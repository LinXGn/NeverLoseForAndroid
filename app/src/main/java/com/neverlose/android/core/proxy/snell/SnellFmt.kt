package com.neverlose.android.core.proxy.snell

import com.neverlose.android.ktx.blankAsNull
import com.neverlose.android.ktx.linkBuilder
import com.neverlose.android.ktx.toLink
import com.neverlose.android.ktx.urlSafe
import com.neverlose.android.core.SingBoxOptions
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

fun buildSingBoxOutboundSnellBean(bean: SnellBean): SingBoxOptions.Outbound_SnellOptions {
    return SingBoxOptions.Outbound_SnellOptions().apply {
        type = "snell"
        server = bean.serverAddress
        server_port = bean.serverPort
        version = bean.version
        psk = bean.psk
        if (bean.reuse == true) {
            reuse = true
        }
        when (bean.version) {
            4 -> {
                if (!bean.userKey.isNullOrBlank()) userkey = bean.userKey
                bean.obfsMode.blankAsNull()?.let { obfs_mode = it }
                bean.obfsHost.blankAsNull()?.let { obfs_host = it }
            }
            6 -> {
                bean.mode.blankAsNull()?.let { mode = it }
            }
        }
    }
}

fun parseSnell(link: String): SnellBean {
    val url = ("https://" + link.substringAfter("://")).toHttpUrlOrNull()
        ?: error("Invalid snell link: $link")
    return SnellBean().apply {
        serverAddress = url.host
        serverPort = url.port
        psk = url.username.ifBlank { url.queryParameter("psk") ?: "" }
        version = url.queryParameter("version")?.toIntOrNull() ?: 4
        userKey = url.queryParameter("userkey") ?: ""
        reuse = url.queryParameter("reuse") == "1" || url.queryParameter("reuse") == "true"
        obfsMode = url.queryParameter("obfs") ?: url.queryParameter("obfs-mode") ?: ""
        obfsHost = url.queryParameter("obfs-host") ?: ""
        mode = url.queryParameter("mode") ?: ""
        name = url.fragment
        initializeDefaultValues()
    }
}

fun SnellBean.toUri(): String {
    val builder = linkBuilder().host(serverAddress).port(serverPort).username(psk)
    if (!name.isNullOrBlank()) {
        builder.encodedFragment(name.urlSafe())
    }
    builder.addQueryParameter("version", version.toString())
    if (!userKey.isNullOrBlank()) {
        builder.addQueryParameter("userkey", userKey)
    }
    if (reuse == true) {
        builder.addQueryParameter("reuse", "1")
    }
    if (!obfsMode.isNullOrBlank()) {
        builder.addQueryParameter("obfs", obfsMode)
    }
    if (!obfsHost.isNullOrBlank()) {
        builder.addQueryParameter("obfs-host", obfsHost)
    }
    if (!mode.isNullOrBlank()) {
        builder.addQueryParameter("mode", mode)
    }
    return builder.toLink("snell")
}
