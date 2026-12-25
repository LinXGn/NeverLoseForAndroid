package com.neverlose.android.bg.proto

import com.neverlose.android.database.DataStore
import com.neverlose.android.database.ProxyEntity

class UrlTest {

    val link = DataStore.connectionTestURL
    private val timeout = 6000

    suspend fun doTest(profile: ProxyEntity): Int {
        return TestInstance(profile, link, timeout).doTest()
    }

}