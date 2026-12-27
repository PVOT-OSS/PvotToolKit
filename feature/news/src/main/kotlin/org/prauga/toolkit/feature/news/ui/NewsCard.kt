// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit.feature.news.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.prauga.pvot.designsystem.components.PvotCard
import com.prauga.pvot.designsystem.motion.pvotReveal
import com.prauga.pvot.designsystem.theme.PvotAppTheme
import com.prauga.pvot.designsystem.theme.PvotSpacing
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import org.prauga.toolkit.core.model.NewsPost
import org.prauga.toolkit.feature.news.R

private const val COVER_ASPECT_RATIO = 16f / 9f
private const val META_SEPARATOR = " · "

/** One post, laid out like the website's news card. */
@Composable
internal fun NewsCard(
    post: NewsPost,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showCover: Boolean = false,
    revealIndex: Int = 0,
) {
    val openLabel = stringResource(R.string.news_open_article)
    PvotCard(
        modifier =
            modifier.fillMaxWidth().pvotReveal(revealIndex).semantics {
                onClick(label = openLabel) {
                    onClick()
                    true
                }
            },
        onClick = onClick,
    ) {
        if (showCover && post.coverUrl != null) {
            AsyncImage(
                model = post.coverUrl,
                contentDescription = null,
                modifier =
                    Modifier.fillMaxWidth()
                        .aspectRatio(COVER_ASPECT_RATIO)
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                contentScale = ContentScale.Crop,
            )
        }

        Column(
            modifier = Modifier.padding(PvotSpacing.L),
            verticalArrangement = Arrangement.spacedBy(PvotSpacing.S),
        ) {
            MetaLine(post)

            Text(
                text = post.title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            post.summary?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun MetaLine(post: NewsPost) {
    val locale = LocalConfiguration.current.locales[0]
    val dateFormat =
        remember(locale) {
            DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
        }
    val readingTime =
        pluralStringResource(
            R.plurals.news_reading_time,
            post.readingMinutes,
            post.readingMinutes,
        )
    Text(
        text =
            listOfNotNull(post.tag, post.date.format(dateFormat), readingTime)
                .joinToString(META_SEPARATOR),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Preview
@Composable
private fun NewsCardPreview() {
    PvotAppTheme {
        NewsCard(
            post =
                NewsPost(
                    id = "2026-08-11-we-are-alive",
                    title = "We're alive, and we're building again",
                    date = LocalDate.of(2026, 8, 11),
                    tag = "Announcement",
                    author = "Saalim Quadri",
                    summary =
                        "It went quiet for a while. It never went away. " +
                            "New home, revived charter, and the work is moving again.",
                    coverUrl = null,
                    url = "https://stormbreaker.squadri.me/news/2026-08-11-we-are-alive/",
                    readingMinutes = 3,
                ),
            onClick = {},
            modifier = Modifier.padding(PvotSpacing.L),
        )
    }
}
