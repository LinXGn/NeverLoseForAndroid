package com.neverlose.android.ui

import android.Manifest.permission.POST_NOTIFICATIONS
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.RemoteException
import android.view.Gravity
import android.view.KeyEvent
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.annotation.IdRes
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.preference.PreferenceDataStore
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.neverlose.android.ui.QxFloatingNav
import com.neverlose.android.ui.QxHomeFragment
import com.neverlose.android.ui.QxAtomsFragment
import com.neverlose.android.ui.QxRuntimeState
import com.neverlose.android.ui.qxComposeView
import com.neverlose.android.presentation.TrafficLedger
import com.neverlose.android.BuildConfig
import com.neverlose.android.GroupType
import com.neverlose.android.R
import com.neverlose.android.NeverLose
import com.neverlose.android.aidl.INeverLoseService
import com.neverlose.android.aidl.SpeedDisplayData
import com.neverlose.android.aidl.TrafficData
import com.neverlose.android.bg.BaseService
import com.neverlose.android.bg.ServiceConnectionClient
import com.neverlose.android.database.DataStore
import com.neverlose.android.database.GroupManager
import com.neverlose.android.database.ProfileManager
import com.neverlose.android.database.ProxyGroup
import com.neverlose.android.database.SubscriptionBean
import com.neverlose.android.database.preference.OnPreferenceDataStoreChangeListener
import com.neverlose.android.databinding.LayoutMainBinding
import com.neverlose.android.fmt.AbstractBean
import com.neverlose.android.fmt.KryoConverters
import com.neverlose.android.fmt.PluginEntry
import com.neverlose.android.group.GroupInterfaceAdapter
import com.neverlose.android.group.GroupUpdater
import com.neverlose.android.ktx.*
import com.neverlose.android.utils.showBlur
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.neverlose.android.presentation.AppUpdates
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import com.neverlose.android.core.utils.Util

/**
 * Single activity shell for Never Lose For Android. The old launcher chrome (stats bar,
 * floating Qx button, quick actions, snowflakes, banners, drawer) is gone; the only
 * overlays are the QX style pages themselves and the floating capsule navigation.
 */
class MainActivity : ThemedActivity(),
    ServiceConnectionClient.Callback,
    OnPreferenceDataStoreChangeListener,
    NavigationHost {

    lateinit var binding: LayoutMainBinding

    /** Runtime state for the Quantumult X style home screen (Never Lose). */
    val qxRuntime = MutableStateFlow(QxRuntimeState())
    private val qxNavVisible = MutableStateFlow(false)
    private val qxNavSelected = MutableStateFlow(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val night = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !night
            isAppearanceLightNavigationBars = !night
        }
        @Suppress("DEPRECATION")
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        @Suppress("DEPRECATION")
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
        binding = LayoutMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val (grandTx, grandRx) = TrafficLedger.totals(this)
        qxRuntime.update { it.copy(grandTx = grandTx, grandRx = grandRx) }

        if (savedInstanceState == null) {
            displayFragmentWithId(R.id.nav_qx_home)
        }

        supportFragmentManager.addOnBackStackChangedListener { syncNavigation() }
        syncNavigation()
        onBackPressedDispatcher.addCallback(this) {
            when {
                supportFragmentManager.backStackEntryCount > 0 -> supportFragmentManager.popBackStack()
                supportFragmentManager.findFragmentById(R.id.fragment_holder) is QxHomeFragment -> moveTaskToBack(true)
                else -> displayFragmentWithId(R.id.nav_qx_home)
            }
        }

        setupQxFloatingNav()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (true) {
                    AppUpdates.check()
                    AppUpdates.newNotice()?.let { tag ->
                        snackbar(getString(R.string.updates_notice, tag))
                            .setAction(R.string.updates_title) { displayFragmentWithId(R.id.nav_settings) }
                            .show()
                    }
                    delay(6 * 3_600_000L)
                }
            }
        }

        changeState(BaseService.State.Idle)
        connection.connect(this, this)
        DataStore.configurationStore.registerChangeListener(this)
        GroupManager.userInterface = GroupInterfaceAdapter(this)

        if (intent?.action == Intent.ACTION_VIEW) {
            onNewIntent(intent)
        }

        if (Build.VERSION.SDK_INT >= 33) {
            val checkPermission = ContextCompat.checkSelfPermission(this@MainActivity, POST_NOTIFICATIONS)
            if (checkPermission != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this@MainActivity, arrayOf(POST_NOTIFICATIONS), 0
                )
            }
        }

        if (isPreview && !DataStore.hidePreviewDialog) {
            MaterialAlertDialogBuilder(this)
                .setTitle(BuildConfig.PRE_VERSION_NAME)
                .setMessage(R.string.preview_version_hint)
                .setPositiveButton(android.R.string.ok, null)
                .setNegativeButton(R.string.hide) { _, _ ->
                    DataStore.hidePreviewDialog = true
                }
                .showBlur()
        }
    }

    override fun showNavigationSheet() {
        displayFragmentWithId(R.id.nav_qx_home, reverseAnim = true)
    }

    /** Kept for NavMenuController compatibility; routes to the home screen. */
    fun showOriginalNavigationSheet() {
        showNavigationSheet()
    }

    @Suppress("CommitTransaction")
    fun displayFragment(fragment: ToolbarFragment, reverseAnim: Boolean = false) {
        val manager = supportFragmentManager
        if (manager.isStateSaved) return
        manager.executePendingTransactions()
        val current = manager.findFragmentById(R.id.fragment_holder)
        if (current?.javaClass == fragment.javaClass && current.arguments == fragment.arguments) return
        if (fragment is QxHomeFragment && manager.backStackEntryCount > 0) {
            manager.popBackStackImmediate(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE)
            if (manager.findFragmentById(R.id.fragment_holder) is QxHomeFragment) return
        }
        val transaction = manager.beginTransaction()
            .setReorderingAllowed(true)
            .setCustomAnimations(R.anim.nl_fade_in, R.anim.nl_fade_out, R.anim.nl_fade_in, R.anim.nl_fade_out)
            .replace(R.id.fragment_holder, fragment)
        if (current != null && fragment !is QxHomeFragment) transaction.addToBackStack(null)
        transaction.commit()
        updateNavigation(fragment)
    }

    private fun syncNavigation() {
        val fragment = supportFragmentManager.findFragmentById(R.id.fragment_holder) ?: return
        updateNavigation(fragment)
    }

    private fun updateNavigation(fragment: androidx.fragment.app.Fragment) {
        when (fragment) {
            is QxHomeFragment -> {
                qxNavSelected.value = 0
                qxNavVisible.value = true
            }
            is ConfigurationFragment -> {
                qxNavSelected.value = 1
                qxNavVisible.value = !fragment.select
            }
            is ToolsFragment -> {
                qxNavSelected.value = 2
                qxNavVisible.value = true
            }
            is SettingsFragment -> {
                qxNavSelected.value = if (fragment is ExtensionsFragment) 3 else 4
                qxNavVisible.value = true
            }
            else -> qxNavVisible.value = false
        }
    }

    fun displayFragmentWithId(@IdRes id: Int, reverseAnim: Boolean = false): Boolean {
        when (id) {
            R.id.nav_qx_home -> displayFragment(QxHomeFragment(), reverseAnim)
            R.id.nav_configuration -> displayFragment(ConfigurationFragment(), reverseAnim)
            R.id.nav_group -> displayFragment(GroupFragment())
            R.id.nav_route -> displayFragment(RouteFragment())
            R.id.nav_settings -> displayFragment(SettingsFragment())
            R.id.nav_traffic -> displayFragment(WebviewFragment())
            R.id.nav_tools -> displayFragment(ToolsFragment())
            R.id.nav_logcat -> displayFragment(LogcatFragment())
            R.id.nav_about -> displayFragment(AboutFragment())
            R.id.nav_qx_atoms -> displayFragment(QxAtomsFragment())
            else -> return false
        }
        return true
    }

    private fun setupQxFloatingNav() {
        val nav = qxComposeView {
            val visible by qxNavVisible.collectAsState()
            val selected by qxNavSelected.collectAsState()
            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            ) {
                QxFloatingNav(selectedIndex = selected) { index ->
                    when (index) {
                        0 -> displayFragmentWithId(R.id.nav_qx_home)
                        1 -> displayFragmentWithId(R.id.nav_configuration)
                        2 -> displayFragmentWithId(R.id.nav_tools)
                        3 -> displayFragment(ExtensionsFragment())
                        4 -> displayFragmentWithId(R.id.nav_settings)
                    }
                }
            }
        }
        val lp = CoordinatorLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        )
        lp.gravity = Gravity.BOTTOM
        binding.coordinator.addView(nav, lp)
    }

    override fun onResume() {
        super.onResume()
        MessageStore.setCurrentActivity(this)
        if (DataStore.hideFromRecentApps) {
            applyHideFromRecentApps(DataStore.hideFromRecentApps)
        }
    }

    fun applyHideFromRecentApps(hide: Boolean) {
        try {
            val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val tasks = activityManager.appTasks
            if (tasks.isNotEmpty()) {
                tasks[0].setExcludeFromRecents(hide)
            }
        } catch (e: Exception) {
            Logs.w("Failed to set excludeFromRecents: ${e.message}")
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val uri = intent.data ?: return
        runOnDefaultDispatcher {
            if (uri.scheme == "sn" && uri.host == "subscription" || uri.scheme == "clash") {
                importSubscription(uri)
            } else {
                importProfile(uri)
            }
        }
    }

    fun urlTest(): Int {
        if (!DataStore.serviceState.connected || connection.service == null) {
            error("not started")
        }
        return connection.service!!.urlTest()
    }

    suspend fun importSubscription(uri: Uri) {
        val group: ProxyGroup
        val url = uri.getQueryParameter("url")
        if (!url.isNullOrBlank()) {
            group = ProxyGroup(type = GroupType.SUBSCRIPTION)
            val subscription = SubscriptionBean()
            group.subscription = subscription
            subscription.link = url
            group.name = uri.getQueryParameter("name")
        } else {
            val data = uri.encodedQuery.takeIf { !it.isNullOrBlank() } ?: return
            try {
                group = KryoConverters.deserialize(
                    ProxyGroup().apply { export = true }, Util.zlibDecompress(Util.b64Decode(data))
                ).apply {
                    export = false
                }
            } catch (e: Exception) {
                onMainDispatcher {
                    alert(e.readableMessage).show()
                }
                return
            }
        }

        val name = group.name.takeIf { !it.isNullOrBlank() } ?: group.subscription?.link
        ?: group.subscription?.token
        if (name.isNullOrBlank()) return

        group.name = group.name.takeIf { !it.isNullOrBlank() }
            ?: ("Subscription #" + System.currentTimeMillis())

        onMainDispatcher {
            displayFragmentWithId(R.id.nav_group)
            MaterialAlertDialogBuilder(this@MainActivity).setTitle(R.string.subscription_import)
                .setMessage(getString(R.string.subscription_import_message, name))
                .setPositiveButton(R.string.yes) { _, _ ->
                    runOnDefaultDispatcher {
                        finishImportSubscription(group)
                    }
                }
                .setNegativeButton(android.R.string.cancel, null)
                .showBlur()
        }
    }

    /** Connection toggle used by the Quantumult X style home switch. */
    fun qxToggleConnection() {
        if (DataStore.serviceState.canStop) {
            NeverLose.stopService()
        } else {
            ensureSelectedProfileThenConnect()
        }
    }

    private fun ensureSelectedProfileThenConnect() {
        runOnDefaultDispatcher {
            val dao = com.neverlose.android.database.NeverLoseDatabase.proxyDao
            var selected = DataStore.selectedProxy.takeIf { it > 0L }?.let { dao.getById(it) }
            if (selected == null) {
                val currentGroupProxies = dao.getByGroup(DataStore.selectedGroup)
                selected = currentGroupProxies.firstOrNull()
                if (selected == null) {
                    val allGroups = com.neverlose.android.database.NeverLoseDatabase.groupDao.allGroups()
                    for (grp in allGroups) {
                        val list = dao.getByGroup(grp.id)
                        if (list.isNotEmpty()) {
                            selected = list.first()
                            DataStore.selectedGroup = grp.id
                            break
                        }
                    }
                }
                if (selected != null) {
                    DataStore.selectedProxy = selected.id
                }
            }
            onMainDispatcher {
                if (selected != null) {
                    connect.launch(null)
                } else {
                    snackbar(R.string.profile_empty).show()
                }
            }
        }
    }

    private suspend fun finishImportSubscription(subscription: ProxyGroup) {
        GroupManager.createGroup(subscription)
        val ok = GroupUpdater.executeUpdate(subscription, true)
        if (ok) {
            val dao = com.neverlose.android.database.NeverLoseDatabase.proxyDao
            val imported = dao.getByGroup(subscription.id)
            if (imported.isNotEmpty()) {
                DataStore.selectedGroup = subscription.id
                if (DataStore.selectedProxy == 0L || dao.getById(DataStore.selectedProxy) == null) {
                    DataStore.selectedProxy = imported.first().id
                }
                onMainDispatcher {
                    displayFragmentWithId(R.id.nav_configuration, reverseAnim = true)
                }
            }
        }
    }

    suspend fun importProfile(uri: Uri) {
        val profiles = try {
            parseProxies(uri.toString()).ifEmpty { error(getString(R.string.no_proxies_found)) }
        } catch (e: Exception) {
            onMainDispatcher {
                alert(e.readableMessage).show()
            }
            return
        }

        onMainDispatcher {
            MaterialAlertDialogBuilder(this@MainActivity).setTitle(R.string.profile_import)
                .setMessage(getString(R.string.profile_import_message, profiles.joinToString("\n") { it.displayName() }))
                .setPositiveButton(R.string.yes) { _, _ ->
                    runOnDefaultDispatcher {
                        finishImportProfiles(profiles)
                    }
                }
                .setNegativeButton(android.R.string.cancel, null)
                .showBlur()
        }
    }

    private suspend fun finishImportProfiles(profiles: List<AbstractBean>) {
        val targetId = DataStore.selectedGroupForImport()
        profiles.forEach { ProfileManager.createProfile(targetId, it) }
        onMainDispatcher {
            displayFragmentWithId(R.id.nav_configuration)
            snackbar(resources.getQuantityString(R.plurals.added, profiles.size, profiles.size)).show()
        }
    }

    override fun missingPlugin(profileName: String, pluginName: String) {
        val pluginEntity = PluginEntry.find(pluginName)
        if (pluginEntity == null) {
            snackbar(getString(R.string.plugin_unknown, pluginName)).show()
            return
        }
        MaterialAlertDialogBuilder(this).setTitle(R.string.missing_plugin)
            .setMessage(
                getString(
                    R.string.profile_requiring_plugin, profileName, pluginEntity.displayName
                )
            )
            .setPositiveButton(R.string.action_download) { _, _ ->
                launchCustomTab(pluginEntity.downloadLink)
            }
            .setNeutralButton(android.R.string.cancel, null)
            .setNeutralButton(R.string.action_learn_more) { _, _ ->
                launchCustomTab("https://matsuridayo.github.io/nb4a-plugin/")
            }
            .showBlur()
    }

    private fun changeState(
        state: BaseService.State,
        msg: String? = null,
        animate: Boolean = false,
    ) {
        DataStore.serviceState = state
        val since = if (state.connected) try {
            connection.service?.connectedSince ?: 0L
        } catch (_: RemoteException) { 0L } else 0L
        qxRuntime.update {
            it.copy(serviceState = state, connectedSince = since,
                samples = if (since != 0L && since == it.connectedSince) it.samples else emptyList())
        }
        if (msg != null) snackbar(getString(R.string.vpn_error, msg)).show()
    }

    override fun snackbarInternal(text: CharSequence): Snackbar {
        return Snackbar.make(binding.coordinator, text, Snackbar.LENGTH_LONG)
    }

    override fun stateChanged(state: BaseService.State, profileName: String?, msg: String?) {
        changeState(state, msg, true)
    }

    val connection = ServiceConnectionClient(ServiceConnectionClient.CONNECTION_ID_MAIN_ACTIVITY_FOREGROUND, true)
    override fun onServiceConnected(service: INeverLoseService) = changeState(
        try {
            BaseService.State.values()[service.state]
        } catch (_: RemoteException) {
            BaseService.State.Idle
        }
    )

    override fun onServiceDisconnected() = changeState(BaseService.State.Idle)
    override fun onBinderDied() {
        connection.disconnect(this)
        connection.connect(this, this)
    }

    private val connect = registerForActivityResult(VpnRequestActivity.StartService()) {
        if (it) snackbar(R.string.vpn_permission_denied).show()
    }

    override fun cbSpeedUpdate(stats: SpeedDisplayData) {
        val (grandTx, grandRx) = TrafficLedger.update(this, stats.txTotal, stats.rxTotal)
        qxRuntime.update {
            it.copy(
                sampleNumber = if (it.serviceState.connected) it.sampleNumber + 1 else it.sampleNumber,
                samples = if (it.serviceState.connected) it.samples.takeLast(60) +
                    ((stats.rxRateProxy + stats.rxRateDirect) to (stats.txRateProxy + stats.txRateDirect)) else emptyList(),
                txRate = stats.txRateProxy + stats.txRateDirect,
                rxRate = stats.rxRateProxy + stats.rxRateDirect,
                txTotal = stats.txTotal,
                rxTotal = stats.rxTotal,
                grandTx = grandTx,
                grandRx = grandRx,
            )
        }
    }

    override fun cbTrafficUpdate(data: TrafficData) {
        runOnDefaultDispatcher {
            ProfileManager.postUpdate(data)
        }
    }

    override fun cbSelectorUpdate(id: Long) {
        val old = DataStore.selectedProxy
        DataStore.selectedProxy = id
        DataStore.currentProfile = id
        runOnDefaultDispatcher {
            ProfileManager.postUpdate(old, true)
            ProfileManager.postUpdate(id, true)
        }
    }

    override fun onPreferenceDataStoreChanged(store: PreferenceDataStore, key: String) {
        // Only the QX chrome remains; nothing to sync here anymore.
    }

    override fun onStart() {
        connection.updateConnectionId(ServiceConnectionClient.CONNECTION_ID_MAIN_ACTIVITY_FOREGROUND)
        super.onStart()
    }

    override fun onStop() {
        connection.updateConnectionId(ServiceConnectionClient.CONNECTION_ID_MAIN_ACTIVITY_BACKGROUND)
        super.onStop()
    }

    override fun onDestroy() {
        super.onDestroy()
        GroupManager.userInterface = null
        DataStore.configurationStore.unregisterChangeListener(this)
        connection.disconnect(this)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (super.onKeyDown(keyCode, event)) return true
        val fragment =
            supportFragmentManager.findFragmentById(R.id.fragment_holder) as? ToolbarFragment
        return fragment != null && fragment.onKeyDown(keyCode, event)
    }
}
