package com.neverlose.android.presentation

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.neverlose.android.database.DataStore
import com.neverlose.android.database.ProfileManager
import com.neverlose.android.database.RuleEntity
import com.neverlose.android.database.NeverLoseDatabase
import com.neverlose.android.ktx.app
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Immutable
data class RuleItemUi(
    val id: Long,
    val name: String,
    val summary: String,
    val outboundCode: Long,
    val outboundLabel: String,
    val enabled: Boolean,
)

@Immutable
data class RouteUiState(
    val rules: List<RuleItemUi> = emptyList(),
    val qxText: String = "",
)

class RouteViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RouteUiState())
    val uiState: StateFlow<RouteUiState> = _uiState.asStateFlow()

    var onNeedReload: (() -> Unit)? = null

    private var cachedRules: List<RuleEntity> = emptyList()

    private val ruleListener = object : ProfileManager.RuleListener {
        override suspend fun onAdd(rule: RuleEntity) {
            reload()
            notifyReload()
        }

        override suspend fun onUpdated(rule: RuleEntity) {
            reload()
            notifyReload()
        }

        override suspend fun onRemoved(ruleId: Long) {
            reload()
            notifyReload()
        }

        override suspend fun onCleared() {
            cachedRules = emptyList()
            _uiState.update { it.copy(rules = emptyList()) }
            notifyReload()
        }
    }

    init {
        ProfileManager.addListener(ruleListener)
        reload()
    }

    override fun onCleared() {
        ProfileManager.removeListener(ruleListener)
        onNeedReload = null
        super.onCleared()
    }

    private suspend fun notifyReload() {
        withContext(Dispatchers.Main) {
            onNeedReload?.invoke()
        }
    }

    fun reload() {
        viewModelScope.launch(Dispatchers.IO) {
            var rules = ProfileManager.getRules()
            if (importBundledQxIfNeeded()) rules = ProfileManager.getRules()
            val mapped = rules.map { it.toUi() }
            val qxText = rules.filter { it.name.startsWith(QX_PREFIX) }
                .joinToString("\n") { it.toQxLine() }
            cachedRules = rules
            _uiState.update { it.copy(rules = mapped, qxText = qxText) }
        }
    }

    /** Replaces every QX rule with the edited Quantumult X rule text. */
    fun replaceQxRules(text: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val parsed = QxFilterParser.parse(text)
            cachedRules.filter { it.name.startsWith(QX_PREFIX) }
                .forEach { ProfileManager.deleteRule(it.id) }
            for (rule in parsed.rules) {
                rule.userOrder = NeverLoseDatabase.rulesDao.nextOrder() ?: 1L
                NeverLoseDatabase.rulesDao.createRule(rule)
            }
            reload()
        }
    }

    /** Imports the bundled Quantumult X rule sets once (Advertising + ChinaMax samples). */
    private fun importBundledQxIfNeeded(): Boolean {
        val ctx = app
        val prefs = ctx.getSharedPreferences("neverlose_qx_bundled", android.content.Context.MODE_PRIVATE)
        if (prefs.getBoolean("imported", false)) return false
        val existing = NeverLoseDatabase.rulesDao.allRules()
        if (existing.any { it.name.startsWith(QX_PREFIX) }) {
            prefs.edit().putBoolean("imported", true).apply()
            return false
        }
        val names = runCatching { ctx.assets.list("qx_rules") }.getOrNull()
            ?.filter { it.endsWith(".list") }.orEmpty()
        var added = 0
        for (file in names) {
            val text = runCatching {
                ctx.assets.open("qx_rules/$file").bufferedReader().use { it.readText() }
            }.getOrNull() ?: continue
            val result = QxFilterParser.parse(text)
            for (rule in result.rules) {
                rule.userOrder = NeverLoseDatabase.rulesDao.nextOrder() ?: 1L
                NeverLoseDatabase.rulesDao.createRule(rule)
                added++
            }
        }
        if (added > 0) prefs.edit().putBoolean("imported", true).apply()
        return added > 0
    }

    fun toggleRule(ruleId: Long, enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val target = cachedRules.firstOrNull { it.id == ruleId }
                ?: NeverLoseDatabase.rulesDao.getById(ruleId)
                ?: return@launch
            target.enabled = enabled
            NeverLoseDatabase.rulesDao.updateRule(target)
            cachedRules = cachedRules.map { if (it.id == ruleId) target else it }
            _uiState.update { state ->
                state.copy(
                    rules = state.rules.map { item ->
                        if (item.id == ruleId) item.copy(enabled = enabled) else item
                    }
                )
            }
            notifyReload()
        }
    }

    fun moveRule(ruleId: Long, delta: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = cachedRules.toMutableList()
            val index = current.indexOfFirst { it.id == ruleId }
            val targetIndex = index + delta
            if (index == -1 || targetIndex !in current.indices) return@launch

            val first = current[index]
            val second = current[targetIndex]
            val swappedOrder = first.userOrder
            first.userOrder = second.userOrder
            second.userOrder = swappedOrder

            current[index] = second
            current[targetIndex] = first
            cachedRules = current

            NeverLoseDatabase.rulesDao.updateRules(listOf(first, second))
            val mapped = current.map { it.toUi() }
            _uiState.update { it.copy(rules = mapped) }

            notifyReload()
        }
    }

    fun setQxRulesEnabled(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val qxRules = cachedRules.filter { it.name.startsWith(QX_PREFIX) }
            val geoRules = cachedRules.filter { r ->
                r.domains == "geosite:category-ads-all" || r.domains == "geosite:cn" || r.ip == "geoip:cn"
            }
            if (qxRules.isEmpty() && geoRules.isEmpty()) return@launch
            val targets = qxRules + geoRules
            targets.forEach { it.enabled = enabled }
            NeverLoseDatabase.rulesDao.updateRules(targets)
            val geoIds = geoRules.map { it.id }.toSet()
            cachedRules = cachedRules.map { rule ->
                if (rule.name.startsWith(QX_PREFIX)) {
                    qxRules.firstOrNull { it.id == rule.id } ?: rule
                } else {
                    rule
                }
            }
            _uiState.update { state ->
                state.copy(
                    rules = state.rules.map { item ->
                        if (item.name.startsWith(QX_PREFIX) || item.id in geoIds) item.copy(enabled = enabled) else item
                    }
                )
            }
            notifyReload()
        }
    }

    fun clearQxRules() {
        viewModelScope.launch(Dispatchers.IO) {
            cachedRules.filter { it.name.startsWith(QX_PREFIX) }
                .forEach { ProfileManager.deleteRule(it.id) }
        }
    }

    fun deleteRule(ruleId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            ProfileManager.deleteRule(ruleId)
        }
    }

    fun resetRules() {
        viewModelScope.launch(Dispatchers.IO) {
            NeverLoseDatabase.rulesDao.reset()
            DataStore.rulesFirstCreate = false
            reload()
            notifyReload()
        }
    }

    private fun RuleEntity.toUi(): RuleItemUi = RuleItemUi(
        id = id,
        name = displayName(),
        summary = mkSummary(),
        outboundCode = outbound,
        outboundLabel = displayOutbound(),
        enabled = enabled,
    )

    private fun RuleEntity.toQxLine(): String {
        val type = name.removePrefix(QX_PREFIX).substringBefore(" · ").uppercase()
        val value = name.removePrefix(QX_PREFIX).substringAfter(" · ", "")
        val policy = when (outbound) {
            -1L -> "DIRECT"
            -2L -> "REJECT"
            else -> "PROXY"
        }
        return "$type, $value, $policy"
    }

    companion object {
        const val QX_PREFIX = "QX · "
    }
}
