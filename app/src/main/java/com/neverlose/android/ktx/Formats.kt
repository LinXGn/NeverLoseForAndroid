package com.neverlose.android.ktx

import com.neverlose.android.fmt.v2ray.RealityError
import com.google.gson.JsonParser
import com.neverlose.android.fmt.AbstractBean
import com.neverlose.android.fmt.Serializable
import com.neverlose.android.fmt.http.parseHttp
import com.neverlose.android.fmt.hysteria.parseHysteria1
import com.neverlose.android.fmt.hysteria.parseHysteria2
import com.neverlose.android.fmt.naive.parseNaive
import com.neverlose.android.fmt.parseUniversal
import com.neverlose.android.fmt.shadowsocks.parseShadowsocks
import com.neverlose.android.fmt.socks.parseSOCKS
import com.neverlose.android.fmt.trojan.parseTrojan
import com.neverlose.android.fmt.tuic.parseTuic
import com.neverlose.android.fmt.juicity.parseJuicity
import com.neverlose.android.fmt.trojan_go.parseTrojanGo
import com.neverlose.android.fmt.v2ray.parseV2Ray
import com.neverlose.android.core.proxy.anytls.parseAnytls
import com.neverlose.android.core.proxy.snell.parseSnell
import com.neverlose.android.core.utils.JavaUtil.gson
import com.neverlose.android.core.utils.Util
import okhttp3.HttpUrl
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

// JSON & Base64

fun JSONObject.toStringPretty(): String {
    return gson.toJson(JsonParser.parseString(this.toString()))
}

inline fun <reified T : Any> JSONArray.filterIsInstance(): List<T> {
    val list = mutableListOf<T>()
    for (i in 0 until this.length()) {
        if (this[i] is T) list.add(this[i] as T)
    }
    return list
}

inline fun JSONArray.forEach(action: (Int, Any) -> Unit) {
    for (i in 0 until this.length()) {
        action(i, this[i])
    }
}

inline fun JSONObject.forEach(action: (String, Any) -> Unit) {
    for (k in this.keys()) {
        action(k, this.get(k))
    }
}

fun isJsonObjectValid(j: Any): Boolean {
    if (j is JSONObject) return true
    if (j is JSONArray) return true
    try {
        JSONObject(j as String)
    } catch (ex: JSONException) {
        try {
            JSONArray(j)
        } catch (ex1: JSONException) {
            return false
        }
    }
    return true
}

// wtf hutool
fun JSONObject.getStr(name: String): String? {
    val obj = this.opt(name) ?: return null
    if (obj is String) {
        if (obj.isBlank()) {
            return null
        }
        return obj
    } else {
        return null
    }
}

fun JSONObject.getBool(name: String): Boolean? {
    return try {
        getBoolean(name)
    } catch (ignored: Exception) {
        null
    }
}


// 重名了喵
fun JSONObject.getIntNya(name: String): Int? {
    return try {
        getInt(name)
    } catch (ignored: Exception) {
        null
    }
}


fun String.decodeBase64UrlSafe(): String {
    return String(Util.b64Decode(this))
}

// Sub

class SubscriptionFoundException(val link: String) : RuntimeException()

suspend fun parseProxies(text: String): List<AbstractBean> {
    val links = text.split('\n').flatMap { it.trim().split(' ') }
    val linksByLine = text.split('\n').map { it.trim() }

    val entities = ArrayList<AbstractBean>()
    val entitiesByLine = ArrayList<AbstractBean>()

    var realityError: RealityError? = null
    fun String.parseLink(entities: ArrayList<AbstractBean>) {
        if (startsWith("clash://install-config?") || startsWith("sn://subscription?")) {
            throw SubscriptionFoundException(this)
        }

        if (startsWith("mieru://", true) || startsWith("mierus://", true)) {
            runCatching { com.neverlose.android.fmt.mieru.parseMieru(this) }
                .onSuccess { entities.addAll(it) }
                .onFailure { Logs.w("Invalid Mieru configuration link") }
        } else if (startsWith("sn://")) {
            runCatching {
                entities.add(parseUniversal(this))
            }.onFailure {
                Logs.w("Invalid proxy link")
            }
        } else if (startsWith("socks://") || startsWith("socks4://") || startsWith("socks4a://") || startsWith(
                "socks5://"
            )
        ) {
            runCatching {
                entities.add(parseSOCKS(this))
            }.onFailure {
                Logs.w("Invalid proxy link")
            }
        } else if (matches("(http|https)://.*".toRegex())) {
            runCatching {
                entities.add(parseHttp(this))
            }.onFailure {
                Logs.w("Invalid proxy link")
                val clashUrl = HttpUrl.Builder()
                    .scheme("https")
                    .host("install-config")
                    .addQueryParameter("url", this)
                    .build()
                    .toString()
                    .replaceFirst("https://", "clash://")
                throw (SubscriptionFoundException(clashUrl))
            }
        } else if (startsWith("vmess://")) {
            runCatching {
                entities.add(parseV2Ray(this))
            }.onFailure {
                if (it is RealityError) realityError = it
                Logs.w("Invalid proxy link")
            }
        } else if (startsWith("vless://")) {
            runCatching {
                entities.add(parseV2Ray(this))
            }.onFailure {
                if (it is RealityError) realityError = it
                Logs.w("Invalid proxy link")
            }
        } else if (startsWith("trojan://")) {
            runCatching {
                entities.add(parseTrojan(this))
            }.onFailure {
                if (it is RealityError) realityError = it
                Logs.w("Invalid proxy link")
            }
        } else if (startsWith("trojan-go://")) {
            runCatching {
                entities.add(parseTrojanGo(this))
            }.onFailure {
                Logs.w("Invalid proxy link")
            }
        } else if (startsWith("ss://")) {
            runCatching {
                entities.add(parseShadowsocks(this))
            }.onFailure {
                Logs.w("Invalid proxy link")
            }
        } else if (startsWith("naive+")) {
            runCatching {
                entities.add(parseNaive(this))
            }.onFailure {
                Logs.w("Invalid proxy link")
            }
        } else if (startsWith("hysteria://")) {
            runCatching {
                entities.add(parseHysteria1(this))
            }.onFailure {
                Logs.w("Invalid proxy link")
            }
        } else if (startsWith("hysteria2://") || startsWith("hy2://")) {
            runCatching {
                entities.add(parseHysteria2(this))
            }.onFailure {
                Logs.w("Invalid proxy link")
            }
        } else if (startsWith("tuic://")) {
            runCatching {
                entities.add(parseTuic(this))
            }.onFailure {
                Logs.w("Invalid proxy link")
            }
        } else if (startsWith("juicity://")) {
            runCatching {
                entities.add(parseJuicity(this))
            }.onFailure {
                Logs.w("Invalid proxy link")
            }
        } else if (startsWith("anytls://")) {
            runCatching {
                entities.add(parseAnytls(this))
            }.onFailure {
                Logs.w("Invalid proxy link")
            }
        } else if (startsWith("snell://")) {
            runCatching {
                entities.add(parseSnell(this))
            }.onFailure {
                Logs.w("Invalid proxy link")
            }
        }
    }

    for (link in links) {
        link.parseLink(entities)
    }
    for (link in linksByLine) {
        link.parseLink(entitiesByLine)
    }
    if (entities.isEmpty() && entitiesByLine.isEmpty()) realityError?.let { throw it }
    if (entities.onEach { it.initializeDefaultValues() }.size == entitiesByLine.onEach { it.initializeDefaultValues() }.size) run test@{
        entities.forEachIndexed { index, bean ->
            val lineBean = entitiesByLine[index]
            if (bean == lineBean && bean.displayName() != lineBean.displayName()) {
//                isBadLink = true
                return@test
            }
        }
    }
    return if (entities.size > entitiesByLine.size) entities else entitiesByLine
}

fun <T : Serializable> T.applyDefaultValues(): T {
    initializeDefaultValues()
    return this
}