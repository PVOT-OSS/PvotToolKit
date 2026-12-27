// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.prauga.pvot.coreui.PvotSectionHeader
import com.prauga.pvot.designsystem.components.PvotCard
import com.prauga.pvot.designsystem.components.list.PvotListGroupDefaults
import com.prauga.pvot.designsystem.theme.PvotSpacing

private val CardRadius = 16.dp

/**
 * Rows drawn as one `PvotListGroup` card but composed as they scroll into view, for groups too long
 * to compose at once. The list around them needs no spacing between its items.
 */
fun <T> LazyListScope.cardRows(
    items: List<T>,
    key: (Int, T) -> Any,
    row: @Composable (T) -> Unit,
) {
    itemsIndexed(items = items, key = key, contentType = { _, _ -> "card-row" }) { index, item ->
        PvotCard(
            modifier = Modifier.fillMaxWidth(),
            shape = segmentShape(first = index == 0, last = index == items.lastIndex),
        ) {
            if (index > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = PvotListGroupDefaults.DividerInset),
                    thickness = PvotListGroupDefaults.DividerThickness,
                    color = PvotListGroupDefaults.colors().dividerColor,
                )
            }
            Box(
                Modifier.padding(
                    start = PvotSpacing.XS,
                    top = if (index == 0) PvotSpacing.XS else 0.dp,
                    end = PvotSpacing.XS,
                    bottom = if (index == items.lastIndex) PvotSpacing.XS else 0.dp,
                )
            ) {
                row(item)
            }
        }
    }
}

/** The title over a group of [cardRows]. */
@Composable
fun CardRowsTitle(title: String, modifier: Modifier = Modifier) {
    PvotSectionHeader(
        title = title,
        modifier = modifier.padding(top = PvotSpacing.L, bottom = PvotSpacing.S),
    )
}

private fun segmentShape(first: Boolean, last: Boolean): Shape {
    val top = if (first) CardRadius else 0.dp
    val bottom = if (last) CardRadius else 0.dp
    return RoundedCornerShape(
        topStart = top,
        topEnd = top,
        bottomStart = bottom,
        bottomEnd = bottom,
    )
}
