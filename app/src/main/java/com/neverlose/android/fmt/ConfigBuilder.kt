package com.neverlose.android.fmt

import android.widget.Toast
import com.neverlose.android.fmt.v2ray.xrayConfig
import java.util.UUID
import com.neverlose.android.*
import com.neverlose.android.bg.VpnService
import com.neverlose.android.database.DataStore
import com.neverlose.android.database.ProxyEntity
import com.neverlose.android.database.ProxyEntity.Companion.TYPE_CONFIG
import com.neverlose.android.database.NeverLoseDatabase
import com.neverlose.android.fmt.ConfigBuildResult.IndexEntity
import com.neverlose.android.fmt.hysteria.HysteriaBean
import com.neverlose.android.fmt.hysteria.buildSingBoxOutboundHysteriaBean
import com.neverlose.android.fmt.internal.ChainBean
import com.neverlose.android.fmt.shadowsocks.ShadowsocksBean
import com.neverlose.android.fmt.shadowsocks.buildSingBoxOutboundShadowsocksBean
import com.neverlose.android.fmt.socks.SOCKSBean
import com.neverlose.android.fmt.socks.buildSingBoxOutboundSocksBean
import com.neverlose.android.fmt.ssh.SSHBean
import com.neverlose.android.fmt.ssh.buildSingBoxOutboundSSHBean
import com.neverlose.android.fmt.tuic.TuicBean
import com.neverlose.android.fmt.tuic.buildSingBoxOutboundTuicBean
import com.neverlose.android.fmt.juicity.JuicityBean
import com.neverlose.android.fmt.juicity.buildSingBoxOutboundJuicityBean
import com.neverlose.android.fmt.v2ray.StandardV2RayBean
import com.neverlose.android.fmt.v2ray.buildSingBoxOutboundStandardV2RayBean
import com.neverlose.android.fmt.wireguard.WireGuardBean
import com.neverlose.android.fmt.wireguard.buildSingBoxEndpointWireGuardBean
import com.neverlose.android.ktx.isIpAddress
import com.neverlose.android.ktx.mkPort
import com.neverlose.android.utils.PackageCache
import com.neverlose.android.core.*
import com.neverlose.android.core.SingBoxOptions.*
import com.neverlose.android.core.plugin.Plugins
import com.neverlose.android.core.proxy.anytls.AnyTLSBean
import com.neverlose.android.core.proxy.anytls.buildSingBoxOutboundAnyTLSBean
import com.neverlose.android.core.proxy.snell.SnellBean
import com.neverlose.android.core.proxy.snell.buildSingBoxOutboundSnellBean
import com.neverlose.android.core.proxy.config.ConfigBean
import com.neverlose.android.core.proxy.shadowtls.ShadowTLSBean
import com.neverlose.android.core.proxy.shadowtls.buildSingBoxOutboundShadowTLSBean
import com.neverlose.android.core.utils.JavaUtil.gson
import com.neverlose.android.core.utils.Util
import com.neverlose.android.core.utils.listByLineOrComma
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

const val TAG_MIXED = "mixed-in"

const val TAG_PROXY = "proxy"
const val TAG_DIRECT = "direct"
const val TAG_BYPASS = "bypass"
const val TAG_BLOCK = "block"

const val LOCALHOST = "127.0.0.1"

class ConfigBuildResult(
    var config: String,
    var externalIndex: List<IndexEntity>,
    var mainEntId: Long,
    var trafficMap: Map<String, List<ProxyEntity>>,
    var profileTagMap: Map<Long, String>,
    val selectorGroupId: Long,
    val xrayConfigs: Map<Int, String> = emptyMap(),
) {
    data class IndexEntity(var chain: LinkedHashMap<Int, ProxyEntity>)
}

fun buildConfig(
    proxy: ProxyEntity, forTest: Boolean = false, forExport: Boolean = false
): ConfigBuildResult {

    if (proxy.type == TYPE_CONFIG) {
        val bean = proxy.requireBean() as ConfigBean
        if (bean.type == 0) {
            return ConfigBuildResult(
                bean.config,
                listOf(),
                proxy.id, //
                mapOf(TAG_PROXY to listOf(proxy)), //
                mapOf(proxy.id to TAG_PROXY), //
                -1L
            )
        }
    }

    val trafficMap = HashMap<String, List<ProxyEntity>>()
    val tagMap = HashMap<Long, String>()
    val globalOutbounds = HashMap<Long, String>()
    val selectorNames = ArrayList<String>()
    val group = NeverLoseDatabase.groupDao.getById(proxy.groupId)

    fun ProxyEntity.resolveChainInternal(): MutableList<ProxyEntity> {
        val bean = requireBean()
        if (bean is ChainBean) {
            val beans = NeverLoseDatabase.proxyDao.getEntities(bean.proxies)
            val beansMap = beans.associateBy { it.id }
            val beanList = ArrayList<ProxyEntity>()
            for (proxyId in bean.proxies) {
                val item = beansMap[proxyId] ?: continue
                beanList.addAll(item.resolveChainInternal())
            }
            return beanList.asReversed()
        }
        return mutableListOf(this)
    }

    fun selectorName(name_: String): String {
        var name = name_
        var count = 0
        while (selectorNames.contains(name)) {
            count++
            name = "$name_-$count"
        }
        selectorNames.add(name)
        return name
    }

    fun ProxyEntity.resolveChain(): MutableList<ProxyEntity> {
        val thisGroup = NeverLoseDatabase.groupDao.getById(groupId)
        val frontProxy = thisGroup?.frontProxy?.let { NeverLoseDatabase.proxyDao.getById(it) }
        val landingProxy = thisGroup?.landingProxy?.let { NeverLoseDatabase.proxyDao.getById(it) }
        val list = resolveChainInternal()
        if (frontProxy != null) {
            list.add(frontProxy)
        }
        if (landingProxy != null) {
            list.add(0, landingProxy)
        }
        return list
    }

    val extraRules = if (forTest) listOf() else NeverLoseDatabase.rulesDao.enabledRules()
    val extraProxies =
        if (forTest) mapOf() else NeverLoseDatabase.proxyDao.getEntities(extraRules.mapNotNull { rule ->
            rule.outbound.takeIf { it > 0 && it != proxy.id }
        }.toHashSet().toList()).associateBy { it.id }
    val buildSelector = !forTest && group?.isSelector == true && !forExport
    val buildLoadBalance = !forTest && group?.isLoadBalance == true && group.isSelector != true && !forExport
    val buildOutboundGroup = buildSelector || buildLoadBalance
    val userDNSRuleList = mutableListOf<DNSRule_DefaultOptions>()
    val domainListDNSDirectForce = mutableListOf<String>()
    val bypassDNSBeans = hashSetOf<AbstractBean>()
    val isVPN = DataStore.serviceMode == Key.MODE_VPN
    val bind = if (!forTest && DataStore.allowAccess) "0.0.0.0" else LOCALHOST
    val remoteDns = DataStore.remoteDns.split("\n")
        .mapNotNull { dns -> dns.trim().takeIf { it.isNotBlank() && !it.startsWith("#") } }
    val directDNS = DataStore.directDns.split("\n")
        .mapNotNull { dns -> dns.trim().takeIf { it.isNotBlank() && !it.startsWith("#") } }
    val enableDnsRouting = DataStore.enableDnsRouting
    val useFakeDns = DataStore.enableFakeDns && !forTest
    val needSniff = DataStore.trafficSniffing > 0
    val xrayConfigs = mutableMapOf<Int, String>()
    val externalIndexMap = ArrayList<IndexEntity>()
    val ipv6Mode = if (forTest) IPv6Mode.ENABLE else DataStore.ipv6Mode

    fun genDomainStrategy(noAsIs: Boolean): String {
        return when {
            !noAsIs -> ""
            ipv6Mode == IPv6Mode.DISABLE -> "ipv4_only"
            ipv6Mode == IPv6Mode.PREFER -> "prefer_ipv6"
            ipv6Mode == IPv6Mode.ONLY -> "ipv6_only"
            else -> "prefer_ipv4"
        }
    }

    return MyOptions().apply {
        if (!forTest && DataStore.enableClashAPI) experimental = ExperimentalOptions().apply {
            clash_api = ClashAPIOptions().apply {
                external_controller = "127.0.0.1:9090"
                external_ui = "../files/yacd"
            }
        }

        log = LogOptions().apply {
            level = when (DataStore.logLevel) {
                0 -> "panic"
                1 -> "warn"
                2 -> "info"
                3 -> "debug"
                4 -> "trace"
                else -> "info"
            }
        }

        dns = DNSOptions().apply {
            servers = mutableListOf()
            rules = mutableListOf()
            independent_cache = true
        }

        fun autoDnsDomainStrategy(s: String): String? {
            if (s.isNotEmpty()) {
                return s
            }
            return when (ipv6Mode) {
                IPv6Mode.DISABLE -> "ipv4_only"
                IPv6Mode.ENABLE -> "prefer_ipv4"
                IPv6Mode.PREFER -> "prefer_ipv6"
                IPv6Mode.ONLY -> "ipv6_only"
                else -> null
            }
        }

        // sing-box 1.12+ removed the per-server `strategy` field. The query
        // result domain strategy now lives on the top-level `dns.strategy`.
        // A per-rule route-action `strategy` cannot be used here: combined with
        // the fakeip rule's `query_type` it forces the removed "legacy DNS
        // mode" and the config is rejected at startup. dns-remote is the
        // `final` server, so its strategy becomes the global default.
        dns.strategy = autoDnsDomainStrategy(SingBoxOptionsUtil.domainStrategy("dns-remote"))

        inbounds = mutableListOf()

        if (!forTest) {
            if (isVPN) inbounds.add(Inbound_TunOptions().apply {
                type = "tun"
                tag = "tun-in"
                interface_name = "tun0"
                stack = when (DataStore.tunImplementation) {
                    TunImplementation.GVISOR -> "gvisor"
                    TunImplementation.SYSTEM -> "system"
                    else -> "mixed" // TunImplementation.MIXED, also the default
                }
                mtu = DataStore.mtu
                // sing-box 1.13 removed inbound sniff/domain_strategy fields;
                // migrated to route sniff/resolve rule actions below.
                // auto_route is required: VpnService.startVpn only adds the TUN
                // DNS servers when TunOptions.autoRoute is set. strict_route is
                // omitted because sing-tun only applies it to ip rules it installs
                // itself, and on Android VpnService.Builder owns routing.
                auto_route = true
                address = when (ipv6Mode) {
                    IPv6Mode.DISABLE -> listOf(VpnService.PRIVATE_VLAN4_CLIENT + "/28")
                    IPv6Mode.ONLY -> listOf(VpnService.PRIVATE_VLAN6_CLIENT + "/126")
                    else -> listOf(
                        VpnService.PRIVATE_VLAN4_CLIENT + "/28",
                        VpnService.PRIVATE_VLAN6_CLIENT + "/126"
                    )
                }
            })
            inbounds.add(Inbound_MixedOptions().apply {
                type = "mixed"
                tag = TAG_MIXED
                listen = bind
                listen_port = DataStore.mixedPort
            })
        }

        outbounds = mutableListOf()
        endpoints = mutableListOf()

        // init routing object
        route = RouteOptions().apply {
            // The urlTest box is a standalone box without a platform
            // interface, and sing-box 1.14 refuses to create its netlink
            // network monitor on Android ("netlink socket ... banned by
            // Google"). With auto_detect_interface off that monitor is
            // optional, so the test instance still starts and dials normally.
            auto_detect_interface = !forTest
            override_android_vpn = true
            rules = mutableListOf()
            rule_set = mutableListOf()
            // sing-box 1.12+ replaced per-server `address_resolver` with dial
            // `domain_resolver`. Outbound (and DNS server) domain addresses are
            // resolved through the direct DNS by default, matching the previous
            // behaviour where the `outbound: any` DNS rule pinned them to
            // dns-direct. The per-server strategy is carried here too: the
            // per-outbound `domain_strategy` field is deprecated and now fatal
            // at startup (sing-box 1.14), so it must not be set on outbounds.
            val serverDomainStrategy = if (forTest) "" else SingBoxOptionsUtil.domainStrategy("server")
            if (serverDomainStrategy.isEmpty()) {
                default_domain_resolver = "dns-direct"
            } else {
                _hack_config_map["default_domain_resolver"] = mapOf(
                    "server" to "dns-direct",
                    "strategy" to serverDomainStrategy
                )
            }
        }

        // returns outbound tag
        fun buildChain(
            chainId: Long, entity: ProxyEntity
        ): String {
            val profileList = entity.resolveChain()
            val chainTrafficSet = HashSet<ProxyEntity>().apply {
                plusAssign(profileList)
                add(entity)
            }

            var currentOutbound: SingBoxOption
            lateinit var pastOutbound: SingBoxOption
            var pastInboundTag = ""
            var pastEntity: ProxyEntity? = null
            val externalChainMap = LinkedHashMap<Int, ProxyEntity>()
            externalIndexMap.add(IndexEntity(externalChainMap))
            val chainOutbounds = ArrayList<SingBoxOption>()

            // chainTagOut: v2ray outbound tag for this chain
            var chainTagOut = ""
            val chainTag = "c-$chainId"
            var muxApplied = false

            val defaultServerDomainStrategy = SingBoxOptionsUtil.domainStrategy("server")

            profileList.forEachIndexed { index, proxyEntity ->
                val bean = proxyEntity.requireBean()

                // tagOut: v2ray outbound tag for a profile
                // profile2 (in) (global)   tag g-(id)
                // profile1                 tag (chainTag)-(id)
                // profile0 (out)           tag (chainTag)-(id) / single: "proxy"
                var tagOut = "$chainTag-${proxyEntity.id}"

                // needGlobal: can only contain one?
                var needGlobal = false

                // first profile set as global
                if (index == profileList.lastIndex) {
                    needGlobal = true
                    tagOut = "g-" + proxyEntity.id
                    bypassDNSBeans += proxyEntity.requireBean()
                }

                // last profile set as "proxy"
                if (chainId == 0L && index == 0) {
                    tagOut = TAG_PROXY
                }

                // selector human readable name
                if (buildOutboundGroup && index == 0) {
                    tagOut = selectorName(bean.displayName())
                }


                // chain rules
                if (index > 0) {
                    // chain route/proxy rules
                    if (pastEntity!!.needExternal()) {
                        val pastBean = pastEntity!!.requireBean()
                        if (pastBean.canMapping() && pastInboundTag.isNotEmpty()) {
                            // plugin traffic enters a local mapping inbound; send it to the next hop
                            route.rules.add(Rule_DefaultOptions().apply {
                                inbound = listOf(pastInboundTag)
                                outbound = tagOut
                            })
                        } else {
                            // plugin dials its server directly (e.g. Mieru, which
                            // cannot use the TCP mapping); route that server traffic
                            // through the next hop by destination instead
                            val pastServer = pastBean.serverAddress
                            val pastPort = pastBean.serverPort
                            if (pastServer.isIpAddress()) {
                                route.rules.add(0, Rule_DefaultOptions().apply {
                                    ip_cidr = listOf(if (pastServer.contains(':')) "$pastServer/128" else "$pastServer/32")
                                    port = listOf(pastPort)
                                    outbound = tagOut
                                })
                            } else {
                                route.rules.add(0, Rule_DefaultOptions().apply {
                                    domain = listOf(pastServer)
                                    port = listOf(pastPort)
                                    outbound = tagOut
                                })
                            }
                        }
                    } else {
                        pastOutbound._hack_config_map["detour"] = tagOut
                    }
                } else {
                    // index == 0 means last profile in chain / not chain
                    chainTagOut = tagOut
                }

                // now tagOut is determined
                if (needGlobal) {
                    globalOutbounds[proxyEntity.id]?.let {
                        if (index == 0) chainTagOut = it // single, duplicate chain
                        return@forEachIndexed
                    }
                    globalOutbounds[proxyEntity.id] = tagOut
                }

                if (proxyEntity.needExternal()) { // externel outbound
                    val localPort = mkPort()
                    externalChainMap[localPort] = proxyEntity
                    currentOutbound = Outbound_SocksOptions().apply {
                        type = "socks"
                        server = LOCALHOST
                        server_port = localPort
                        if (proxyEntity.vmessBean != null) {
                            username = "nl"
                            password = UUID.randomUUID().toString()
                        }
                    }
                } else {
                    // internal outbound

                    currentOutbound = when (bean) {
                        is ConfigBean -> {
                            // The core decodes every outbound before starting,
                            // so an unknown `type` aborts the whole service with
                            // a bare "unknown outbound type" error. Validate it
                            // here so the message names the profile instead.
                            validateCustomOutbound(bean)
                            CustomSingBoxOption(bean.config) as SingBoxOption
                        }

                        is ShadowTLSBean -> // before StandardV2RayBean
                            buildSingBoxOutboundShadowTLSBean(bean)

                        is StandardV2RayBean -> // http/trojan/vmess/vless
                            buildSingBoxOutboundStandardV2RayBean(bean)

                        is HysteriaBean ->
                            buildSingBoxOutboundHysteriaBean(bean)

                        is TuicBean ->
                            buildSingBoxOutboundTuicBean(bean)

                        is JuicityBean ->
                            buildSingBoxOutboundJuicityBean(bean)

                        is SOCKSBean ->
                            buildSingBoxOutboundSocksBean(bean)

                        is ShadowsocksBean ->
                            buildSingBoxOutboundShadowsocksBean(bean)

                        is WireGuardBean ->
                            buildSingBoxEndpointWireGuardBean(bean)

                        is SSHBean ->
                            buildSingBoxOutboundSSHBean(bean)

                        is AnyTLSBean ->
                            buildSingBoxOutboundAnyTLSBean(bean)

                        is SnellBean ->
                            buildSingBoxOutboundSnellBean(bean)

                        else -> throw IllegalStateException("can't reach")
                    }

                    // internal mux
                    if (!muxApplied) {
                        val muxObj = proxyEntity.singMux()
                        if (muxObj != null && muxObj.enabled) {
                            muxApplied = true
                            currentOutbound._hack_config_map["multiplex"] = muxObj.asMap()
                        }
                    }
                }

                // internal & external
                currentOutbound.apply {
                    // udp over tcp
                    try {
                        val sUoT = bean.javaClass.getField("sUoT").get(bean)
                        if (sUoT is Boolean && sUoT) {
                            _hack_config_map["udp_over_tcp"] = true
                        }
                    } catch (_: Exception) {
                    }

                    // don't loopback
                    pastEntity?.requireBean()?.apply {
                        if (defaultServerDomainStrategy != "" && !serverAddress.isIpAddress()) {
                            domainListDNSDirectForce.add("full:$serverAddress")
                        }
                    }

                    _hack_config_map["tag"] = tagOut

                    // The config serializer merges _hack_config_map into the
                    // serialized object, but the top-level outbound tag must
                    // survive even when that merge is skipped: dns-remote's
                    // detour references this tag by name. Set the field too.
                    try {
                        currentOutbound.javaClass.getField("tag").set(currentOutbound, tagOut)
                    } catch (_: Exception) {
                    }

                    _hack_custom_config = bean.customOutboundJson
                }

                // External proxy need a dokodemo-door inbound to forward the traffic
                // For external proxy software, their traffic must goes to v2ray-core to use protected fd.
                bean.finalAddress = bean.serverAddress
                bean.finalPort = bean.serverPort
                // External plugins dial the server by themselves (and Mieru may
                // use UDP, which the local mapping inbound cannot relay). Route
                // the plugin's own traffic straight to the server so it does
                // not loop back into the proxy. Only the entry node of a chain
                // (index == lastIndex) gets this direct rule; earlier hops are
                // routed through the next outbound by the chain rules above.
                if (proxyEntity.needExternal() && proxyEntity.vmessBean == null && index == profileList.lastIndex) {
                    val pluginServer = bean.serverAddress
                    if (pluginServer.isIpAddress()) {
                        route.rules.add(0, Rule_DefaultOptions().apply {
                            ip_cidr = listOf(if (pluginServer.contains(':')) "$pluginServer/128" else "$pluginServer/32")
                            outbound = TAG_DIRECT
                        })
                    } else {
                        route.rules.add(0, Rule_DefaultOptions().apply {
                            domain = listOf(pluginServer)
                            outbound = TAG_DIRECT
                        })
                    }
                }
                if (bean.canMapping() && proxyEntity.needExternal()) {
                    // With ss protect, don't use mapping
                    var needExternal = true
                    if (index == profileList.lastIndex && proxyEntity.vmessBean == null) {
                        val pluginId = when (bean) {
                            is HysteriaBean -> if (bean.protocolVersion == 1) "hysteria-plugin" else "hysteria2-plugin"
                            else -> ""
                        }
                        if (Plugins.isUsingMatsuriExe(pluginId)) {
                            needExternal = false
                        } else if (Plugins.getPluginExternal(pluginId) != null) {
                            throw Exception("You are using an unsupported $pluginId, please download the correct plugin.")
                        }
                    }
                    if (needExternal) {
                        val mappingPort = mkPort()
                        bean.finalAddress = LOCALHOST
                        bean.finalPort = mappingPort

                        inbounds.add(Inbound_DirectOptions().apply {
                            type = "direct"
                            listen = LOCALHOST
                            listen_port = mappingPort
                            tag = "$chainTag-mapping-${proxyEntity.id}"

                            override_address = bean.serverAddress
                            override_port = bean.serverPort

                            pastInboundTag = tag

                            // no chain rule and not outbound, so need to set to direct
                            if (index == profileList.lastIndex) {
                                route.rules.add(Rule_DefaultOptions().apply {
                                    inbound = listOf(tag)
                                    outbound = TAG_DIRECT
                                })
                            }
                        })
                    }
                }

                if (proxyEntity.vmessBean != null && proxyEntity.needExternal()) {
                    val socks = currentOutbound as Outbound_SocksOptions
                    xrayConfigs[socks.server_port] = proxyEntity.vmessBean!!.xrayConfig(socks.server_port, socks.password)
                }

                // WireGuard is an endpoint (sing-box 1.13+), not an outbound,
                // but it is still referenced by tag exactly like an outbound.
                if (currentOutbound is Endpoint_WireGuardOptions) {
                    endpoints.add(currentOutbound)
                } else {
                    outbounds.add(currentOutbound)
                }
                chainOutbounds.add(currentOutbound)
                pastOutbound = currentOutbound
                pastEntity = proxyEntity
            }

            trafficMap[chainTagOut] = chainTrafficSet.toList()
            return chainTagOut
        }

        // build outbounds
        if (buildOutboundGroup) {
            val list = group.id.let { NeverLoseDatabase.proxyDao.getByGroup(it) }
            list.forEach {
                tagMap[it.id] = buildChain(it.id, it)
            }
            if (buildLoadBalance) {
                outbounds.add(0, Outbound_LoadBalanceOptions().apply {
                    type = "loadbalance"
                    tag = TAG_PROXY
                    strategy = group.loadBalanceStrategy.takeIf { it.isNotBlank() } ?: "consistent-hashing"
                    url = group.loadBalanceUrl.takeIf { it.isNotBlank() }
                    interval = group.loadBalanceInterval.takeIf { it.isNotBlank() }
                    idle_timeout = group.loadBalanceIdleTimeout.takeIf { it.isNotBlank() }
                    interrupt_exist_connections = group.loadBalanceInterruptExistConnections
                    outbounds = tagMap.values.toList()
                })
            } else {
                outbounds.add(0, Outbound_SelectorOptions().apply {
                    type = "selector"
                    tag = TAG_PROXY
                    default_ = tagMap[proxy.id]
                    outbounds = tagMap.values.toList()
                })
            }
        } else {
            buildChain(0, proxy)
        }
        // build outbounds from route item
        extraProxies.forEach { (key, p) ->
            tagMap[key] = buildChain(key, p)
        }

        // apply user rules
        for (rule in (if (forExport) extraRules else compactDomainRules(extraRules))) {
            if (rule.packages.isNotEmpty()) {
                PackageCache.awaitLoadSync()
            }
            val uidList = rule.packages.map {
                if (!isVPN) {
                    Toast.makeText(
                        NeverLose.application,
                        NeverLose.application.getString(R.string.route_need_vpn, rule.displayName()),
                        Toast.LENGTH_SHORT
                    ).show()
                }
                PackageCache[it]?.takeIf { uid -> uid >= 1000 }
            }.toHashSet().filterNotNull()
            val ruleSets = mutableListOf<RuleSet>()

            val ruleObj = Rule_DefaultOptions().apply {
                if (uidList.isNotEmpty()) {
                    PackageCache.awaitLoadSync()
                    user_id = uidList
                }
                var domainList: List<String>? = null
                if (rule.domains.isNotBlank()) {
                    domainList = rule.domains.listByLineOrComma()
                    makeSingBoxRule(domainList, false)
                }
                if (rule.ip.isNotBlank()) {
                    makeSingBoxRule(rule.ip.listByLineOrComma(), true)
                }

                if (rule_set != null) generateRuleSet(rule_set, ruleSets)

                if (rule.port.isNotBlank()) {
                    port = mutableListOf<Int>()
                    port_range = mutableListOf<String>()
                    rule.port.listByLineOrComma().map {
                        if (it.contains(":")) {
                            port_range.add(it)
                        } else {
                            it.toIntOrNull()?.apply { port.add(this) }
                        }
                    }
                }
                if (rule.sourcePort.isNotBlank()) {
                    source_port = mutableListOf<Int>()
                    source_port_range = mutableListOf<String>()
                    rule.sourcePort.listByLineOrComma().map {
                        if (it.contains(":")) {
                            source_port_range.add(it)
                        } else {
                            it.toIntOrNull()?.apply { source_port.add(this) }
                        }
                    }
                }
                if (rule.network.isNotBlank()) {
                    network = listOf(rule.network)
                }
                if (rule.source.isNotBlank()) {
                    source_ip_cidr = rule.source.listByLineOrComma()
                }
                if (rule.protocol.isNotBlank()) {
                    protocol = rule.protocol.listByLineOrComma()
                }

                fun makeDnsRuleObj(): DNSRule_DefaultOptions {
                    return DNSRule_DefaultOptions().apply {
                        if (uidList.isNotEmpty()) user_id = uidList
                        domainList?.let { makeSingBoxRule(it) }
                    }
                }

                when (rule.outbound) {
                    -1L -> {
                        userDNSRuleList += makeDnsRuleObj().apply { server = "dns-direct" }
                    }

                    0L -> {
                        if (useFakeDns) userDNSRuleList += makeDnsRuleObj().apply {
                            server = "dns-fake"
                            inbound = listOf("tun-in")
                            query_type = listOf("A", "AAAA")
                        } else {
                            userDNSRuleList += makeDnsRuleObj().apply {
                                server = "dns-local"
                            }
                        }
                        userDNSRuleList += makeDnsRuleObj().apply {
                            server = "dns-remote"
                        }
                    }

                    -2L -> {
                        // Block: respond with an empty NOERROR. `disable_cache`
                        // is not valid on a predefined action.
                        userDNSRuleList += makeDnsRuleObj().apply {
                            action = "predefined"
                            rcode = "NOERROR"
                        }
                    }
                }

                outbound = when (val outId = rule.outbound) {
                    0L -> TAG_PROXY
                    -1L -> TAG_BYPASS
                    -2L -> TAG_BLOCK
                    else -> if (outId == proxy.id) TAG_PROXY else tagMap[outId] ?: ""
                }

                _hack_custom_config = rule.config
            }

            if (!ruleObj.checkEmpty()) {
                if (ruleObj.outbound.isNullOrBlank()) {
                    Toast.makeText(
                        NeverLose.application,
                        "Warning: " + rule.displayName() + ": A non-existent outbound was specified.",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    // block 改用新的写法
                    if (ruleObj.outbound == TAG_BLOCK) {
                        ruleObj.outbound = null
                        ruleObj.action = "reject"
                    } else {
                        // Check if custom rule JSON specifies a non-route action (e.g. sniff, resolve, reject)
                        var actionDisallowsOutbound = false
                        if (!rule.config.isNullOrBlank()) {
                            try {
                                @Suppress("UNCHECKED_CAST")
                                val customMap = gson.fromJson(rule.config, Map::class.java) as? Map<String, Any>
                                val actionVal = customMap?.get("action") as? String
                                if (!actionVal.isNullOrBlank() && actionVal != "route") {
                                    actionDisallowsOutbound = true
                                }
                            } catch (e: Exception) {
                                // Ignore malformed custom JSON
                            }
                        }

                        if (actionDisallowsOutbound) {
                            ruleObj.outbound = null
                        }
                    }
                    route.rules.add(ruleObj)
                    route.rule_set.addAll(ruleSets)
                }
            }
        }

        // 对 rule_set tag 去重
        if (route.rule_set != null) {
            route.rule_set = route.rule_set.distinctBy { it.tag }
        }

        for (freedom in arrayOf(TAG_DIRECT, TAG_BYPASS)) outbounds.add(Outbound().apply {
            tag = freedom
            type = "direct"
        })

        // Bypass Lookup for the first profile
        bypassDNSBeans.forEach {
            var serverAddr = it.serverAddress

            if (it is ConfigBean) {
                var config = mutableMapOf<String, Any>()
                config = gson.fromJson(it.config, config.javaClass)
                config["server"]?.apply {
                    serverAddr = toString()
                }
            }

            if (!serverAddr.isIpAddress()) {
                domainListDNSDirectForce.add("full:${serverAddr}")
            }
        }

        remoteDns.forEach {
            var address = it
            if (address.contains("://")) {
                address = address.substringAfter("://")
            }
            "https://$address".toHttpUrlOrNull()?.apply {
                if (!host.isIpAddress()) {
                    domainListDNSDirectForce.add("full:$host")
                }
            }
        }

        fun DNSServerOptions.setTransport(address: String) {
            val scheme = if (address.contains("://")) address.substringBefore("://") else ""
            val rest = if (scheme.isNotEmpty()) address.substringAfter("://") else address

            fun setHost(defaultPort: Int) {
                server = rest.substringBeforeLast(':', rest)
                server_port = rest.substringAfterLast(':', defaultPort.toString()).toIntOrNull() ?: defaultPort
            }

            // Legacy keyword transports that carried no "scheme://" prefix.
            when (address) {
                "local" -> {
                    type = "local"
                    return
                }

                "fakeip" -> {
                    type = "fakeip"
                    return
                }
            }

            when (scheme) {
                "dhcp" -> {
                    // "dhcp://auto" auto-detects the interface. A named
                    // interface would need an `interface` field, which the
                    // simple direct/remote DNS input does not expose.
                    type = "dhcp"
                }

                "tcp" -> {
                    type = "tcp"
                    setHost(53)
                }

                "tls" -> {
                    type = "tls"
                    setHost(853)
                }

                "quic" -> {
                    type = "quic"
                    setHost(853)
                }

                "https", "http", "h3" -> {
                    val url = "https://$rest".toHttpUrlOrNull()
                    type = if (scheme == "h3") "h3" else "https"
                    if (url != null) {
                        server = url.host
                        server_port = url.port
                        path = url.encodedPath.takeIf { it.isNotEmpty() && it != "/" }
                    } else {
                        setHost(443)
                    }
                }

                else -> {
                    type = "udp"
                    setHost(53)
                }
            }
        }

        dns.servers.add(DNSServerOptions().apply {
            type = "local"
            tag = "dns-local"
            // sing-box 1.14 refuses a detour that points at an empty `direct`
            // outbound: "detour to an empty direct outbound makes no sense".
            // An unset detour uses the built-in local dialer instead, which is
            // exactly what the system resolver needs.
        })

        directDNS.firstOrNull().let {
            dns.servers.add(DNSServerOptions().apply {
                setTransport(it ?: throw Exception("No direct DNS, check your settings!"))
                tag = "dns-direct"
                // Same reason as dns-local: no detour to the empty `direct`
                // outbound, direct DNS is dialed locally.
                // Resolve this server's own domain via the system resolver to
                // avoid a loop through the default (dns-direct) resolver.
                domain_resolver = "dns-local"
            })
        }

        remoteDns.firstOrNull().let {
            // Always use direct DNS for urlTest
            if (!forTest) dns.servers.add(DNSServerOptions().apply {
                setTransport(it ?: throw Exception("No remote DNS, check your settings!"))
                tag = "dns-remote"
                // Route the remote resolver through the proxy outbound. The tag
                // must stay explicit: an unset detour falls back to the default
                // outbound, which may be the empty `direct` one.
                detour = TAG_PROXY
                domain_resolver = "dns-direct"
            })
        }

        dns.final_ = if (forTest) "dns-direct" else "dns-remote"

        // dns object user rules
        if (enableDnsRouting) {
            userDNSRuleList.forEach {
                if (!it.checkEmpty()) dns.rules.add(it)
            }
        }

        if (forTest) {
            dns.rules = listOf()
        } else {
            // built-in DNS rules
            route.rules.add(0, Rule_DefaultOptions().apply {
                protocol = listOf("dns")
                action = "hijack-dns"
            })
            route.rules.add(0, Rule_DefaultOptions().apply {
                port = listOf(53)
                action = "hijack-dns"
            })

            // sing-box 1.13 removed inbound sniff/domain_strategy fields; they
            // are migrated to route sniff/resolve actions here. Inserted last
            // with add(0, ...) so sniff runs before everything else.
            val listenInbounds = mutableListOf<String>()
            if (isVPN) listenInbounds.add("tun-in")
            listenInbounds.add(TAG_MIXED)
            if (DataStore.resolveDestination) {
                route.rules.add(0, Rule_DefaultOptions().apply {
                    inbound = listenInbounds.toList()
                    action = "resolve"
                    strategy = genDomainStrategy(true)
                })
            }
            if (needSniff) {
                route.rules.add(0, Rule_DefaultOptions().apply {
                    inbound = listenInbounds.toList()
                    action = "sniff"
                })
            }
            if (DataStore.bypassLanInCore) {
                route.rules.add(Rule_DefaultOptions().apply {
                    outbound = TAG_BYPASS
                    ip_is_private = true
                })
            }
            // block mcast
            route.rules.add(Rule_DefaultOptions().apply {
                ip_cidr = listOf("224.0.0.0/3", "ff00::/8")
                source_ip_cidr = listOf("224.0.0.0/3", "ff00::/8")
                action = "reject"
            })
            // FakeDNS obj
            if (useFakeDns) {
                dns.servers.add(DNSServerOptions().apply {
                    type = "fakeip"
                    tag = "dns-fake"
                    inet4_range = "198.18.0.0/15"
                    inet6_range = "fc00::/18"
                })
                dns.rules.add(DNSRule_DefaultOptions().apply {
                    inbound = listOf("tun-in")
                    server = "dns-fake"
                    disable_cache = true
                    query_type = listOf("A", "AAAA")
                })
            }
            // avoid loopback
            dns.rules.add(0, DNSRule_DefaultOptions().apply {
                outbound = mutableListOf("any")
                server = "dns-direct"
            })
            // force bypass (always top DNS rule)
            if (domainListDNSDirectForce.isNotEmpty()) {
                dns.rules.add(0, DNSRule_DefaultOptions().apply {
                    makeSingBoxRule(domainListDNSDirectForce.toHashSet().toList())
                    server = "dns-direct"
                })
            }
        }

        if (!forTest) _hack_custom_config = DataStore.globalCustomConfig
    }.let {
        val configMap = it.asMap()
        Util.mergeJSON(configMap, proxy.requireBean().customConfigJson)
        ConfigBuildResult(
            gson.toJson(configMap),
            externalIndexMap,
            proxy.id,
            trafficMap,
            tagMap,
            if (buildOutboundGroup) group.id else -1L,
            xrayConfigs,
        )
    }

}

// Outbound types registered by the bundled sing-box core. Kept in sync with
// sing-box/include/registry.go and its quic/wireguard/naive stubs. The optional
// entries are registered as stubs even when their build tag is off, so the
// decoder recognizes them; they then fail with a clearer "not included in this
// build" error instead of "unknown outbound type".
private val SING_BOX_OUTBOUND_TYPES = setOf(
    "direct", "block", "bridge", "selector", "urltest", "loadbalance",
    "socks", "http", "shadowsocks", "snell", "vmess", "trojan", "naive",
    "tor", "ssh", "shadowtls", "vless", "anytls", "hysteria", "hysteria2",
    "tuic", "wireguard", "shadowsocksr",
)

// The core decodes `outbounds[]` before starting, so a bad `type` aborts the
// whole service with "unknown outbound type". Validate custom outbounds while
// building the config so the error names the profile and lists valid types.
// `tag` is filled in by buildChain via _hack_config_map, so it may be absent.
private fun validateCustomOutbound(bean: ConfigBean) {
    val profileName = bean.displayName()
    val config = bean.config
    if (config.isNullOrBlank()) {
        throw IllegalArgumentException("自定义出站「$profileName」的配置为空")
    }
    val map = try {
        gson.fromJson(config, Map::class.java) as? Map<*, *>
    } catch (e: Exception) {
        throw IllegalArgumentException("自定义出站「$profileName」不是合法的 JSON", e)
    }
    val type = (map?.get("type") as? String)?.trim()
    if (type.isNullOrEmpty()) {
        throw IllegalArgumentException("自定义出站「$profileName」缺少 type 字段")
    }
    if (type !in SING_BOX_OUTBOUND_TYPES) {
        throw IllegalArgumentException(
            "自定义出站「$profileName」的类型 \"$type\" 不受当前内核支持；" +
                    "可用类型：" + SING_BOX_OUTBOUND_TYPES.sorted().joinToString(", ")
        )
    }
}
