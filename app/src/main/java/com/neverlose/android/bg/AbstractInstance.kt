package com.neverlose.android.bg

import java.io.Closeable

interface AbstractInstance : Closeable {

    fun launch()

}