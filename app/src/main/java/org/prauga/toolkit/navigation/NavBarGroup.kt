// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit.navigation

import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.NavMetadataKey

/** Screens the nav bar switches between, which fade into each other instead of sliding. */
internal enum class NavBarGroup {
    TABS,
    DEVICE;

    companion object {
        fun of(key: NavKey): NavBarGroup? =
            when {
                ToolkitDestination.entries.any { it.route == key } -> TABS
                DeviceDestination.of(key) != null -> DEVICE
                else -> null
            }
    }
}

internal data object NavBarGroupKey : NavMetadataKey<NavBarGroup>
