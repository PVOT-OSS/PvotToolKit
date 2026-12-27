// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.prauga.toolkit.feature.news.navigation.NewsRoute

class NavBarGroupTest {
    @Test
    fun everyTabIsInTheTabsGroup() {
        ToolkitDestination.entries.forEach {
            assertEquals(NavBarGroup.TABS, NavBarGroup.of(it.route))
        }
    }

    @Test
    fun everyDeviceScreenIsInTheDeviceGroup() {
        DeviceDestination.entries.forEach {
            assertEquals(NavBarGroup.DEVICE, NavBarGroup.of(it.route))
        }
    }

    @Test
    fun aFullScreenRouteHasNoGroup() {
        assertNull(NavBarGroup.of(NewsRoute))
    }
}
