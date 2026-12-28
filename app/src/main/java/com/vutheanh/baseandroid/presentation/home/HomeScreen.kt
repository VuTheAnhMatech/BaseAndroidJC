package com.vutheanh.baseandroid.presentation.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vutheanh.baseandroid.R
import com.vutheanh.baseandroid.domain.model.HomePost
import com.vutheanh.baseandroid.presentation.common.CollectEffects
import com.vutheanh.baseandroid.presentation.theme.BaseTheme

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenPost: (Int) -> Unit,
    onOpenSettings: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            is HomeEffect.ShowMessage -> snackbarHostState.showSnackbar(resources.getString(effect.messageRes))
        }
    }
    HomeContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onReload = viewModel::reload,
        onOpenPost = onOpenPost,
        onOpenSettings = onOpenSettings
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeContent(
    state: HomeUiState,
    snackbarHostState: SnackbarHostState,
    onReload: () -> Unit,
    onOpenPost: (Int) -> Unit,
    onOpenSettings: () -> Unit
) {
    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.home_title),
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f).semantics { heading() }
                )
                TextButton(onClick = onOpenSettings) {
                    Text(stringResource(R.string.settings_title))
                }
            }
            when (state) {
                HomeUiState.Loading -> {
                    val loadingLabel = stringResource(R.string.home_loading)
                    CircularProgressIndicator(Modifier.semantics { contentDescription = loadingLabel })
                }
                is HomeUiState.Error -> {
                    Text(stringResource(state.messageRes))
                    Button(onClick = onReload) {
                        Text(stringResource(R.string.common_retry))
                    }
                }
                is HomeUiState.Content -> PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = onReload,
                    modifier = Modifier.fillMaxSize()
                ) {
                    PostList(state = state, onOpenPost = onOpenPost)
                }
            }
        }
    }
}

@Composable
private fun PostList(state: HomeUiState.Content, onOpenPost: (Int) -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (state.isFromCache) {
            item {
                Text(
                    text = stringResource(R.string.home_offline_notice),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (state.posts.isEmpty()) {
            item { Text(stringResource(R.string.home_empty)) }
        }
        items(state.posts, key = { it.id }) { post ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenPost(post.id) }
                    .padding(vertical = 4.dp)
            ) {
                Text(post.title, style = MaterialTheme.typography.titleMedium)
                Text(post.body, style = MaterialTheme.typography.bodyMedium, maxLines = 2)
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
            snackbarHostState = remember { SnackbarHostState() },
            onReload = {},
            onOpenPost = {},
            onOpenSettings = {}
        )
    }
}
