package com.neverlose.android.presentation

import android.content.Context

/**
 * All-time traffic ledger persisted in private SharedPreferences.
 * The service reports usage for the current session; we keep the last reported session
 * values and accumulate the positive deltas. A drop in the session counter means the
 * service restarted, so the new value itself is the delta.
 */
object TrafficLedger {
    private const val PREFS = "neverlose_traffic"
    private const val KEY_TOTAL_TX = "total_tx"
    private const val KEY_TOTAL_RX = "total_rx"
    private const val KEY_SESSION_TX = "session_tx"
    private const val KEY_SESSION_RX = "session_rx"

    @Synchronized
    fun totals(context: Context): Pair<Long, Long> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getLong(KEY_TOTAL_TX, 0L) to prefs.getLong(KEY_TOTAL_RX, 0L)
    }

    @Synchronized
    fun update(context: Context, sessionTx: Long, sessionRx: Long): Pair<Long, Long> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val lastTx = prefs.getLong(KEY_SESSION_TX, 0L)
        val lastRx = prefs.getLong(KEY_SESSION_RX, 0L)
        var totalTx = prefs.getLong(KEY_TOTAL_TX, 0L)
        var totalRx = prefs.getLong(KEY_TOTAL_RX, 0L)
        val deltaTx = if (sessionTx >= lastTx) sessionTx - lastTx else sessionTx
        val deltaRx = if (sessionRx >= lastRx) sessionRx - lastRx else sessionRx
        if (deltaTx > 0) totalTx += deltaTx
        if (deltaRx > 0) totalRx += deltaRx
        if (deltaTx > 0 || deltaRx > 0 || sessionTx != lastTx || sessionRx != lastRx) {
            prefs.edit()
                .putLong(KEY_TOTAL_TX, totalTx)
                .putLong(KEY_TOTAL_RX, totalRx)
                .putLong(KEY_SESSION_TX, sessionTx)
                .putLong(KEY_SESSION_RX, sessionRx)
                .apply()
        }
        return totalTx to totalRx
    }
}
