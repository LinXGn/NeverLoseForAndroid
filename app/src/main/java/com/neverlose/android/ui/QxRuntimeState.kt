package com.neverlose.android.ui

import com.neverlose.android.bg.BaseService

/**
 * Runtime state shared between MainActivity (service connection callbacks) and the QX-style home screen.
 */
data class QxRuntimeState(
    val serviceState: BaseService.State = BaseService.State.Idle,
    val connectedSince: Long = 0L,
    val sampleNumber: Long = 0L,
    val samples: List<Pair<Long, Long>> = emptyList(),
    val txRate: Long = 0L,
    val rxRate: Long = 0L,
    val txTotal: Long = 0L,
    val rxTotal: Long = 0L,
    /** All-time traffic persisted by [com.neverlose.android.presentation.TrafficLedger]. */
    val grandTx: Long = 0L,
    val grandRx: Long = 0L,
)
