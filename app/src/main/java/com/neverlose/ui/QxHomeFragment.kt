package com.neverlose.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.fragment.app.viewModels
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.ProxyEntity
import io.nekohasekai.sagernet.ui.MainActivity
import io.nekohasekai.sagernet.ui.ToolbarFragment
import io.nekohasekai.sagernet.ui.bottomsheet.ProfileMenuBottomSheet
import top.nkbe.mikubox.ui.component.mikuComposeView
import top.nkbe.mikubox.ui.viewmodel.ProfilesViewModel

/**
 * Quantumult X style home screen. Lives inside MainActivity's fragment holder and shares
 * the activity's service connection so the connection toggle behaves like the original home page.
 */
class QxHomeFragment : ToolbarFragment() {

    private val profilesViewModel: ProfilesViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val activity = requireActivity() as MainActivity
        return requireContext().mikuComposeView {
            val runtime by activity.qxRuntime.collectAsState()
            QxHomeScreen(
                runtime = runtime,
                viewModel = profilesViewModel,
                callbacks = QxHomeCallbacks(
                    onToggleConnection = { activity.qxToggleConnection() },
                    onOpenNodes = { activity.displayFragmentWithId(R.id.nav_configuration) },
                    onOpenGroups = { activity.displayFragmentWithId(R.id.nav_group) },
                    onOpenRoute = { activity.displayFragmentWithId(R.id.nav_route) },
                    onOpenLogs = { activity.displayFragmentWithId(R.id.nav_logcat) },
                    onOpenTools = { activity.displayFragmentWithId(R.id.nav_tools) },
                    onOpenTraffic = { activity.displayFragmentWithId(R.id.nav_traffic) },
                    onOpenSettings = { activity.displayFragmentWithId(R.id.nav_settings) },
                    onAddProfile = {
                        ProfileMenuBottomSheet().show(
                            childFragmentManager,
                            ProfileMenuBottomSheet.TAG,
                        )
                    },
                    onSelectProfile = ::selectProfile,
                ),
            )
        }
    }

    private fun selectProfile(entity: ProxyEntity) {
        if (DataStore.selectedProxy != entity.id) {
            DataStore.selectedProxy = entity.id
        }
        if (DataStore.serviceState.canStop) {
            SagerNet.reloadService()
        }
    }
}
