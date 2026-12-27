// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.prauga.pvot.designsystem.components.PvotScreen
import com.prauga.pvot.designsystem.components.PvotScreenDefaults
import com.prauga.pvot.designsystem.components.PvotScreenScaffold
import com.prauga.pvot.designsystem.navigation.PvotTopBar
import com.prauga.pvot.designsystem.navigation.rememberPvotTopBarCompact
import com.prauga.pvot.designsystem.theme.PvotSpacing

/** A scrolling screen shown with the nav bar: a title that folds into the top bar over a list. */
@Composable
fun TabScreen(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    state: LazyListState = rememberLazyListState(),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(PvotSpacing.L),
    content: LazyListScope.() -> Unit,
) {
    val compact = rememberPvotTopBarCompact(state)
    PvotScreenScaffold(
        modifier = modifier,
        topBar = {
            PvotTopBar(title = title, onBack = onBack, compact = compact, subtitle = subtitle)
        },
    ) { padding ->
        PvotScreen(
            state = state,
            contentPadding =
                PvotScreenDefaults.contentPadding(
                    top = padding.calculateTopPadding() + PvotSpacing.S
                ),
            verticalArrangement = verticalArrangement,
            horizontalAlignment = Alignment.Start,
            content = content,
        )
    }
}
