package com.neverlose.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neverlose.android.R

private val QxRuleTypes = listOf(
    "HOST", "HOST-SUFFIX", "HOST-WILDCARD", "HOST-KEYWORD",
    "USER-AGENT", "IP-CIDR", "IP6-CIDR", "GEOIP", "IP-ASN",
)

/** Quantumult X style custom rule editor: editable rule text plus a list of rule types. */
@Composable
fun QxRuleEditorScreen(
    initialText: String,
    onSave: (String) -> Unit,
    onCancel: () -> Unit,
) {
    val palette = rememberQxPalette()
    var text by remember { mutableStateOf(initialText) }

    QxScaffold(
        title = stringResource(R.string.qx_import_qx_rules),
        palette = palette,
        onBack = onCancel,
        actions = {
            TextButton(onClick = { onSave(text) }) {
                Text(text = stringResource(R.string.qx_ok), color = palette.accent)
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "每行一条：类型, 内容, 策略（PROXY / DIRECT / REJECT），# 开头为注释",
                color = palette.secondaryLabel,
                fontSize = 12.sp,
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(QxRuleTypes) { type ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(palette.card)
                            .clickable {
                                if (text.isNotEmpty() && !text.endsWith("\n")) text += "\n"
                                text += "$type, , PROXY\n"
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = type,
                            color = palette.accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(bottom = 12.dp),
                textStyle = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp,
                    color = palette.label,
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = palette.label,
                    unfocusedTextColor = palette.label,
                    focusedContainerColor = palette.card,
                    unfocusedContainerColor = palette.card,
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = palette.separator,
                    cursorColor = palette.accent,
                ),
            )
        }
    }
}
