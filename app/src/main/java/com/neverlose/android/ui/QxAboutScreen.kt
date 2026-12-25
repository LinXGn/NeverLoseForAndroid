package com.neverlose.android.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.neverlose.android.BuildConfig
import com.neverlose.android.R

@Composable
fun QxAboutScreen(onBack: () -> Unit) {
    val palette = rememberQxPalette()

    QxScaffold(
        title = stringResource(R.string.qx_about_title),
        palette = palette,
        onBack = onBack,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "hero") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Image(
                        painter = painterResource(R.drawable.neverlose_logo),
                        contentDescription = stringResource(R.string.qx_internal_name),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(128.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(palette.card),
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.qx_internal_name),
                        color = palette.label,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(R.string.qx_home_subtitle),
                        color = palette.secondaryLabel,
                        fontSize = 13.sp,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.qx_about_desc),
                        color = palette.secondaryLabel,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                }
            }
            item(key = "info") {
                QxCard(palette = palette) {
                    QxRow(
                        title = stringResource(R.string.qx_version),
                        value = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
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
                        title = stringResource(R.string.qx_build_date),
                        value = BuildConfig.BUILD_DATE,
                        palette = palette,
                    )
                    QxDivider(palette)
                    QxRow(
                        title = stringResource(R.string.qx_core),
                        value = "sing-box",
                        palette = palette,
                    )
                }
            }
            item(key = "license") {
                QxCard(palette = palette) {
                    QxRow(
                        title = stringResource(R.string.qx_license),
                        value = "GPL-3.0",
                        palette = palette,
                    )
                }
            }
        }
    }
}
