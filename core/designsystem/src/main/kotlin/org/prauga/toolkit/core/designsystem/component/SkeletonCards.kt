// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit.core.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.prauga.pvot.designsystem.components.PvotSkeleton
import com.prauga.pvot.designsystem.theme.PvotShapes

/** Card-shaped placeholders for content still loading. */
fun LazyListScope.skeletonCards(count: Int, height: Dp) {
    items(count = count, key = { "skeleton-$it" }) {
        PvotSkeleton(modifier = Modifier.fillMaxWidth().height(height), shape = PvotShapes.Card)
    }
}
