package com.neverlose.android.features.ui.page.tools

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.neverlose.android.ui.QxIconButton
import com.neverlose.android.ui.QxScaffold
import com.neverlose.android.ui.rememberQxPalette
import com.neverlose.android.BuildConfig
import com.neverlose.android.R

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebviewScreen(
    initialUrl: String,
    onOpenMenu: () -> Unit,
    onUpdateUrl: (String) -> Unit,
) {
    val palette = rememberQxPalette()
    val context = LocalContext.current
    var currentUrl by rememberSaveable { mutableStateOf(initialUrl) }
    var isClosed by rememberSaveable { mutableStateOf(false) }
    var showUrlDialog by rememberSaveable { mutableStateOf(false) }

    val webView = remember {
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)
        WebView(context).apply {
            settings.domStorageEnabled = true
            settings.javaScriptEnabled = true
            webViewClient = WebViewClient()
            loadUrl(currentUrl)
        }
    }

    DisposableEffect(webView) {
        onDispose {
            webView.onPause()
            webView.removeAllViews()
            webView.destroy()
        }
    }

    QxScaffold(
        title = "流量面板",
        palette = palette,
        onBack = onOpenMenu,
        actions = {
            QxIconButton(
                icon = R.drawable.ic_baseline_refresh_24,
                contentDescription = "刷新",
                tint = palette.accent,
                onClick = { if (!isClosed) webView.reload() },
            )
            QxIconButton(
                icon = R.drawable.ic_search_black_24,
                contentDescription = "修改地址",
                tint = palette.accent,
                onClick = { showUrlDialog = true },
            )
            QxIconButton(
                icon = R.drawable.ic_clear_black_24,
                contentDescription = if (isClosed) "打开" else "关闭",
                tint = palette.accent,
                onClick = {
                    if (isClosed) {
                        isClosed = false
                        webView.onResume()
                        webView.loadUrl(currentUrl)
                    } else {
                        isClosed = true
                        webView.onPause()
                        webView.loadUrl("about:blank")
                    }
                },
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background),
        ) {
            if (isClosed) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "流量面板已关闭",
                            color = palette.label,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = {
                            isClosed = false
                            webView.onResume()
                            webView.loadUrl(currentUrl)
                        }) {
                            Text("重新打开")
                        }
                    }
                }
            } else {
                AndroidView(
                    factory = { webView },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }

    if (showUrlDialog) {
        var draft by remember(showUrlDialog) { mutableStateOf(currentUrl) }
        AlertDialog(
            onDismissRequest = { showUrlDialog = false },
            containerColor = palette.card,
            title = { Text("面板地址", color = palette.label, fontWeight = FontWeight.SemiBold) },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = palette.label,
                        unfocusedTextColor = palette.label,
                        cursorColor = palette.accent,
                        focusedBorderColor = palette.accent,
                        unfocusedBorderColor = palette.separator,
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val trimmed = draft.trim()
                    if (trimmed.isNotEmpty()) {
                        currentUrl = trimmed
                        isClosed = false
                        onUpdateUrl(trimmed)
                        webView.onResume()
                        webView.loadUrl(trimmed)
                    }
                    showUrlDialog = false
                }) {
                    Text("确定", color = palette.accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showUrlDialog = false }) {
                    Text("取消", color = palette.secondaryLabel)
                }
            },
        )
    }
}
