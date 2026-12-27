// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit.feature.deviceinfo.tests

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.prauga.pvot.designsystem.components.list.PvotListGroup
import org.prauga.toolkit.core.designsystem.component.ReadoutRow
import org.prauga.toolkit.core.designsystem.component.TabScreen
import org.prauga.toolkit.feature.deviceinfo.R

@Composable
internal fun TestsScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    TabScreen(
        title = stringResource(R.string.tests_title),
        modifier = modifier,
        onBack = onBack,
    ) {
        item(key = "intro") {
            Text(
                text = stringResource(R.string.tests_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item(key = "tests") {
            PvotListGroup {
                DeviceTest.entries.forEach { test ->
                    item {
                        ReadoutRow(
                            label = stringResource(test.labelRes),
                            value = stringResource(R.string.tests_not_run),
                        )
                    }
                }
            }
        }
    }
}
