package com.example.dossierr.features.primary.portfolio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dossierr.domain.model.Category
import com.example.dossierr.domain.model.CategoryPreference
import com.example.dossierr.domain.model.Portfolio
import com.example.dossierr.domain.model.PortfolioSectionType
import com.example.dossierr.domain.model.Profession
import com.example.dossierr.domain.model.WorkItem
import com.example.dossierr.domain.model.WorkItemType
import com.example.dossierr.domain.model.ProfileLinkStatus
import com.example.dossierr.domain.model.User

import com.example.dossierr.domain.repository.EducationRepository
import com.example.dossierr.domain.repository.NotificationRepository
import com.example.dossierr.domain.repository.PortfolioRepository
import com.example.dossierr.domain.repository.UserRepository
import com.example.dossierr.domain.repository.WorkRepository

import com.example.dossierr.domain.template.engineering.EngineeringTemplate
import com.example.dossierr.domain.template.creative.CreativeTemplate
import com.example.dossierr.domain.template.media.MediaTemplate

import dagger.hilt.android.lifecycle.HiltViewModel

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

import kotlinx.coroutines.launch

import javax.inject.Inject


@HiltViewModel
class PortfolioViewModel @Inject constructor(

    // =================================================
    // User Repository
    // =================================================

    private val userRepository: UserRepository,

    // =================================================
    // Portfolio Repository
    // =================================================

    private val portfolioRepository: PortfolioRepository,

    // =================================================
    // Education Repository
    // =================================================

    private val educationRepository: EducationRepository,

    // =================================================
    // Work Repository
    // =================================================



    private val workRepository: WorkRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {


    // =================================================
    // UI State
    // =================================================

    private val _uiState =
        MutableStateFlow(
            PortfolioUiState(
                isLoading = true
            )
        )


    val uiState: StateFlow<PortfolioUiState> =
        _uiState.asStateFlow()

    private val busyLikeWorkIds = mutableSetOf<String>()

    private suspend fun populateWorkInteractions(rawWork: List<WorkItem>): List<WorkItem> {
        if (rawWork.isEmpty()) return rawWork
        val ids = rawWork.map { it.id }.toSet()
        val interactions = workRepository.getWorkItemInteractions(ids)
            .getOrDefault(emptyList())
            .associateBy { it.workItemId }
        return rawWork.map { work ->
            interactions[work.id]?.let { interaction ->
                work.copy(isLiked = interaction.isLiked)
            } ?: work
        }
    }


    // =================================================
    // Loading Job
    // =================================================

    private var loadJob: Job? = null
    private var hasLoadedOnce = false
    private val viewCountSubmittedFor = mutableSetOf<String>()

    fun recordPortfolioVisit(targetUserId: String) {
        if (targetUserId.isBlank() || !viewCountSubmittedFor.add(targetUserId)) return
        viewModelScope.launch {
            portfolioRepository.recordPortfolioView(targetUserId).fold(
                onSuccess = { totalViews ->
                    _uiState.update { state ->
                        state.copy(portfolio = state.portfolio?.copy(totalViews = totalViews))
                    }
                },
                onFailure = { viewCountSubmittedFor.remove(targetUserId) }
            )
        }
    }


    // =================================================
    // Load Current User + Portfolio
    // + Education + Work
    // =================================================

    fun loadCurrentUser(
        forceRefresh: Boolean = false,
        targetUserId: String? = null
    ) {

        // =================================================
        // Already Loaded
        // =================================================

        if (
            hasLoadedOnce &&
            !forceRefresh &&
            _uiState.value.portfolio?.id?.isNotBlank() == true
        ) {
            return
        }


        // =================================================
        // Prevent Duplicate Requests
        // =================================================

        if (
            loadJob?.isActive == true
        ) {
            return
        }


        // =================================================
        // Start Loading
        // =================================================

        loadJob =
            viewModelScope.launch {

                _uiState.update { currentState ->

                    currentState.copy(
                        isLoading = !forceRefresh || !currentState.hasPortfolio,
                        isRefreshing = forceRefresh,
                        errorMessage = null
                    )
                }


                try {

                    // -----------------------------------------
                    // 1. Load Current User
                    // -----------------------------------------

                    val user =
                        if (targetUserId == null) {
                            userRepository.getCurrentUser().getOrThrow()
                        } else {
                            userRepository.getPublicUserProfile(targetUserId).getOrThrow()
                        }


                    // -----------------------------------------
                    // User Not Found
                    // -----------------------------------------

                    if (
                        user == null
                    ) {

                        _uiState.update { currentState ->

                            currentState.copy(

                                isLoading = false,
                                isRefreshing = false,
                                user = null,

                                portfolio = null,

                                educationItems =
                                    emptyList(),




                                workItems =
                                    emptyList(),

                                currentProfession = null,

                                categoryPreference = null,

                                selectedSection = null,

                                errorMessage =
                                    "User profile not found."
                            )
                        }

                        // The request completed,
                        // but there is no usable portfolio.
                        hasLoadedOnce = true

                        return@launch
                    }


                    _uiState.update { it.copy(user = user) }
                    if (targetUserId != null) {
                        val currentLinkStatus = userRepository.getLinkStatus(targetUserId).getOrDefault(ProfileLinkStatus.NOT_LINKED)
                        _uiState.update {
                            it.copy(
                                linkStatus = currentLinkStatus,
                                linkRequestSent = (currentLinkStatus != ProfileLinkStatus.NOT_LINKED)
                            )
                        }
                    }

                    // -----------------------------------------
                    // 2. Get Profession
                    // -----------------------------------------

                    val profession =
                        user.profession


                    // -----------------------------------------
                    // 3. Get Portfolio
                    // -----------------------------------------

                    val portfolio =
                        if (targetUserId == null) {
                            portfolioRepository.getCurrentUserPortfolio().getOrThrow()
                        } else {
                            portfolioRepository.getPortfolioByUserId(targetUserId).getOrThrow()
                        }


                    // -----------------------------------------
                    // 4. Portfolio Exists
                    // -----------------------------------------

                    if (
                        portfolio != null
                    ) {

                        // -------------------------------------
                        // Profession Preference
                        // -------------------------------------

                        val preference =
                            getPreferenceForProfession(
                                profession =
                                    portfolio.profession
                            )


                        // -------------------------------------
                        // Education
                        // -------------------------------------

                        val educationItems =
                            educationRepository
                                .getPortfolioEducation(
                                    portfolioId =
                                        portfolio.id
                                )
                                .getOrElse {
                                    emptyList()
                                }

                        // -------------------------------------
// Work / Projects
// -------------------------------------

                        val rawWorkItems =
                            workRepository
                                .getPortfolioWork(
                                    portfolioId =
                                        portfolio.id
                                )
                                .getOrElse {
                                    emptyList()
                                }
                        val workItems = populateWorkInteractions(rawWorkItems)


                        val linkedPeopleCount =
                            if (targetUserId == null) {
                                userRepository.getLinkedPeopleCount().getOrDefault(0)
                            } else {
                                userRepository.getProfileLinkedPeopleCount(targetUserId).getOrDefault(0)
                            }

                        val recentLinkedUsers =
                            if (targetUserId == null) {
                                userRepository.getRecentLinkedUsers().getOrDefault(emptyList())
                            } else {
                                emptyList()
                            }

                        val linkedPeopleAvatars = recentLinkedUsers.mapNotNull { it.avatarUrl }

                        val currentLinkStatus =
                            if (targetUserId != null) {
                                userRepository.getLinkStatus(targetUserId).getOrDefault(ProfileLinkStatus.NOT_LINKED)
                            } else {
                                ProfileLinkStatus.NOT_LINKED
                            }

                        val isPortfolioLiked =
                            userRepository.isPortfolioLiked(portfolio.id).getOrDefault(false)

                        // -------------------------------------
                        // Update State
                        // -------------------------------------

                        _uiState.update { currentState ->

                            currentState.copy(

                                isLoading = false,
                                isRefreshing = false,
                                user = user,

                                portfolio = portfolio,

                                educationItems =
                                    educationItems,
                                workItems =
                                    workItems,


                                currentProfession =
                                    portfolio.profession,

                                categoryPreference =
                                    preference,

                                selectedSection =
                                    getInitialSection(
                                        portfolio =
                                            portfolio,

                                        preference =
                                            preference
                                    ),

                                errorMessage = null,
                                linkedPeopleCount = linkedPeopleCount,
                                linkedPeopleAvatars = linkedPeopleAvatars,
                                recentLinkedUsers = recentLinkedUsers,
                                linkStatus = currentLinkStatus,
                                linkRequestSent = (currentLinkStatus != ProfileLinkStatus.NOT_LINKED),
                                isPortfolioLiked = isPortfolioLiked
                            )
                        }


                        // -------------------------------------
                        // Mark Initial Load Complete
                        // -------------------------------------

                        hasLoadedOnce = true
                    }


                    // -----------------------------------------
                    // 5. Portfolio Does Not Exist
                    // -----------------------------------------

                    else if (targetUserId == null) {
                        val portfolioProfession = profession ?: Profession.OTHER
                        val preference = getPreferenceForProfession(portfolioProfession)
                        _uiState.update { it.copy(isCreatingPortfolio = true) }
                        val createdPortfolio = portfolioRepository.createPortfolio(
                            createPortfolioFromProfile(user)
                        ).getOrThrow()
                        val linkedPeopleCount =
                            userRepository.getLinkedPeopleCount().getOrDefault(0)

                        _uiState.update { currentState ->
                            currentState.copy(
                                isLoading = false,
                                isRefreshing = false,
                                isCreatingPortfolio = false,
                                user = user,
                                portfolio = createdPortfolio,
                                educationItems = emptyList(),
                                workItems = emptyList(),
                                currentProfession = portfolioProfession,
                                categoryPreference = preference,
                                selectedSection = getInitialSection(
                                    portfolio = createdPortfolio,
                                    preference = preference
                                ),
                                errorMessage = null,
                                linkedPeopleCount = linkedPeopleCount
                            )
                        }
                        hasLoadedOnce = true
                    } else {
                        val preference = profession?.let(::getPreferenceForProfession)
                        _uiState.update { currentState ->
                            currentState.copy(
                                isLoading = false,
                                isRefreshing = false,
                                user = user,
                                portfolio = null,
                                educationItems = emptyList(),
                                workItems = emptyList(),
                                currentProfession = profession,
                                categoryPreference = preference,
                                selectedSection = null,
                                errorMessage = null
                            )
                        }
                        hasLoadedOnce = true
                    }
                }

                catch (
                    exception: CancellationException
                ) {

                    throw exception
                }

                catch (
                    _: Exception
                ) {

                    // IMPORTANT:
                    // Do NOT set hasLoadedOnce = true.
                    //
                    // This allows the user to retry after
                    // a failed network/database request.

                    val loadedUser = _uiState.value.user
                    if (targetUserId == null && loadedUser != null) {
                        val fallbackPortfolio = createPortfolioFromProfile(loadedUser)
                        val preference = getPreferenceForProfession(fallbackPortfolio.profession)
                        _uiState.update { currentState ->
                            currentState.copy(
                                isLoading = false,
                                isRefreshing = false,
                                isCreatingPortfolio = false,
                                user = loadedUser,
                                portfolio = fallbackPortfolio,
                                educationItems = emptyList(),
                                workItems = emptyList(),
                                currentProfession = fallbackPortfolio.profession,
                                categoryPreference = preference,
                                selectedSection = getInitialSection(
                                    portfolio = fallbackPortfolio,
                                    preference = preference
                                ),
                                errorMessage = "Your profile is shown. Add a project to retry portfolio setup."
                            )
                        }
                    } else {
                        _uiState.update { currentState ->
                            currentState.copy(
                                isLoading = false,
                                isRefreshing = false,
                                isCreatingPortfolio = false,
                                errorMessage = "Unable to load your portfolio."
                            )
                        }
                    }
                }
            }

    }


    fun ensurePortfolioCreated(onReady: (Portfolio?) -> Unit) {
        val currentPortfolio = _uiState.value.portfolio
        if (!currentPortfolio?.id.isNullOrBlank()) {
            onReady(currentPortfolio)
            return
        }

        val user = _uiState.value.user
        if (user == null || _uiState.value.isCreatingPortfolio) {
            onReady(null)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isCreatingPortfolio = true, errorMessage = null) }
            portfolioRepository.createPortfolio(createPortfolioFromProfile(user)).fold(
                onSuccess = { createdPortfolio ->
                    _uiState.update {
                        it.copy(
                            isCreatingPortfolio = false,
                            portfolio = createdPortfolio,
                            currentProfession = createdPortfolio.profession,
                            errorMessage = null
                        )
                    }
                    onReady(createdPortfolio)
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isCreatingPortfolio = false,
                            errorMessage = "Couldn't prepare your portfolio for this project. Please try again."
                        )
                    }
                    onReady(null)
                }
            )
        }
    }

    fun sendPortfolioLinkRequest(targetUserId: String) {
        if (targetUserId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingLinkRequest = true) }
            userRepository.sendLinkRequest(targetUserId).fold(
                onSuccess = { created ->
                    userRepository.setLinkStatus(targetUserId, ProfileLinkStatus.LINKING)
                    _uiState.update {
                        it.copy(
                            isSendingLinkRequest = false,
                            linkRequestSent = true,
                            linkStatus = ProfileLinkStatus.LINKING,
                            linkRequestMessage = if (created) {
                                "Link request sent."
                            } else {
                                "A link request is already pending."
                            }
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isSendingLinkRequest = false,
                            linkRequestMessage = "Unable to send the link request. Please try again."
                        )
                    }
                }
            )
        }
    }

    fun unlinkPortfolioUser(targetUserId: String) {
        if (targetUserId.isBlank() || _uiState.value.isSendingLinkRequest) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingLinkRequest = true, linkRequestMessage = null) }
            userRepository.unlinkProfileUser(targetUserId).fold(
                onSuccess = {
                    _uiState.update { state ->
                        state.copy(
                            isSendingLinkRequest = false,
                            linkRequestSent = false,
                            linkStatus = ProfileLinkStatus.NOT_LINKED,
                            linkedPeopleCount = (state.linkedPeopleCount - 1).coerceAtLeast(0),
                            linkRequestMessage = null
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isSendingLinkRequest = false,
                            linkRequestMessage = "Couldn't unlink this profile. Please try again."
                        )
                    }
                }
            )
        }
    }

    fun clearLinkRequestMessage() {
        _uiState.update { it.copy(linkRequestMessage = null) }
    }

    // =================================================
    // Start Portfolio Creation
    // =================================================

    fun startPortfolioCreation() {

        viewModelScope.launch {

            _uiState.update { currentState ->

                currentState.copy(

                    isLoading = true,

                    errorMessage = null,

                    successMessage = null
                )
            }


            try {

                // =================================================
                // Get Current User
                // =================================================

                val user =
                    userRepository
                        .getCurrentUser()
                        .getOrThrow()


                // =================================================
                // User Not Found
                // =================================================

                if (user == null) {

                    _uiState.update { currentState ->

                        currentState.copy(

                            isLoading = false,

                            isCreatingPortfolio = false,

                            errorMessage =
                                "User profile not found."
                        )
                    }


                    return@launch
                }


                // =================================================
                // Get Profession
                // =================================================

                val profession =
                    user.profession


                // =================================================
                // Profession Not Selected
                // =================================================

                if (profession == null) {

                    _uiState.update { currentState ->

                        currentState.copy(

                            isLoading = false,

                            isCreatingPortfolio = false,

                            user = user,

                            errorMessage =
                                "Please select your profession before creating a portfolio."
                        )
                    }


                    return@launch
                }


                // =================================================
                // Get Profession Recommendation
                // =================================================

                val preference =
                    getPreferenceForProfession(
                        profession =
                            profession
                    )


                // =================================================
                // Enable Creation Flow
                // =================================================

                _uiState.update { currentState ->

                    currentState.copy(

                        isLoading = false,

                        isCreatingPortfolio = true,

                        user = user,

                        currentProfession =
                            profession,

                        categoryPreference =
                            preference,

                        errorMessage = null
                    )
                }


            } catch (
                exception: Exception
            ) {

                _uiState.update { currentState ->

                    currentState.copy(

                        isLoading = false,

                        isCreatingPortfolio = false,

                        errorMessage =
                            "Unable to load your profile."
                    )
                }
            }
        }
    }


    // =================================================
    // Cancel Portfolio Creation
    // =================================================

    fun cancelPortfolioCreation() {

        _uiState.update { currentState ->

            currentState.copy(

                isCreatingPortfolio = false
            )
        }
    }


    // =================================================
    // Set Portfolio
    // =================================================

    fun setPortfolio(
        portfolio: Portfolio
    ) {

        val preference =
            getPreferenceForProfession(
                profession =
                    portfolio.profession
            )


        _uiState.update { currentState ->

            currentState.copy(

                isLoading = false,

                isCreatingPortfolio = false,

                portfolio = portfolio,

                currentProfession =
                    portfolio.profession,

                categoryPreference =
                    preference,

                selectedSection =
                    getInitialSection(
                        portfolio =
                            portfolio,

                        preference =
                            preference
                    ),

                errorMessage = null
            )
        }


        /*
         * Education is loaded separately because
         * this method may be called immediately
         * after portfolio creation.
         */

        loadEducation(
            portfolioId =
                portfolio.id
        )


        /*
         * Work is loaded separately because
         * this method may be called immediately
         * after portfolio creation.
         */

        refreshWork(
            portfolioId =
                portfolio.id
        )
    }


    // =================================================
    // Load Education
    // =================================================

    private fun loadEducation(
        portfolioId: String
    ) {

        if (portfolioId.isBlank()) {

            _uiState.update { currentState ->

                currentState.copy(

                    educationItems =
                        emptyList()
                )
            }


            return
        }



        viewModelScope.launch {

            educationRepository
                .getPortfolioEducation(
                    portfolioId =
                        portfolioId
                )
                .onSuccess { educationItems ->

                    _uiState.update { currentState ->

                        currentState.copy(

                            educationItems =
                                educationItems
                        )
                    }
                }
                .onFailure {

                    /*
                     * Education failure should not
                     * make the entire portfolio
                     * disappear.
                     *
                     * The portfolio itself has
                     * already loaded successfully.
                     */

                    _uiState.update { currentState ->

                        currentState.copy(

                            educationItems =
                                emptyList()
                        )
                    }
                }
        }
    }

// =================================================
// Refresh Work / Projects
// =================================================

    // =================================================
// Refresh Work / Projects
// =================================================

    fun togglePortfolioLike() {
        val state = _uiState.value
        val currentPortfolio = state.portfolio ?: return
        val shouldLike = !state.isPortfolioLiked
        val updatedLikes = (currentPortfolio.totalLikes + if (shouldLike) 1 else -1).coerceAtLeast(0)
        val updatedPortfolio = currentPortfolio.copy(totalLikes = updatedLikes)

        _uiState.update {
            it.copy(
                isPortfolioLiked = shouldLike,
                portfolio = updatedPortfolio
            )
        }

        viewModelScope.launch {
            userRepository.setPortfolioLiked(currentPortfolio.id, shouldLike)
            portfolioRepository.likePortfolio(currentPortfolio.id, currentPortfolio.userId).fold(
                onSuccess = { newCount ->
                    if (newCount >= 0) {
                        _uiState.update { current ->
                            current.portfolio?.let { p ->
                                current.copy(portfolio = p.copy(totalLikes = newCount))
                            } ?: current
                        }
                    }
                },
                onFailure = {
                    portfolioRepository.updatePortfolio(updatedPortfolio).fold(
                        onSuccess = { persistedPortfolio ->
                            _uiState.update { current ->
                                current.copy(
                                    portfolio = persistedPortfolio,
                                    isPortfolioLiked = shouldLike
                                )
                            }
                        },
                        onFailure = {
                            // Keep the UI and local like state consistent when
                            // neither the RPC nor the direct update succeeds.
                            userRepository.setPortfolioLiked(currentPortfolio.id, !shouldLike)
                            _uiState.update { current ->
                                current.copy(
                                    portfolio = currentPortfolio,
                                    isPortfolioLiked = !shouldLike
                                )
                            }
                        }
                    )
                }
            )
            if (shouldLike) {
                val ownerUserId = currentPortfolio.userId
                val currentUserId = userRepository.getCurrentUser().getOrNull()?.id
                if (ownerUserId.isNotBlank() && ownerUserId != currentUserId) {
                    val senderName = userRepository.getCurrentUser().getOrNull()?.let { user ->
                        user.fullName.ifBlank { "@${user.username}" }
                    } ?: "Someone"
                    notificationRepository.sendNotification(
                        recipientUserId = ownerUserId,
                        type = "LIKE_PROFILE",
                        title = "Portfolio Liked",
                        message = "$senderName liked your portfolio",
                        targetId = currentPortfolio.id
                    )
                }
            }
        }
    }

    fun toggleWorkLike(workItemId: String) {
        if (workItemId in busyLikeWorkIds) return
        val currentWork = _uiState.value.workItems.firstOrNull { it.id == workItemId } ?: return
        val shouldLike = !currentWork.isLiked
        val newTotalLikes = (currentWork.totalLikes + if (shouldLike) 1 else -1).coerceAtLeast(0)

        busyLikeWorkIds.add(workItemId)

        _uiState.update { state ->
            state.copy(
                workItems = state.workItems.map { workItem ->
                    if (workItem.id == workItemId) {
                        workItem.copy(
                            isLiked = shouldLike,
                            totalLikes = newTotalLikes
                        )
                    } else {
                        workItem
                    }
                }
            )
        }

        viewModelScope.launch {
            workRepository.setWorkLike(workItemId, shouldLike).fold(
                onSuccess = { count ->
                    busyLikeWorkIds.remove(workItemId)
                    _uiState.update { state ->
                        state.copy(
                            workItems = state.workItems.map { workItem ->
                                if (workItem.id == workItemId) {
                                    workItem.copy(totalLikes = count)
                                } else {
                                    workItem
                                }
                            }
                        )
                    }
                    if (shouldLike) {
                        val ownerUserId = _uiState.value.portfolio?.userId ?: currentWork.userId
                        val currentUserId = userRepository.getCurrentUser().getOrNull()?.id
                        if (ownerUserId.isNotBlank() && ownerUserId != currentUserId) {
                            val senderName = userRepository.getCurrentUser().getOrNull()?.let { user ->
                                user.fullName.ifBlank { "@${user.username}" }
                            } ?: "Someone"
                            val projectTitle = currentWork.title.takeIf { it.isNotBlank() }
                            val notifMessage = if (projectTitle != null) {
                                "$senderName liked your project '$projectTitle'"
                            } else {
                                "$senderName liked your project"
                            }
                            notificationRepository.sendNotification(
                                recipientUserId = ownerUserId,
                                type = "LIKE_PROJECT",
                                title = "Project Liked",
                                message = notifMessage,
                                targetId = workItemId
                            )
                        }
                    }
                },
                onFailure = {
                    busyLikeWorkIds.remove(workItemId)
                    _uiState.update { state ->
                        state.copy(
                            workItems = state.workItems.map { workItem ->
                                if (workItem.id == workItemId) {
                                    workItem.copy(
                                        isLiked = currentWork.isLiked,
                                        totalLikes = currentWork.totalLikes
                                    )
                                } else {
                                    workItem
                                }
                            }
                        )
                    }
                }
            )
        }
    }

    fun refreshWork(
        portfolioId: String
    ) {

        // ---------------------------------------------
        // Validate Portfolio ID
        // ---------------------------------------------

        if (portfolioId.isBlank()) {

            _uiState.update { currentState ->

                currentState.copy(

                    errorMessage =
                        "Portfolio ID is missing."
                )
            }

            return
        }


        // ---------------------------------------------
        // Load Work
        // ---------------------------------------------

        viewModelScope.launch {

            workRepository
                .getPortfolioWork(
                    portfolioId =
                        portfolioId
                )

                // -----------------------------------------
                // Success
                // -----------------------------------------

                .onSuccess { rawWorkItems ->
                    val workItems = populateWorkInteractions(rawWorkItems)
                    _uiState.update { currentState ->

                        currentState.copy(

                            workItems =
                                workItems,

                            errorMessage =
                                null
                        )
                    }
                }


                // -----------------------------------------
                // Failure
                // -----------------------------------------

                .onFailure { exception ->

                    _uiState.update { currentState ->

                        currentState.copy(

                            errorMessage =
                                "Unable to load projects."
                        )
                    }
                }
        }
    }

    // =================================================
    // Delete Education
    // =================================================

    fun deleteEducation(
        educationId: String
    ) {

        if (educationId.isBlank()) {

            _uiState.update { currentState ->

                currentState.copy(

                    errorMessage =
                        "Education ID is missing."
                )
            }


            return
        }


        viewModelScope.launch {

            // -----------------------------------------
            // Start deleting
            // -----------------------------------------

            _uiState.update { currentState ->

                currentState.copy(

                    isSaving = true,

                    errorMessage = null,

                    successMessage = null
                )
            }


            try {

                // -----------------------------------------
                // Delete from repository
                // -----------------------------------------

                educationRepository
                    .deleteEducation(
                        educationId =
                            educationId
                    )
                    .onSuccess {

                        // ---------------------------------
                        // Remove immediately from UI
                        // ---------------------------------

                        _uiState.update { currentState ->

                            currentState.copy(

                                educationItems =
                                    currentState
                                        .educationItems
                                        .filter {

                                            it.id != educationId
                                        },

                                isSaving = false,

                                successMessage =
                                    "Education deleted successfully.",

                                errorMessage = null
                            )
                        }
                    }
                    .onFailure { exception ->

                        _uiState.update { currentState ->

                            currentState.copy(

                                isSaving = false,

                                errorMessage =
                                    "Unable to delete education."
                            )
                        }
                    }


            } catch (
                exception: CancellationException
            ) {

                throw exception

            } catch (
                exception: Exception
            ) {

                _uiState.update { currentState ->

                    currentState.copy(

                        isSaving = false,

                        errorMessage =
                            "Unable to delete education."
                    )
                }
            }
        }
    }


    // =================================================
    // Delete Work / Project
    // =================================================

    fun deleteWork(
        workItemId: String
    ) {

        if (workItemId.isBlank()) {

            _uiState.update { currentState ->

                currentState.copy(

                    errorMessage =
                        "Work item ID is missing."
                )
            }


            return
        }


        viewModelScope.launch {

            // -----------------------------------------
            // Start deleting
            // -----------------------------------------

            _uiState.update { currentState ->

                currentState.copy(

                    isSaving = true,

                    errorMessage = null,

                    successMessage = null
                )
            }


            try {

                // -----------------------------------------
                // Delete from repository
                // -----------------------------------------

                workRepository
                    .deleteWork(
                        workItemId =
                            workItemId
                    )
                    .onSuccess {

                        // ---------------------------------
                        // Remove immediately from UI
                        // ---------------------------------

                        _uiState.update { currentState ->

                            currentState.copy(

                                workItems =
                                    currentState
                                        .workItems
                                        .filter {

                                            it.id != workItemId
                                        },

                                isSaving = false,

                                successMessage =
                                    "Work deleted successfully.",

                                errorMessage = null
                            )
                        }
                    }
                    .onFailure { exception ->

                        _uiState.update { currentState ->

                            currentState.copy(

                                isSaving = false,

                                errorMessage =
                                    "Unable to delete work."
                            )
                        }
                    }


            } catch (
                exception: CancellationException
            ) {

                throw exception

            } catch (
                exception: Exception
            ) {

                _uiState.update { currentState ->

                    currentState.copy(

                        isSaving = false,

                        errorMessage =
                            "Unable to delete work."
                    )
                }
            }
        }
    }







    // =================================================
    // Profession Preference
    // =================================================

    private fun createPortfolioFromProfile(user: User): Portfolio {
        val profession = user.profession ?: Profession.OTHER
        val preference = getPreferenceForProfession(profession)
        return Portfolio(
            userId = user.id,
            category = profession.category,
            profession = profession,
            headline = user.headline,
            portfolioProfileImageUrl = user.avatarUrl,
            about = user.bio.orEmpty(),
            skills = user.skills,
            enabledSections = preference?.recommendedSections.orEmpty()
        )
    }

    private fun getPreferenceForProfession(
        profession: Profession
    ): CategoryPreference? {

        return when (
            profession.category
        ) {

            Category.ENGINEERING,
            Category.TECHNOLOGY -> {
                EngineeringTemplate.getPreference(profession)
            }

            Category.MEDIA -> MediaTemplate.getPreference(profession)

            Category.DESIGN -> CreativeTemplate.getPreference(profession)

            else -> {

                null
            }
        }
    }









    // =================================================
    // Initial Section
    // =================================================

    private fun getInitialSection(
        portfolio: Portfolio,
        preference: CategoryPreference?
    ): PortfolioSectionType? {

        portfolio
            .getOrderedSections()
            .firstOrNull()
            ?.let { section ->

                return section
            }


        return preference
            ?.recommendedSections
            ?.firstOrNull()
    }


    // =================================================
    // Select Portfolio Section
    // =================================================

    fun selectSection(
        sectionType: PortfolioSectionType
    ) {

        _uiState.update { currentState ->

            currentState.copy(

                selectedSection =
                    sectionType
            )
        }
    }


    // =================================================
    // Select Work Item Type
    // =================================================

    fun selectWorkItemType(
        workItemType: WorkItemType?
    ) {

        _uiState.update { currentState ->

            currentState.copy(

                selectedWorkItemType =
                    workItemType
            )
        }
    }






    // =================================================
    // Update Portfolio
    // =================================================


    fun updatePortfolio(
        portfolio: Portfolio
    ) {

        val preference =
            getPreferenceForProfession(
                profession =
                    portfolio.profession
            )


        _uiState.update { currentState ->

            currentState.copy(

                portfolio =
                    portfolio,

                currentProfession =
                    portfolio.profession,

                categoryPreference =
                    preference,

                selectedSection =
                    getInitialSection(
                        portfolio =
                            portfolio,

                        preference =
                            preference
                    ),

                errorMessage = null
            )
        }
    }







    // =================================================
    // Toggle Portfolio Section
    // =================================================

    fun toggleSection(
        sectionType: PortfolioSectionType
    ) {

        val currentPortfolio =
            _uiState.value
                .portfolio
                ?: return


        val updatedSections =
            currentPortfolio
                .enabledSections
                .toMutableList()


        if (
            sectionType in updatedSections
        ) {

            updatedSections.remove(
                sectionType
            )

        } else {

            updatedSections.add(
                sectionType
            )
        }


        updatePortfolio(

            portfolio =
                currentPortfolio.copy(

                    enabledSections =
                        updatedSections
                )
        )
    }






    // =================================================
    // Loading State
    // =================================================

    fun setLoading(
        isLoading: Boolean
    ) {

        _uiState.update { currentState ->

            currentState.copy(

                isLoading =
                    isLoading
            )
        }
    }





    // =================================================
    // Saving State
    // =================================================

    fun setSaving(
        isSaving: Boolean
    ) {

        _uiState.update { currentState ->

            currentState.copy(

                isSaving =
                    isSaving
            )
        }
    }





    // =================================================
    // Error State
    // =================================================

    fun setError(
        message: String
    ) {

        _uiState.update { currentState ->

            currentState.copy(

                isLoading = false,

                isSaving = false,

                errorMessage =
                    message
            )
        }
    }


    // =================================================
    // Clear Error Message
    // =================================================

    fun clearErrorMessage() {

        _uiState.update { currentState ->

            currentState.copy(

                errorMessage = null
            )
        }
    }






    // =================================================
    // Success Message
    // =================================================

    fun setSuccessMessage(
        message: String
    ) {

        _uiState.update { currentState ->

            currentState.copy(

                successMessage =
                    message,

                errorMessage = null
            )
        }
    }








    // =================================================
    // Clear Success Message
    // =================================================

    fun clearSuccessMessage() {

        _uiState.update { currentState ->

            currentState.copy(

                successMessage = null
            )
        }
    }










    // =================================================
    // Work Item Filter
    // =================================================

    fun clearWorkItemFilter() {

        _uiState.update { currentState ->

            currentState.copy(

                selectedWorkItemType =
                    null
            )
        }
    }







    // =================================================
    // ViewModel Cleanup
    // =================================================

    override fun onCleared() {

        loadJob?.cancel()

        loadJob = null

        super.onCleared()
    }
}