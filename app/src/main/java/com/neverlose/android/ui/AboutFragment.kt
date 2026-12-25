package com.neverlose.android.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.neverlose.android.ui.QxAboutScreen
import com.neverlose.android.R
import com.neverlose.android.ui.qxComposeView

class AboutFragment : ToolbarFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        return qxComposeView {
            QxAboutScreen(
                onBack = {
                    requireActivity().onBackPressedDispatcher.onBackPressed()
                },
            )
        }
    }
}
