// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit.feature.deviceinfo.hardware

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prauga.pvot.designsystem.components.PvotScreen
import com.prauga.pvot.designsystem.components.PvotScreenDefaults
import com.prauga.pvot.designsystem.components.PvotScreenScaffold
import com.prauga.pvot.designsystem.components.PvotTabRow
import com.prauga.pvot.designsystem.navigation.PvotTopBar
import com.prauga.pvot.designsystem.theme.PvotSpacing
import org.prauga.toolkit.core.designsystem.component.CardRowsTitle
import org.prauga.toolkit.core.designsystem.component.ReadoutRow
import org.prauga.toolkit.core.designsystem.component.cardRows
import org.prauga.toolkit.core.designsystem.component.skeletonCards
import org.prauga.toolkit.core.designsystem.format.rememberUnitFormatter
import org.prauga.toolkit.feature.deviceinfo.R

private const val SKELETON_CARDS = 4
private val SkeletonHeight = 120.dp

@Composable
internal fun DeviceInfoScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DeviceInfoViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    DeviceInfoContent(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
private fun DeviceInfoContent(
    state: DeviceInfoUiState,
    onEvent: (DeviceInfoEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ready = state as? DeviceInfoUiState.Ready
    PvotScreenScaffold(
        modifier = modifier,
        topBar = {
            Column(Modifier.background(MaterialTheme.colorScheme.background)) {
                PvotTopBar(
                    title = ready?.deviceName ?: stringResource(R.string.device_info_title),
                    onBack = onBack,
                    backdrop = null,
                    inlineTitle = true,
                )
                PvotTabRow(
                    tabs = DeviceInfoTab.entries.map { stringResource(it.labelRes) },
                    selectedIndex = ready?.tab?.ordinal ?: 0,
                    onSelect = { onEvent(DeviceInfoEvent.TabSelected(DeviceInfoTab.entries[it])) },
                    scrollable = true,
                )
            }
        },
    ) { padding ->
        val contentPadding =
            PvotScreenDefaults.contentPadding(top = padding.calculateTopPadding() + PvotSpacing.L)
        if (ready == null) {
            PvotScreen(contentPadding = contentPadding) {
                skeletonCards(count = SKELETON_CARDS, height = SkeletonHeight)
            }
        } else {
            Sections(state = ready, contentPadding = contentPadding)
        }
    }
}

@Composable
private fun Sections(state: DeviceInfoUiState.Ready, contentPadding: PaddingValues) {
    val resources = LocalResources.current
    val format = rememberUnitFormatter()
    // Each tab has its own list, so it opens at its top and keeps its place on rotation.
    val listState = key(state.tab) { rememberLazyListState() }

    PvotScreen(
        state = listState,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(0.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        state.sections.forEachIndexed { index, section ->
            if (state.sections.size > 1) {
                item(key = "$index#title") {
                    CardRowsTitle(section.title.resolve(resources, format))
                }
            }
            cardRows(items = section.lines, key = { _, line -> "$index#${line.label}" }) { line ->
                ReadoutRow(
                    label = stringResource(line.label),
                    value = line.value.resolve(resources, format),
                )
            }
        }
    }
}
