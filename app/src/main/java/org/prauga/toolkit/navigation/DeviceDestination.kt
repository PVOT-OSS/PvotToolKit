// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import org.prauga.toolkit.R
import org.prauga.toolkit.core.designsystem.R as DesignR
import org.prauga.toolkit.feature.deviceinfo.navigation.DeviceInfoRoute
import org.prauga.toolkit.feature.deviceinfo.navigation.SensorsRoute
import org.prauga.toolkit.feature.deviceinfo.navigation.TestsRoute

/** The nav bar swaps to these while the device screens are open. */
internal enum class DeviceDestination(
    val route: NavKey,
    @param:DrawableRes val iconRes: Int,
    @param:StringRes val labelRes: Int,
    @param:StringRes val contentDescriptionRes: Int,
) {
    HARDWARE(
        route = DeviceInfoRoute,
        iconRes = DesignR.drawable.ic_tab_hardware,
        labelRes = R.string.tab_device_hw,
        contentDescriptionRes = R.string.tab_device_hw_description,
    ),
    SENSORS(
        route = SensorsRoute,
        iconRes = R.drawable.ic_tab_sensors,
        labelRes = R.string.tab_sensors,
        contentDescriptionRes = R.string.tab_sensors_description,
    ),
    TESTS(
        route = TestsRoute,
        iconRes = R.drawable.ic_tab_tests,
        labelRes = R.string.tab_tests,
        contentDescriptionRes = R.string.tab_tests_description,
    );

    companion object {
        fun of(route: NavKey): DeviceDestination? = entries.firstOrNull { it.route == route }
    }
}
