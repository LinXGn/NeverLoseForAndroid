package com.neverlose.android.features.ui.page.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neverlose.android.ui.QxCard
import com.neverlose.android.ui.rememberQxPalette

@Immutable
data class HostnameFinderUiState(
    val host: String = "",
    val selectedSource: String = "Anubis",
    val sources: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val resultTitle: String = "",
    val resultText: String = "",
    val inputError: String? = null,
)

@Composable
fun HostnameFinderScreen(
    state: HostnameFinderUiState,
    onHostChange: (String) -> Unit,
    onSelectSource: (String) -> Unit,
    onSearch: () -> Unit,
    onCopyResults: () -> Unit,
    onBack: () -> Unit,
) {
    val palette = rememberQxPalette()
    QxToolFrame(title = "主机名探测", palette = palette, onBack = onBack) {
        QxCard(palette = palette) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QxToolField("主机名 / 域名", state.host, palette, onHostChange)
                if (state.sources.isNotEmpty()) {
                    Text("数据源", color = palette.secondaryLabel, fontSize = 12.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.sources) { source ->
                            val selected = source == state.selectedSource
                            Text(
                                text = source,
                                color = if (selected) Color.White else palette.label,
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) palette.accent else palette.background)
                                    .clickable { onSelectSource(source) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
                QxToolButton(
                    text = "开始查找",
                    palette = palette,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = state.host.isNotBlank(),
                    loading = state.isLoading,
                    onClick = onSearch,
                )
                Text(
                    text = "复制结果",
                    color = if (state.resultText.isNotBlank()) palette.accent else palette.tertiaryLabel,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(enabled = state.resultText.isNotBlank()) { onCopyResults() }
                        .padding(4.dp),
                )
            }
        }
        state.inputError?.let { Text(it, color = palette.red, fontSize = 12.sp) }
        QxToolResultCard(
            title = state.resultTitle.ifBlank { "查询结果" },
            text = state.resultText,
            palette = palette,
        )
    }
}
