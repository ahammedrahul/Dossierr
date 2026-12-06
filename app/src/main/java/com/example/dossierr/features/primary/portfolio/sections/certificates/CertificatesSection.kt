package com.example.dossierr.features.primary.portfolio.sections.certificates

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.luminance
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.dossierr.app.navigation.LocalAppSnackbarHostState
import com.example.dossierr.domain.model.Certificate
import java.net.URI

@Composable
fun CertificatesSection(
    userId: String,
    isOwner: Boolean,
    onAddCertificateClick: (String) -> Unit,
    onEditCertificateClick: (Certificate) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CertificateViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = LocalAppSnackbarHostState.current
    var deleteTarget by remember { mutableStateOf<Certificate?>(null) }
    var previewUrl by remember { mutableStateOf<String?>(null) }
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val cardContainerColor = if (isDarkTheme) MaterialTheme.colorScheme.surface.copy(alpha = 0.85f) else Color.White
    val cardBorder = BorderStroke(1.dp, if (isDarkTheme) Color.White.copy(alpha = 0.14f) else Color(0xFFE2E8F0))

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.load(userId, force = true) }
    LaunchedEffect(userId) {
        if (userId.isNotBlank()) {
            viewModel.load(userId, force = true)
        }
    }
    LaunchedEffect(state.message) {
        state.message?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
    }
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
    }

    if (!isOwner && state.certificates.isEmpty()) {
        return
    }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.CardMembership, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text("Certificates", modifier = Modifier.weight(1f).padding(start = 8.dp), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (isOwner && state.certificates.isNotEmpty()) {
                TextButton(
                    onClick = { onAddCertificateClick(userId) },
                    enabled = !state.isSaving,
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = "Add Certificate +",
                        color = Color(0xFF00B4D8),
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        if (state.isLoading && state.certificates.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (state.certificates.isEmpty()) {
            if (isOwner) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = cardContainerColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    border = cardBorder
                ) {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CardMembership, null, modifier = Modifier.size(38.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("No certificates added yet.", modifier = Modifier.padding(top = 10.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(
                            onClick = { onAddCertificateClick(userId) },
                            modifier = Modifier.padding(top = 10.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0083B0), contentColor = Color.White)
                        ) { Text("Add your first certificate") }
                    }
                }
            }
        } else {
            state.certificates.forEach { certificate ->
                CertificateCard(
                    certificate = certificate,
                    isOwner = isOwner,
                    cardContainerColor = cardContainerColor,
                    cardBorder = cardBorder,
                    onEdit = { onEditCertificateClick(certificate) },
                    onDelete = { deleteTarget = certificate },
                    onPreview = { previewUrl = certificate.imageDisplayUrl },
                    onOpen = {
                        val url = runCatching {
                            URI(certificate.certificateUrl).takeIf { it.scheme.equals("https", true) && !it.host.isNullOrBlank() }?.toString()
                        }.getOrNull()
                        if (url == null) {
                            viewModel.notifyMessage("This certificate link is invalid.")
                        } else runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                            .onFailure { viewModel.notifyMessage("No app can open this certificate link.") }
                    }
                )
            }
        }
    }

    deleteTarget?.let { certificate ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete certificate?") },
            text = { Text("This will remove “${certificate.title}” and its image.") },
            confirmButton = { TextButton(onClick = { viewModel.delete(certificate); deleteTarget = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } }
        )
    }
    previewUrl?.let { url ->
        Dialog(onDismissRequest = { previewUrl = null }) {
            AsyncImage(model = url, contentDescription = "Certificate image preview", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth().heightIn(max = 600.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surface))
        }
    }
}

@Composable
private fun CertificateCard(
    certificate: Certificate,
    isOwner: Boolean,
    cardContainerColor: Color,
    cardBorder: BorderStroke,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onPreview: () -> Unit,
    onOpen: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardContainerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = cardBorder
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 92.dp, height = 116.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF16191E))
                    .clickable(enabled = certificate.imageDisplayUrl != null, onClick = onPreview),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = certificate.imageDisplayUrl,
                    contentDescription = "Certificate image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = certificate.title,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isOwner) {
                        Box {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Certificate options",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Edit Certificate") },
                                    onClick = { menuExpanded = false; onEdit() },
                                    leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) }
                                )
                                DropdownMenuItem(
                                    text = { Text("Delete Certificate") },
                                    onClick = { menuExpanded = false; onDelete() },
                                    leadingIcon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = Color(0xFFD92D20)) },
                                    colors = MenuDefaults.itemColors(
                                        textColor = Color(0xFFD92D20),
                                        leadingIconColor = Color(0xFFD92D20)
                                    )
                                )
                            }
                        }
                    }
                }

                certificate.issuer?.takeIf(String::isNotBlank)?.let { issuer ->
                    Text(
                        text = "Issued by $issuer",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                certificate.completedAt?.takeIf(String::isNotBlank)?.let { date ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Completed $date",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Surface(
                    onClick = onOpen,
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFE0F4FA),
                    border = BorderStroke(1.dp, Color(0xFFB8E2EC))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = Color(0xFF007A99)
                        )
                        Text(
                            text = "View Certificate",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF007A99)
                        )
                    }
                }
            }
        }
    }
}
