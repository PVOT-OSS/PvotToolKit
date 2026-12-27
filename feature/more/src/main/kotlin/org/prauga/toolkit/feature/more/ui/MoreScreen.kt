// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit.feature.more.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prauga.pvot.designsystem.components.PvotChoiceSheet
import com.prauga.pvot.designsystem.components.list.PvotListGroup
import com.prauga.pvot.designsystem.components.list.PvotPreferenceRow
import com.prauga.pvot.designsystem.components.list.PvotSwitchRow
import com.prauga.pvot.designsystem.theme.PvotAppTheme
import org.prauga.toolkit.core.designsystem.component.ReadoutRow
import org.prauga.toolkit.core.designsystem.component.TabScreen
import org.prauga.toolkit.core.designsystem.link.openArticle
import org.prauga.toolkit.core.model.AppVersion
import org.prauga.toolkit.core.model.LinkItem
import org.prauga.toolkit.core.model.LinkSection
import org.prauga.toolkit.core.model.ThemePreference
import org.prauga.toolkit.feature.more.R

@Composable
internal fun MoreScreen(
    onOpenDevices: () -> Unit,
    onOpenNews: () -> Unit,
    onOpenLicenses: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MoreViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val toolbarColor = MaterialTheme.colorScheme.surface.toArgb()
    val openDevices by rememberUpdatedState(onOpenDevices)
    val openNews by rememberUpdatedState(onOpenNews)
    val openLicenses by rememberUpdatedState(onOpenLicenses)
    val currentToolbarColor by rememberUpdatedState(toolbarColor)

    val notificationPermission =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            viewModel.onEvent(MoreEvent.NotificationPermissionResult(granted))
        }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                MoreEffect.RequestNotificationPermission ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                MoreEffect.OpenDevices -> openDevices()
                MoreEffect.OpenNews -> openNews()
                MoreEffect.OpenLicenses -> openLicenses()
                is MoreEffect.OpenLink -> context.openArticle(effect.url, currentToolbarColor)
            }
        }
    }

    MoreContent(state = state, onEvent = viewModel::onEvent, modifier = modifier)
}

@Composable
private fun MoreContent(
    state: MoreUiState,
    onEvent: (MoreEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var choosingTheme by rememberSaveable { mutableStateOf(false) }

    TabScreen(title = stringResource(R.string.more_title), modifier = modifier) {
        item(key = "browse") { BrowseGroup(onEvent) }
        item(key = "app") {
            AppGroup(state = state, onEvent = onEvent, onChooseTheme = { choosingTheme = true })
        }
        items(items = state.sections, key = { it.id }) { section ->
            LinkGroup(section = section, onLinkClick = { onEvent(MoreEvent.LinkClicked(it)) })
        }
        item(key = "about") {
            AboutGroup(
                appVersion = state.appVersion,
                onOpenLicenses = { onEvent(MoreEvent.LicensesClicked) },
            )
        }
    }

    PvotChoiceSheet(
        visible = choosingTheme,
        title = stringResource(R.string.more_theme),
        entries = ThemePreference.entries.map { stringResource(it.labelRes()) },
        selected = state.theme.ordinal,
        onDismiss = { choosingTheme = false },
        onSelect = { index ->
            onEvent(MoreEvent.ThemeSelected(ThemePreference.entries[index]))
            choosingTheme = false
        },
    )
}

@Composable
private fun BrowseGroup(onEvent: (MoreEvent) -> Unit) {
    PvotListGroup(title = stringResource(R.string.more_browse)) {
        item {
            PvotPreferenceRow(
                title = stringResource(R.string.more_browse_devices),
                onClick = { onEvent(MoreEvent.DevicesClicked) },
                summary = stringResource(R.string.more_browse_devices_description),
            )
        }
        item {
            PvotPreferenceRow(
                title = stringResource(R.string.more_browse_news),
                onClick = { onEvent(MoreEvent.NewsClicked) },
                summary = stringResource(R.string.more_browse_news_description),
            )
        }
    }
}

@Composable
private fun AppGroup(
    state: MoreUiState,
    onEvent: (MoreEvent) -> Unit,
    onChooseTheme: () -> Unit,
) {
    PvotListGroup(title = stringResource(R.string.more_settings)) {
        item {
            PvotPreferenceRow(
                title = stringResource(R.string.more_theme),
                onClick = onChooseTheme,
                value = stringResource(state.theme.labelRes()),
                showChevron = false,
            )
        }
        item {
            PvotSwitchRow(
                title = stringResource(R.string.more_battery_toggle),
                checked = state.batteryMonitorEnabled,
                onCheckedChange = { onEvent(MoreEvent.BatteryMonitorToggled(it)) },
                summary = stringResource(R.string.more_battery_description),
            )
        }
    }
}

@Composable
private fun LinkGroup(section: LinkSection, onLinkClick: (LinkItem) -> Unit) {
    PvotListGroup(title = section.title) {
        section.items.forEach { link ->
            item {
                PvotPreferenceRow(
                    title = link.label,
                    onClick = { onLinkClick(link) },
                    summary = link.description,
                    value = stringResource(R.string.more_soon).takeIf { link.soon },
                    showChevron = link.openable,
                    enabled = link.openable,
                )
            }
        }
    }
}

@Composable
private fun AboutGroup(appVersion: AppVersion, onOpenLicenses: () -> Unit) {
    PvotListGroup(title = stringResource(R.string.more_about)) {
        item {
            ReadoutRow(
                label = stringResource(R.string.more_about_version),
                value =
                    stringResource(
                        R.string.more_about_version_format,
                        appVersion.name,
                        appVersion.code,
                    ),
            )
        }
        item {
            PvotPreferenceRow(
                title = stringResource(R.string.more_about_licenses),
                onClick = onOpenLicenses,
                summary = stringResource(R.string.more_about_licenses_description),
            )
        }
    }
}

private fun ThemePreference.labelRes(): Int =
    when (this) {
        ThemePreference.SYSTEM -> R.string.more_theme_system
        ThemePreference.LIGHT -> R.string.more_theme_light
        ThemePreference.DARK -> R.string.more_theme_dark
    }

@Preview
@Composable
private fun MorePreview() {
    PvotAppTheme {
        MoreContent(
            state = MoreUiState(appVersion = AppVersion(name = "0.1.0", code = 100)),
            onEvent = {},
        )
    }
}
