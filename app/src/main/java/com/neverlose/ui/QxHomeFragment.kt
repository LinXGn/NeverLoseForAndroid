package com.neverlose.ui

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
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.ProfileManager
import io.nekohasekai.sagernet.database.ProxyEntity
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.group.RawUpdater
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.ktx.SubscriptionFoundException
import io.nekohasekai.sagernet.ktx.onMainDispatcher
import io.nekohasekai.sagernet.ktx.readableMessage
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import io.nekohasekai.sagernet.ktx.snackbar
import io.nekohasekai.sagernet.ui.MainActivity
import io.nekohasekai.sagernet.ui.ScannerActivity
import io.nekohasekai.sagernet.ui.ToolbarFragment
import io.nekohasekai.sagernet.ui.bottomsheet.ProfileMenuBottomSheet
import io.nekohasekai.sagernet.ui.profile.HttpSettingsActivity
import io.nekohasekai.sagernet.ui.profile.HysteriaSettingsActivity
import io.nekohasekai.sagernet.ui.profile.JuicitySettingsActivity
import io.nekohasekai.sagernet.ui.profile.MieruSettingsActivity
import io.nekohasekai.sagernet.ui.profile.NaiveSettingsActivity
import io.nekohasekai.sagernet.ui.profile.SSHSettingsActivity
import io.nekohasekai.sagernet.ui.profile.ShadowsocksSettingsActivity
import io.nekohasekai.sagernet.ui.profile.SocksSettingsActivity
import io.nekohasekai.sagernet.ui.profile.TrojanGoSettingsActivity
import io.nekohasekai.sagernet.ui.profile.TrojanSettingsActivity
import io.nekohasekai.sagernet.ui.profile.TuicSettingsActivity
import io.nekohasekai.sagernet.ui.profile.VMessSettingsActivity
import io.nekohasekai.sagernet.ui.profile.WireGuardSettingsActivity
import moe.matsuri.nb4a.proxy.anytls.AnyTLSSettingsActivity
import moe.matsuri.nb4a.proxy.config.ConfigSettingActivity
import moe.matsuri.nb4a.proxy.shadowtls.ShadowTLSSettingsActivity
import moe.matsuri.nb4a.proxy.snell.SnellSettingsActivity
import com.neverlose.ui.qxComposeView
import com.neverlose.app.ProfilesViewModel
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
        return requireContext().qxComposeView {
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
        if (DataStore.selectedProxy != entity.id) {
            DataStore.selectedProxy = entity.id
        }
        if (DataStore.serviceState.canStop) {
            SagerNet.reloadService()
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
                val text = SagerNet.getClipboardText()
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
                Intent(requireActivity(), io.nekohasekai.sagernet.ui.profile.ChainSettingsActivity::class.java)
            )
        }
    }
}
