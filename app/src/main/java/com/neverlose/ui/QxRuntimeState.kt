package com.neverlose.ui

import io.nekohasekai.sagernet.bg.BaseService

/**
 * Runtime state shared between MainActivity (service connection callbacks) and the QX-style home screen.
 */
data class QxRuntimeState(
    val serviceState: BaseService.State = BaseService.State.Idle,
    val txRate: Long = 0L,
    val rxRate: Long = 0L,
    val txTotal: Long = 0L,
    val rxTotal: Long = 0L,
)
