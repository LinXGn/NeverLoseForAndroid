package com.neverlose.android.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.neverlose.android.R
import com.neverlose.android.ui.MainActivity
import com.neverlose.android.ui.ToolbarFragment

class QxAtomsFragment : ToolbarFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val activity = requireActivity() as MainActivity
        return qxComposeView {
            QxAtomsScreen(
                QxAtomCallbacks(
                    onOpenNodes = { activity.displayFragmentWithId(R.id.nav_configuration) },
                    onOpenGroups = { activity.displayFragmentWithId(R.id.nav_group) },
                    onOpenRoute = { activity.displayFragmentWithId(R.id.nav_route) },
                    onOpenLogs = { activity.displayFragmentWithId(R.id.nav_logcat) },
                    onOpenTools = { activity.displayFragmentWithId(R.id.nav_tools) },
                    onOpenSettings = { activity.displayFragmentWithId(R.id.nav_settings) },
                    onOpenAbout = { activity.displayFragmentWithId(R.id.nav_about) },
                    onQuickStart = { activity.qxToggleConnection() },
                    onClose = { activity.onBackPressedDispatcher.onBackPressed() },
                ),
            )
        }
    }
}
