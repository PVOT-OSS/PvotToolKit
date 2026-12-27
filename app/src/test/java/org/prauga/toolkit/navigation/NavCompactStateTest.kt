// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit.navigation

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavCompactStateTest {
    private val testSubject = NavCompactState(thresholdPx = 10f)

    @Test
    fun scrollingPastTheThresholdCompactsTheBar() {
        scroll(-6f)
        assertFalse(testSubject.compact)

        scroll(-6f)
        assertTrue(testSubject.compact)
    }

    @Test
    fun turningBackStartsTheCountAgain() {
        scroll(-8f)
        scroll(2f)
        scroll(-8f)

        assertFalse(testSubject.compact)
    }

    @Test
    fun aListThatCannotScrollLeavesTheBarFull() {
        scroll(consumed = 0f, available = -50f)

        assertFalse(testSubject.compact)
    }

    @Test
    fun reachingTheTopBringsTheFullBarBack() {
        scroll(-20f)
        scroll(consumed = 1f, available = 5f)

        assertFalse(testSubject.compact)
    }

    private fun scroll(consumed: Float, available: Float = 0f) {
        testSubject.connection.onPostScroll(
            consumed = Offset(0f, consumed),
            available = Offset(0f, available),
            source = NestedScrollSource.UserInput,
        )
    }
}
