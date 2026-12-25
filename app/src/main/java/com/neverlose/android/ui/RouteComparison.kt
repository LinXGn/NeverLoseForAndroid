package com.neverlose.android.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.neverlose.android.R
import com.neverlose.android.NeverLose
import com.neverlose.android.bg.proto.UrlTest
import com.neverlose.android.database.DataStore
import com.neverlose.android.database.ProxyEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

@Composable
internal fun RouteComparison(
    profiles: List<ProxyEntity>,
    currentId: Long,
    onDismiss: () -> Unit,
    onSelect: (ProxyEntity) -> Unit,
) {
    val candidates = remember {
        // Include the current route even if its previous measurement failed.
        (profiles.filter { isMeasured(it.status, it.ping) }.take(3) +
            profiles.filter { it.id == currentId }).distinctBy { it.id }
    }
    val network = remember { NeverLose.underlyingNetwork }
    var pending by remember { mutableStateOf(true) }
    var issue by remember { mutableStateOf<Int?>(null) }
    var winner by remember { mutableStateOf<RouteQuality?>(null) }
    LaunchedEffect(Unit) {
        if (!DataStore.runningTest.compareAndSet(false, true)) {
            issue = R.string.route_busy
            pending = false
            return@LaunchedEffect
        }
        try {
            val tester = UrlTest()
            val results = mutableListOf<RouteQuality>()
            for (batch in candidates.chunked(DataStore.connectionTestConcurrent.coerceIn(1, 4))) {
                results += coroutineScope {
                    batch.map { profile ->
                        async {
                            val samples = mutableListOf<Int>()
                            try {
                                repeat(3) {
                                    currentCoroutineContext().ensureActive()
                                    samples += tester.doTest(profile)
                                }
                                routeQuality(profile.id, samples)
                            } catch (e: CancellationException) {
                                throw e
                            } catch (_: Exception) {
                                null
                            }
                        }
                    }.awaitAll().filterNotNull()
                }
            }
            if (network != NeverLose.underlyingNetwork) issue = R.string.route_changed
            else winner = recommendRoute(results, currentId)
        } finally {
            DataStore.runningTest.set(false)
            pending = false
        }
    }
    val result = winner
    val profile = candidates.find { it.id == result?.id }
    val message = when {
        pending -> stringResource(R.string.route_testing, candidates.size)
        issue != null -> stringResource(requireNotNull(issue))
        profile == null || result == null -> stringResource(R.string.route_none)
        else -> stringResource(
            if (profile.id == currentId) R.string.route_keep else R.string.route_best,
            profile.displayName(), result.median, result.spread,
        )
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.route_compare)) },
        text = { Text(message) },
        confirmButton = {
            if (profile != null && profile.id != currentId) {
                TextButton(onClick = {
                    if (network != NeverLose.underlyingNetwork || DataStore.selectedProxy != currentId) {
                        winner = null
                        issue = R.string.route_changed
                    } else {
                        onDismiss()
                        onSelect(profile)
                    }
                }) { Text(stringResource(R.string.route_switch)) }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(if (pending) android.R.string.cancel else R.string.qx_close))
            }
        },
    )
}
