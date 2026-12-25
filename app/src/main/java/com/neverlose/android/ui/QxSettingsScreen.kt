package com.neverlose.android.ui

import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.roundToInt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.neverlose.android.BuildConfig
import com.neverlose.android.R
import com.neverlose.android.utils.Theme
import com.neverlose.android.presentation.SettingsScreenCallbacks
import com.neverlose.android.presentation.SettingsUiState
import com.neverlose.android.presentation.SettingsViewModel

private sealed interface QxSettingDialog {
    data class Choice(
        val title: String,
        val options: List<Pair<String, String>>,
        val selected: String,
        val onSelect: (String) -> Unit,
    ) : QxSettingDialog

    data class Input(
        val title: String,
        val initial: String,
        val onConfirm: (String) -> Unit,
    ) : QxSettingDialog
}

private typealias QxChoose = (String, List<Pair<String, String>>, String, (String) -> Unit) -> Unit
private typealias QxInput = (String, String, (String) -> Unit) -> Unit

@Composable
fun QxSettingsScreen(
    extensions: Boolean = false,
    viewModel: SettingsViewModel,
    callbacks: SettingsScreenCallbacks,
    onBack: (() -> Unit)? = null,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = rememberQxPalette()
    if (extensions) {
        val vpnMode = state.serviceMode == com.neverlose.android.Key.MODE_VPN
        var requestedMode by remember { mutableStateOf<Boolean?>(null) }
        requestedMode?.let { enable ->
            com.neverlose.android.presentation.QxConfirmDialog(
                title = stringResource(R.string.privacy_mode),
                message = stringResource(if (enable) R.string.privacy_mode_on else R.string.privacy_mode_off),
                confirmText = stringResource(R.string.apply),
                dismissText = stringResource(android.R.string.cancel),
                onConfirm = {
                    requestedMode = null
                    callbacks.onSetServiceMode(if (enable) com.neverlose.android.Key.MODE_VPN
                        else com.neverlose.android.Key.MODE_PROXY)
                },
                onDismiss = { requestedMode = null },
            )
        }
        QxSettingsPage(stringResource(R.string.extensions_title), palette, null) {
            item(key = "privacy") {
                val configured = state.logLevel == 0 && !state.allowAccess &&
                    !state.enableClashAPI && !state.globalAllowInsecure
                QxCard(palette = palette) {
                    QxSwitchRow(
                        title = stringResource(R.string.privacy_preset),
                        checked = state.privacySnapshot >= 0,
                        subtitle = stringResource(when {
                            state.privacySnapshot < 0 -> R.string.privacy_summary
                            configured -> R.string.privacy_saved
                            else -> R.string.privacy_changed
                        }),
                        palette = palette,
                        onCheckedChange = { callbacks.onPrivacyPreset() },
                    )
                    QxDivider(palette)
                    QxSwitchRow(
                        title = stringResource(R.string.privacy_mode),
                        checked = vpnMode,
                        onCheckedChange = { requestedMode = it },
                        subtitle = stringResource(when {
                            !vpnMode -> R.string.privacy_proxy
                            state.proxyApps -> R.string.privacy_apps
                            state.bypassLan -> R.string.privacy_lan
                            else -> R.string.privacy_tun
                        }),
                        palette = palette,
                    )
                    QxDivider(palette)
                    QxRow(
                        title = stringResource(R.string.privacy_vpn),
                        palette = palette,
                        onClick = callbacks.onVpnProtection,
                        trailing = { QxChevron(palette) },
                    )
                }
            }
        }
        return
    }
    val context = LocalContext.current
    val resources = context.resources
    var page by rememberSaveable { mutableStateOf("root") }
    var dialog by remember { mutableStateOf<QxSettingDialog?>(null) }

    androidx.activity.compose.BackHandler(enabled = page != "root" && dialog == null) { page = "root" }

    val choose: QxChoose = { title, options, selected, onSelect ->
        dialog = QxSettingDialog.Choice(title, options, selected, onSelect)
    }
    val input: QxInput = { title, initial, onConfirm ->
        dialog = QxSettingDialog.Input(title, initial, onConfirm)
    }

    fun paired(entriesRes: Int, valuesRes: Int): List<Pair<String, String>> {
        val entries = resources.getStringArray(entriesRes)
        val values = resources.getStringArray(valuesRes)
        return entries.zip(values).map { it.first to it.second }
    }

    val serviceModes = remember { paired(R.array.service_modes, R.array.service_mode_values) }
    val tunModes = remember { paired(R.array.tun_implementation, R.array.int_array_3) }
    val logLevels = remember { paired(R.array.log_level, R.array.int_array_5) }
    val sniffingOptions = remember { paired(R.array.traffic_sniffing_values, R.array.int_array_2) }
    val ipv6Options = remember { paired(R.array.ipv6_mode, R.array.int_array_4) }
    val rulesProviders = remember { paired(R.array.rules_dat_provider, R.array.int_array_6) }
    val dnsStrategies = remember {
        resources.getStringArray(R.array.dns_network_select).map { it to it }
    }
    val tlsVersions = remember {
        resources.getStringArray(R.array.app_tls_version).map { it to it }
    }
    val nightModes = remember { paired(R.array.night_mode, R.array.int_array_4) }
    val languageOptions = remember { paired(R.array.language_entry, R.array.language_value) }
    val defaultThemeName = stringResource(R.string.qx_internal_name)
    val themeOptions = remember(defaultThemeName) {
        listOf(
            defaultThemeName to "0",
            "Red" to Theme.RED.toString(),
            "Pink" to Theme.PINK.toString(),
            "Purple" to Theme.PURPLE.toString(),
            "Deep Purple" to Theme.DEEP_PURPLE.toString(),
            "Indigo" to Theme.INDIGO.toString(),
            "Blue" to Theme.BLUE.toString(),
            "Light Blue" to Theme.LIGHT_BLUE.toString(),
            "Cyan" to Theme.CYAN.toString(),
            "Teal" to Theme.TEAL.toString(),
            "Green" to Theme.GREEN.toString(),
            "Lime" to Theme.LIME.toString(),
            "Yellow" to Theme.YELLOW.toString(),
            "Amber" to Theme.AMBER.toString(),
            "Orange" to Theme.ORANGE.toString(),
            "Deep Orange" to Theme.DEEP_ORANGE.toString(),
            "Brown" to Theme.BROWN.toString(),
            "Grey" to Theme.GREY.toString(),
            "Blue Grey" to Theme.BLUE_GREY.toString(),
            "Black" to Theme.BLACK.toString(),
            "Dynamic" to Theme.DYNAMIC.toString(),
        )
    }

    fun labelOf(options: List<Pair<String, String>>, value: String): String =
        options.firstOrNull { it.second == value }?.first ?: value

    val label = labelOf(serviceModes, state.serviceMode)

    when (page) {
        "general" -> QxGeneralPage(
            state = state,
            palette = palette,
            choose = choose,
            input = input,
            labelOf = ::labelOf,
            serviceModes = serviceModes,
            tunModes = tunModes,
            logLevels = logLevels,
            callbacks = callbacks,
            onBack = { page = "root" },
        )
        "network" -> QxNetworkPage(
            state = state,
            palette = palette,
            choose = choose,
            input = input,
            labelOf = ::labelOf,
            sniffingOptions = sniffingOptions,
            ipv6Options = ipv6Options,
            tlsVersions = tlsVersions,
            callbacks = callbacks,
            onBack = { page = "root" },
        )
        "dns" -> QxDnsPage(
            state = state,
            palette = palette,
            choose = choose,
            input = input,
            dnsStrategies = dnsStrategies,
            callbacks = callbacks,
            onBack = { page = "root" },
        )
        "rules" -> QxRulesPage(
            state = state,
            palette = palette,
            choose = choose,
            input = input,
            labelOf = ::labelOf,
            rulesProviders = rulesProviders,
            callbacks = callbacks,
            onBack = { page = "root" },
        )
        "appearance" -> QxAppearancePage(
            state = state,
            palette = palette,
            choose = choose,
            input = input,
            labelOf = ::labelOf,
            themeOptions = themeOptions,
            nightModes = nightModes,
            languageOptions = languageOptions,
            callbacks = callbacks,
            onBack = { page = "root" },
        )
        "other" -> QxOtherPage(
            state = state,
            palette = palette,
            callbacks = callbacks,
            onUpdate = { page = "updates" },
            onOpenAbout = { page = "about" },
            onBack = { page = "root" },
        )
        "updates" -> QxUpdates(palette) { page = "root" }
        "about" -> QxAboutPage(palette = palette, onBack = { page = "root" })
        else -> QxSettingsRootPage(
            state = state,
            palette = palette,
            serviceLabel = label,
            onOpenPage = { page = it },
            onBack = onBack,
        )
    }

    when (val d = dialog) {
        null -> Unit
        is QxSettingDialog.Choice -> QxChoiceDialog(
            title = d.title,
            options = d.options,
            selected = d.selected,
            palette = palette,
            onSelect = { value ->
                d.onSelect(value)
                dialog = null
            },
            onDismiss = { dialog = null },
        )
        is QxSettingDialog.Input -> QxInputDialog(
            title = d.title,
            initial = d.initial,
            palette = palette,
            onConfirm = { value ->
                d.onConfirm(value)
                dialog = null
            },
            onDismiss = { dialog = null },
        )
    }
}

@Composable
private fun QxSettingsPage(
    title: String,
    palette: QxPalette,
    onBack: (() -> Unit)?,
    content: LazyListScope.() -> Unit,
) {
    QxScaffold(title = title, palette = palette, onBack = onBack) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            content = content,
        )
    }
}

@Composable
private fun QxSettingsRootPage(
    state: SettingsUiState,
    palette: QxPalette,
    serviceLabel: String,
    onOpenPage: (String) -> Unit,
    onBack: (() -> Unit)?,
) {
    QxSettingsPage(
        title = stringResource(R.string.qx_settings_title),
        palette = palette,
        onBack = onBack,
    ) {
        item(key = "updates") {
            val update by com.neverlose.android.presentation.AppUpdates.state.collectAsStateWithLifecycle()
            QxCard(palette) {
                QxRow(
                    title = stringResource(R.string.updates_title),
                    leading = { QxIconTile(R.drawable.ic_baseline_update_24, palette.navAccent) },
                    value = if (update.available) update.release?.tag else null,
                    subtitle = if (update.available) stringResource(R.string.update_available_title) else null,
                    palette = palette,
                    onClick = { onOpenPage("updates") },
                    trailing = { QxChevron(palette) },
                )
            }
        }
        item(key = "categories") {
            QxCard(palette = palette) {
                QxRow(
                    title = stringResource(R.string.qx_general),
                    leading = { QxIconTile(R.drawable.ic_action_settings, Color(0xFF8E8E93)) },
                    value = serviceLabel,
                    palette = palette,
                    onClick = { onOpenPage("general") },
                    trailing = { QxChevron(palette) },
                )
                QxDivider(palette, inset = 56.dp)
                QxRow(
                    title = stringResource(R.string.qx_network),
                    leading = { QxIconTile(R.drawable.ic_wifi, Color(0xFF007AFF)) },
                    palette = palette,
                    onClick = { onOpenPage("network") },
                    trailing = { QxChevron(palette) },
                )
                QxDivider(palette, inset = 56.dp)
                QxRow(
                    title = stringResource(R.string.qx_main_dns),
                    leading = { QxIconTile(R.drawable.ic_action_dns, palette.purple) },
                    value = state.remoteDns,
                    palette = palette,
                    onClick = { onOpenPage("dns") },
                    trailing = { QxChevron(palette) },
                )
                QxDivider(palette, inset = 56.dp)
                QxRow(
                    title = stringResource(R.string.qx_rules),
                    leading = { QxIconTile(R.drawable.ic_maps_directions, palette.orange) },
                    palette = palette,
                    onClick = { onOpenPage("rules") },
                    trailing = { QxChevron(palette) },
                )
            }
        }
        item(key = "preferences") {
            QxCard(palette = palette) {
                QxRow(
                    title = stringResource(R.string.qx_appearance),
                    leading = { QxIconTile(R.drawable.ic_baseline_color_lens_24, palette.pink) },
                    palette = palette,
                    onClick = { onOpenPage("appearance") },
                    trailing = { QxChevron(palette) },
                )
                QxDivider(palette, inset = 56.dp)
                QxRow(
                    title = stringResource(R.string.qx_other),
                    leading = { QxIconTile(R.drawable.baseline_construction_24, palette.secondaryLabel) },
                    palette = palette,
                    onClick = { onOpenPage("other") },
                    trailing = { QxChevron(palette) },
                )
                QxDivider(palette, inset = 56.dp)
                QxRow(
                    title = stringResource(R.string.qx_about),
                    leading = { QxIconTile(R.drawable.ic_baseline_info_24, palette.navAccent) },
                    value = BuildConfig.VERSION_NAME,
                    palette = palette,
                    onClick = { onOpenPage("about") },
                    trailing = { QxChevron(palette) },
                )
            }
        }
    }
}

@Composable
private fun QxGeneralPage(
    state: SettingsUiState,
    palette: QxPalette,
    choose: QxChoose,
    input: QxInput,
    labelOf: (List<Pair<String, String>>, String) -> String,
    serviceModes: List<Pair<String, String>>,
    tunModes: List<Pair<String, String>>,
    logLevels: List<Pair<String, String>>,
    callbacks: SettingsScreenCallbacks,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    QxSettingsPage(
        title = stringResource(R.string.qx_general),
        palette = palette,
        onBack = onBack,
    ) {
        item(key = "service_mode") {
            Column(modifier = Modifier.padding(horizontal = 2.dp)) {
                QxSectionLabel(
                    text = stringResource(R.string.qx_service_mode),
                    palette = palette,
                    modifier = Modifier.padding(start = 6.dp),
                )
                QxSegmented(
                    options = serviceModes.map { it.first },
                    selectedIndex = serviceModes.indexOfFirst { it.second == state.serviceMode },
                    palette = palette,
                ) { index -> callbacks.onSetServiceMode(serviceModes[index].second) }
            }
        }
        item(key = "general") {
            QxCard(palette = palette) {
                QxRow(
                    title = stringResource(R.string.qx_tun_implementation),
                    value = labelOf(tunModes, state.tunImplementation.toString()),
                    palette = palette,
                    onClick = {
                        choose(
                            context.getString(R.string.qx_tun_implementation),
                            tunModes,
                            state.tunImplementation.toString(),
                        ) { value -> value.toIntOrNull()?.let(callbacks.onSetTunImplementation) }
                    },
                    trailing = { QxChevron(palette) },
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_mtu),
                    value = state.mtu.toString(),
                    palette = palette,
                    onClick = {
                        input(
                            context.getString(R.string.qx_mtu),
                            state.mtu.toString(),
                        ) { value -> value.trim().toIntOrNull()?.let(callbacks.onSetMtu) }
                    },
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_speed_interval),
                    value = "${state.speedInterval}s",
                    palette = palette,
                    onClick = {
                        input(
                            context.getString(R.string.qx_speed_interval),
                            state.speedInterval.toString(),
                        ) { value -> value.trim().toIntOrNull()?.let(callbacks.onSetSpeedInterval) }
                    },
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_traffic_stats),
                    checked = state.profileTrafficStatistics,
                    palette = palette,
                    onCheckedChange = callbacks.onSetProfileTrafficStatistics,
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_stability),
                    checked = state.connectionStability,
                    palette = palette,
                    onCheckedChange = callbacks.onSetConnectionStability,
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_stability_interval),
                    value = "${state.connectionStabilityInterval}s",
                    palette = palette,
                    onClick = {
                        input(
                            context.getString(R.string.qx_stability_interval),
                            state.connectionStabilityInterval.toString(),
                        ) { value ->
                            value.trim().toIntOrNull()?.let(callbacks.onSetConnectionStabilityInterval)
                        }
                    },
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_direct_speed),
                    checked = state.showDirectSpeed,
                    palette = palette,
                    onCheckedChange = callbacks.onSetShowDirectSpeed,
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_group_notification),
                    checked = state.showGroupInNotification,
                    palette = palette,
                    onCheckedChange = callbacks.onSetShowGroupInNotification,
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_confirm_delete_pref),
                    checked = state.confirmProfileDelete,
                    palette = palette,
                    onCheckedChange = callbacks.onSetConfirmProfileDelete,
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_show_address),
                    checked = state.alwaysShowAddress,
                    palette = palette,
                    onCheckedChange = callbacks.onSetAlwaysShowAddress,
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_metered),
                    checked = state.meteredNetwork,
                    palette = palette,
                    onCheckedChange = callbacks.onSetMeteredNetwork,
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_wakelock),
                    checked = state.acquireWakeLock,
                    palette = palette,
                    onCheckedChange = callbacks.onSetAcquireWakeLock,
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_hide_recent),
                    checked = state.hideFromRecentApps,
                    palette = palette,
                    onCheckedChange = callbacks.onSetHideFromRecentApps,
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_log_level),
                    value = labelOf(logLevels, state.logLevel.toString()),
                    palette = palette,
                    onClick = {
                        choose(
                            context.getString(R.string.qx_log_level),
                            logLevels,
                            state.logLevel.toString(),
                        ) { value -> value.toIntOrNull()?.let(callbacks.onSetLogLevel) }
                    },
                    trailing = { QxChevron(palette) },
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_log_buf),
                    value = state.logBufSize.toString(),
                    palette = palette,
                    onClick = {
                        input(
                            context.getString(R.string.qx_log_buf),
                            state.logBufSize.toString(),
                        ) { value -> value.trim().toIntOrNull()?.let(callbacks.onSetLogBufSize) }
                    },
                )
            }
        }
    }
}

@Composable
private fun QxNetworkPage(
    state: SettingsUiState,
    palette: QxPalette,
    choose: QxChoose,
    input: QxInput,
    labelOf: (List<Pair<String, String>>, String) -> String,
    sniffingOptions: List<Pair<String, String>>,
    ipv6Options: List<Pair<String, String>>,
    tlsVersions: List<Pair<String, String>>,
    callbacks: SettingsScreenCallbacks,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    QxSettingsPage(
        title = stringResource(R.string.qx_network),
        palette = palette,
        onBack = onBack,
    ) {
        item(key = "network") {
            QxCard(palette = palette) {
                QxRow(
                    title = stringResource(R.string.qx_app_manager),
                    palette = palette,
                    onClick = callbacks.onOpenAppManager,
                    trailing = { QxChevron(palette) },
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_proxy_apps),
                    checked = state.proxyApps,
                    palette = palette,
                    onCheckedChange = callbacks.onSetProxyApps,
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_bypass_lan),
                    checked = state.bypassLan,
                    palette = palette,
                    onCheckedChange = callbacks.onSetBypassLan,
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_bypass_lan_core),
                    checked = state.bypassLanInCore,
                    palette = palette,
                    onCheckedChange = callbacks.onSetBypassLanInCore,
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_sniffing),
                    value = labelOf(sniffingOptions, state.trafficSniffing.toString()),
                    palette = palette,
                    onClick = {
                        choose(
                            context.getString(R.string.qx_sniffing),
                            sniffingOptions,
                            state.trafficSniffing.toString(),
                        ) { value -> value.toIntOrNull()?.let(callbacks.onSetTrafficSniffing) }
                    },
                    trailing = { QxChevron(palette) },
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_resolve_destination),
                    checked = state.resolveDestination,
                    palette = palette,
                    onCheckedChange = callbacks.onSetResolveDestination,
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_ipv6),
                    value = labelOf(ipv6Options, state.ipv6Mode.toString()),
                    palette = palette,
                    onClick = {
                        choose(
                            context.getString(R.string.qx_ipv6),
                            ipv6Options,
                            state.ipv6Mode.toString(),
                        ) { value -> value.toIntOrNull()?.let(callbacks.onSetIpv6Mode) }
                    },
                    trailing = { QxChevron(palette) },
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_mixed_port),
                    value = state.mixedPort.toString(),
                    palette = palette,
                    onClick = {
                        input(
                            context.getString(R.string.qx_mixed_port),
                            state.mixedPort.toString(),
                        ) { value -> value.trim().toIntOrNull()?.let(callbacks.onSetMixedPort) }
                    },
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_append_http),
                    checked = state.appendHttpProxy,
                    palette = palette,
                    onCheckedChange = callbacks.onSetAppendHttpProxy,
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_allow_lan),
                    checked = state.allowAccess,
                    palette = palette,
                    onCheckedChange = callbacks.onSetAllowAccess,
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_connection_test),
                    value = state.connectionTestURL.take(28),
                    palette = palette,
                    onClick = {
                        input(
                            context.getString(R.string.qx_connection_test),
                            state.connectionTestURL,
                        ) { value ->
                            callbacks.onSetConnectionTestConfig(value, state.connectionTestConcurrent)
                        }
                    },
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_connection_concurrent),
                    value = state.connectionTestConcurrent.toString(),
                    palette = palette,
                    onClick = {
                        input(
                            context.getString(R.string.qx_connection_concurrent),
                            state.connectionTestConcurrent.toString(),
                        ) { value ->
                            value.trim().toIntOrNull()?.let {
                                callbacks.onSetConnectionTestConfig(state.connectionTestURL, it)
                            }
                        }
                    },
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_clash_api),
                    checked = state.enableClashAPI,
                    palette = palette,
                    onCheckedChange = callbacks.onSetEnableClashApi,
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_net_reset),
                    checked = state.networkChangeResetConnections,
                    palette = palette,
                    onCheckedChange = callbacks.onSetNetworkChangeResetConnections,
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_wake_reset),
                    checked = state.wakeResetConnections,
                    palette = palette,
                    onCheckedChange = callbacks.onSetWakeResetConnections,
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_allow_insecure),
                    checked = state.globalAllowInsecure,
                    palette = palette,
                    onCheckedChange = callbacks.onSetGlobalAllowInsecure,
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_tls_version),
                    value = labelOf(tlsVersions, state.appTLSVersion),
                    palette = palette,
                    onClick = {
                        choose(
                            context.getString(R.string.qx_tls_version),
                            tlsVersions,
                            state.appTLSVersion,
                            callbacks.onSetAppTlsVersion,
                        )
                    },
                    trailing = { QxChevron(palette) },
                )
            }
        }
    }
}

@Composable
private fun QxDnsPage(
    state: SettingsUiState,
    palette: QxPalette,
    choose: QxChoose,
    input: QxInput,
    dnsStrategies: List<Pair<String, String>>,
    callbacks: SettingsScreenCallbacks,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    QxSettingsPage(
        title = stringResource(R.string.qx_main_dns),
        palette = palette,
        onBack = onBack,
    ) {
        item(key = "dns") {
            QxCard(palette = palette) {
                QxRow(
                    title = stringResource(R.string.qx_remote_dns),
                    value = state.remoteDns.take(28),
                    palette = palette,
                    onClick = {
                        input(
                            context.getString(R.string.qx_remote_dns),
                            state.remoteDns,
                            callbacks.onSetRemoteDns,
                        )
                    },
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_dns_strategy_remote),
                    value = state.domainStrategyForRemote,
                    palette = palette,
                    onClick = {
                        choose(
                            context.getString(R.string.qx_dns_strategy_remote),
                            dnsStrategies,
                            state.domainStrategyForRemote,
                            callbacks.onSetDomainStrategyRemote,
                        )
                    },
                    trailing = { QxChevron(palette) },
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_direct_dns),
                    value = state.directDns.take(28),
                    palette = palette,
                    onClick = {
                        input(
                            context.getString(R.string.qx_direct_dns),
                            state.directDns,
                            callbacks.onSetDirectDns,
                        )
                    },
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_dns_strategy_server),
                    value = state.domainStrategyForServer,
                    palette = palette,
                    onClick = {
                        choose(
                            context.getString(R.string.qx_dns_strategy_server),
                            dnsStrategies,
                            state.domainStrategyForServer,
                            callbacks.onSetDomainStrategyServer,
                        )
                    },
                    trailing = { QxChevron(palette) },
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_dns_routing),
                    checked = state.enableDnsRouting,
                    palette = palette,
                    onCheckedChange = callbacks.onSetEnableDnsRouting,
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_fake_dns),
                    checked = state.enableFakeDns,
                    palette = palette,
                    onCheckedChange = callbacks.onSetEnableFakeDns,
                )
            }
        }
    }
}

@Composable
private fun QxRulesPage(
    state: SettingsUiState,
    palette: QxPalette,
    choose: QxChoose,
    input: QxInput,
    labelOf: (List<Pair<String, String>>, String) -> String,
    rulesProviders: List<Pair<String, String>>,
    callbacks: SettingsScreenCallbacks,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    QxSettingsPage(
        title = stringResource(R.string.qx_rules),
        palette = palette,
        onBack = onBack,
    ) {
        item(key = "rules") {
            QxCard(palette = palette) {
                QxRow(
                    title = stringResource(R.string.qx_rules_provider),
                    value = labelOf(rulesProviders, state.rulesProvider.toString()),
                    palette = palette,
                    onClick = {
                        choose(
                            context.getString(R.string.qx_rules_provider),
                            rulesProviders,
                            state.rulesProvider.toString(),
                        ) { value -> value.toIntOrNull()?.let(callbacks.onSetRulesProvider) }
                    },
                    trailing = { QxChevron(palette) },
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_geosite_url),
                    value = state.rulesGeositeUrl.take(28),
                    palette = palette,
                    onClick = {
                        input(
                            context.getString(R.string.qx_geosite_url),
                            state.rulesGeositeUrl,
                            callbacks.onSetRulesGeositeUrl,
                        )
                    },
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_geoip_url),
                    value = state.rulesGeoipUrl.take(28),
                    palette = palette,
                    onClick = {
                        input(
                            context.getString(R.string.qx_geoip_url),
                            state.rulesGeoipUrl,
                            callbacks.onSetRulesGeoipUrl,
                        )
                    },
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_global_config),
                    palette = palette,
                    onClick = callbacks.onOpenGlobalCustomConfig,
                    trailing = { QxChevron(palette) },
                )
            }
        }
    }
}

@Composable
private fun QxAppearancePage(
    state: SettingsUiState,
    palette: QxPalette,
    choose: QxChoose,
    input: QxInput,
    labelOf: (List<Pair<String, String>>, String) -> String,
    themeOptions: List<Pair<String, String>>,
    nightModes: List<Pair<String, String>>,
    languageOptions: List<Pair<String, String>>,
    callbacks: SettingsScreenCallbacks,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    val colors = PalettePreferences.get(context)
    var editing by rememberSaveable { mutableStateOf<PaletteSlot?>(null) }
    val panelColor = palette.panel ?: palette.accent.copy(alpha = .045f).compositeOver(palette.card)
    editing?.let { slot ->
        QxColorPicker(slot.title, if (slot == PaletteSlot.Panel) panelColor else palette.accent,
            onSave = { colors.save(dark, slot, it); editing = null }, onDismiss = { editing = null })
    }
    QxSettingsPage(
        title = stringResource(R.string.qx_appearance),
        palette = palette,
        onBack = onBack,
    ) {
        item(key = "glass") {
            val title = stringResource(R.string.glass_strength)
            QxCard(palette) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text("$title  ${colors.glassPercent}%", color = palette.label)
                    androidx.compose.material3.Slider(
                        value = colors.glassPercent.toFloat(), valueRange = 0f..100f,
                        onValueChange = { colors.setGlassPreview(it.roundToInt()) },
                        onValueChangeFinished = colors::saveGlass,
                        modifier = Modifier.semantics { contentDescription = title },
                    )
                    Text(stringResource(R.string.glass_detail), color = palette.secondaryLabel, fontSize = 13.sp)
                }
            }
        }
        item(key = "night_mode") {
            Column(modifier = Modifier.padding(horizontal = 2.dp)) {
                QxSectionLabel(
                    text = stringResource(R.string.qx_night_theme),
                    palette = palette,
                    modifier = Modifier.padding(start = 6.dp),
                )
                QxSegmented(
                    options = nightModes.map { it.first },
                    selectedIndex = nightModes.indexOfFirst { it.second == state.nightTheme.toString() },
                    palette = palette,
                ) { index -> callbacks.onSetNightTheme(nightModes[index].second.toInt()) }
            }
        }
        item(key = "appearance") {
            QxCard(palette = palette) {
                QxRow(
                    title = stringResource(R.string.qx_theme),
                    value = labelOf(themeOptions, state.appTheme.toString()),
                    palette = palette,
                    onClick = {
                        choose(
                            context.getString(R.string.qx_theme),
                            themeOptions,
                            state.appTheme.toString(),
                        ) { value -> value.toIntOrNull()?.let { colors.save(dark, PaletteSlot.Accent, null); callbacks.onSetAppTheme(it) } }
                    },
                    trailing = { QxChevron(palette) },
                )
                QxDivider(palette)
                PaletteSlot.entries.forEach { slot ->
                    val color = if (slot == PaletteSlot.Panel) panelColor else palette.accent
                    QxRow(
                        title = stringResource(slot.title),
                        value = "#" + rgbHex(color.toArgb()),
                        palette = palette,
                        onClick = { editing = slot },
                        trailing = { Box(Modifier.size(24.dp).background(color, RoundedCornerShape(8.dp))) },
                    )
                    QxDivider(palette)
                }
                QxSwitchRow(
                    title = stringResource(R.string.qx_true_black),
                    checked = state.trueBlackEnabled,
                    palette = palette,
                    onCheckedChange = callbacks.onSetTrueBlack,
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_language),
                    value = labelOf(languageOptions, state.appLanguageTag),
                    palette = palette,
                    onClick = {
                        choose(
                            context.getString(R.string.qx_language),
                            languageOptions,
                            state.appLanguageTag,
                            callbacks.onSetLanguage,
                        )
                    },
                    trailing = { QxChevron(palette) },
                )
                QxDivider(palette)
                QxSwitchRow(
                    title = stringResource(R.string.qx_show_splash),
                    checked = state.showSplashScreen,
                    palette = palette,
                    onCheckedChange = callbacks.onSetShowSplashScreen,
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_font_scale),
                    value = state.fontSize.toString(),
                    palette = palette,
                    onClick = {
                        input(
                            context.getString(R.string.qx_font_scale),
                            state.fontSize.toString(),
                        ) { value -> value.trim().toIntOrNull()?.let(callbacks.onSetFontScale) }
                    },
                )
            }
        }
    }
}

@Composable
private fun QxOtherPage(
    state: SettingsUiState,
    palette: QxPalette,
    callbacks: SettingsScreenCallbacks,
    onUpdate: () -> Unit,
    onOpenAbout: () -> Unit,
    onBack: () -> Unit,
) {
    QxSettingsPage(
        title = stringResource(R.string.qx_other),
        palette = palette,
        onBack = onBack,
    ) {
        item(key = "other") {
            QxCard(palette = palette) {
                QxRow(
                    title = stringResource(R.string.qx_clear_cache),
                    palette = palette,
                    onClick = callbacks.onClearCache,
                    trailing = { QxChevron(palette) },
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_check_update),
                    palette = palette,
                    onClick = onUpdate,
                    trailing = { QxChevron(palette) },
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_about),
                    value = stringResource(R.string.qx_internal_name),
                    palette = palette,
                    onClick = onOpenAbout,
                    trailing = { QxChevron(palette) },
                )
            }
        }
        item(key = "note") {
            Text(
                text = stringResource(R.string.qx_about_desc),
                color = palette.secondaryLabel,
                fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun QxAboutPage(palette: QxPalette, onBack: () -> Unit) {
    QxSettingsPage(
        title = stringResource(R.string.qx_about),
        palette = palette,
        onBack = onBack,
    ) {
        item(key = "about") {
            QxCard(palette = palette) {
                QxRow(
                    title = stringResource(R.string.qx_internal_name),
                    value = "v${BuildConfig.VERSION_NAME}",
                    palette = palette,
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_package_name),
                    value = BuildConfig.APPLICATION_ID,
                    palette = palette,
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_core),
                    value = "sing-box",
                    palette = palette,
                )
                QxDivider(palette)
                QxRow(
                    title = stringResource(R.string.qx_license),
                    value = "GPL-3.0",
                    palette = palette,
                )
            }
        }
    }
}
