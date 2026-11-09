package com.example.dossierr.data.repository

import com.example.dossierr.data.remote.mapper.toCreateDto
import com.example.dossierr.data.remote.mapper.toDomain
import com.example.dossierr.data.remote.mapper.toDto
import com.example.dossierr.data.remote.supabase.database.WorkRemoteDataSource
import com.example.dossierr.domain.model.WorkItem
import com.example.dossierr.domain.repository.AuthRepository
import com.example.dossierr.domain.repository.WorkRepository
import javax.inject.Inject

/**
 * Implementation of WorkRepository.
 *
 * Responsibilities:
 *
 * - Communicates with WorkRemoteDataSource.
 * - Converts DTOs into domain models.
 * - Converts domain models into DTOs.
 * - Wraps remote operations inside Result.
 *
 * The rest of the application works only
 * with WorkItem and never directly accesses
 * Supabase.
 */
class WorkRepositoryImpl @Inject constructor(
    private val workRemoteDataSource: WorkRemoteDataSource,
    private val authRepository: AuthRepository
) : WorkRepository {


    // =================================================
    // Get Portfolio Work
    // =================================================

    /**
     * Returns all work items belonging to
     * the specified portfolio.
     *
     * Work is loaded using portfolio_id rather
     * than user_id because work belongs to a
     * specific portfolio.
     */
    override suspend fun getPortfolioWork(
        portfolioId: String
    ): Result<List<WorkItem>> = runCatching {
        workRemoteDataSource.getPortfolioWork(portfolioId).map { it.toDomain() }
    }

    override suspend fun getHomeFeed(
        cursorCreatedAt: String?,
        cursorId: String?,
        pageSize: Int,
        excludeUserId: String
    ): Result<List<WorkItem>> = runCatching {
        workRemoteDataSource.getHomeFeed(cursorCreatedAt, cursorId, pageSize, excludeUserId).map { it.toDomain() }
    }

    override suspend fun setWorkLike(workItemId: String, isLiked: Boolean): Result<Int> = runCatching {
        workRemoteDataSource.setWorkLike(workItemId, isLiked)
    }

    override suspend fun setWorkBookmark(workItemId: String, isSaved: Boolean): Result<Unit> = runCatching {
        workRemoteDataSource.setWorkBookmark(workItemId, isSaved)
    }

    override suspend fun getWorkItemInteractions(workItemIds: Set<String>): Result<List<com.example.dossierr.domain.model.WorkItemInteraction>> = runCatching {
        workRemoteDataSource.getWorkItemInteractions(workItemIds).map {
            com.example.dossierr.domain.model.WorkItemInteraction(it.workItemId, it.isLiked, it.isSaved)
        }
    }

    override suspend fun reportWorkItem(workItemId: String): Result<Unit> = runCatching {
        workRemoteDataSource.reportWorkItem(workItemId)
    }

    override suspend fun getWorkItemComments(workItemId: String): Result<List<com.example.dossierr.domain.model.WorkItemComment>> = runCatching {
        workRemoteDataSource.getWorkItemComments(workItemId).map { dto ->
            com.example.dossierr.domain.model.WorkItemComment(dto.id, dto.workItemId, dto.userId, dto.body, dto.createdAt)
        }
    }

    override suspend fun createWorkItemComment(workItemId: String, body: String): Result<com.example.dossierr.domain.model.WorkItemComment> = runCatching {
        val userId = authRepository.getCurrentUser()?.id ?: error("Sign in to comment")
        workRemoteDataSource.createWorkItemComment(workItemId, userId, body).let { dto ->
            com.example.dossierr.domain.model.WorkItemComment(dto.id, dto.workItemId, dto.userId, dto.body, dto.createdAt)
        }
    }


    // =================================================
    // Get Single Work Item
    // =================================================

    override suspend fun getWorkItem(
        workItemId: String
    ): Result<WorkItem?> {

        return runCatching {

            workRemoteDataSource
                .getWorkItem(
                    workItemId = workItemId
                )
                ?.toDomain()
        }
    }


    // =================================================
    // Create Work
    // =================================================

    override suspend fun createWork(
        workItem: WorkItem
    ): Result<WorkItem> {

        return runCatching {

            workRemoteDataSource
                .createWork(
                    workItem = workItem.toCreateDto()
                )
                .toDomain()
        }
    }


    // =================================================
    // Update Work
    // =================================================

    override suspend fun updateWork(
        workItem: WorkItem
    ): Result<WorkItem> {

        return runCatching {

            workRemoteDataSource
                .updateWork(
                    workItem = workItem.toDto()
                )
                .toDomain()
        }
    }


    // =================================================
    // Delete Work
    // =================================================

    override suspend fun deleteWork(
        workItemId: String
    ): Result<Unit> {

        return runCatching {

            workRemoteDataSource
                .deleteWork(
                    workItemId = workItemId
                )
        }
    }
}