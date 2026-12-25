package com.neverlose.android.components.speedtest

import android.content.Context
import android.net.ConnectivityManager
import android.os.Bundle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.neverlose.android.R
import com.neverlose.android.ui.ThemedActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.ConnectionPool
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import com.neverlose.android.ui.setQxContent
import com.neverlose.android.features.ui.page.tools.SpeedTestScreen
import com.neverlose.android.features.ui.page.tools.SpeedTestUiState
import java.io.IOException
import java.util.concurrent.TimeUnit

class SpeedTestActivity : ThemedActivity() {

    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private var testJob: Job? = null
    private val testDurationSeconds = 15.0

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .connectionPool(ConnectionPool(5, 5, TimeUnit.MINUTES))
        .build()

    private val dummyData by lazy { ByteArray(1024 * 1024) }
    private var uiState by mutableStateOf(SpeedTestUiState())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        uiState = SpeedTestUiState()

        setQxContent {
            SpeedTestScreen(
                state = uiState,
                onStartFull = { startFullSpeedTest() },
                onStop = { stopSpeedTest() },
                onTestDownload = { runIndividualTest(isDownload = true) },
                onTestUpload = { runIndividualTest(isDownload = false) },
                onTestPing = { runPingOnlyTest() },
                onTestJitter = { runJitterOnlyTest() },
                onBack = { finish() },
            )
        }

        scope.launch(Dispatchers.IO) {
            dummyData.fill(1)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        testJob?.cancel()
        client.dispatcher.cancelAll()
        scope.cancel()
    }

    private fun canStart(): Boolean {
        if (uiState.isRunning) return false
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        if (cm.activeNetwork != null) return true
        uiState = uiState.copy(message = "未连接网络，请检查 Wi-Fi 或移动数据")
        return false
    }

    private fun speedText(speed: Double): String =
        if (speed > 0 && speed.isFinite()) getString(R.string.st_format_mbps, speed) else "Error"

    private fun stopSpeedTest() {
        testJob?.cancel("Test stopped by user")
        client.dispatcher.cancelAll()
        testJob = null
        uiState = SpeedTestUiState()
    }

    private fun resetIdleGauge() {
        if (isFinishing) return
        val pending = setOf(getString(R.string.st_status_testing), getString(R.string.st_status_waiting),
            getString(R.string.st_status_running))
        fun finish(value: String) = if (value in pending) "Error" else value
        uiState = uiState.copy(isRunning = false, liveMbps = 0f,
            downloadText = finish(uiState.downloadText), uploadText = finish(uiState.uploadText),
            pingText = finish(uiState.pingText), jitterText = finish(uiState.jitterText))
    }

    private suspend fun performLatencyCheck(iterations: Int = 10): List<Long> = withContext(Dispatchers.IO) {
        val targetUrl = "https://www.gstatic.com/generate_204"
        val results = mutableListOf<Long>()

        // Cap the latency phase even when the probe host cannot be reached.
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(6)
        for (i in 0 until iterations) {
            val remaining = deadline - System.nanoTime()
            if (!isActive || remaining <= 0) break
            val start = System.nanoTime()
            try {
                val request = Request.Builder()
                    .url(targetUrl)
                    .header("Connection", "keep-alive")
                    .header("Cache-Control", "no-cache")
                    .build()
                val call = client.newCall(request)
                call.timeout().timeout(minOf(remaining, TimeUnit.SECONDS.toNanos(2)), TimeUnit.NANOSECONDS)
                call.execute().use { response ->
                    val end = System.nanoTime()
                    if (response.isSuccessful || response.code == 204) {
                        results.add((end - start) / 1_000_000)
                    }
                }
            } catch (_: Exception) {
            }
            delay(50)
        }

        // Jitter compares adjacent samples in arrival order.
        return@withContext results
    }

    private fun runPingOnlyTest() {
        if (!canStart()) return
        uiState = uiState.copy(
            message = null,
            isRunning = true,
            liveMbps = 0f,
            pingText = getString(R.string.st_status_testing),
        )
        testJob = scope.launch {
            try {
                val latencies = performLatencyCheck(12)
                uiState = uiState.copy(
                    pingText = if (latencies.isNotEmpty()) "${latencies.average().toLong()} ms" else "Error",
                )
            } catch (_: Exception) {
                if (isActive && !isFinishing) uiState = uiState.copy(pingText = "Error")
            } finally {
                if (isActive) resetIdleGauge()
            }
        }
    }

    private fun runJitterOnlyTest() {
        if (!canStart()) return
        uiState = uiState.copy(
            message = null,
            isRunning = true,
            liveMbps = 0f,
            jitterText = getString(R.string.st_status_testing),
        )
        testJob = scope.launch {
            try {
                val latencies = performLatencyCheck(12)
                uiState = uiState.copy(
                    jitterText = if (latencies.size >= 2) "${calculateJitter(latencies)} ms" else "N/A",
                )
            } catch (_: Exception) {
                if (isActive && !isFinishing) uiState = uiState.copy(jitterText = "Error")
            } finally {
                if (isActive) resetIdleGauge()
            }
        }
    }

    private fun runIndividualTest(isDownload: Boolean) {
        if (!canStart()) return
        uiState = uiState.copy(isRunning = true, liveMbps = 0f, message = null)
        testJob = scope.launch {
            try {
                if (isDownload) {
                    uiState = uiState.copy(downloadText = getString(R.string.st_status_running))
                    val downloadSpeed = measureDownloadSpeed()
                    uiState = uiState.copy(
                        downloadText = speedText(downloadSpeed),
                        liveMbps = downloadSpeed.toFloat(),
                    )
                } else {
                    uiState = uiState.copy(uploadText = getString(R.string.st_status_running))
                    val uploadSpeed = measureUploadSpeed()
                    uiState = uiState.copy(
                        uploadText = speedText(uploadSpeed),
                        liveMbps = uploadSpeed.toFloat(),
                    )
                }
            } catch (_: Exception) {
            } finally {
                if (isActive) resetIdleGauge()
            }
        }
    }

    private fun startFullSpeedTest() {
        if (!canStart()) return
        uiState = SpeedTestUiState(
            liveMbps = 0f,
            isRunning = true,
            downloadText = getString(R.string.st_status_waiting),
            uploadText = getString(R.string.st_status_waiting),
            pingText = getString(R.string.st_status_testing),
            jitterText = getString(R.string.st_status_testing),
        )

        testJob = scope.launch {
            try {
                val latencies = performLatencyCheck(12)
                uiState = if (latencies.isNotEmpty()) {
                    uiState.copy(
                        pingText = "${latencies.average().toLong()} ms",
                        jitterText = if (latencies.size >= 2) "${calculateJitter(latencies)} ms" else "N/A",
                    )
                } else {
                    uiState.copy(pingText = "N/A", jitterText = "N/A")
                }


                uiState = uiState.copy(downloadText = getString(R.string.st_status_running))
                val downloadSpeed = measureDownloadSpeed()
                uiState = uiState.copy(
                    downloadText = speedText(downloadSpeed),
                    liveMbps = downloadSpeed.toFloat(),
                )

                uiState = uiState.copy(liveMbps = 0f)

                uiState = uiState.copy(uploadText = getString(R.string.st_status_running))
                val uploadSpeed = measureUploadSpeed()
                uiState = uiState.copy(
                    uploadText = speedText(uploadSpeed),
                    liveMbps = uploadSpeed.toFloat(),
                )

            } catch (_: CancellationException) {
            } catch (_: Exception) {
            } finally {
                if (isActive) resetIdleGauge()
            }
        }
    }

    private suspend fun measureDownloadSpeed(): Double = withContext(Dispatchers.IO) {
        val urls = listOf(
            "https://dl.google.com/android/studio/install/android-studio-ide-2023.3.1.20-windows.exe",
            "https://download.mozilla.org/?product=firefox-latest-ssl&os=win64&lang=en-US",
            "https://github.com/topjohnwu/Magisk/releases/download/canary-28103/app-release.apk",
        )

        var totalBytes = 0L
        var speedMbps = 0.0
        var currentUrlIndex = 0
        val startTime = System.nanoTime()
        var lastUpdateTime = System.currentTimeMillis()

        while (isActive) {
            val elapsedSeconds = (System.nanoTime() - startTime) / 1_000_000_000.0
            if (elapsedSeconds > testDurationSeconds || currentUrlIndex >= urls.size) break

            try {
                val request = Request.Builder()
                    .url(urls[currentUrlIndex])
                    .header("Cache-Control", "no-cache")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
                    val body = response.body ?: throw IOException("Body null")
                    val stream = body.byteStream()
                    val buffer = ByteArray(8192)
                    var bytesRead: Int

                    while (isActive) {
                        bytesRead = stream.read(buffer)
                        if (bytesRead == -1) break
                        totalBytes += bytesRead

                        val innerElapsed = (System.nanoTime() - startTime) / 1_000_000_000.0
                        if (innerElapsed > testDurationSeconds) break

                        val now = System.currentTimeMillis()
                        if (now - lastUpdateTime > 200) {
                            speedMbps = (totalBytes * 8) / (innerElapsed * 1_000_000.0)
                            withContext(Dispatchers.Main) {
                                if (isActive && !isFinishing) uiState = uiState.copy(liveMbps = speedMbps.toFloat())
                            }
                            lastUpdateTime = now
                        }
                    }
                }
            } catch (_: Exception) {
                currentUrlIndex++
                delay(100)
            }
        }
        val duration = (System.nanoTime() - startTime) / 1_000_000_000.0
        return@withContext measuredMbps(totalBytes, duration)
    }

    private suspend fun measureUploadSpeed(): Double = withContext(Dispatchers.IO) {
        val uploadUrls = listOf(
            "https://httpbun.com/post",
            "https://postman-echo.com/post",
            "https://httpbin.org/post",
        )

        val mediaType = "application/octet-stream".toMediaType()
        val payloadSize = dummyData.size.toLong()
        var totalBytesUploaded = 0L
        var speedMbps = 0.0
        var currentUrlIndex = 0
        val startTime = System.nanoTime()
        var lastUpdateTime = System.currentTimeMillis()

        while (isActive) {
            val elapsedSeconds = (System.nanoTime() - startTime) / 1_000_000_000.0
            if (elapsedSeconds > testDurationSeconds || currentUrlIndex >= uploadUrls.size) break

            try {
                val requestBody = dummyData.toRequestBody(mediaType, 0, dummyData.size)
                val request = Request.Builder()
                    .url(uploadUrls[currentUrlIndex])
                    .post(requestBody)
                    .header("Cache-Control", "no-cache")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        totalBytesUploaded += payloadSize
                    } else {
                        throw IOException("HTTP ${response.code}")
                    }
                }

                val now = System.currentTimeMillis()
                if (now - lastUpdateTime > 200) {
                    val currentElapsed = (System.nanoTime() - startTime) / 1_000_000_000.0
                    if (currentElapsed > 0) {
                        speedMbps = (totalBytesUploaded * 8) / (currentElapsed * 1_000_000.0)
                        withContext(Dispatchers.Main) {
                            if (isActive && !isFinishing) uiState = uiState.copy(liveMbps = speedMbps.toFloat())
                        }
                        lastUpdateTime = now
                    }
                }
            } catch (_: Exception) {
                currentUrlIndex++
                delay(100)
            }
        }
        val duration = (System.nanoTime() - startTime) / 1_000_000_000.0
        return@withContext measuredMbps(totalBytesUploaded, duration)
    }
}
