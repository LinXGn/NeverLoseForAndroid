package com.neverlose.android.features.ui.page.sheets

import androidx.annotation.DrawableRes
import androidx.annotation.IdRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neverlose.android.R
import com.neverlose.android.ui.QxCard
import com.neverlose.android.ui.QxDivider
import com.neverlose.android.ui.QxPalette
import com.neverlose.android.ui.rememberQxPalette

private data class Entry(@IdRes val id: Int, @StringRes val label: Int, @DrawableRes val icon: Int)

private val imports = listOf(
    Entry(R.id.action_scan_qr_code, R.string.profile_sheet_scan, R.drawable.ic_action_qr),
    Entry(R.id.action_import_clipboard, R.string.profile_sheet_clipboard, R.drawable.ic_content_paste),
    Entry(R.id.action_import_file, R.string.profile_sheet_file, R.drawable.ic_action_file),
)

private val manual = listOf(
    Entry(R.id.action_new_vless, R.string.profile_vless, R.drawable.baseline_flight_takeoff_24),
    Entry(R.id.action_new_vmess, R.string.action_vmess, R.drawable.ic_baseline_cast_connected_24),
    Entry(R.id.action_new_ss, R.string.action_shadowsocks, R.drawable.ic_action_lock),
    Entry(R.id.action_new_trojan, R.string.action_trojan, R.drawable.ic_baseline_security_24),
    Entry(R.id.action_new_hysteria, R.string.action_hysteria, R.drawable.ic_baseline_speed_24),
    Entry(R.id.action_new_tuic, R.string.action_tuic, R.drawable.ic_baseline_stream_24),
    Entry(R.id.action_new_anytls, R.string.action_anytls, R.drawable.ic_notification_enhanced_encryption),
    Entry(R.id.action_new_snell, R.string.action_snell, R.drawable.ic_baseline_security_24),
    Entry(R.id.action_new_shadowtls, R.string.action_shadowtls, R.drawable.ic_certificate_outline),
    Entry(R.id.action_new_wg, R.string.action_wireguard, R.drawable.ic_baseline_vpn_key_24),
    Entry(R.id.action_new_socks, R.string.action_socks, R.drawable.ic_maps_directions_boat),
    Entry(R.id.action_new_http, R.string.action_http, R.drawable.ic_wan),
    Entry(R.id.action_new_ssh, R.string.action_ssh, R.drawable.ic_device_developer_mode),
    Entry(R.id.action_new_naive, R.string.action_naive, R.drawable.ic_baseline_layers_24),
    Entry(R.id.action_new_mieru, R.string.action_mieru, R.drawable.ic_baseline_transform_24),
    Entry(R.id.action_new_juicity, R.string.action_juicity, R.drawable.ic_baseline_compare_arrows_24),
    Entry(R.id.action_new_trojan_go, R.string.action_trojan_go, R.drawable.ic_baseline_security_24),
    Entry(R.id.action_new_config, R.string.custom_config, R.drawable.ic_code_braces),
    Entry(R.id.action_new_chain, R.string.proxy_chain, R.drawable.ic_baseline_link_24),
)

@Composable
fun ProfileMenuSheetContent(onDismiss: () -> Unit, onActionClick: (Int) -> Unit) {
    val palette = rememberQxPalette()
    Surface(
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = palette.background,
    ) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(10.dp))
            Box(Modifier.align(Alignment.CenterHorizontally).size(36.dp, 4.dp)
                .background(palette.tertiaryLabel.copy(alpha = .45f), CircleShape))
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.profile_sheet_title), Modifier.weight(1f),
                    color = palette.label, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDismiss) {
                    Icon(painterResource(R.drawable.ic_navigation_close),
                        stringResource(R.string.profile_sheet_close), tint = palette.secondaryLabel,
                        modifier = Modifier.size(30.dp).background(palette.separator.copy(alpha = .45f),
                            CircleShape).padding(6.dp))
                }
            }
            BoxWithConstraints(Modifier.fillMaxWidth().weight(1f, fill = false)) {
                val width = maxWidth / LocalDensity.current.fontScale.coerceAtLeast(1f)
                val columns = if (width >= 330.dp) 2 else 1
                val accents = listOf(palette.accent, palette.teal, palette.purple)
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                    QxCard(palette) {
                        if (width >= 260.dp) {
                            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                                verticalAlignment = Alignment.CenterVertically) {
                                imports.forEachIndexed { index, entry ->
                                    if (index > 0) Box(Modifier.width(.5.dp).fillMaxHeight(.48f)
                                        .background(palette.separator))
                                    Column(Modifier.weight(1f).fillMaxHeight()
                                        .clickable(role = Role.Button) { onActionClick(entry.id) }
                                        .padding(vertical = 14.dp, horizontal = 3.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center) {
                                        Badge(entry, accents[index], large = true)
                                        Spacer(Modifier.height(7.dp))
                                        Text(stringResource(entry.label), color = palette.label,
                                            fontSize = 14.sp, textAlign = TextAlign.Center)
                                    }
                                }
                            }
                        } else {
                            imports.forEachIndexed { index, entry ->
                                if (index > 0) QxDivider(palette, 54.dp)
                                EntryRow(entry, accents[index], palette, Modifier.fillMaxWidth(), onActionClick)
                            }
                        }
                    }
                    Text(stringResource(R.string.profile_sheet_manual),
                        modifier = Modifier.padding(start = 12.dp, top = 20.dp, bottom = 7.dp),
                        fontSize = 14.sp, color = palette.secondaryLabel)
                    QxCard(palette) {
                        manual.chunked(columns).forEachIndexed { index, pair ->
                            if (index > 0) QxDivider(palette, if (columns == 1) 54.dp else 12.dp)
                            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                                verticalAlignment = Alignment.CenterVertically) {
                                pair.forEachIndexed { slot, entry ->
                                    if (slot > 0) Box(Modifier.width(.5.dp).fillMaxHeight(.55f)
                                        .background(palette.separator))
                                    EntryRow(entry, palette.accent, palette,
                                        Modifier.weight(1f).fillMaxHeight(), onActionClick)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun Badge(entry: Entry, tint: Color, large: Boolean = false) {
    Icon(painterResource(entry.icon), contentDescription = null, tint = tint,
        modifier = Modifier.size(if (large) 40.dp else 28.dp)
            .background(tint.copy(alpha = .12f), RoundedCornerShape(if (large) 13.dp else 9.dp))
            .padding(if (large) 9.dp else 5.dp))
}

@Composable
private fun EntryRow(entry: Entry, tint: Color, palette: QxPalette, modifier: Modifier, action: (Int) -> Unit) {
    Row(modifier.heightIn(min = 52.dp).clickable(role = Role.Button) { action(entry.id) }
        .padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Badge(entry, tint)
        Spacer(Modifier.width(9.dp))
        Text(stringResource(entry.label), color = palette.label, modifier = Modifier.weight(1f),
            fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}
