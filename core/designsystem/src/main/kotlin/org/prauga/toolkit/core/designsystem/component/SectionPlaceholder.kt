// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.prauga.pvot.coreui.PvotEmptyContent
import com.prauga.pvot.designsystem.components.PvotScreenDefaults
import com.prauga.pvot.designsystem.components.PvotScreenScaffold
import com.prauga.pvot.designsystem.navigation.PvotTopBar
import com.prauga.pvot.designsystem.theme.PvotAppTheme
import org.prauga.toolkit.core.designsystem.R

/** A screen whose feature is not built yet, saying what will live there. */
@Composable
fun SectionPlaceholder(
    title: String,
    description: String,
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    PvotScreenScaffold(
        modifier = modifier,
        topBar = { PvotTopBar(title = title, onBack = onBack) },
    ) { padding ->
        Box(
            modifier =
                Modifier.fillMaxSize()
                    .padding(
                        PvotScreenDefaults.contentPadding(top = padding.calculateTopPadding())
                    ),
            contentAlignment = Alignment.Center,
        ) {
            PvotEmptyContent(
                message = description,
                icon = { Icon(painterResource(iconRes), contentDescription = null) },
            )
        }
    }
}

@Preview
@Composable
private fun SectionPlaceholderPreview() {
    PvotAppTheme {
        SectionPlaceholder(
            title = "Title",
            description = "One line saying what will live here.",
            iconRes = R.drawable.ic_tab_builds,
        )
    }
}
