package com.neverlose.android.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.net.toUri
import androidx.fragment.app.viewModels
import com.neverlose.android.R
import com.neverlose.android.NeverLose
import com.neverlose.android.database.DataStore
import com.neverlose.android.database.ProfileManager
import com.neverlose.android.database.ProxyEntity
import com.neverlose.android.fmt.AbstractBean
import com.neverlose.android.group.RawUpdater
import com.neverlose.android.ktx.Logs
import com.neverlose.android.ktx.SubscriptionFoundException
import com.neverlose.android.ktx.onMainDispatcher
import com.neverlose.android.ktx.readableMessage
import com.neverlose.android.ktx.runOnDefaultDispatcher
import com.neverlose.android.ktx.snackbar
import com.neverlose.android.ui.MainActivity
import com.neverlose.android.ui.ScannerActivity
import com.neverlose.android.ui.ToolbarFragment
import com.neverlose.android.ui.bottomsheet.ProfileMenuBottomSheet
import com.neverlose.android.ui.profile.HttpSettingsActivity
import com.neverlose.android.ui.profile.HysteriaSettingsActivity
import com.neverlose.android.ui.profile.JuicitySettingsActivity
import com.neverlose.android.ui.profile.MieruSettingsActivity
import com.neverlose.android.ui.profile.NaiveSettingsActivity
import com.neverlose.android.ui.profile.SSHSettingsActivity
import com.neverlose.android.ui.profile.ShadowsocksSettingsActivity
import com.neverlose.android.ui.profile.SocksSettingsActivity
import com.neverlose.android.ui.profile.TrojanGoSettingsActivity
import com.neverlose.android.ui.profile.TrojanSettingsActivity
import com.neverlose.android.ui.profile.TuicSettingsActivity
import com.neverlose.android.ui.profile.VMessSettingsActivity
import com.neverlose.android.ui.profile.WireGuardSettingsActivity
import com.neverlose.android.core.proxy.anytls.AnyTLSSettingsActivity
import com.neverlose.android.core.proxy.config.ConfigSettingActivity
import com.neverlose.android.core.proxy.shadowtls.ShadowTLSSettingsActivity
import com.neverlose.android.core.proxy.snell.SnellSettingsActivity
import com.neverlose.android.ui.qxComposeView
import com.neverlose.android.presentation.ProfilesViewModel
import java.util.zip.ZipInputStream

/**
 * Quantumult X style home screen. Shares MainActivity's service connection so the
 * connection toggle and traffic counters behave like the original home page.
 */
class QxHomeFragment : ToolbarFragment(), ProfileMenuBottomSheet.OnOptionClickListener {

    private val profilesViewModel: ProfilesViewModel by viewModels()

    private val importFile =
        registerForActivityResult(ActivityResultContracts.GetContent()) { file ->
            if (file != null) runOnDefaultDispatcher {
                try {
                    val fileName = requireContext().contentResolver
                        .query(file, null, null, null, null)
                        ?.use { cursor ->
                            cursor.moveToFirst()
                            cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME)
                                .let(cursor::getString)
                        }
                    val proxies = mutableListOf<AbstractBean>()
                    if (fileName != null && fileName.endsWith(".zip")) {
                        ZipInputStream(
                            requireContext().contentResolver.openInputStream(file)!!
                        ).use { zip ->
                            while (true) {
                                val entry = zip.nextEntry ?: break
                                if (entry.isDirectory) continue
                                val fileText = zip.bufferedReader().readText()
                                RawUpdater.parseRaw(fileText, entry.name)
                                    ?.let { pl -> proxies.addAll(pl) }
                                zip.closeEntry()
                            }
                        }
                    } else {
                        val fileText = requireContext().contentResolver
                            .openInputStream(file)!!
                            .use { it.bufferedReader().readText() }
                        RawUpdater.parseRaw(fileText, fileName ?: "")
                            ?.let { pl -> proxies.addAll(pl) }
                    }
                    if (proxies.isEmpty()) {
                        onMainDispatcher {
                            snackbar(getString(R.string.no_proxies_found_in_file)).show()
                        }
                    } else {
                        importProxies(proxies)
                    }
                } catch (e: SubscriptionFoundException) {
                    (requireActivity() as MainActivity).importSubscription(e.link.toUri())
                } catch (e: Exception) {
                    Logs.w(e)
                    onMainDispatcher { snackbar(e.readableMessage).show() }
                }
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        val activity = requireActivity() as MainActivity
        return qxComposeView {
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
                    onOpenSettings = { activity.displayFragmentWithId(R.id.nav_settings) },
                    onOpenAtoms = { activity.displayFragmentWithId(R.id.nav_qx_atoms) },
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
        if (DataStore.selectedProxy == entity.id) return
        DataStore.selectedProxy = entity.id
        if (DataStore.serviceState.canStop) {
            NeverLose.reloadService()
        }
    }

    private suspend fun importProxies(proxies: List<AbstractBean>) {
        val targetId = DataStore.selectedGroupForImport()
        for (proxy in proxies) {
            ProfileManager.createProfile(targetId, proxy)
        }
        onMainDispatcher {
            DataStore.editingGroup = targetId
            snackbar(
                requireContext().resources.getQuantityString(
                    R.plurals.added, proxies.size, proxies.size
                )
            ).show()
        }
    }

    override fun onOptionClicked(viewId: Int) {
        when (viewId) {
            R.id.action_scan_qr_code -> {
                startActivity(Intent(context, ScannerActivity::class.java))
            }

            R.id.action_import_clipboard -> {
                val text = NeverLose.getClipboardText()
                if (text.isBlank()) {
                    (activity as? MainActivity)?.snackbar(R.string.clipboard_empty)?.show()
                } else runOnDefaultDispatcher {
                    try {
                        val proxies = RawUpdater.parseRaw(text)
                        if (proxies.isNullOrEmpty()) {
                            onMainDispatcher {
                                snackbar(getString(R.string.no_proxies_found_in_clipboard)).show()
                            }
                        } else {
                            importProxies(proxies)
                        }
                    } catch (e: SubscriptionFoundException) {
                        (requireActivity() as MainActivity).importSubscription(e.link.toUri())
                    } catch (e: Exception) {
                        Logs.w(e)
                        onMainDispatcher { snackbar(e.readableMessage).show() }
                    }
                }
            }

            R.id.action_import_file -> {
                importFile.launch("*/*")
            }

            R.id.action_new_socks -> startActivity(
                Intent(requireActivity(), SocksSettingsActivity::class.java)
            )

            R.id.action_new_http -> startActivity(
                Intent(requireActivity(), HttpSettingsActivity::class.java)
            )

            R.id.action_new_ss -> startActivity(
                Intent(requireActivity(), ShadowsocksSettingsActivity::class.java)
            )

            R.id.action_new_vmess -> startActivity(
                Intent(requireActivity(), VMessSettingsActivity::class.java)
            )

            R.id.action_new_vless -> startActivity(
                Intent(requireActivity(), VMessSettingsActivity::class.java).apply {
                    putExtra("vless", true)
                }
            )

            R.id.action_new_trojan -> startActivity(
                Intent(requireActivity(), TrojanSettingsActivity::class.java)
            )

            R.id.action_new_trojan_go -> startActivity(
                Intent(requireActivity(), TrojanGoSettingsActivity::class.java)
            )

            R.id.action_new_mieru -> startActivity(
                Intent(requireActivity(), MieruSettingsActivity::class.java)
            )

            R.id.action_new_naive -> startActivity(
                Intent(requireActivity(), NaiveSettingsActivity::class.java)
            )

            R.id.action_new_hysteria -> startActivity(
                Intent(requireActivity(), HysteriaSettingsActivity::class.java)
            )

            R.id.action_new_tuic -> startActivity(
                Intent(requireActivity(), TuicSettingsActivity::class.java)
            )

            R.id.action_new_juicity -> startActivity(
                Intent(requireActivity(), JuicitySettingsActivity::class.java)
            )

            R.id.action_new_ssh -> startActivity(
                Intent(requireActivity(), SSHSettingsActivity::class.java)
            )

            R.id.action_new_wg -> startActivity(
                Intent(requireActivity(), WireGuardSettingsActivity::class.java)
            )

            R.id.action_new_shadowtls -> startActivity(
                Intent(requireActivity(), ShadowTLSSettingsActivity::class.java)
            )

            R.id.action_new_anytls -> startActivity(
                Intent(requireActivity(), AnyTLSSettingsActivity::class.java)
            )

            R.id.action_new_snell -> startActivity(
                Intent(requireActivity(), SnellSettingsActivity::class.java)
            )

            R.id.action_new_config -> startActivity(
                Intent(requireActivity(), ConfigSettingActivity::class.java)
            )

            R.id.action_new_chain -> startActivity(
                Intent(requireActivity(), com.neverlose.android.ui.profile.ChainSettingsActivity::class.java)
            )
        }
    }
}
