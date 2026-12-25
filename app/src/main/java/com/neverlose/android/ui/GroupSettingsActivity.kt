package com.neverlose.android.ui

import com.neverlose.android.ui.QxPreferenceHost
import com.neverlose.android.ui.setQxContent

import android.annotation.SuppressLint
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
import androidx.preference.*
import com.github.shadowsocks.plugin.Empty
import com.github.shadowsocks.plugin.fragment.AlertDialogFragment
import com.neverlose.android.GroupType
import com.neverlose.android.Key
import com.neverlose.android.R
import com.neverlose.android.NeverLose
import com.neverlose.android.database.*
import com.neverlose.android.database.preference.OnPreferenceDataStoreChangeListener
import com.neverlose.android.ktx.Logs
import com.neverlose.android.ktx.applyDefaultValues
import com.neverlose.android.ktx.onMainDispatcher
import com.neverlose.android.ktx.runOnDefaultDispatcher
import com.neverlose.android.widget.OutboundPreference
import kotlinx.parcelize.Parcelize
import com.takisoft.preferencex.SimpleMenuPreference
import com.google.android.material.appbar.CollapsingToolbarLayout
import com.neverlose.android.ui.bottomsheet.GroupSettingsMenuBottomSheet
import com.neverlose.android.ui.toolbar.GroupSettingsMenuController

@Suppress("UNCHECKED_CAST")
class GroupSettingsActivity(
    @LayoutRes resId: Int = R.layout.nl_collapse_layout,
) : ThemedActivity(resId),
    OnPreferenceDataStoreChangeListener,
    GroupSettingsMenuBottomSheet.OnOptionClickListener {

    private lateinit var frontProxyPreference: OutboundPreference
    private lateinit var landingProxyPreference: OutboundPreference
    
    private lateinit var menuController: GroupSettingsMenuController

    fun ProxyGroup.init() {
        DataStore.groupName = name ?: ""
        DataStore.groupType = type
        DataStore.groupOrder = order
        DataStore.groupIsSelector = isSelector
        DataStore.groupIsLoadBalance = isLoadBalance
        DataStore.groupLoadBalanceStrategy = loadBalanceStrategy
        DataStore.groupLoadBalanceUrl = loadBalanceUrl
        DataStore.groupLoadBalanceInterval = loadBalanceInterval
        DataStore.groupLoadBalanceIdleTimeout = loadBalanceIdleTimeout
        DataStore.groupLoadBalanceInterruptExistConnections = loadBalanceInterruptExistConnections

        DataStore.frontProxy = frontProxy
        DataStore.landingProxy = landingProxy
        DataStore.frontProxyTmp = if (frontProxy >= 0) 3 else 0
        DataStore.landingProxyTmp = if (landingProxy >= 0) 3 else 0

        val subscription = subscription ?: SubscriptionBean().applyDefaultValues()
        DataStore.subscriptionLink = subscription.link
        DataStore.subscriptionForceResolve = subscription.forceResolve
        DataStore.subscriptionDeduplication = subscription.deduplication
        DataStore.subscriptionUpdateWhenConnectedOnly = subscription.updateWhenConnectedOnly
        DataStore.subscriptionUserAgent = subscription.customUserAgent
        DataStore.subscriptionAutoUpdate = subscription.autoUpdate
        DataStore.subscriptionAutoUpdateDelay = subscription.autoUpdateDelay
    }

    fun ProxyGroup.serialize() {
        name = DataStore.groupName.takeIf { it.isNotBlank() } ?: "My group"
        type = DataStore.groupType
        order = DataStore.groupOrder
        isSelector = DataStore.groupIsSelector
        isLoadBalance = DataStore.groupIsLoadBalance && !isSelector
        loadBalanceStrategy = DataStore.groupLoadBalanceStrategy.ifBlank { "consistent-hashing" }
        loadBalanceUrl = DataStore.groupLoadBalanceUrl
        loadBalanceInterval = DataStore.groupLoadBalanceInterval
        loadBalanceIdleTimeout = DataStore.groupLoadBalanceIdleTimeout
        loadBalanceInterruptExistConnections = DataStore.groupLoadBalanceInterruptExistConnections

        frontProxy = if (DataStore.frontProxyTmp == 3) DataStore.frontProxy else -1
        landingProxy = if (DataStore.landingProxyTmp == 3) DataStore.landingProxy else -1

        val isSubscription = type == GroupType.SUBSCRIPTION
        if (isSubscription) {
            subscription = (subscription ?: SubscriptionBean().applyDefaultValues()).apply {
                link = DataStore.subscriptionLink
                forceResolve = DataStore.subscriptionForceResolve
                deduplication = DataStore.subscriptionDeduplication
                updateWhenConnectedOnly = DataStore.subscriptionUpdateWhenConnectedOnly
                customUserAgent = DataStore.subscriptionUserAgent
                autoUpdate = DataStore.subscriptionAutoUpdate
                autoUpdateDelay = DataStore.subscriptionAutoUpdateDelay
            }
        }
    }

    fun needSave(): Boolean {
        if (!DataStore.dirty) return false
        return true
    }

    fun PreferenceFragmentCompat.createPreferences(
        savedInstanceState: Bundle?,
        rootKey: String?,
    ) {
        addPreferencesFromResource(R.xml.group_preferences)

        fun styleRows(group: PreferenceGroup) {
            for (index in 0 until group.preferenceCount) {
                val row = group.getPreference(index)
                row.layoutResource = R.layout.qx_group_row
                row.widgetLayoutResource = 0
                if (row is PreferenceGroup) styleRows(row)
            }
        }
        styleRows(preferenceScreen)

        frontProxyPreference = findPreference(Key.GROUP_FRONT_PROXY)!!
        frontProxyPreference.apply {
            setEntries(R.array.front_proxy_entry)
            setEntryValues(R.array.front_proxy_value)
            setOnPreferenceChangeListener { _, newValue ->
                if (newValue.toString() == "3") {
                    selectProfileForAddFront.launch(
                        Intent(this@GroupSettingsActivity, ProfileSelectActivity::class.java)
                    )
                    false
                } else {
                    true
                }
            }
        }
        landingProxyPreference = findPreference(Key.GROUP_LANDING_PROXY)!!
        landingProxyPreference.apply {
            setEntries(R.array.front_proxy_entry)
            setEntryValues(R.array.front_proxy_value)
            setOnPreferenceChangeListener { _, newValue ->
                if (newValue.toString() == "3") {
                    selectProfileForAddLanding.launch(
                        Intent(this@GroupSettingsActivity, ProfileSelectActivity::class.java)
                    )
                    false
                } else {
                    true
                }
            }
        }

        val groupType = findPreference<SimpleMenuPreference>(Key.GROUP_TYPE)!!
        val groupSubscription = findPreference<PreferenceCategory>(Key.GROUP_SUBSCRIPTION)!!
        val subscriptionUpdate = findPreference<PreferenceCategory>(Key.SUBSCRIPTION_UPDATE)!!

        fun updateGroupType(groupType: Int = DataStore.groupType) {
            val isSubscription = groupType == GroupType.SUBSCRIPTION
            groupSubscription.isVisible = isSubscription
            subscriptionUpdate.isVisible = isSubscription
        }
        updateGroupType()
        groupType.setOnPreferenceChangeListener { _, newValue ->
            updateGroupType((newValue as String).toInt())
            true
        }

        val selector = findPreference<SwitchPreference>(Key.GROUP_IS_SELECTOR)!!
        val balance = findPreference<SwitchPreference>(Key.GROUP_IS_LOAD_BALANCE)!!
        val options = listOf(
            Key.GROUP_LOAD_BALANCE_STRATEGY, Key.GROUP_LOAD_BALANCE_URL,
            Key.GROUP_LOAD_BALANCE_INTERVAL, Key.GROUP_LOAD_BALANCE_IDLE_TIMEOUT,
            Key.GROUP_LOAD_BALANCE_INTERRUPT_EXIST_CONNECTIONS,
        ).map { findPreference<Preference>(it)!! }
        fun showOptions(show: Boolean) = options.forEach { it.isVisible = show }
        showOptions(balance.isChecked)
        selector.setOnPreferenceChangeListener { _, value ->
            if (value == true) {
                balance.isChecked = false
                showOptions(false)
            }
            true
        }
        balance.setOnPreferenceChangeListener { _, value ->
            if (value == true) selector.isChecked = false
            showOptions(value == true)
            true
        }

        val subscriptionAutoUpdate =
            findPreference<SwitchPreference>(Key.SUBSCRIPTION_AUTO_UPDATE)!!
        val subscriptionAutoUpdateDelay =
            findPreference<EditTextPreference>(Key.SUBSCRIPTION_AUTO_UPDATE_DELAY)!!

        subscriptionAutoUpdateDelay.isVisible = subscriptionAutoUpdate.isChecked
        subscriptionAutoUpdateDelay.setOnPreferenceChangeListener { _, newValue ->
            val delay = (newValue as String).toIntOrNull()
            if (delay == null) {
                false
            } else {
                delay >= 15
            }
        }
        subscriptionAutoUpdate.setOnPreferenceChangeListener { _, newValue ->
            subscriptionAutoUpdateDelay.isVisible = (newValue as Boolean)
            true
        }
    }

    class UnsavedChangesDialogFragment : AlertDialogFragment<Empty, Empty>() {
        override fun AlertDialog.Builder.prepare(listener: DialogInterface.OnClickListener) {
            setTitle(R.string.unsaved_changes_prompt)
            setPositiveButton(R.string.yes) { _, _ ->
                runOnDefaultDispatcher {
                    (requireActivity() as GroupSettingsActivity).saveAndExit()
                }
            }
            setNegativeButton(R.string.no) { _, _ ->
                requireActivity().finish()
            }
            setNeutralButton(android.R.string.cancel, null)
        }
    }

    @Parcelize
    data class GroupIdArg(val groupId: Long) : Parcelable
    class DeleteConfirmationDialogFragment : AlertDialogFragment<GroupIdArg, Empty>() {
        override fun AlertDialog.Builder.prepare(listener: DialogInterface.OnClickListener) {
            setTitle(R.string.delete_group_prompt)
            setPositiveButton(R.string.yes) { _, _ ->
                runOnDefaultDispatcher {
                    GroupManager.deleteGroup(arg.groupId)
                }
                requireActivity().finish()
            }
            setNegativeButton(R.string.no, null)
        }
    }

    companion object {
        const val EXTRA_GROUP_ID = "id"
    }

    @SuppressLint("CommitTransaction")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            val editingId = intent.getLongExtra(EXTRA_GROUP_ID, 0L)
            DataStore.editingId = editingId
            runOnDefaultDispatcher {
                if (editingId == 0L) {
                    ProxyGroup().init()
                } else {
                    val entity = NeverLoseDatabase.groupDao.getById(editingId)
                    if (entity == null) {
                        onMainDispatcher { finish() }
                        return@runOnDefaultDispatcher
                    }
                    entity.init()
                }
                onMainDispatcher {
                    DataStore.dirty = false
                    showEditor()
                }
            }
        } else {
            showEditor()
        }
    }

    private fun showEditor() {
        if (isFinishing || isDestroyed) return
        DataStore.profileCacheStore.registerChangeListener(this)
        setQxContent {
            QxPreferenceHost(
                title = getString(R.string.group_settings),
                onBack = { onBackPressed() },
                onSave = { runOnDefaultDispatcher { saveAndExit() } },
                grouped = true,
                onDelete = if (intent.getLongExtra(EXTRA_GROUP_ID, 0L) != 0L) ::confirmDelete else null,
                fragmentManager = supportFragmentManager,
            ) { MyPreferenceFragmentCompat() }
        }
    }

    private fun confirmDelete() {
        if (DataStore.editingId == 0L) {
            finish()
            return
        }
        val id = DataStore.editingId
        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle("删除分组")
            .setMessage("确定删除这个分组？")
            .setPositiveButton("删除") { _, _ ->
                runOnDefaultDispatcher {
                    com.neverlose.android.database.GroupManager.deleteGroup(id)
                    onMainDispatcher { finish() }
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        if (::menuController.isInitialized) {
            menuController.refresh()
        }
    }

    suspend fun saveAndExit() {

        val editingId = DataStore.editingId
        if (editingId == 0L) {
            GroupManager.createGroup(ProxyGroup().apply { serialize() })
        } else if (needSave()) {
            val entity = NeverLoseDatabase.groupDao.getById(DataStore.editingId)
            if (entity == null) {
                finish()
                return
            }
            val keepUserInfo = (entity.type == GroupType.SUBSCRIPTION &&
                    DataStore.groupType == GroupType.SUBSCRIPTION &&
                    entity.subscription?.link == DataStore.subscriptionLink)
            if (!keepUserInfo) {
                entity.subscription?.subscriptionUserinfo = "";
            }
            GroupManager.updateGroup(entity.apply { serialize() })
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

        var activity: GroupSettingsActivity? = null

        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            preferenceManager.preferenceDataStore = DataStore.profileCacheStore
            try {
                activity = (requireActivity() as GroupSettingsActivity).apply {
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

            setDivider(null)
            listView.itemAnimator = null
            listView.clipToPadding = false
            val density = resources.displayMetrics.density
            listView.setPadding(0, (8 * density).toInt(), 0, (32 * density).toInt())
        }

        override fun onCreateAdapter(preferenceScreen: PreferenceScreen): androidx.recyclerview.widget.RecyclerView.Adapter<*> {
            return com.neverlose.android.ui.GroupPreferenceAdapter(preferenceScreen)
        }

        fun handleOptionClick(itemId: Int) {
            when (itemId) {
                R.id.action_delete -> {
                    if (DataStore.editingId == 0L) {
                        requireActivity().finish()
                    } else {
                        DeleteConfirmationDialogFragment().apply {
                            arg(GroupIdArg(DataStore.editingId))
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

    val selectProfileForAddFront = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (it.resultCode == Activity.RESULT_OK) runOnDefaultDispatcher {
            val profile = ProfileManager.getProfile(
                it.data!!.getLongExtra(ProfileSelectActivity.EXTRA_PROFILE_ID, 0)
            ) ?: return@runOnDefaultDispatcher
            DataStore.frontProxy = profile.id
            onMainDispatcher {
                frontProxyPreference.value = "3"
            }
        }
    }

    val selectProfileForAddLanding = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (it.resultCode == Activity.RESULT_OK) runOnDefaultDispatcher {
            val profile = ProfileManager.getProfile(
                it.data!!.getLongExtra(ProfileSelectActivity.EXTRA_PROFILE_ID, 0)
            ) ?: return@runOnDefaultDispatcher
            DataStore.landingProxy = profile.id
            onMainDispatcher {
                landingProxyPreference.value = "3"
            }
        }
    }
}
