package com.neverlose.android.utils

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.view.Window
import android.view.WindowManager
import androidx.appcompat.app.AppCompatDelegate
import com.neverlose.android.R
import com.neverlose.android.database.DataStore
import com.neverlose.android.ktx.app

object Theme {

    const val RED = 1
    const val PINK_SSR = 2
    const val PINK = 3
    const val PURPLE = 4
    const val DEEP_PURPLE = 5
    const val INDIGO = 6
    const val BLUE = 7
    const val LIGHT_BLUE = 8
    const val CYAN = 9
    const val TEAL = 10
    const val GREEN = 11
    const val LIGHT_GREEN = 12
    const val LIME = 13
    const val YELLOW = 14
    const val AMBER = 15
    const val ORANGE = 16
    const val DEEP_ORANGE = 17
    const val BROWN = 18
    const val GREY = 19
    const val BLUE_GREY = 20
    const val BLACK = 21
    const val DYNAMIC = 22

    private fun defaultTheme() = TEAL

    fun apply(context: Context) {
        context.setTheme(getTheme())
        if (usingNightMode() && DataStore.trueBlackEnabled) {
            context.theme?.applyStyle(R.style.Theme_NeverLose_True_Black, true)
        }
    }

    fun applyDialog(context: Context) {
        context.setTheme(getDialogTheme())
        if (usingNightMode() && DataStore.trueBlackEnabled) {
            context.theme?.applyStyle(R.style.Theme_NeverLose_True_Black, true)
        }
    }

    fun applyWindowBlur(window: Window?) {
        if (window == null) return
        try {
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            val attributes = window.attributes

            if (Build.VERSION.SDK_INT >= 31) {
                window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                attributes.blurBehindRadius = 30
                attributes.dimAmount = 0.3f
            } else {
                attributes.dimAmount = 0.6f
            }
            window.attributes = attributes
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getTheme(): Int {
        return getTheme(DataStore.appTheme)
    }

    fun getDialogTheme(): Int {
        return getDialogTheme(DataStore.appTheme)
    }

    fun getTheme(theme: Int): Int {
        return when (theme) {
            RED -> R.style.Theme_NeverLose_Red
            PINK -> R.style.Theme_NeverLose
            PINK_SSR -> R.style.Theme_NeverLose_Pink_SSR
            PURPLE -> R.style.Theme_NeverLose_Purple
            DEEP_PURPLE -> R.style.Theme_NeverLose_DeepPurple
            INDIGO -> R.style.Theme_NeverLose_Indigo
            BLUE -> R.style.Theme_NeverLose_Blue
            LIGHT_BLUE -> R.style.Theme_NeverLose_LightBlue
            CYAN -> R.style.Theme_NeverLose_Cyan
            TEAL -> R.style.Theme_NeverLose_Teal
            GREEN -> R.style.Theme_NeverLose_Green
            LIGHT_GREEN -> R.style.Theme_NeverLose_LightGreen
            LIME -> R.style.Theme_NeverLose_Lime
            YELLOW -> R.style.Theme_NeverLose_Yellow
            AMBER -> R.style.Theme_NeverLose_Amber
            ORANGE -> R.style.Theme_NeverLose_Orange
            DEEP_ORANGE -> R.style.Theme_NeverLose_DeepOrange
            BROWN -> R.style.Theme_NeverLose_Brown
            GREY -> R.style.Theme_NeverLose_Grey
            BLUE_GREY -> R.style.Theme_NeverLose_BlueGrey
            BLACK -> R.style.Theme_NeverLose_Black
            DYNAMIC -> R.style.Theme_NeverLose_Dynamic
            else -> getTheme(defaultTheme())
        }
    }

    fun getDialogTheme(theme: Int): Int {
        return when (theme) {
            RED -> R.style.Theme_NeverLose_Dialog_Red
            PINK -> R.style.Theme_NeverLose_Dialog
            PINK_SSR -> R.style.Theme_NeverLose_Dialog_Pink_SSR
            PURPLE -> R.style.Theme_NeverLose_Dialog_Purple
            DEEP_PURPLE -> R.style.Theme_NeverLose_Dialog_DeepPurple
            INDIGO -> R.style.Theme_NeverLose_Dialog_Indigo
            BLUE -> R.style.Theme_NeverLose_Dialog_Blue
            LIGHT_BLUE -> R.style.Theme_NeverLose_Dialog_LightBlue
            CYAN -> R.style.Theme_NeverLose_Dialog_Cyan
            TEAL -> R.style.Theme_NeverLose_Dialog_Teal
            GREEN -> R.style.Theme_NeverLose_Dialog_Green
            LIGHT_GREEN -> R.style.Theme_NeverLose_Dialog_LightGreen
            LIME -> R.style.Theme_NeverLose_Dialog_Lime
            YELLOW -> R.style.Theme_NeverLose_Dialog_Yellow
            AMBER -> R.style.Theme_NeverLose_Dialog_Amber
            ORANGE -> R.style.Theme_NeverLose_Dialog_Orange
            DEEP_ORANGE -> R.style.Theme_NeverLose_Dialog_DeepOrange
            BROWN -> R.style.Theme_NeverLose_Dialog_Brown
            GREY -> R.style.Theme_NeverLose_Dialog_Grey
            BLUE_GREY -> R.style.Theme_NeverLose_Dialog_BlueGrey
            BLACK -> R.style.Theme_NeverLose_Dialog_Black
            DYNAMIC -> R.style.Theme_NeverLose_Dialog_Dynamic
            else -> getDialogTheme(defaultTheme())
        }
    }

    var currentNightMode = -1

    fun getNightMode(): Int {
        if (currentNightMode == -1) {
            currentNightMode = DataStore.nightTheme
        }
        return getNightMode(currentNightMode)
    }

    fun getNightMode(mode: Int): Int {
        return when (mode) {
            0 -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            1 -> AppCompatDelegate.MODE_NIGHT_YES
            2 -> AppCompatDelegate.MODE_NIGHT_NO
            else -> AppCompatDelegate.MODE_NIGHT_AUTO_BATTERY
        }
    }

    fun usingNightMode(): Boolean {
        return when (DataStore.nightTheme) {
            1 -> true
            2 -> false
            else -> (app.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        }
    }

    fun applyNightTheme() {
        AppCompatDelegate.setDefaultNightMode(getNightMode())
    }
}

fun com.google.android.material.dialog.MaterialAlertDialogBuilder.showBlur(): androidx.appcompat.app.AlertDialog {
    val dialog = this.create()
    com.neverlose.android.utils.Theme.applyWindowBlur(dialog.window)
    dialog.show()
    return dialog
}

fun androidx.appcompat.app.AlertDialog.Builder.showBlur(): androidx.appcompat.app.AlertDialog {
    val dialog = this.create()
    com.neverlose.android.utils.Theme.applyWindowBlur(dialog.window)
    dialog.show()
    return dialog
}
