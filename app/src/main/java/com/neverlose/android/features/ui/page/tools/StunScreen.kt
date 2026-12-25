package com.neverlose.android.features.ui.page.tools

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neverlose.android.ui.QxCard
import com.neverlose.android.ui.QxScaffold
import com.neverlose.android.ui.QxSectionLabel
import com.neverlose.android.ui.rememberQxPalette
import com.neverlose.android.R

@Immutable
data class StunUiState(
    val server: String = "stun.voipgate.com:3478",
    val isTesting: Boolean = false,
    val result: String = "",
    val errorMessage: String? = null,
)

@Composable
fun StunScreen(
    state: StunUiState,
    onServerChange: (String) -> Unit,
    onStartTest: () -> Unit,
    onDismissError: () -> Unit,
    onBack: () -> Unit,
) {
    val palette = rememberQxPalette()

    QxScaffold(
        title = stringResource(R.string.stun_test),
        palette = palette,
        onBack = onBack,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
        ) {
            QxSectionLabel(
                text = "STUN 服务器",
                palette = palette,
                modifier = Modifier.padding(start = 2.dp, top = 4.dp),
            )
            QxCard(palette = palette) {
                Column(modifier = Modifier.padding(14.dp)) {
                    OutlinedTextField(
                        value = state.server,
                        onValueChange = onServerChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("STUN 服务器地址") },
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
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onStartTest,
                        enabled = !state.isTesting && state.server.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = Color.White,
                        ),
                    ) {
                        if (state.isTesting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("测试中…")
                        } else {
                            Text("开始测试")
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            QxCard(palette = palette) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "测试结果",
                        color = palette.label,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = state.result.ifBlank { "—" },
                        color = if (state.result.isBlank()) palette.secondaryLabel else palette.label,
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }

    state.errorMessage?.let { message ->
        AlertDialog(
            onDismissRequest = onDismissError,
            containerColor = palette.card,
            title = { Text("出错了", color = palette.label, fontWeight = FontWeight.SemiBold) },
            text = { Text(message, color = palette.secondaryLabel) },
            confirmButton = {
                TextButton(onClick = onDismissError) {
                    Text("确定", color = palette.accent)
                }
            },
        )
    }
}
