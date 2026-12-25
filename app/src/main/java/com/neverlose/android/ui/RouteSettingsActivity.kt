package com.neverlose.android.ui

import android.app.Activity
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.os.Parcelable
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.Toolbar
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.neverlose.android.ui.QxRouteSettingsScreen
import com.neverlose.android.ui.RouteFormCallbacks
import com.neverlose.android.ui.RouteFormState
import com.neverlose.android.ui.setQxContent
import androidx.core.view.ViewCompat
import androidx.preference.EditTextPreference
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceDataStore
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceGroup
import com.github.shadowsocks.plugin.Empty
import com.github.shadowsocks.plugin.fragment.AlertDialogFragment
import com.google.android.material.appbar.CollapsingToolbarLayout
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.neverlose.android.Key
import com.neverlose.android.R
import com.neverlose.android.NeverLose
import com.neverlose.android.database.DataStore
import com.neverlose.android.database.ProfileManager
import com.neverlose.android.database.RuleEntity
import com.neverlose.android.database.NeverLoseDatabase
import com.neverlose.android.database.preference.OnPreferenceDataStoreChangeListener
import com.neverlose.android.ktx.Logs
import com.neverlose.android.ktx.app
import com.neverlose.android.ktx.onMainDispatcher
import com.neverlose.android.ktx.runOnDefaultDispatcher
import com.neverlose.android.utils.PackageCache
import com.neverlose.android.widget.AppListPreference
import com.neverlose.android.widget.ListListener
import com.neverlose.android.widget.OutboundPreference
import kotlinx.parcelize.Parcelize
import com.neverlose.android.core.ui.EditConfigPreference
import com.neverlose.android.ui.bottomsheet.RouteSettingsMenuBottomSheet
import com.neverlose.android.ui.profile.ConfigEditActivity
import com.neverlose.android.ui.toolbar.RouteSettingsMenuController

@Suppress("UNCHECKED_CAST")
class RouteSettingsActivity(
    @LayoutRes resId: Int = R.layout.nl_collapse_layout_list,
) : ThemedActivity(resId),
    OnPreferenceDataStoreChangeListener,
    RouteSettingsMenuBottomSheet.OnOptionClickListener {

    private lateinit var menuController: RouteSettingsMenuController
    private var form by mutableStateOf(RouteFormState())

    fun init(packageName: String?) {
        RuleEntity().apply {
            if (!packageName.isNullOrBlank()) {
                packages = setOf(packageName)
                name = app.getString(R.string.route_for, PackageCache.loadLabel(packageName))
            }
        }.init()
    }

    fun RuleEntity.init() {
        DataStore.routeName = name
        DataStore.serverConfig = config
        DataStore.routeDomain = domains
        DataStore.routeIP = ip
        DataStore.routePort = port
        DataStore.routeSourcePort = sourcePort
        DataStore.routeNetwork = network
        DataStore.routeSource = source
        DataStore.routeProtocol = protocol
        DataStore.routeOutboundRule = outbound
        DataStore.routeOutbound = when (outbound) {
            0L -> 0
            -1L -> 1
            -2L -> 2
            else -> 3
        }
        DataStore.routePackages = packages.joinToString("\n")
    }

    fun RuleEntity.serialize() {
        name = DataStore.routeName
        config = DataStore.serverConfig
        domains = DataStore.routeDomain
        ip = DataStore.routeIP
        port = DataStore.routePort
        sourcePort = DataStore.routeSourcePort
        network = DataStore.routeNetwork
        source = DataStore.routeSource
        protocol = DataStore.routeProtocol
        outbound = when (DataStore.routeOutbound) {
            0 -> 0L
            1 -> -1L
            2 -> -2L
            else -> DataStore.routeOutboundRule
        }
        packages = DataStore.routePackages.split("\n").filter { it.isNotBlank() }.toSet()

        if (DataStore.editingId == 0L) {
            enabled = true
        }
    }

    private lateinit var editConfigPreference: EditConfigPreference

    fun needSave(): Boolean {
        return DataStore.dirty
    }

    fun PreferenceFragmentCompat.createPreferences(
        savedInstanceState: Bundle?,
        rootKey: String?,
    ) {
        addPreferencesFromResource(R.xml.route_preferences)

        val styleValue = DataStore.categoryStyle
        preferenceScreen?.let { screen ->
            updateAllCategoryStyles(styleValue, screen)
        }

        editConfigPreference = findPreference(Key.SERVER_CONFIG)!!
    }

    override fun onResume() {
        super.onResume()
        form = syncForm()

        if (::editConfigPreference.isInitialized) {
            editConfigPreference.notifyChanged()
        }
        
        if (::menuController.isInitialized) {
            menuController.refresh()
        }
    }

    val selectProfileForAdd = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result -> 
        if (result.resultCode == Activity.RESULT_OK) {
            runOnDefaultDispatcher {
                val dataIntent = result.data ?: return@runOnDefaultDispatcher
                val profile = ProfileManager.getProfile(
                    dataIntent.getLongExtra(
                        ProfileSelectActivity.EXTRA_PROFILE_ID, 0
                    )
                ) ?: return@runOnDefaultDispatcher
                DataStore.routeOutboundRule = profile.id
                onMainDispatcher {
                    outbound.value = "3"
                }
            }
        }
    }

    val selectAppList = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        form = syncForm()
    }

    lateinit var outbound: OutboundPreference
    lateinit var apps: AppListPreference

    fun PreferenceFragmentCompat.viewCreated(view: View, savedInstanceState: Bundle?) {
        outbound = findPreference(Key.ROUTE_OUTBOUND)!!
        apps = findPreference(Key.ROUTE_PACKAGES)!!

        outbound.setOnPreferenceChangeListener { _, newValue ->
            if (newValue.toString() == "3") {
                selectProfileForAdd.launch(
                    Intent(
                        this@RouteSettingsActivity, ProfileSelectActivity::class.java
                    )
                )
                false
            } else {
                true
            }
        }

        apps.setOnPreferenceClickListener {
            selectAppList.launch(
                Intent(
                    this@RouteSettingsActivity, AppListActivity::class.java
                )
            )
            true
        }
    }

    fun displayPreferenceDialog(preference: Preference): Boolean {
        return false
    }

    class UnsavedChangesDialogFragment : AlertDialogFragment<Empty, Empty>() {
        override fun AlertDialog.Builder.prepare(listener: DialogInterface.OnClickListener) {
            setTitle(R.string.unsaved_changes_prompt)
            setPositiveButton(R.string.yes) { _, _ ->
                runOnDefaultDispatcher {
                    (requireActivity() as RouteSettingsActivity).saveAndExit()
                }
            }
            setNegativeButton(R.string.no) { _, _ ->
                requireActivity().finish()
            }
            setNeutralButton(android.R.string.cancel, null)
        }
    }

    @Parcelize
    data class ProfileIdArg(val ruleId: Long) : Parcelable
    class DeleteConfirmationDialogFragment : AlertDialogFragment<ProfileIdArg, Empty>() {
        override fun AlertDialog.Builder.prepare(listener: DialogInterface.OnClickListener) {
            setTitle(R.string.delete_route_prompt)
            setPositiveButton(R.string.yes) { _, _ ->
                runOnDefaultDispatcher {
                    ProfileManager.deleteRule(arg.ruleId)
                }
                requireActivity().finish()
            }
            setNegativeButton(R.string.no, null)
        }
    }

    companion object {
        const val EXTRA_ROUTE_ID = "id"
        const val EXTRA_PACKAGE_NAME = "pkg"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setQxContent {
            QxRouteSettingsScreen(
                form = form,
                callbacks = RouteFormCallbacks(
                    onBack = { onBackPressed() },
                    onNameChange = { form = form.copy(name = it); DataStore.routeName = it },
                    onDomainChange = { form = form.copy(domain = it); DataStore.routeDomain = it },
                    onIpChange = { form = form.copy(ip = it); DataStore.routeIP = it },
                    onPortChange = { form = form.copy(port = it); DataStore.routePort = it },
                    onSourcePortChange = { form = form.copy(sourcePort = it); DataStore.routeSourcePort = it },
                    onNetworkChange = { form = form.copy(network = it); DataStore.routeNetwork = it },
                    onSourceChange = { form = form.copy(source = it); DataStore.routeSource = it },
                    onProtocolChange = { form = form.copy(protocol = it); DataStore.routeProtocol = it },
                    onOpenConfig = { startActivity(Intent(this@RouteSettingsActivity, ConfigEditActivity::class.java)) },
                    onOpenApps = { selectAppList.launch(Intent(this@RouteSettingsActivity, AppListActivity::class.java)) },
                    onSelectOutbound = { value ->
                        form = form.copy(outbound = value)
                        if (value == 3) {
                            selectProfileForAdd.launch(Intent(this@RouteSettingsActivity, ProfileSelectActivity::class.java))
                        } else {
                            DataStore.routeOutbound = value
                        }
                    },
                    onSave = { runOnDefaultDispatcher { saveAndExit() } },
                    onDelete = { confirmDelete() },
                ),
            )
        }

        if (savedInstanceState == null) {
            val editingId = intent.getLongExtra(EXTRA_ROUTE_ID, 0L)
            DataStore.editingId = editingId
            runOnDefaultDispatcher {
                if (editingId == 0L) {
                    onMainDispatcher { form = syncForm() }
                    init(intent.getStringExtra(EXTRA_PACKAGE_NAME))
                } else {
                    val ruleEntity = NeverLoseDatabase.rulesDao.getById(editingId)
                    if (ruleEntity == null) {
                        onMainDispatcher { finish() }
                        return@runOnDefaultDispatcher
                    }
                    ruleEntity.init()
                    onMainDispatcher { form = syncForm() }
                }
                onMainDispatcher {
                    form = syncForm()
                    DataStore.dirty = false
                    DataStore.profileCacheStore.registerChangeListener(this@RouteSettingsActivity)
                }
            }
        }
    }

    private fun syncForm(): RouteFormState {
        val appsCount = DataStore.routePackages.split("\n").count { it.isNotBlank() }
        val configLines = DataStore.serverConfig.split("\n").count { it.isNotBlank() }
        val nodeName = if (DataStore.routeOutboundRule != 0L) {
            NeverLoseDatabase.proxyDao.getById(DataStore.routeOutboundRule)?.displayName() ?: ""
        } else ""
        return RouteFormState(
            name = DataStore.routeName,
            configSummary = if (configLines == 0) "未设置" else "$configLines 行",
            appsSummary = if (appsCount == 0) "未设置" else "$appsCount 个应用",
            domain = DataStore.routeDomain,
            ip = DataStore.routeIP,
            port = DataStore.routePort,
            sourcePort = DataStore.routeSourcePort,
            network = DataStore.routeNetwork,
            source = DataStore.routeSource,
            protocol = DataStore.routeProtocol,
            outbound = DataStore.routeOutbound,
            nodeName = nodeName,
        )
    }

    private fun confirmDelete() {
        if (DataStore.editingId == 0L) {
            finish()
            return
        }
        MaterialAlertDialogBuilder(this@RouteSettingsActivity)
            .setTitle("删除路由")
            .setMessage("确定删除这条路由规则？")
            .setPositiveButton("删除") { _, _ ->
                val id = DataStore.editingId
                runOnDefaultDispatcher {
                    ProfileManager.deleteRule(id)
                    onMainDispatcher { finish() }
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    suspend fun saveAndExit() {

        if (!needSave()) {
            onMainDispatcher {
                MaterialAlertDialogBuilder(this@RouteSettingsActivity).setTitle(R.string.empty_route)
                    .setMessage(R.string.empty_route_notice)
                    .setPositiveButton(android.R.string.ok, null)
                    .show()
            }
            return
        }

        val editingId = DataStore.editingId
        if (editingId == 0L) {
            if (intent.hasExtra(EXTRA_PACKAGE_NAME)) {
                setResult(RESULT_OK, Intent())
            }

            ProfileManager.createRule(RuleEntity().apply { serialize() })
        } else {
            val entity = NeverLoseDatabase.rulesDao.getById(DataStore.editingId)
            if (entity == null) {
                finish()
                return
            }
            ProfileManager.updateRule(entity.apply { serialize() })
        }
        finish()

    }

    override fun onOptionClicked(viewId: Int) {
        when (viewId) {
            R.id.action_apply -> runOnDefaultDispatcher { saveAndExit() }
            R.id.action_delete -> confirmDelete()
        }
    }

    override fun onBackPressed() {
        if (needSave()) {
            UnsavedChangesDialogFragment().apply { key() }.show(supportFragmentManager, null)
        } else super.onBackPressed()
    }

    override fun onDestroy() {
        DataStore.profileCacheStore.unregisterChangeListener(this)
        super.onDestroy()
    }

    override fun onPreferenceDataStoreChanged(store: PreferenceDataStore, key: String) {
        if (key != Key.PROFILE_DIRTY) {
            DataStore.dirty = true
        }
    }

    class MyPreferenceFragmentCompat : PreferenceFragmentCompat() {

        var activity: RouteSettingsActivity? = null

        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            preferenceManager.preferenceDataStore = DataStore.profileCacheStore
            try {
                activity = (requireActivity() as RouteSettingsActivity).apply {
                    createPreferences(savedInstanceState, rootKey)
                }
            } catch (e: Exception) {
                Toast.makeText(
                    NeverLose.application,
                    "Error on createPreferences, please try again.",
                    Toast.LENGTH_SHORT
                ).show()
                Logs.e(e)
            }
        }

        override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
            super.onViewCreated(view, savedInstanceState)

            ViewCompat.setOnApplyWindowInsetsListener(listView, ListListener)

            activity?.apply {
                viewCreated(view, savedInstanceState)
            }
        }

        fun handleOptionClick(itemId: Int) {
            when (itemId) {
                R.id.action_delete -> {
                    if (DataStore.editingId == 0L) {
                        requireActivity().finish()
                    } else {
                        DeleteConfirmationDialogFragment().apply {
                            arg(ProfileIdArg(DataStore.editingId))
                            key()
                        }.show(parentFragmentManager, null)
                    }
                }

                R.id.action_apply -> {
                    runOnDefaultDispatcher {
                        activity?.saveAndExit()
                    }
                }
            }
        }

        override fun onDisplayPreferenceDialog(preference: Preference) {
            activity?.apply {
                if (displayPreferenceDialog(preference)) return
            }
            super.onDisplayPreferenceDialog(preference)
        }

    }

    object PasswordSummaryProvider : Preference.SummaryProvider<EditTextPreference> {

        override fun provideSummary(preference: EditTextPreference): CharSequence {
            val text = preference.text
            return if (text.isNullOrBlank()) {
                preference.context.getString(androidx.preference.R.string.not_set)
            } else {
                "\u2022".repeat(text.length)
            }
        }

    }

    private fun updateAllCategoryStyles(styleValue: String?, group: PreferenceGroup) {
        val newLayout = when (styleValue) {
            "style1" -> R.layout.nl_preference_category_1
            "style2" -> R.layout.nl_preference_category_2
            "style3" -> R.layout.nl_preference_category_3
            "style4" -> R.layout.nl_preference_category_4
            "style5" -> R.layout.nl_preference_category_5
            "style6" -> R.layout.nl_preference_category_6
            "style7" -> R.layout.nl_preference_category_7
            "style8" -> R.layout.nl_preference_category_8
            "style9" -> R.layout.nl_preference_category_9
            "style10" -> R.layout.nl_preference_category_10
            else -> R.layout.nl_preference_category_1
        }

        for (i in 0 until group.preferenceCount) {
            val preference = group.getPreference(i)
            if (preference is PreferenceCategory) {
                preference.layoutResource = newLayout
            }
            if (preference is PreferenceGroup) {
                updateAllCategoryStyles(styleValue, preference)
            }
        }
    }
}
