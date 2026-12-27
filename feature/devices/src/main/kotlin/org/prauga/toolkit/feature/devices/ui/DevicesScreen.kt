// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit.feature.devices.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.prauga.pvot.designsystem.theme.PvotAppTheme
import org.prauga.toolkit.core.designsystem.R as DesignR
import org.prauga.toolkit.core.designsystem.component.SectionPlaceholder
import org.prauga.toolkit.feature.devices.R

@Composable
internal fun DevicesScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    SectionPlaceholder(
        title = stringResource(R.string.devices_title),
        description = stringResource(R.string.devices_description),
        iconRes = DesignR.drawable.ic_tab_hardware,
        modifier = modifier,
        onBack = onBack,
    )
}

@Preview
@Composable
private fun DevicesScreenPreview() {
    PvotAppTheme { DevicesScreen(onBack = {}) }
}
