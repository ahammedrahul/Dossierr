package com.example.dossierr.features.primary.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.dossierr.features.primary.home.HomeProjectUiModel

@Composable
fun FeaturedWorkCard(project: HomeProjectUiModel, currentUserFullName: String?, onClick: () -> Unit) {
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
