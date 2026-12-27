// SPDX-FileCopyrightText: 2026 Saalim Quadri <danascape@gmail.com>
// SPDX-License-Identifier: Apache-2.0

package org.prauga.toolkit.feature.news.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prauga.pvot.coreui.PvotEmptyContent
import com.prauga.pvot.coreui.PvotErrorContent
import com.prauga.pvot.designsystem.components.PvotStatus
import com.prauga.pvot.designsystem.components.PvotStatusDot
import com.prauga.pvot.designsystem.components.PvotSubScreen
import com.prauga.pvot.designsystem.theme.PvotAppTheme
import com.prauga.pvot.designsystem.theme.PvotSpacing
import java.time.LocalDate
import org.prauga.toolkit.core.common.LoadError
import org.prauga.toolkit.core.designsystem.component.skeletonCards
import org.prauga.toolkit.core.designsystem.link.openArticle
import org.prauga.toolkit.core.model.NewsPost
import org.prauga.toolkit.feature.news.R

private const val SKELETON_CARDS = 4
private const val MESSAGE_HEIGHT_FRACTION = 0.7f
private val SkeletonHeight = 160.dp

@Composable
internal fun NewsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NewsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val toolbarColor by rememberUpdatedState(MaterialTheme.colorScheme.surface.toArgb())

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is NewsEffect.OpenArticle -> context.openArticle(effect.url, toolbarColor)
            }
        }
    }

    NewsContent(
        state = state,
        onBack = onBack,
        onPostClick = { post -> viewModel.onEvent(NewsEvent.ArticleClicked(post.url)) },
        onRetry = { viewModel.onEvent(NewsEvent.Retry) },
        modifier = modifier,
    )
}

@Composable
private fun NewsContent(
    state: NewsUiState,
    onBack: () -> Unit,
    onPostClick: (NewsPost) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PvotSubScreen(
        title = stringResource(R.string.news_title),
        onBack = onBack,
        modifier = modifier,
    ) {
        when (state) {
            NewsUiState.Loading -> skeletonCards(count = SKELETON_CARDS, height = SkeletonHeight)
            NewsUiState.Empty ->
                centered { PvotEmptyContent(message = stringResource(R.string.news_empty)) }
            is NewsUiState.Failed ->
                centered { LoadFailure(error = state.error, onRetry = onRetry) }
            is NewsUiState.Ready -> posts(state, onPostClick)
        }
    }
}

/** Only the newest post carries its cover, matching the website. */
private fun LazyListScope.posts(state: NewsUiState.Ready, onPostClick: (NewsPost) -> Unit) {
    if (state.stale) item(key = "stale") { OfflineNotice() }
    itemsIndexed(items = state.posts, key = { _, post -> post.id }) { index, post ->
        NewsCard(
            post = post,
            onClick = { onPostClick(post) },
            showCover = index == 0,
            revealIndex = index,
        )
    }
}

private fun LazyListScope.centered(content: @Composable () -> Unit) {
    item(key = "message") {
        Box(
            modifier = Modifier.fillMaxWidth().fillParentMaxHeight(MESSAGE_HEIGHT_FRACTION),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

@Composable
private fun OfflineNotice() {
    Row(
        horizontalArrangement = Arrangement.spacedBy(PvotSpacing.S),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PvotStatusDot(PvotStatus.Warning)
        Text(
            text = stringResource(R.string.news_offline_copy),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun LoadFailure(error: LoadError, onRetry: () -> Unit) {
    val (title, message) =
        when (error) {
            LoadError.OFFLINE -> {
                stringResource(R.string.news_error_offline_title) to
                    stringResource(R.string.news_error_offline_message)
            }

            LoadError.SERVER -> {
                stringResource(R.string.news_error_server_title) to
                    stringResource(R.string.news_error_server_message)
            }

            LoadError.MALFORMED -> {
                stringResource(R.string.news_error_malformed_title) to
                    stringResource(R.string.news_error_malformed_message)
            }
        }

    PvotErrorContent(title = title, message = message, onRetry = onRetry)
}

private val PreviewPosts =
    listOf(
        NewsPost(
            id = "2026-08-12-stormbreaker-clang-default",
            title = "StormBreaker Clang is now our default toolchain",
            date = LocalDate.parse("2026-08-12"),
            tag = "Toolchain",
            author = "Saalim Quadri",
            summary =
                "Our in-house LLVM/Clang build is back, and from here on it " +
                    "compiles every StormBreaker kernel by default.",
            coverUrl = null,
            url = "https://stormbreaker.squadri.me/news/2026-08-12-stormbreaker-clang-default/",
            readingMinutes = 2,
        ),
        NewsPost(
            id = "2026-08-11-we-are-alive",
            title = "We're alive, and we're building again",
            date = LocalDate.parse("2026-08-11"),
            tag = "Announcement",
            author = "Saalim Quadri",
            summary = "It went quiet for a while. It never went away.",
            coverUrl = null,
            url = "https://stormbreaker.squadri.me/news/2026-08-11-we-are-alive/",
            readingMinutes = 3,
        ),
    )

@Preview
@Composable
private fun NewsReadyPreview() {
    PvotAppTheme {
        NewsContent(
            state = NewsUiState.Ready(PreviewPosts, stale = false),
            onBack = {},
            onPostClick = {},
            onRetry = {},
        )
    }
}

@Preview
@Composable
private fun NewsOfflinePreview() {
    PvotAppTheme {
        NewsContent(
            state = NewsUiState.Ready(PreviewPosts, stale = true),
            onBack = {},
            onPostClick = {},
            onRetry = {},
        )
    }
}

@Preview
@Composable
private fun NewsFailedPreview() {
    PvotAppTheme {
        NewsContent(
            state = NewsUiState.Failed(LoadError.OFFLINE),
            onBack = {},
            onPostClick = {},
            onRetry = {},
        )
    }
}
