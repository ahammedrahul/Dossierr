package com.example.dossierr.features.primary.portfolio.sections.certificates

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.dossierr.app.navigation.LocalAppSnackbarHostState
import com.example.dossierr.domain.model.Certificate

@Composable
fun CertificateFormScreen(
    userId: String,
    certificateId: String?,
    onBackClick: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CertificateViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = LocalAppSnackbarHostState.current

    LaunchedEffect(userId) { viewModel.load(userId, force = true) }
    LaunchedEffect(state.message) {
        state.message?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
    }
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
    }

    val existing = remember(state.certificates, certificateId) {
        certificateId?.let { id -> state.certificates.firstOrNull { it.id == id } }
    }
    val hasLoaded = state.loadedUserId == userId && !state.isLoading
    val editCertificateMissing = hasLoaded && !certificateId.isNullOrBlank() && existing == null

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding().height(42.dp).padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(20.dp))
                    }
                    Text(
                        if (certificateId.isNullOrBlank()) "Add Certificate" else "Edit Certificate",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        when {
            state.isLoading || state.loadedUserId != userId -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    if (state.errorMessage != null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Certificate details couldn’t be loaded.")
                            TextButton(onClick = { viewModel.load(userId, force = true) }) { Text("Try again") }
                        }
                    } else CircularProgressIndicator()
                }
            }
            editCertificateMissing -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text("This certificate is no longer available.")
                }
            }
            else -> {
                key(certificateId, existing?.updatedAt) {
                    CertificateFormContent(
                        existing = existing,
                        isSaving = state.isSaving,
                        onBackClick = onBackClick,
                        modifier = Modifier.fillMaxSize().padding(padding)
                    ) { title, issuer, link, date, image ->
                        viewModel.save(userId, existing, title, issuer, link, date, image, onSaved)
                    }
                }
            }
        }
    }
}

@Composable
private fun CertificateFormContent(
    existing: Certificate?,
    isSaving: Boolean,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSave: (String, String, String, String, Uri?) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title.orEmpty()) }
    var issuer by remember { mutableStateOf(existing?.issuer.orEmpty()) }
    var link by remember { mutableStateOf(existing?.certificateUrl.orEmpty()) }
    var date by remember { mutableStateOf(existing?.completedAt.orEmpty()) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { imageUri = it }

    Column(
        modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.CardMembership, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Certificate details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }
            Text("Certificate image", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (imageUri != null || existing?.imageDisplayUrl != null) {
                AsyncImage(
                    model = imageUri ?: existing?.imageDisplayUrl,
                    contentDescription = "Certificate image preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    enabled = !isSaving,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(if (imageUri == null && existing == null) "Choose image" else "Replace image")
                }
                Text("img <5mb · JPG or PNG · Max 5 MB", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (imageUri != null) {
                TextButton(onClick = { imageUri = null }, enabled = !isSaving) { Text("Remove selected image") }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(140) },
                label = { Text("Certificate title *") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )
            OutlinedTextField(
                value = link,
                onValueChange = { link = it },
                label = { Text("Official certificate link *") },
                placeholder = { Text("https://coursera.org/verify/...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = issuer,
                onValueChange = { issuer = it },
                label = { Text("Issuing organization") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = date,
                onValueChange = { date = it },
                label = { Text("Completion date (YYYY-MM-DD)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
        Row(Modifier.fillMaxWidth().navigationBarsPadding().imePadding(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onBackClick, enabled = !isSaving, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                Text("Cancel")
            }
            Button(
                onClick = { onSave(title, issuer, link, date, imageUri) },
                enabled = !isSaving,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0083B0), contentColor = Color.White)
            ) {
                if (isSaving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                else Text("Save Certificate")
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
