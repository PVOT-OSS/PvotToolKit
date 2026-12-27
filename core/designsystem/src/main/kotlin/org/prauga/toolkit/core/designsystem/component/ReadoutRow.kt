// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit.core.designsystem.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.prauga.pvot.designsystem.components.list.PvotListGroup
import com.prauga.pvot.designsystem.components.list.PvotListRow
import com.prauga.pvot.designsystem.theme.PvotAppTheme

private const val INLINE_VALUE_LIMIT = 24

/** A label with its value at the end of the row, or under the label when the value is long. */
@Composable
fun ReadoutRow(label: String, value: String, modifier: Modifier = Modifier) {
    val inline = value.length <= INLINE_VALUE_LIMIT && '\n' !in value
    PvotListRow(
        title = { Text(label) },
        modifier = modifier.semantics(mergeDescendants = true) {},
        supportingText = if (inline) null else ({ Text(value) }),
        trailing =
            if (inline) {
                {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.End,
                    )
                }
            } else {
                null
            },
    )
}

@Preview
@Composable
private fun ReadoutRowPreview() {
    PvotAppTheme {
        PvotListGroup(title = "System") {
            item { ReadoutRow(label = "Release", value = "17") }
            item { ReadoutRow(label = "Kernel", value = "4.19.325-cip135-st19-perf-ga5558927fe07") }
        }
    }
}
