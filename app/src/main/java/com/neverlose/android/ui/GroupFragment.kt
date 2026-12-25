package com.neverlose.android.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.fragment.app.viewModels
import com.neverlose.android.R
import com.neverlose.android.NeverLose
import com.neverlose.android.database.NeverLoseDatabase
import com.neverlose.android.ktx.Logs
import com.neverlose.android.ktx.onMainDispatcher
import com.neverlose.android.ktx.readableMessage
import com.neverlose.android.ktx.runOnDefaultDispatcher
import com.neverlose.android.ktx.showAllowingStateLoss
import com.neverlose.android.ktx.snackbar
import com.neverlose.android.ktx.startFilesForResult
import com.neverlose.android.widget.QRCodeDialog
import com.neverlose.android.ui.qxComposeView
import com.neverlose.android.ui.QxGroupsScreen
import com.neverlose.android.presentation.GroupScreenCallbacks
import com.neverlose.android.presentation.GroupViewModel

class GroupFragment : ToolbarFragment() {

    private val viewModel: GroupViewModel by viewModels()
    private var pendingExportGroupId: Long = 0L

    private val exportProfiles =
        registerForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { data ->
            val groupId = pendingExportGroupId
            if (data != null && groupId != 0L) {
                runOnDefaultDispatcher {
                    val profiles = NeverLoseDatabase.proxyDao.getByGroup(groupId)
                    val links = profiles.joinToString("\n") { it.toStdLink(compact = true) }
                    try {
                        requireActivity().contentResolver.openOutputStream(data)!!.bufferedWriter().use {
                            it.write(links)
                        }
                        onMainDispatcher {
                            snackbar(getString(R.string.action_export_msg)).show()
                        }
                    } catch (e: Exception) {
                        Logs.w(e)
                        onMainDispatcher {
                            snackbar(e.readableMessage).show()
                        }
                    }
                }
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        return qxComposeView {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            QxGroupsScreen(
                state = state,
                callbacks = GroupScreenCallbacks(
                    onOpenMenu = {
                        (activity as? NavigationHost)?.showNavigationSheet()
                            ?: activity?.onBackPressedDispatcher?.onBackPressed()
                    },
                    onCreateGroup = {
                        startActivity(Intent(requireContext(), GroupSettingsActivity::class.java))
                    },
                    onUpdateAll = {
                        viewModel.updateAllSubscriptions()
                    },
                    onOpenGroup = { groupId ->
                        viewModel.openGroupNodes(groupId) {
                            (activity as? MainActivity)?.displayFragmentWithId(
                                R.id.nav_configuration,
                                reverseAnim = true,
                            )
                        }
                    },
                    onEditGroup = { groupId ->
                        startActivity(
                            Intent(requireContext(), GroupSettingsActivity::class.java).apply {
                                putExtra(GroupSettingsActivity.EXTRA_GROUP_ID, groupId)
                            }
                        )
                    },
                    onUpdateGroup = { groupId ->
                        viewModel.updateGroup(groupId)
                    },
                    onMoveGroup = { groupId, delta ->
                        viewModel.moveGroup(groupId, delta)
                    },
                    onShareUniversalQr = { group ->
                        QRCodeDialog(group.universalLink, group.name)
                            .showAllowingStateLoss(parentFragmentManager)
                    },
                    onCopyUniversalLink = { group ->
                        val success = NeverLose.trySetPrimaryClip(group.universalLink)
                        (activity as? MainActivity)?.snackbar(
                            if (success) R.string.action_export_msg else R.string.action_export_err
                        )?.show()
                    },
                    onExportClipboard = { group ->
                        runOnDefaultDispatcher {
                            val profiles = NeverLoseDatabase.proxyDao.getByGroup(group.id)
                            val links = profiles.joinToString("\n") { it.toStdLink(compact = true) }
                            onMainDispatcher {
                                NeverLose.trySetPrimaryClip(links)
                                snackbar(getString(R.string.copy_toast_msg)).show()
                            }
                        }
                    },
                    onExportFile = { group ->
                        pendingExportGroupId = group.id
                        startFilesForResult(exportProfiles, "profiles_${group.name}.txt")
                    },
                    onClearGroup = { groupId ->
                        viewModel.clearGroup(groupId)
                    },
                    onDeleteGroup = { groupId ->
                        viewModel.deleteGroup(groupId)
                    },
                ),
                onBack = {
                    requireActivity().onBackPressedDispatcher.onBackPressed()
                },
            )
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                NeverLoseDatabase.groupDao.observeCounts().distinctUntilChanged().collect {
                    viewModel.reload()
                }
            }
        }
    }
}
