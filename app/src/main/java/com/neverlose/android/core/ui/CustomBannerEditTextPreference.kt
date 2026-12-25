package com.neverlose.android.core.ui

import android.content.Context
import android.util.AttributeSet
import androidx.preference.EditTextPreference
import com.neverlose.android.R

class CustomBannerEditTextPreference @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = androidx.preference.R.attr.editTextPreferenceStyle,
    defStyleRes: Int = 0,
) : EditTextPreference(context, attrs, defStyleAttr, defStyleRes) {

    init {
        layoutResource = R.layout.nl_top
    }
}
