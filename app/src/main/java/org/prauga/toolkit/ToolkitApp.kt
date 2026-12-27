// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.prauga.pvot.designsystem.components.PvotScreenScaffold
import com.prauga.pvot.designsystem.motion.PvotDurations
import com.prauga.pvot.designsystem.motion.PvotMotion
import com.prauga.pvot.designsystem.navigation.PvotNavBar
import com.prauga.pvot.designsystem.navigation.PvotTabItem
import org.prauga.toolkit.core.designsystem.navigation.isFullScreen
import org.prauga.toolkit.navigation.DeviceDestination
import org.prauga.toolkit.navigation.NavCompactState
import org.prauga.toolkit.navigation.Navigator
import org.prauga.toolkit.navigation.ToolkitDestination
import org.prauga.toolkit.navigation.ToolkitNavDisplay
import org.prauga.toolkit.navigation.rememberNavigator
import org.prauga.toolkit.navigation.toolkitEntryProvider

private fun <T> barMotion() = tween<T>(PvotDurations.Medium, easing = PvotMotion.Settle)

/** How far content scrolls one way before the nav bar reacts, so a nudge does not flip it. */
private val ScrollThreshold = 24.dp

@Composable
internal fun ToolkitApp(modifier: Modifier = Modifier) {
    val navigator = rememberNavigator()
    val entryProvider = remember(navigator) { toolkitEntryProvider(navigator) }
    val topKey = navigator.state.currentStack.lastOrNull()
    val fullScreen = topKey?.let { entryProvider(it).metadata.isFullScreen() } ?: false

    val fontScale = LocalDensity.current.fontScale
    val threshold = with(LocalDensity.current) { ScrollThreshold.toPx() }
    val navCompact = remember(threshold) { NavCompactState(threshold) }
    LaunchedEffect(topKey) { navCompact.expand() }

    PvotScreenScaffold(
        modifier = modifier,
        bottomBar = {
            AnimatedVisibility(
                visible = !fullScreen,
                enter = slideInVertically(barMotion()) { it } + fadeIn(barMotion()),
                exit = slideOutVertically(barMotion()) { it } + fadeOut(barMotion()),
            ) {
                ToolkitNavBar(
                    navigator = navigator,
                    compact = navCompact.compact || fontScale >= ICONS_ONLY_FONT_SCALE,
                )
            }
        },
    ) {
        ToolkitNavDisplay(
            navigator = navigator,
            entryProvider = entryProvider,
            modifier = Modifier.fillMaxSize().nestedScroll(navCompact.connection),
        )
    }
}

/** Text size from which the selected tab's label no longer fits beside the other four. */
private const val ICONS_ONLY_FONT_SCALE = 1.3f

/** The five tabs, or the device screens while one of them is open. */
@Composable
private fun ToolkitNavBar(
    navigator: Navigator,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val device = navigator.state.openDeviceScreen
    if (device != null) {
        PvotNavBar(
            selectedTab = device.ordinal,
            onTabClick = { navigator.switchDevice(DeviceDestination.entries[it]) },
            tabs = DeviceTabs,
            modifier = modifier,
            compact = compact,
        )
    } else {
        PvotNavBar(
            selectedTab = navigator.state.selectedTab.ordinal,
            onTabClick = { navigator.selectTab(ToolkitDestination.entries[it]) },
            tabs = MainTabs,
            modifier = modifier,
            compact = compact,
        )
    }
}

private val DeviceTabs =
    DeviceDestination.entries.map {
        PvotTabItem(it.iconRes, it.labelRes, it.contentDescriptionRes)
    }

private val MainTabs =
    ToolkitDestination.entries.map {
        PvotTabItem(it.iconRes, it.labelRes, it.contentDescriptionRes)
    }
