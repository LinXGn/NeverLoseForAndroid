package io.nekohasekai.sagernet.ui.toolbar

import io.nekohasekai.sagernet.ui.MainActivity

class NavMenuController(private val activity: MainActivity) {

    fun showMenu() {
        activity.showNavigationSheet()
    }
}
