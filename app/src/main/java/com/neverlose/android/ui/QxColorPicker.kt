package com.neverlose.android.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.neverlose.android.R
import kotlin.math.roundToInt
import java.util.Locale

internal enum class PaletteSlot(val title: Int) {
    Accent(R.string.custom_palette), Panel(R.string.palette_panel)
}

internal class PalettePreferences private constructor(context: Context) {
    private val prefs = context.getSharedPreferences("interface_colors", Context.MODE_PRIVATE)
    var glassPercent by mutableIntStateOf(prefs.getInt("glass_percent", 55).coerceIn(0, 100))
        private set

    fun setGlassPreview(value: Int) { glassPercent = value.coerceIn(0, 100) }
    fun saveGlass() { prefs.edit().putInt("glass_percent", glassPercent).apply() }

    private val overrides = mutableStateMapOf<String, Int>()

    init {
        for (dark in listOf(false, true)) {
            for (slot in PaletteSlot.entries) {
                val key = key(dark, slot)
                if (prefs.contains(key)) overrides[key] = prefs.getInt(key, 0)
            }
        }
    }

    private fun key(dark: Boolean, slot: PaletteSlot) = (if (dark) "dark_" else "light_") + slot.name

    fun color(dark: Boolean, slot: PaletteSlot) = overrides[key(dark, slot)]

    fun save(dark: Boolean, slot: PaletteSlot, rgb: Int?) {
        val key = key(dark, slot)
        if (rgb == null) {
            prefs.edit().remove(key).apply()
            overrides.remove(key)
        } else {
            prefs.edit().putInt(key, rgb).apply()
            overrides[key] = rgb
        }
    }

    companion object {
        @Volatile private var instance: PalettePreferences? = null
        fun get(context: Context): PalettePreferences = instance ?: synchronized(this) {
            instance ?: PalettePreferences(context.applicationContext).also { instance = it }
        }
    }
}

internal fun rgbHex(color: Int): String = String.format(Locale.ROOT, "%06X", color and 0xFFFFFF)

private val rgbPattern = Regex("#?[0-9a-fA-F]{6}")

internal fun parsePaletteRgb(input: String): Int? =
    if (rgbPattern.matches(input)) input.removePrefix("#").toInt(16) else null

@Composable
internal fun QxColorPicker(title: Int, initial: Color, onSave: (Int?) -> Unit, onDismiss: () -> Unit) {
    var hex by rememberSaveable { mutableStateOf(rgbHex(initial.toArgb())) }
    var preview by rememberSaveable { mutableIntStateOf(initial.toArgb() and 0xFFFFFF) }
    val valid = parsePaletteRgb(hex) != null
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Box(Modifier.fillMaxWidth().height(52.dp)
                    .background(Color(preview or 0xFF000000.toInt()), RoundedCornerShape(12.dp)))
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(value = hex, onValueChange = { value ->
                    hex = value
                    parsePaletteRgb(value)?.let { preview = it }
                }, label = { Text("#RRGGBB") }, singleLine = true, isError = !valid)
                listOf(R.string.palette_red, R.string.palette_green, R.string.palette_blue).forEachIndexed { i, title ->
                    val shift = (2 - i) * 8
                    val channel = (preview ushr shift) and 255
                    val label = stringResource(title)
                    Text("$label  $channel")
                    Slider(modifier = Modifier.semantics { contentDescription = label }, value = channel.toFloat(), valueRange = 0f..255f, onValueChange = {
                        preview = (preview and (255 shl shift).inv()) or (it.roundToInt() shl shift)
                        hex = rgbHex(preview)
                    })
                }
                TextButton(onClick = { onSave(null) }) { Text(stringResource(R.string.palette_reset)) }
            }
        },
        confirmButton = { TextButton(enabled = valid, onClick = { onSave(preview or 0xFF000000.toInt()) }) {
            Text(stringResource(android.R.string.ok))
        } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) } },
    )
}
