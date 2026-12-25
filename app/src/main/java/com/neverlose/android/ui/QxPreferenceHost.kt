package com.neverlose.android.ui

import android.view.View
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentContainerView
import androidx.fragment.app.FragmentManager
import com.neverlose.android.R

/**
 * QX-style host chrome (top bar + save/delete) that embeds a legacy PreferenceFragment
 * inside a Compose FragmentContainerView until the form itself is rewritten.
 */
@Composable
fun QxPreferenceHost(
    title: String,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onDelete: (() -> Unit)? = null,
    fragmentManager: FragmentManager,
    grouped: Boolean = false,
    fragmentFactory: () -> Fragment,
) {
    val palette = rememberQxPalette()

    QxScaffold(
        title = title,
        palette = palette,
        onBack = onBack,
        actions = {
            Text(
                text = "保存",
                color = palette.accent,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onSave)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
            if (onDelete != null) {
                QxIconButton(
                    icon = R.drawable.ic_action_delete,
                    contentDescription = "删除",
                    tint = palette.red,
                    onClick = onDelete,
                )
            }
        },
    ) {
        AndroidView(
            modifier = if (grouped) Modifier.fillMaxSize().navigationBarsPadding().padding(horizontal = 16.dp)
            else Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(16.dp)).background(palette.card),
            factory = { context ->
                val container = FragmentContainerView(context)
                val id = View.generateViewId()
                container.id = id
                container.post {
                    if (fragmentManager.findFragmentById(id) == null) {
                        fragmentManager.beginTransaction()
                            .replace(id, fragmentFactory())
                            .commitAllowingStateLoss()
                    }
                }
                container
            },
        )
    }
}
