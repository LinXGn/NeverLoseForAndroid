package io.nekohasekai.sagernet.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.neverlose.ui.QxAboutScreen
import io.nekohasekai.sagernet.R
import com.neverlose.ui.qxComposeView

class AboutFragment : ToolbarFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        return qxComposeView {
            QxAboutScreen(
                onBack = {
                    (activity as? MainActivity)?.displayFragmentWithId(
                        R.id.nav_qx_home,
                        reverseAnim = true,
                    )
                },
            )
        }
    }
}
