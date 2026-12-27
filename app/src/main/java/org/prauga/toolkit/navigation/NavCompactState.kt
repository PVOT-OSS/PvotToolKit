// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource

/** Compacts the nav bar as content scrolls; only scrolling that moved the content counts. */
internal class NavCompactState(private val thresholdPx: Float) {
    var compact: Boolean by mutableStateOf(false)
        private set

    private var travel = 0f

    val connection: NestedScrollConnection =
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (available.y > 0f) expand() else track(consumed.y)
                return Offset.Zero
            }
        }

    fun expand() {
        travel = 0f
        compact = false
    }

    private fun track(delta: Float) {
        if (delta == 0f) return
        if ((delta < 0f) != (travel < 0f)) travel = 0f
        travel += delta
        if (travel < -thresholdPx) compact = true else if (travel > thresholdPx) compact = false
    }
}
