package com.neko.widget

import android.content.Context
import android.util.AttributeSet
import androidx.annotation.DrawableRes
import androidx.appcompat.widget.AppCompatImageView
import androidx.preference.PreferenceDataStore
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.preference.OnPreferenceDataStoreChangeListener

/**
 * Displays the user-selected Qx character illustration inside the Settings banner
 * and refreshes immediately when the preference changes.
 */
class BannerSettingsCharacterImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatImageView(context, attrs, defStyleAttr), OnPreferenceDataStoreChangeListener {

    init {
        applyCharacter()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!isInEditMode) {
            DataStore.configurationStore.registerChangeListener(this)
            applyCharacter()
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        if (!isInEditMode) {
            DataStore.configurationStore.unregisterChangeListener(this)
        }
    }

    override fun onPreferenceDataStoreChanged(store: PreferenceDataStore, key: String) {
        if (key == KEY_CHARACTER) {
            post { applyCharacter() }
        }
    }

    private fun applyCharacter() {
        val resId = if (isInEditMode) {
            R.drawable.neverlose_logo
        } else {
            resolveDrawable(DataStore.bannerSettingsCharacter)
        }
        setImageResource(resId)
    }

    companion object {
        const val KEY_CHARACTER = "banner_settings_character"

        @DrawableRes
        fun resolveDrawable(key: String?): Int = when (key) {
            "nl_icon_deep_sea_girl" -> R.drawable.neverlose_logo
            "nl_icon_mesmerizer" -> R.drawable.neverlose_logo
            "nl_icon_rabbit_hole" -> R.drawable.neverlose_logo
            "nl_icon_cinnaqx" -> R.drawable.neverlose_logo
            "nl_icon_magical_mirai_2024" -> R.drawable.neverlose_logo
            "nl_icon_racing_qx_2025" -> R.drawable.neverlose_logo
            "nl_icon_snow_qx_2025" -> R.drawable.neverlose_logo
            "nl_icon_sakura" -> R.drawable.neverlose_logo
            "nl_icon_symphony_2022" -> R.drawable.neverlose_logo
            "nl_icon_cherry_pop" -> R.drawable.neverlose_logo
            "nl_icon_retry_now" -> R.drawable.neverlose_logo
            "nl_icon_qx" -> R.drawable.neverlose_logo
            "nl_banner_image_2" -> R.drawable.neverlose_logo
            "nl_banner_qx_v2" -> R.drawable.neverlose_logo
            "nl_banner_qx_v2_chinese" -> R.drawable.neverlose_logo
            "nl_banner_qx_v2_append" -> R.drawable.neverlose_logo
            "nl_banner_qx_v3" -> R.drawable.neverlose_logo
            "nl_banner_qx_v3_english" -> R.drawable.neverlose_logo
            "nl_banner_qx_v4" -> R.drawable.neverlose_logo
            "nl_banner_qx_super_pack" -> R.drawable.neverlose_logo
            "nl_banner_qx_v6" -> R.drawable.neverlose_logo
            else -> R.drawable.neverlose_logo
        }
    }
}
