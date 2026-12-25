package com.neverlose.android.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.preference.*
import com.neverlose.android.R

// Keep Preference's original click target for anchored menus and editor dialogs.
@SuppressLint("RestrictedApi")
internal class GroupPreferenceAdapter(screen: PreferenceScreen) : PreferenceGroupAdapter(screen) {
    override fun onBindViewHolder(holder: PreferenceViewHolder, position: Int) {
        super.onBindViewHolder(holder, position)
        val item = getItem(position) ?: return
        val title = item.title?.toString().orEmpty()
        val summary = item.summary?.toString()
        val enabled = item.isEnabled
        val checked = (item as? SwitchPreference)?.isChecked
        val first = position == 0 || getItem(position - 1) is PreferenceCategory
        val last = position == itemCount - 1 || getItem(position + 1) is PreferenceCategory
        val root = holder.itemView
        root.findViewById<ComposeView>(R.id.group_row_content).setContent {
            val palette = rememberQxPalette()
            if (item is PreferenceCategory) {
                Text(title, color = palette.secondaryLabel, fontSize = 14.sp,
                    modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 7.dp))
            } else {
                val top = if (first) 18.dp else 0.dp
                val bottom = if (last) 18.dp else 0.dp
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(top, top, bottom, bottom))
                    .background(palette.card)) {
                    if (checked != null) {
                        QxSwitchRow(title, checked, palette, { root.performClick() },
                            subtitle = summary, enabled = enabled)
                    } else {
                        QxRow(title = title, palette = palette, value = summary,
                            onClick = if (enabled) ({ root.performClick() }) else null,
                            trailing = { QxChevron(palette) })
                    }
                    if (!last) QxDivider(palette, 16.dp)
                }
            }
        }
    }
}
