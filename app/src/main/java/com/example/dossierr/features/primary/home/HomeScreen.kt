package com.example.dossierr.features.primary.home

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.dossierr.features.primary.home.components.FeedbackCard
import com.example.dossierr.features.primary.home.components.HomeProjectCardUi
import com.example.dossierr.features.primary.home.components.ProjectCommentsDialog
import com.example.dossierr.features.primary.home.components.ProjectDetailsDialog

@Composable
fun HomeScreen(
    onScrollDirectionChange: (Boolean) -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    var selectedProject by remember { mutableStateOf<HomeProjectUiModel?>(null) }
    var commentProject by remember { mutableStateOf<HomeProjectUiModel?>(null) }
    val context = LocalContext.current

    LaunchedEffect(listState) {
        var previousOffset = 0
        snapshotFlow { listState.firstVisibleItemScrollOffset }.collect { offset ->
            onScrollDirectionChange(offset <= previousOffset)
            previousOffset = offset
        }
    }

    LaunchedEffect(listState, state.projects, state.hasMore, state.isLoadingMore) {
        snapshotFlow {
            val loadedIds = state.projects.map { "work:${it.work.id}" }.toSet()
            listState.layoutInfo.visibleItemsInfo.any { it.key in loadedIds }
        }.collect { visible ->
            if (visible && state.hasMore && !state.isLoadingMore && !state.isLoading) {
                val visibleKeys = listState.layoutInfo.visibleItemsInfo.mapNotNull { it.key as? String }
                val secondLastId = state.projects.getOrNull(state.projects.lastIndex - 1)?.work?.id
                if (secondLastId != null && "work:$secondLastId" in visibleKeys) {
                    viewModel.loadNextPage()
                }
            }
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        if (state.isLoading) {
            item(key = "initial-loader") {
                Box(Modifier.fillMaxWidth().padding(vertical = 36.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
        } else if (state.projects.isEmpty()) {
            state.errorMessage?.let { message ->
                item(key = "feed-error") {
                    FeedbackCard(message, "Try again", viewModel::retry)
                }
            }
        } else {
            items(state.projects, key = { "work:${it.work.id}" }) { project ->
                HomeProjectCardUi(
                    project = project,
                    currentUserFullName = state.currentUserFullName,
                    isSaved = project.work.id in state.savedWorkIds,
                    isLiking = project.work.id in state.busyLikeWorkIds,
                    onLike = { viewModel.toggleLike(project.work.id) },
                    onComment = { commentProject = project; viewModel.loadComments(project.work.id) },
                    onBookmark = { viewModel.toggleBookmark(project.work.id) },
                    onShare = {
                        val shareText = listOfNotNull(project.work.title, project.work.workLink).joinToString("\n")
                        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }, "Share project"))
                    },
                    onClick = { selectedProject = project }
                )
            }
            if (state.isLoadingMore) {
                item(key = "pagination-loader") {
                    Box(Modifier.fillMaxWidth().padding(18.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    }
                }
            }
            state.errorMessage?.takeIf { state.projects.isNotEmpty() }?.let { message ->
                item(key = "pagination-error") {
                    FeedbackCard(message, "Retry", viewModel::retry)
                }
            }
        }
    }

    state.actionError?.let { message ->
        AlertDialog(
            onDismissRequest = viewModel::clearActionError,
            title = { Text("Action couldn't be completed") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = viewModel::clearActionError) { Text("OK") } }
        )
    }

    selectedProject?.let { project ->
        ProjectDetailsDialog(project = project, onDismiss = { selectedProject = null })
    }
    commentProject?.let { project ->
        ProjectCommentsDialog(
            project = project,
            comments = state.commentsByWorkId[project.work.id].orEmpty(),
            isLoading = project.work.id in state.loadingCommentsFor,
            isPosting = project.work.id in state.postingCommentFor,
            errorMessage = state.commentError,
            onSend = { body -> viewModel.postComment(project.work.id, body) },
            onDismiss = { commentProject = null; viewModel.clearCommentError() }
        )
    }
}
