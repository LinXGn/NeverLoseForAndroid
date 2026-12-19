package com.neverlose.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Immutable
data class RouteFormState(
    val name: String = "",
    val configSummary: String = "未设置",
    val appsSummary: String = "未设置",
    val domain: String = "",
    val ip: String = "",
    val port: String = "",
    val sourcePort: String = "",
    val network: String = "",
    val source: String = "",
    val protocol: String = "",
    val outbound: Int = 0,
    val nodeName: String = "",
)

data class RouteFormCallbacks(
    val onBack: () -> Unit,
    val onNameChange: (String) -> Unit,
    val onDomainChange: (String) -> Unit,
    val onIpChange: (String) -> Unit,
    val onPortChange: (String) -> Unit,
    val onSourcePortChange: (String) -> Unit,
    val onNetworkChange: (String) -> Unit,
    val onSourceChange: (String) -> Unit,
    val onProtocolChange: (String) -> Unit,
    val onOpenConfig: () -> Unit,
    val onOpenApps: () -> Unit,
    val onSelectOutbound: (Int) -> Unit,
    val onSave: () -> Unit,
    val onDelete: () -> Unit,
)

@Composable
fun QxRouteSettingsScreen(
    form: RouteFormState,
    callbacks: RouteFormCallbacks,
) {
    val palette = rememberQxPalette()

    QxScaffold(
        title = "路由设置",
        palette = palette,
        onBack = callbacks.onBack,
        actions = {
            Text(
                text = "保存",
                color = palette.accent,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = callbacks.onSave)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
        },
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "basic") {
                QxCard(palette = palette) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        QxField("路由名称", form.name, palette, callbacks.onNameChange)
                    }
                }
            }
            item(key = "match") {
                QxCard(palette = palette) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QxLinkRow("应用", form.appsSummary, palette, callbacks.onOpenApps)
                        QxLinkRow("自定义配置", form.configSummary, palette, callbacks.onOpenConfig)
                        QxField("domain", form.domain, palette, callbacks.onDomainChange)
                        QxField("ip", form.ip, palette, callbacks.onIpChange)
                        QxField("port", form.port, palette, callbacks.onPortChange)
                        QxField("sourcePort", form.sourcePort, palette, callbacks.onSourcePortChange)
                        QxField("network", form.network, palette, callbacks.onNetworkChange)
                        QxField("source", form.source, palette, callbacks.onSourceChange)
                        QxField("protocol", form.protocol, palette, callbacks.onProtocolChange)
                    }
                }
            }
            item(key = "outbound") {
                QxCard(palette = palette) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "出站",
                            color = palette.label,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0 to "代理", 1 to "直连", 2 to "拦截", 3 to "指定节点")
                                .forEach { (value, label) ->
                                    val active = form.outbound == value
                                    Text(
                                        text = label,
                                        color = if (active) Color.White else palette.label,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (active) palette.accent else palette.background)
                                            .clickable { callbacks.onSelectOutbound(value) }
                                            .padding(vertical = 10.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    )
                                }
                        }
                        if (form.outbound == 3 && form.nodeName.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "指定节点：${form.nodeName}",
                                color = palette.secondaryLabel,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }
            }
            item(key = "delete") {
                QxCard(palette = palette) {
                    Text(
                        text = "删除此路由",
                        color = palette.red,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = callbacks.onDelete)
                            .padding(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun QxField(
    label: String,
    value: String,
    palette: QxPalette,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text(label) },
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = palette.label,
            unfocusedTextColor = palette.label,
            focusedContainerColor = palette.background,
            unfocusedContainerColor = palette.background,
            focusedBorderColor = palette.accent,
            unfocusedBorderColor = palette.separator,
            cursorColor = palette.accent,
        ),
    )
}

@Composable
private fun QxLinkRow(
    title: String,
    value: String,
    palette: QxPalette,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = palette.label, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(text = value, color = palette.secondaryLabel, fontSize = 12.sp)
        }
        QxChevron(palette)
    }
}
