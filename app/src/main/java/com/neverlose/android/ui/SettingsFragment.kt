package com.neverlose.android.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.viewModels
import com.yalantis.ucrop.UCrop
import com.neverlose.android.Key
import com.neverlose.android.R
import com.neverlose.android.NeverLose
import com.neverlose.android.database.DataStore
import com.neverlose.android.ktx.Logs
import com.neverlose.android.ktx.dp2pxf
import com.neverlose.android.ktx.launchCustomTab
import com.neverlose.android.ktx.needReload
import com.neverlose.android.ktx.needRestart
import com.neverlose.android.ktx.snackbar
import com.neverlose.android.ui.profile.ConfigEditActivity
import com.neverlose.android.utils.DPIController
import com.neverlose.android.utils.Theme
import com.neverlose.android.ui.qxComposeView
import com.neverlose.android.presentation.QxConfirmDialog
import com.neverlose.android.presentation.SettingsScreenCallbacks
import com.neverlose.android.presentation.SettingsViewModel
import java.io.File

class ExtensionsFragment : SettingsFragment()

open class SettingsFragment : ToolbarFragment() {

    private val viewModel: SettingsViewModel by viewModels()

    private var showLocationRationaleDialog by mutableStateOf(false)

    private val pickSheetBannerImage =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                if (isGif(uri)) {
                    try {
                        viewModel.saveStoredBanner(
                            context = requireContext(),
                            sourceUri = uri,
                            prefix = "sheet_banner_",
                            prefKey = "custom_sheet_banner_uri",
                            extension = ".gif",
                        )
                        snackbar(R.string.custom_banner_set).show()
                    } catch (e: Exception) {
                        Logs.e("Failed to save GIF banner", e)
                        snackbar("Failed to save: ${e.message}").show()
                    }
                } else {
                    startCropSheetActivity(uri)
                }
            }
        }

    private val cropSheetBannerImage =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                val cacheUri = UCrop.getOutput(result.data!!)
                if (cacheUri != null) {
                    try {
                        viewModel.saveStoredBanner(
                            context = requireContext(),
                            sourceUri = cacheUri,
                            prefix = "sheet_banner_",
                            prefKey = "custom_sheet_banner_uri",
                            extension = ".jpg",
                        )
                        snackbar(R.string.custom_banner_set).show()
                    } catch (e: Exception) {
                        Logs.e("Failed to save sheet banner", e)
                        snackbar("Failed to save: ${e.message}").show()
                    }
                }
            } else if (result.resultCode == UCrop.RESULT_ERROR) {
                val cropError = result.data?.let { UCrop.getError(it) }
                cropError?.let { Logs.e("Sheet UCrop error", it) }
                snackbar("Crop failed: ${cropError?.message}").show()
            }
        }

    private val requestLocationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            DataStore.showWeatherInfo = granted
            viewModel.refreshFromDataStore()
        }

    private fun confirmPrivacyPreset() {
        val saved = DataStore.privacySnapshot
        val restore = saved >= 0
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(R.string.privacy_preset)
            .setMessage(if (restore) R.string.privacy_restore else R.string.privacy_details)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.apply) { _, _ ->
                if (restore) {
                    DataStore.logLevel = saved shr 3
                    DataStore.allowAccess = saved and 1 != 0
                    DataStore.enableClashAPI = saved and 2 != 0
                    DataStore.globalAllowInsecure = saved and 4 != 0
                    DataStore.privacySnapshot = -1
                } else {
                    DataStore.privacySnapshot = (DataStore.logLevel shl 3) or
                        (if (DataStore.allowAccess) 1 else 0) or
                        (if (DataStore.enableClashAPI) 2 else 0) or
                        (if (DataStore.globalAllowInsecure) 4 else 0)
                    DataStore.logLevel = 0
                    DataStore.allowAccess = false
                    DataStore.enableClashAPI = false
                    DataStore.globalAllowInsecure = false
                }
                viewModel.refreshFromDataStore()
                needRestart()
            }.show()
    }

    private fun showVpnProtection() {
        val vpn = DataStore.vpnService
        val status = if (android.os.Build.VERSION.SDK_INT >= 29 && vpn != null) {
            runCatching {
                when {
                    vpn.isLockdownEnabled -> R.string.privacy_locked
                    vpn.isAlwaysOn -> R.string.privacy_always
                    else -> R.string.privacy_unlocked
                }
            }.getOrDefault(R.string.privacy_unknown)
        } else R.string.privacy_unknown
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle(R.string.privacy_vpn)
            .setMessage(getString(status) + "\n\n" + getString(R.string.privacy_vpn_details))
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.privacy_open) { _, _ ->
                runCatching {
                    startActivity(Intent(android.provider.Settings.ACTION_VPN_SETTINGS))
                }.onFailure { snackbar(R.string.privacy_manual).show() }
            }.show()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        return qxComposeView {
            val callbacks = SettingsScreenCallbacks(
                onOpenMenu = {
                    (activity as? NavigationHost)?.showNavigationSheet()
                        ?: activity?.onBackPressedDispatcher?.onBackPressed()
                },
                onOpenAppManager = {
                    startActivity(Intent(requireContext(), AppManagerActivity::class.java))
                },
                onOpenGlobalCustomConfig = {
                    startActivity(
                        Intent(requireContext(), ConfigEditActivity::class.java).apply {
                            putExtra("useConfigStore", "1")
                            putExtra("key", Key.GLOBAL_CUSTOM_CONFIG)
                        }
                    )
                },
                onSetAutoConnect = { enabled ->
                    DataStore.configurationStore.putBoolean(Key.PERSIST_ACROSS_REBOOT, enabled)
                },
                onSetServiceMode = { mode ->
                    DataStore.serviceMode = mode
                    if (DataStore.serviceState.started) NeverLose.stopService()
                },
                onSetTunImplementation = { impl ->
                    DataStore.tunImplementation = impl
                    needReload()
                },
                onSetMtu = { mtu ->
                    DataStore.mtu = mtu
                    needReload()
                },
                onSetSpeedInterval = { interval ->
                    DataStore.speedInterval = interval
                    needReload()
                },
                onSetProfileTrafficStatistics = { enabled ->
                    DataStore.profileTrafficStatistics = enabled
                },
                onSetConnectionStability = { enabled ->
                    DataStore.connectionStability = enabled
                    needReload()
                },
                onSetConnectionStabilityInterval = { seconds ->
                    DataStore.connectionStabilityInterval = seconds
                    needReload()
                },
                onSetShowDirectSpeed = { enabled ->
                    DataStore.showDirectSpeed = enabled
                    needReload()
                },
                onSetShowGroupInNotification = { enabled ->
                    DataStore.showGroupInNotification = enabled
                },
                onSetConfirmProfileDelete = { enabled ->
                    DataStore.confirmProfileDelete = enabled
                },
                onSetAlwaysShowAddress = { enabled ->
                    DataStore.alwaysShowAddress = enabled
                },
                onSetMeteredNetwork = { enabled ->
                    DataStore.meteredNetwork = enabled
                },
                onSetAcquireWakeLock = { enabled ->
                    DataStore.acquireWakeLock = enabled
                    needReload()
                },
                onSetHideFromRecentApps = { enabled ->
                    DataStore.hideFromRecentApps = enabled
                },
                onSetLogLevel = { level ->
                    DataStore.logLevel = level
                    needRestart()
                },
                onSetLogBufSize = { sizeKb ->
                    DataStore.logBufSize = sizeKb
                    needRestart()
                },
                onPrivacyPreset = { confirmPrivacyPreset() },
                onVpnProtection = { showVpnProtection() },
                onSetProxyApps = { enabled ->
                    DataStore.proxyApps = enabled
                    if (enabled) DataStore.dirty = true
                    startActivity(Intent(requireContext(), AppManagerActivity::class.java))
                },
                onSetBypassLan = { enabled ->
                    DataStore.bypassLan = enabled
                    needReload()
                },
                onSetBypassLanInCore = { enabled ->
                    DataStore.bypassLanInCore = enabled
                    needReload()
                },
                onSetTrafficSniffing = { value ->
                    DataStore.trafficSniffing = value
                    needReload()
                },
                onSetResolveDestination = { enabled ->
                    DataStore.resolveDestination = enabled
                    needReload()
                },
                onSetIpv6Mode = { mode ->
                    DataStore.ipv6Mode = mode
                    needReload()
                },
                onSetRulesProvider = { provider ->
                    DataStore.rulesProvider = provider
                },
                onSetRulesGeositeUrl = { url ->
                    DataStore.rulesGeositeUrl = url
                },
                onSetRulesGeoipUrl = { url ->
                    DataStore.rulesGeoipUrl = url
                },
                onSetRemoteDns = { dns ->
                    DataStore.remoteDns = dns
                    needReload()
                },
                onSetDomainStrategyRemote = { strategy ->
                    DataStore.configurationStore.putString("domain_strategy_for_remote", strategy)
                },
                onSetDirectDns = { dns ->
                    DataStore.directDns = dns
                    needReload()
                },
                onSetDomainStrategyServer = { strategy ->
                    DataStore.configurationStore.putString("domain_strategy_for_server", strategy)
                },
                onSetEnableDnsRouting = { enabled ->
                    DataStore.enableDnsRouting = enabled
                    needReload()
                },
                onSetEnableFakeDns = { enabled ->
                    DataStore.enableFakeDns = enabled
                    needReload()
                },
                onSetMixedPort = { port ->
                    DataStore.mixedPort = port
                    needReload()
                },
                onSetAppendHttpProxy = { enabled ->
                    DataStore.appendHttpProxy = enabled
                    needReload()
                },
                onSetAllowAccess = { enabled ->
                    DataStore.allowAccess = enabled
                    needReload()
                },
                onSetConnectionTestConfig = { url, concurrent ->
                    DataStore.connectionTestURL = url
                    DataStore.connectionTestConcurrent = concurrent.coerceIn(1, 16)
                },
                onSetEnableClashApi = { enabled ->
                    DataStore.enableClashAPI = enabled
                    needReload()
                },
                onSetNetworkChangeResetConnections = { enabled ->
                    DataStore.networkChangeResetConnections = enabled
                },
                onSetWakeResetConnections = { enabled ->
                    DataStore.wakeResetConnections = enabled
                },
                onSetGlobalAllowInsecure = { enabled ->
                    DataStore.globalAllowInsecure = enabled
                },
                onSetAllowInsecureOnRequest = { enabled ->
                    DataStore.allowInsecureOnRequest = enabled
                },
                onSetAppTlsVersion = { version ->
                    DataStore.appTLSVersion = version
                },
                onClearCache = {
                    viewModel.clearAppCache(
                        context = requireContext(),
                        onSuccess = {
                            Toast.makeText(
                                requireContext(),
                                R.string.clear_cache_success,
                                Toast.LENGTH_SHORT
                            ).show()
                            Handler(Looper.getMainLooper()).postDelayed({
                                if (isAdded) needReload()
                            }, 500)
                        },
                        onError = { msg ->
                            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                        },
                    )
                },
                onSetAppTheme = { themeId ->
                    DataStore.appTheme = themeId
                    if (DataStore.serviceState.started) NeverLose.reloadService()
                    val themeRes = Theme.getTheme(themeId)
                    requireActivity().apply {
                        setTheme(themeRes)
                        ActivityCompat.recreate(this)
                    }
                },
                onSetDynamicTheme = { isDynamic ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        if (isDynamic) {
                            if (DataStore.appTheme != Theme.DYNAMIC) {
                                DataStore.lastAppTheme = DataStore.appTheme
                            }
                            DataStore.appTheme = Theme.DYNAMIC
                        } else {
                            DataStore.appTheme =
                                DataStore.lastAppTheme.takeIf { it != Theme.DYNAMIC && it != 0 }
                                    ?: Theme.TEAL
                        }
                        Theme.apply(requireContext().applicationContext)
                        requireActivity().recreate()
                    }
                },
                onSetNightTheme = { mode ->
                    DataStore.nightTheme = mode
                    Theme.currentNightMode = mode
                    Theme.applyNightTheme()
                    if (!Theme.usingNightMode() && DataStore.trueBlackEnabled) {
                        DataStore.trueBlackEnabled = false
                    }
                },
                onSetTrueBlack = { enabled ->
                    DataStore.trueBlackEnabled = enabled
                    Theme.apply(requireContext().applicationContext)
                    requireActivity().recreate()
                },
                onSetBoldFont = { enabled ->
                    DataStore.boldFontEnabled = enabled
                    Theme.apply(requireContext().applicationContext)
                    requireActivity().recreate()
                },
                onSetFontScale = { scale ->
                    DataStore.fontSize = scale
                    requireActivity().recreate()
                },
                onApplyDpi = { dpi ->
                    val clamped = dpi.coerceIn(200, 500)
                    DataStore.dpiValue = clamped
                    DPIController.applyDpi(requireContext(), clamped)
                    requireActivity().recreate()
                },
                onResetDpi = {
                    DataStore.dpiValue = 0
                    val sysDpi = resources.displayMetrics.densityDpi
                    snackbar(getString(R.string.dpi_reset_to_default, sysDpi)).show()
                    requireActivity().recreate()
                },
                onSetLanguage = { localeTag ->
                    AppCompatDelegate.setApplicationLocales(
                        LocaleListCompat.forLanguageTags(localeTag)
                    )
                    viewModel.refreshFromDataStore()
                },
                onSetShowSplashScreen = { enabled ->
                    DataStore.showSplashScreen = enabled
                },
                onSetCustomProfileName = { name ->
                    DataStore.customProfileName = name
                },
                onSetShowBottomBar = { enabled ->
                    DataStore.showBottomBar = enabled
                },
                onSetBlurBottomStatus = { enabled ->
                    DataStore.blurBottomStatus = enabled
                },
                onSetBlurBottomBlobAnim = { enabled ->
                    DataStore.blurBottomBlobAnim = enabled
                },
                onSetBlurBottomRadius = { radius ->
                    DataStore.blurBottomRadius = radius
                },
                onSetBlurBottomAlpha = { alpha ->
                    DataStore.blurBottomAlpha = alpha
                },
                onSetConnectionTestWithIp = { enabled ->
                    DataStore.connectionTestWithIp = enabled
                },
                onSetShowIpInTwoLine = { enabled ->
                    DataStore.showIpInTwoLine = enabled
                },
                onSetShowFabTimer = { enabled ->
                    DataStore.showFabTimer = enabled
                },
                onSetFabStyle = { style ->
                    DataStore.fabStyle = style
                    requireActivity().apply {
                        finish()
                        startActivity(intent)
                    }
                },
                onSetDoubleColumnProfileList = { enabled ->
                    DataStore.doubleColumnProfileList = enabled
                },
                onSetShowQuickActions = { enabled ->
                    DataStore.showQuickActions = enabled
                },
                onSetDisableBottomSheet = { enabled ->
                    DataStore.disableBottomSheet = enabled
                },
                onSetDisableBottomSheetHome = { enabled ->
                    DataStore.disableBottomSheetHome = enabled
                },
                onSetDisableParticlesSheet = { enabled ->
                    DataStore.disableParticlesSheet = enabled
                },
                onPickSheetBanner = {
                    pickSheetBannerImage.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onDeleteSheetBanner = {
                    viewModel.deleteStoredBanner(requireContext(), "custom_sheet_banner_uri")
                    snackbar(R.string.custom_banner_removed).show()
                },
                onToggleWeatherInfo = { enabled ->
                    if (enabled) {
                        val granted = ContextCompat.checkSelfPermission(
                            requireContext(),
                            Manifest.permission.ACCESS_FINE_LOCATION,
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            DataStore.showWeatherInfo = true
                        } else {
                            showLocationRationaleDialog = true
                        }
                    } else {
                        DataStore.showWeatherInfo = false
                    }
                },
                onSetManualWeatherEnabled = { enabled ->
                    DataStore.manualWeatherEnabled = enabled
                    if (!enabled) {
                        DataStore.manualWeatherCity = ""
                    }
                },
                onSetManualWeatherCity = { city ->
                    DataStore.manualWeatherCity = city
                },
                onSetShowWeatherCondition = { enabled ->
                    DataStore.showWeatherCondition = enabled
                },
                onSetHideWeatherCity = { enabled ->
                    DataStore.hideWeatherCity = enabled
                },
                onOpenUrl = { url ->
                    requireContext().launchCustomTab(url)
                },
            )

            com.neverlose.android.ui.QxSettingsScreen(
                viewModel = viewModel,
                extensions = this@SettingsFragment is ExtensionsFragment,
                callbacks = callbacks,
                onBack = null,
            )

            if (showLocationRationaleDialog) {
                QxConfirmDialog(
                    title = getString(R.string.permission_location_title),
                    message = getString(R.string.permission_location_message),
                    confirmText = getString(R.string.permission_grant),
                    dismissText = getString(R.string.permission_deny),
                    onConfirm = {
                        requestLocationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    },
                    onDismiss = {
                        showLocationRationaleDialog = false
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshFromDataStore()
    }

    private fun startCropSheetActivity(sourceUri: Uri) {
        val destinationUri = Uri.fromFile(File(requireContext().cacheDir, "cropped_sheet_banner_temp.jpg"))
        val displayMetrics = resources.displayMetrics
        val screenWidthPx = displayMetrics.widthPixels.toFloat()
        val targetHeightPx = dp2pxf(150)

        val uCrop = UCrop.of(sourceUri, destinationUri)
            .withAspectRatio(screenWidthPx, targetHeightPx)
            .withMaxResultSize(1920, 1080)

        try {
            val options = UCrop.Options()
            options.setDimmedLayerColor(Color.parseColor("#CCFFFFFF"))
            options.setCircleDimmedLayer(false)
            options.setShowCropGrid(true)
            options.setFreeStyleCropEnabled(false)
            uCrop.withOptions(options)
        } catch (e: Exception) {
            Logs.e("Failed to set UCrop theme", e)
        }
        cropSheetBannerImage.launch(uCrop.getIntent(requireContext()))
    }

    private fun isGif(uri: Uri): Boolean {
        return try {
            requireContext().contentResolver.getType(uri)?.contains("gif", ignoreCase = true) == true
        } catch (_: Exception) {
            false
        }
    }
}
