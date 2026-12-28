package com.vutheanh.baseandroid.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vutheanh.baseandroid.R
import com.vutheanh.baseandroid.domain.model.HomePost
import com.vutheanh.baseandroid.presentation.theme.BaseTheme

@Composable
fun HomeScreen(viewModel: HomeViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(state = state, onRetry = viewModel::reload)
}

@Composable
private fun HomeContent(state: HomeUiState, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.home_title),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() }
        )
        when (state) {
            HomeUiState.Loading -> {
                val loadingLabel = stringResource(R.string.home_loading)
                CircularProgressIndicator(Modifier.semantics { contentDescription = loadingLabel })
            }
            is HomeUiState.Error -> {
                Text(stringResource(state.messageRes))
                Button(onClick = onRetry) {
                    Text(stringResource(R.string.common_retry))
                }
            }
            is HomeUiState.Content -> {
                if (state.isFromCache) {
                    Text(
                        text = stringResource(R.string.home_offline_notice),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (state.posts.isEmpty()) {
                    Text(stringResource(R.string.home_empty))
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.posts, key = { it.id }) { post ->
                            Column {
                                Text(post.title, style = MaterialTheme.typography.titleMedium)
                                Text(post.body, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeContentPreview() {
    BaseTheme {
        HomeContent(
            state = HomeUiState.Content(listOf(HomePost(1, "Title", "Body")), isFromCache = true),
            onRetry = {}
        )
    }
}
