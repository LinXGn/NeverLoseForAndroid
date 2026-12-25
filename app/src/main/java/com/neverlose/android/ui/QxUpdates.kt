package com.neverlose.android.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.neverlose.android.presentation.AppUpdates
import com.neverlose.android.presentation.RELEASES_URL
import com.neverlose.android.presentation.UpdateError
import com.neverlose.android.BuildConfig
import com.neverlose.android.R
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun QxUpdates(palette: QxPalette, onBack: () -> Unit) {
    val state by AppUpdates.state.collectAsStateWithLifecycle()
    val release = state.release
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    fun open(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            Toast.makeText(context, R.string.error_open_link, Toast.LENGTH_SHORT).show()
        }
    }
    LaunchedEffect(lifecycle, state.automatic) {
        if (state.automatic) lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                AppUpdates.check(onPage = true)
                delay(120_000L)
            }
        }
    }
    QxScaffold(stringResource(R.string.updates_title), palette, onBack) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                QxCard(palette) {
                    QxRow(stringResource(R.string.updates_installed), palette, value = BuildConfig.VERSION_NAME)
                    QxDivider(palette)
                    QxRow(stringResource(R.string.updates_latest), palette, value = release?.tag ?: "—",
                        subtitle = release?.published)
                    if (state.checking) LinearProgressIndicator(Modifier.fillMaxWidth(), color = palette.accent)
                    QxDivider(palette)
                    val status = when {
                        state.checking -> R.string.check_update_checking
                        state.error == UpdateError.LIMITED -> R.string.updates_limited
                        state.error == UpdateError.EMPTY -> R.string.updates_empty
                        state.error != null -> R.string.updates_failed
                        release == null -> R.string.updates_unchecked
                        state.available -> R.string.update_available_title
                        else -> R.string.updates_current
                    }
                    QxRow(stringResource(status), palette, subtitle = state.checkedAt.takeIf { it > 0 }?.let {
                        stringResource(R.string.updates_time, DateFormat.getDateTimeInstance(
                            DateFormat.SHORT, DateFormat.SHORT).format(Date(it)))
                    })
                    QxDivider(palette)
                    QxRow(stringResource(R.string.qx_check_update), palette,
                        onClick = if (state.checking) null else ({ scope.launch { AppUpdates.check(manual = true) }; Unit }),
                        trailing = { QxChevron(palette) })
                }
            }
            item {
                QxCard(palette) {
                    QxSwitchRow(stringResource(R.string.updates_auto), state.automatic, palette,
                        AppUpdates::setAutomatic, subtitle = stringResource(R.string.updates_schedule))
                }
            }
            item {
                QxCard(palette) {
                    if (release?.apk != null && (state.available || BuildConfig.VERSION_NAME == release.tag.removePrefix("v"))) {
                        QxRow(stringResource(R.string.updates_download), palette, value = release.abi,
                            onClick = { open(release.apk) }, trailing = { QxChevron(palette) })
                        QxDivider(palette)
                    }
                    QxRow("GitHub Releases", palette,
                        subtitle = if (release != null && release.apk == null) stringResource(R.string.updates_noapk) else null,
                        onClick = { open(release?.page ?: RELEASES_URL) }, trailing = { QxChevron(palette) })
                }
            }
            if (release != null && release.notes.isNotBlank()) {
                item {
                    QxCard(palette) {
                        Text(stringResource(R.string.updates_notes), Modifier.padding(16.dp),
                            color = palette.label, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        QxDivider(palette)
                        Text(release.notes, Modifier.padding(16.dp), color = palette.label,
                            fontSize = 15.sp, lineHeight = 23.sp)
                    }
                }
            }
        }
    }
}
