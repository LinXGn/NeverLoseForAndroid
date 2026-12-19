package io.nekohasekai.sagernet.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.fragment.app.viewModels
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.ktx.launchCustomTab
import io.nekohasekai.sagernet.ktx.needReload
import com.neverlose.ui.qxComposeView
import com.neverlose.ui.QxRouteScreen
import com.neverlose.app.RouteScreenCallbacks
import com.neverlose.app.RouteViewModel

class RouteFragment : ToolbarFragment() {

    private val viewModel: RouteViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        viewModel.onNeedReload = {
            if (isAdded) needReload()
        }
        return qxComposeView {
            val state by viewModel.uiState.collectAsState()
            QxRouteScreen(
                state = state,
                callbacks = RouteScreenCallbacks(
                    onOpenMenu = {
                        (activity as? NavigationHost)?.showNavigationSheet()
                            ?: activity?.onBackPressedDispatcher?.onBackPressed()
                    },
                    onCreateRoute = {
                        startActivity(Intent(requireContext(), RouteSettingsActivity::class.java))
                    },
                    onManageAssets = {
                        startActivity(Intent(requireContext(), AssetsActivity::class.java))
                    },
                    onOpenDocs = {
                        requireContext().launchCustomTab("https://matsuridayo.github.io/nb4a-route/")
                    },
                    onEditRule = { ruleId ->
                        startActivity(
                            Intent(requireContext(), RouteSettingsActivity::class.java).apply {
                                putExtra(RouteSettingsActivity.EXTRA_ROUTE_ID, ruleId)
                            }
                        )
                    },
                    onToggleRule = { ruleId, enabled ->
                        viewModel.toggleRule(ruleId, enabled)
                    },
                    onMoveRule = { ruleId, delta ->
                        viewModel.moveRule(ruleId, delta)
                    },
                    onDeleteRule = { ruleId ->
                        viewModel.deleteRule(ruleId)
                    },
                    onResetRules = {
                        viewModel.resetRules()
                    },
                ),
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
