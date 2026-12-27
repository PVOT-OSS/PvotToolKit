// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit.feature.deviceinfo.sensors

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prauga.pvot.designsystem.components.list.PvotListRow
import com.prauga.pvot.designsystem.theme.PvotSpacing
import org.prauga.toolkit.core.designsystem.component.TabScreen
import org.prauga.toolkit.core.designsystem.component.cardRows
import org.prauga.toolkit.core.designsystem.component.skeletonCards
import org.prauga.toolkit.feature.deviceinfo.R

private const val SKELETON_ROWS = 6
private val SkeletonHeight = 72.dp

@Composable
internal fun SensorsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SensorsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SensorsContent(state = state, onBack = onBack, modifier = modifier)
}

@Composable
private fun SensorsContent(
    state: SensorsUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sensors = (state as? SensorsUiState.Ready)?.sensors
    TabScreen(
        title = stringResource(R.string.sensors_title),
        modifier = modifier,
        subtitle = sensors?.let { pluralStringResource(R.plurals.sensors_count, it.size, it.size) },
        onBack = onBack,
        verticalArrangement = Arrangement.spacedBy(if (sensors == null) PvotSpacing.M else 0.dp),
    ) {
        if (sensors == null) {
            skeletonCards(count = SKELETON_ROWS, height = SkeletonHeight)
        } else {
            cardRows(items = sensors, key = { index, sensor -> "$index#${sensor.name}" }) { sensor
                ->
                PvotListRow(
                    title = { Text(sensor.name) },
                    supportingText = {
                        Text(stringResource(R.string.sensors_subtitle, sensor.type, sensor.vendor))
                    },
                )
            }
        }
    }
}
