package com.example.dossierr.features.primary.portfolio.sections.certificates

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.domain.model.Certificate
import com.example.dossierr.domain.repository.CertificateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.URI
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

data class CertificateUiState(
    val certificates: List<Certificate> = emptyList(),
    val isLoading: Boolean = false,
    val loadedUserId: String? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val message: String? = null
)

@HiltViewModel
class CertificateViewModel @Inject constructor(
    private val repository: CertificateRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CertificateUiState())
    val uiState: StateFlow<CertificateUiState> = _uiState.asStateFlow()
    private var loadedUserId: String? = null

    fun load(userId: String, force: Boolean = false) {
        if (userId.isBlank() || (!force && loadedUserId == userId) || _uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getCertificates(userId).fold(
                onSuccess = { certificates ->
                    loadedUserId = userId
                    _uiState.update { it.copy(isLoading = false, loadedUserId = userId, certificates = certificates) }
                },
                onFailure = { error ->
                    Log.w("Certificates", "Could not load certificates", error)
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Certificates couldn’t be loaded. Please try again.") }
                }
            )
        }
    }

    fun save(
        userId: String,
        existing: Certificate?,
        title: String,
        issuer: String,
        officialUrl: String,
        completedAt: String,
        imageUri: Uri?,
        onSaved: () -> Unit
    ) {
        if (_uiState.value.isSaving) return
        val cleanTitle = title.trim()
        val cleanUrl = officialUrl.trim()
        val cleanIssuer = issuer.trim().takeIf(String::isNotEmpty)
        val cleanDate = completedAt.trim().takeIf(String::isNotEmpty)
        val validationError = when {
            cleanTitle.isEmpty() -> "Enter a certificate title."
            cleanTitle.length > 140 -> "Certificate titles can be up to 140 characters."
            !isHttpsUrl(cleanUrl) -> "Enter a valid HTTPS certificate link."
            cleanDate != null && !isValidDate(cleanDate) ->
                "Enter the completion date as YYYY-MM-DD."
            imageUri == null && existing == null -> "Choose a certificate image."
            userId.isBlank() -> "Please sign in again to manage certificates."
            else -> null
        }
        if (validationError != null) {
            _uiState.update { it.copy(message = validationError) }
            return
        }

        val entry = Certificate(
            id = existing?.id ?: UUID.randomUUID().toString(),
            userId = userId,
            title = cleanTitle,
            issuer = cleanIssuer,
            certificateUrl = cleanUrl,
            imageUrl = existing?.imageUrl.orEmpty(),
            completedAt = cleanDate,
            createdAt = existing?.createdAt.orEmpty(),
            updatedAt = existing?.updatedAt.orEmpty()
        )
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, message = null) }
            try {
                val result = if (existing == null) {
                    repository.addCertificate(entry, requireNotNull(imageUri))
                } else {
                    repository.updateCertificate(entry, imageUri)
                }
                result.fold(
                    onSuccess = {
                        _uiState.update { state ->
                            state.copy(
                                isSaving = false,
                                certificates = (state.certificates.filterNot { item -> item.id == it.id } + it)
                                    .sortedByDescending { item -> item.createdAt },
                                message = if (existing == null) "Certificate added." else "Certificate updated."
                            )
                        }
                        onSaved()
                    },
                    onFailure = { error ->
                        Log.w("Certificates", "Could not save certificate", error)
                        _uiState.update { it.copy(isSaving = false, message = friendlySaveError(error)) }
                    }
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            }
        }
    }

    fun delete(certificate: Certificate) {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, message = null) }
            repository.deleteCertificate(certificate.id, certificate.userId).fold(
                onSuccess = { imageCleaned ->
                    _uiState.update { state ->
                        state.copy(
                            isSaving = false,
                            certificates = state.certificates.filterNot { it.id == certificate.id },
                            message = if (imageCleaned) "Certificate deleted." else "Certificate deleted, but its image couldn’t be removed."
                        )
                    }
                },
                onFailure = { error ->
                    Log.w("Certificates", "Could not delete certificate", error)
                    _uiState.update { it.copy(isSaving = false, message = "Certificate couldn’t be deleted. Please try again.") }
                }
            )
        }
    }

    fun notifyMessage(message: String) = _uiState.update { it.copy(message = message) }

    fun clearMessage() = _uiState.update { it.copy(message = null, errorMessage = null) }

    private fun isValidDate(value: String): Boolean = runCatching {
        require(value.matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(value) != null
    }.getOrDefault(false)

    private fun isHttpsUrl(value: String): Boolean = runCatching {
        val uri = URI(value)
        uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
    }.getOrDefault(false)

    private fun friendlySaveError(error: Throwable): String = when {
        error.message?.contains("5 MB", true) == true -> "Choose an image smaller than 5 MB."
        error.message?.contains("JPG", true) == true || error.message?.contains("PNG", true) == true ->
            error.message ?: "Choose a JPG or PNG image."
        else -> "Certificate couldn’t be saved. Check your connection and try again."
    }
}
