package com.example.dossierr.features.primary.home

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.dossierr.domain.model.PublicUserSummary
import com.example.dossierr.domain.model.WorkItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private fun categoryIcon(category: String): String = when (category) {
    "Software Engineers" -> "⌘"
    "Designers" -> "✦"
    "Journalists" -> "▤"
    "Researchers" -> "⌕"
    "Data Scientists" -> "▥"
    else -> "◈"
}

private val professionalCategories = listOf(
    "Software Engineers", "Designers", "Journalists",
    "Researchers", "Data Scientists", "Product Managers"
)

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
        contentPadding = PaddingValues(start = 0.dp, end = 0.dp, top = 0.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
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
                WorkFeedCard(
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

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun projectOwnerName(project: HomeProjectUiModel, currentUserFullName: String?): String =
    project.owner?.fullName?.trim()?.takeIf(String::isNotEmpty)
        ?: project.owner?.username?.trim()?.takeIf(String::isNotEmpty)
        ?: currentUserFullName?.trim()?.takeIf(String::isNotEmpty)
        ?: "Dossierr member"

@Composable
private fun FeaturedWorkCard(project: HomeProjectUiModel, currentUserFullName: String?, onClick: () -> Unit) {
    Card(
        modifier = Modifier.size(width = 260.dp, height = 154.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.fillMaxSize()) {
            if (!project.work.workImage.isNullOrBlank()) {
                AsyncImage(
                    model = project.work.workImage,
                    contentDescription = project.work.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(84.dp)
                )
            } else {
                Box(Modifier.fillMaxWidth().height(84.dp).background(MaterialTheme.colorScheme.primaryContainer))
            }
            Column(Modifier.padding(horizontal = 12.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(project.work.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Avatar(
                        url = project.portfolioProfileImageUrl?.takeIf(String::isNotBlank) ?: project.owner?.avatarUrl,
                        name = project.owner?.fullName.orEmpty(),
                        size = 22.dp
                    )
                    Text(projectOwnerName(project, currentUserFullName), modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun WorkFeedCard(
    project: HomeProjectUiModel,
    currentUserFullName: String?,
    isSaved: Boolean,
    isLiking: Boolean,
    onLike: () -> Unit,
    onComment: () -> Unit,
    onBookmark: () -> Unit,
    onShare: () -> Unit,
    onClick: () -> Unit
) {
    val work = project.work
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                Avatar(
                    url = project.portfolioProfileImageUrl?.takeIf(String::isNotBlank) ?: project.owner?.avatarUrl,
                    name = project.owner?.fullName.orEmpty(),
                    size = 44.dp
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        projectOwnerName(project, currentUserFullName),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val username = project.owner?.username.orEmpty()
                    val headline = project.owner?.headline.orEmpty()
                    Text(
                        listOfNotNull(headline.takeIf(String::isNotBlank), username.takeIf(String::isNotBlank)?.let { "@$it" })
                            .joinToString(" · ").ifBlank { "Professional" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(relativeTime(work.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            }

            Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    modifier = Modifier.size(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Outlined.Article, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(work.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    val description = work.shortDescription?.takeIf(String::isNotBlank)
                        ?: work.detailedDescription.orEmpty()
                    if (description.isNotBlank()) {
                        Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    }
                    Text(
                        work.subtitle?.takeIf(String::isNotBlank) ?: work.workType.displayName,
                        modifier = Modifier.clip(RoundedCornerShape(50.dp)).background(MaterialTheme.colorScheme.secondaryContainer).padding(horizontal = 11.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!work.workImage.isNullOrBlank()) {
                    AsyncImage(
                        model = work.workImage,
                        contentDescription = work.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(width = 112.dp, height = 96.dp).clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick)
                    )
                }
            }

            if (work.technologies.isNotEmpty()) {
                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    items(work.technologies.take(8), key = { it }) { tag ->
                        Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer) {
                            Text(tag, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(relativeTime(work.createdAt), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onLike, enabled = !isLiking) {
                    Icon(
                        if (work.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (work.isLiked) "Unlike project" else "Like project",
                        tint = if (work.isLiked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(work.totalLikes.toString(), style = MaterialTheme.typography.labelMedium)
                IconButton(onClick = onComment) {
                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comments", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(work.totalComments.toString(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onBookmark) {
                    Icon(if (isSaved) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder, contentDescription = if (isSaved) "Remove saved project" else "Save project", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Outlined.Share, contentDescription = "Share project", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun RecommendedPersonCard(
    user: PublicUserSummary,
    isSending: Boolean,
    isSent: Boolean,
    onConnect: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Avatar(user.avatarUrl, user.fullName, 46.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(user.fullName.ifBlank { "@${user.username}" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    listOfNotNull(user.username.takeIf(String::isNotBlank)?.let { "@$it" }, user.headline.takeIf(String::isNotBlank)).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Button(
                onClick = onConnect,
                enabled = !isSending && !isSent,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 13.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors()
            ) {
                if (isSending) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                else Text(if (isSent) "Sent" else "Connect")
            }
        }
    }
}

@Composable
private fun Avatar(url: String?, name: String, size: androidx.compose.ui.unit.Dp) {
    if (!url.isNullOrBlank()) {
        AsyncImage(
            model = url,
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size).clip(CircleShape)
        )
    } else {
        Surface(modifier = Modifier.size(size), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
            Box(contentAlignment = Alignment.Center) {
                Text(name.firstOrNull()?.uppercase() ?: "D", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
    }
}

@Composable
private fun ProjectDetailsDialog(project: HomeProjectUiModel, onDismiss: () -> Unit) {
    val work = project.work
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(work.title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(work.detailedDescription?.takeIf(String::isNotBlank) ?: work.shortDescription.orEmpty())
                if (work.technologies.isNotEmpty()) Text(work.technologies.joinToString(" · "), color = MaterialTheme.colorScheme.primary)
                if (!work.workLink.isNullOrBlank()) {
                    val context = LocalContext.current
                    TextButton(onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(work.workLink)))
                        }
                    }) {
                        Icon(Icons.Outlined.OpenInNew, contentDescription = null)
                        Text(work.workLinkTitle?.ifBlank { "View work" } ?: "View work")
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
private fun FeedbackCard(message: String, actionLabel: String?, onAction: () -> Unit) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (actionLabel != null) TextButton(onClick = onAction) { Text(actionLabel) }
        }
    }
}

@Composable
private fun ProjectCommentsDialog(
    project: HomeProjectUiModel,
    comments: List<HomeCommentUiModel>,
    isLoading: Boolean,
    isPosting: Boolean,
    errorMessage: String?,
    onSend: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var draft by remember(project.work.id) { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Comments · ${project.work.totalComments}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when {
                    isLoading -> Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    comments.isEmpty() -> Text(
                        "No comments yet. Start the conversation.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    else -> androidx.compose.foundation.lazy.LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(250.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(comments, key = { it.comment.id }) { item ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    item.author?.fullName?.ifBlank { item.author.username } ?: "Dossierr member",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(item.comment.body, style = MaterialTheme.typography.bodyMedium)
                                Text(relativeTime(item.comment.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                errorMessage?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it.take(2000) },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Write a comment") },
                        maxLines = 3,
                        shape = RoundedCornerShape(14.dp)
                    )
                    IconButton(
                        onClick = {
                            val value = draft.trim()
                            if (value.isNotEmpty() && !isPosting) {
                                onSend(value)
                                draft = ""
                            }
                        },
                        enabled = draft.isNotBlank() && !isPosting
                    ) {
                        if (isPosting) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        else Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Post comment", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

private fun relativeTime(createdAt: String): String {
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSSSSSX",
        "yyyy-MM-dd'T'HH:mm:ss.SSSX",
        "yyyy-MM-dd'T'HH:mm:ssX"
    )
    val publishedAt = patterns.firstNotNullOfOrNull { pattern ->
        runCatching {
            SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
                isLenient = false
            }.parse(createdAt)?.time
        }.getOrNull()
    } ?: return "Recently"
    val seconds = ((Date().time - publishedAt) / 1000L).coerceAtLeast(0L)
    return when {
        seconds < 60 -> "Just now"
        seconds < 3_600 -> "${seconds / 60} min ago"
        seconds < 86_400 -> "${seconds / 3_600} hr ago"
        seconds < 604_800 -> {
            val days = seconds / 86_400
            "$days day${if (days == 1L) "" else "s"} ago"
        }
        else -> "${seconds / 604_800} wk ago"
    }
}
