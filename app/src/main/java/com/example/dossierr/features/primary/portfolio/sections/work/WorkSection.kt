package com.example.dossierr.features.primary.portfolio.sections.work

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dossierr.domain.model.WorkItem
import com.example.dossierr.features.primary.portfolio.components.PortfolioSection

// =============================================================================
// Design Tokens
// =============================================================================
private val PureWhite = Color(0xFFFFFFFF)
private val DarkText = Color(0xFF0F172A)
private val MutedText = Color(0xFF64748B)
private val LightBorder = Color(0xFFE2E8F0)

private val DarkAquaPrimary = Color(0xFF003554)
private val DarkAquaSecondary = Color(0xFF006494)
private val DarkAquaAccent = Color(0xFF00A8E8)

private val DarkAquaGradient = Brush.horizontalGradient(
    colors = listOf(
        DarkAquaPrimary,
        DarkAquaSecondary,
        DarkAquaAccent
    )
)

@Composable
fun WorkSection(
    workItems: List<WorkItem>,
    onAddWorkClick: () -> Unit,
    onWorkItemClick: (WorkItem) -> Unit,
    onLikeClick: (WorkItem) -> Unit,
    onRepositoryClick: (WorkItem) -> Unit,
    onExternalLinkClick: (WorkItem) -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Impact✨"
) {
    val visibleWorkItems = workItems
        .filter { it.isPublic }
        .sortedWith(
            compareByDescending<WorkItem> { it.isPinned }
                .thenBy { it.displayOrder }
        )

    PortfolioSection(
        title = title,
        modifier = modifier.fillMaxWidth(),
        action = {
            if (visibleWorkItems.isNotEmpty()) {
                TextButton(onClick = onAddWorkClick) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Add $title",
                        tint = DarkAquaSecondary
                    )
                    Text(
                        text = "Add",
                        color = DarkAquaSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    ) {
        if (visibleWorkItems.isEmpty()) {
            WorkEmptyState(
                title = title,
                onAddWorkClick = onAddWorkClick
            )
        } else {
            AdaptiveWorkItemsLayout(
                workItems = visibleWorkItems,
                onWorkItemClick = onWorkItemClick,
                onLikeClick = onLikeClick,
                onRepositoryClick = onRepositoryClick,
                onExternalLinkClick = onExternalLinkClick
            )
        }
    }
}

// =============================================================================
// Dynamic Adaptive Layout
// =============================================================================
@Composable
private fun AdaptiveWorkItemsLayout(
    workItems: List<WorkItem>,
    onWorkItemClick: (WorkItem) -> Unit,
    onLikeClick: (WorkItem) -> Unit,
    onRepositoryClick: (WorkItem) -> Unit,
    onExternalLinkClick: (WorkItem) -> Unit
) {
    val count = workItems.size

    when {
        // Condition 1: <= 2 Projects -> Vertical Stacking
        count <= 2 -> {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                workItems.forEach { workItem ->
                    WorkCardRenderer(
                        workItem = workItem,
                        onWorkItemClick = onWorkItemClick,
                        onLikeClick = onLikeClick,
                        onRepositoryClick = onRepositoryClick,
                        onExternalLinkClick = onExternalLinkClick
                    )
                }
            }
        }

        // Condition 2: 3–4 Projects -> 2 Alternating Horizontal Scroll Rows
        count in 3..4 -> {
            val line1 = workItems.filterIndexed { index, _ -> index % 2 == 0 }
            val line2 = workItems.filterIndexed { index, _ -> index % 2 != 0 }

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                HorizontalCardRow(
                    items = line1,
                    onWorkItemClick = onWorkItemClick,
                    onLikeClick = onLikeClick,
                    onRepositoryClick = onRepositoryClick,
                    onExternalLinkClick = onExternalLinkClick
                )

                if (line2.isNotEmpty()) {
                    HorizontalCardRow(
                        items = line2,
                        onWorkItemClick = onWorkItemClick,
                        onLikeClick = onLikeClick,
                        onRepositoryClick = onRepositoryClick,
                        onExternalLinkClick = onExternalLinkClick
                    )
                }
            }
        }

        // Condition 3: 5+ Projects -> First 3 in Line 1, remaining in Line 2
        else -> {
            val line1 = workItems.take(3)
            val line2 = workItems.drop(3)

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                HorizontalCardRow(
                    items = line1,
                    onWorkItemClick = onWorkItemClick,
                    onLikeClick = onLikeClick,
                    onRepositoryClick = onRepositoryClick,
                    onExternalLinkClick = onExternalLinkClick
                )

                HorizontalCardRow(
                    items = line2,
                    onWorkItemClick = onWorkItemClick,
                    onLikeClick = onLikeClick,
                    onRepositoryClick = onRepositoryClick,
                    onExternalLinkClick = onExternalLinkClick
                )
            }
        }
    }
}

@Composable
private fun HorizontalCardRow(
    items: List<WorkItem>,
    onWorkItemClick: (WorkItem) -> Unit,
    onLikeClick: (WorkItem) -> Unit,
    onRepositoryClick: (WorkItem) -> Unit,
    onExternalLinkClick: (WorkItem) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items.forEach { workItem ->
            WorkCardRenderer(
                workItem = workItem,
                onWorkItemClick = onWorkItemClick,
                onLikeClick = onLikeClick,
                onRepositoryClick = onRepositoryClick,
                onExternalLinkClick = onExternalLinkClick,
                modifier = Modifier.width(300.dp)
            )
        }
    }
}

// =============================================================================
// Empty Work State Composable
// =============================================================================
@Composable
private fun WorkEmptyState(
    title: String,
    onAddWorkClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(PureWhite)
            .border(1.dp, LightBorder, RoundedCornerShape(20.dp))
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0F7FA).copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.FolderSpecial,
                    contentDescription = null,
                    tint = DarkAquaSecondary,
                    modifier = Modifier.size(30.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "No $title added yet",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp
                ),
                color = DarkText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Showcase your best $title to highlight your technical skills and real-world achievements.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                ),
                color = MutedText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(50.dp),
                        ambientColor = DarkAquaPrimary.copy(alpha = 0.35f),
                        spotColor = DarkAquaSecondary.copy(alpha = 0.45f)
                    )
                    .clip(RoundedCornerShape(50.dp))
                    .background(DarkAquaGradient)
                    .clickable { onAddWorkClick() }
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add $title",
                        tint = PureWhite,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "Add $title",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ),
                        color = PureWhite
                    )
                }
            }
        }
    }
}