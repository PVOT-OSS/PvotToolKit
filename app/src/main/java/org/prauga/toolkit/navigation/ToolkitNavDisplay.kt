// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.get
import androidx.navigation3.scene.Scene
import androidx.navigation3.ui.NavDisplay
import com.prauga.pvot.designsystem.motion.PvotDurations
import com.prauga.pvot.designsystem.motion.PvotPageTransitions
import org.prauga.toolkit.feature.builds.navigation.buildsEntry
import org.prauga.toolkit.feature.deviceinfo.navigation.DeviceInfoRoute
import org.prauga.toolkit.feature.deviceinfo.navigation.deviceEntries
import org.prauga.toolkit.feature.devices.navigation.DevicesRoute
import org.prauga.toolkit.feature.devices.navigation.devicesEntry
import org.prauga.toolkit.feature.discover.navigation.discoverEntry
import org.prauga.toolkit.feature.licenses.navigation.LicensesRoute
import org.prauga.toolkit.feature.licenses.navigation.licensesEntry
import org.prauga.toolkit.feature.monitor.navigation.CpuDetailRoute
import org.prauga.toolkit.feature.monitor.navigation.MonitorRoute
import org.prauga.toolkit.feature.monitor.navigation.cpuDetailEntry
import org.prauga.toolkit.feature.monitor.navigation.monitorEntry
import org.prauga.toolkit.feature.more.navigation.moreEntry
import org.prauga.toolkit.feature.news.navigation.NewsRoute
import org.prauga.toolkit.feature.news.navigation.newsEntry
import org.prauga.toolkit.feature.tune.navigation.tuneEntry

internal fun toolkitEntryProvider(navigator: Navigator): (NavKey) -> NavEntry<NavKey> =
    entryProvider {
        discoverEntry(
            onOpenDevice = { navigator.navigate(DeviceInfoRoute) },
            onOpenMonitoring = { navigator.navigate(MonitorRoute) },
            onOpenNews = { navigator.navigate(NewsRoute) },
        )
        deviceEntries(onBack = navigator::goBack)
        tuneEntry()
        monitorEntry(onOpenCpuDetail = { navigator.navigate(CpuDetailRoute) })
        cpuDetailEntry(onBack = navigator::goBack)
        buildsEntry()
        moreEntry(
            onOpenDevices = { navigator.navigate(DevicesRoute) },
            onOpenNews = { navigator.navigate(NewsRoute) },
            onOpenLicenses = { navigator.navigate(LicensesRoute) },
        )
        newsEntry(onBack = navigator::goBack)
        devicesEntry(onBack = navigator::goBack)
        licensesEntry(onBack = navigator::goBack)
    }

@Composable
internal fun ToolkitNavDisplay(
    navigator: Navigator,
    entryProvider: (NavKey) -> NavEntry<NavKey>,
    modifier: Modifier = Modifier,
) {
    NavDisplay(
        entries = navigator.state.toDecoratedEntries(entryProvider),
        modifier = modifier,
        onBack = navigator::goBack,
        transitionSpec = {
            if (betweenSiblings()) siblingFade() else PvotPageTransitions.push()
        },
        popTransitionSpec = {
            if (betweenSiblings()) siblingFade() else PvotPageTransitions.pop()
        },
        predictivePopTransitionSpec = {
            if (betweenSiblings()) siblingFade() else PvotPageTransitions.pop()
        },
    )
}

private fun siblingFade(): ContentTransform =
    fadeIn(tween(PvotDurations.Short)) togetherWith fadeOut(tween(PvotDurations.Short))

/** Whether both screens are on the nav bar now shown, so neither is above the other. */
private fun AnimatedContentTransitionScope<Scene<NavKey>>.betweenSiblings(): Boolean {
    val from = initialState.navBarGroup()
    return from != null && from == targetState.navBarGroup()
}

private fun Scene<NavKey>.navBarGroup(): NavBarGroup? =
    entries.lastOrNull()?.metadata?.get(NavBarGroupKey)
