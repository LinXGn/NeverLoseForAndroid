package com.neverlose.android.features.ui.page.route

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neverlose.android.ui.QxCard
import com.neverlose.android.ui.QxIconButton
import com.neverlose.android.ui.QxScaffold
import com.neverlose.android.ui.QxRow
import com.neverlose.android.ui.rememberQxPalette
import com.neverlose.android.R

@Immutable
data class AssetItemUi(
    val fileName: String,
    val localVersion: String,
    val isBuiltIn: Boolean,
    val isUpdating: Boolean,
)

@Immutable
data class AssetsUiState(
    val assets: List<AssetItemUi> = emptyList(),
    val statusMessage: String? = null,
    val errorMessage: String? = null,
)

@Composable
fun AssetsScreen(
    state: AssetsUiState,
    onBack: () -> Unit,
    onImportFile: () -> Unit,
    onRefresh: () -> Unit,
    onUpdateAsset: (String) -> Unit,
    onDeleteAsset: (String) -> Unit,
    onDismissStatus: () -> Unit,
    onDismissError: () -> Unit,
) {
    val palette = rememberQxPalette()
    QxScaffold(
        title = "规则资源",
        palette = palette,
        onBack = onBack,
        actions = {
            QxIconButton(
                icon = R.drawable.ic_av_playlist_add,
                contentDescription = "导入资源",
                tint = palette.accent,
                onClick = onImportFile,
            )
            QxIconButton(
                icon = R.drawable.ic_baseline_refresh_24,
                contentDescription = "刷新",
                tint = palette.accent,
                onClick = onRefresh,
            )
        },
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            state.statusMessage?.let { message ->
                item(key = "status") {
                    QxCard(palette = palette) {
                        QxRow(
                            title = message,
                            palette = palette,
                            onClick = onDismissStatus,
                        )
                    }
                }
            }
            state.errorMessage?.let { message ->
                item(key = "error") {
                    QxCard(palette = palette) {
                        QxRow(
                            title = message,
                            palette = palette,
                            onClick = onDismissError,
                        )
                    }
                }
            }
            if (state.assets.isEmpty()) {
                item(key = "empty") {
                    QxCard(palette = palette) {
                        Text(
                            text = "暂无规则资源",
                            color = palette.secondaryLabel,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(20.dp),
                        )
                    }
                }
            } else {
                items(state.assets, key = { it.fileName }) { asset ->
                    QxCard(palette = palette) {
                        Row(
                            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            androidx.compose.foundation.layout.Column(
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(
                                    text = asset.fileName,
                                    color = palette.label,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                )
                                Text(
                                    text = (if (asset.isBuiltIn) "内置" else "自定义") +
                                        " · 版本 " + asset.localVersion.ifBlank { "—" },
                                    color = palette.secondaryLabel,
                                    fontSize = 12.sp,
                                )
                            }
                            if (asset.isUpdating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = palette.accent,
                                )
                            } else {
                                Icon(
                                    painter = painterResource(R.drawable.ic_baseline_update_24),
                                    contentDescription = "更新",
                                    tint = palette.accent,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clickable { onUpdateAsset(asset.fileName) }
                                        .padding(8.dp),
                                )
                                if (!asset.isBuiltIn) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_action_delete),
                                        contentDescription = "删除",
                                        tint = palette.red,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clickable { onDeleteAsset(asset.fileName) }
                                            .padding(8.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
