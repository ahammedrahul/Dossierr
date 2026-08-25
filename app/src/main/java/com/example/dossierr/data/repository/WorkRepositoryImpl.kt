package com.example.dossierr.data.repository

import com.example.dossierr.data.remote.mapper.toCreateDto
import com.example.dossierr.data.remote.mapper.toDomain
import com.example.dossierr.data.remote.mapper.toDto
import com.example.dossierr.data.remote.supabase.database.WorkRemoteDataSource
import com.example.dossierr.domain.model.WorkItem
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
    private val workRemoteDataSource: WorkRemoteDataSource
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
    ): Result<List<WorkItem>> {

        return runCatching {

            workRemoteDataSource
                .getPortfolioWork(
                    portfolioId = portfolioId
                )
                .map { workItemDto ->

                    workItemDto.toDomain()
                }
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