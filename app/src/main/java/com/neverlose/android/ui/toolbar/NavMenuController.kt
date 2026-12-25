package com.neverlose.android.ui.toolbar

import com.neverlose.android.ui.MainActivity

class NavMenuController(private val activity: MainActivity) {

    fun showMenu() {
        activity.showNavigationSheet()
    }
}
