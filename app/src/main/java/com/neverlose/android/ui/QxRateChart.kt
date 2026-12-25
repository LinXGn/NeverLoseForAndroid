package com.neverlose.android.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp

@Composable
internal fun QxRateChart(samples: List<Pair<Long, Long>>, sampleNumber: Long, palette: QxPalette) {
    val firstNumber = remember { sampleNumber }
    val newest = (sampleNumber - firstNumber).toFloat()
    val position = animateFloatAsState(newest, tween(450, easing = LinearEasing), label = "traffic scroll")
    val peak = remember(samples) { samples.maxOfOrNull { maxOf(it.first, it.second) } ?: 0L }
    val scale = animateFloatAsState(peak.coerceAtLeast(1024L).toFloat(), tween(600), label = "traffic scale")
    val download = remember { Path() }
    val upload = remember { Path() }

    Canvas(Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(56.dp)) {
        val inset = 2.dp.toPx()
        val bottom = size.height - inset
        drawLine(palette.separator, Offset(0f, bottom), Offset(size.width, bottom), 1.dp.toPx())
        if (samples.isEmpty()) return@Canvas

        // Keep one extra sample beyond the 60 visible positions while the graph scrolls.
        val step = size.width / 59f
        val start = size.width - (samples.lastIndex - (newest - position.value)) * step
        val range = scale.value
        fun heightOf(rate: Long) = bottom - (bottom - inset) * (rate / range).coerceIn(0f, 1f)
        download.reset()
        upload.reset()
        var oldRx = heightOf(samples.first().first)
        var oldTx = heightOf(samples.first().second)
        download.moveTo(start, oldRx)
        upload.moveTo(start, oldTx)
        for (i in 1..samples.lastIndex) {
            val x = start + i * step
            val middle = x - step / 2
            val rx = heightOf(samples[i].first)
            val tx = heightOf(samples[i].second)
            download.cubicTo(middle, oldRx, middle, rx, x, rx)
            upload.cubicTo(middle, oldTx, middle, tx, x, tx)
            oldRx = rx
            oldTx = tx
        }
        val stroke = Stroke(2.dp.toPx(), cap = StrokeCap.Round)
        clipRect {
            drawPath(download, palette.teal, style = stroke)
            drawPath(upload, palette.purple, style = stroke)
        }
    }
}
