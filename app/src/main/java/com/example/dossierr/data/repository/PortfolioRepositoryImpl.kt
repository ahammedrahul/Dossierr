package com.example.dossierr.data.repository

import com.example.dossierr.data.remote.mapper.toCreateDto
import com.example.dossierr.data.remote.mapper.toDomain
import com.example.dossierr.data.remote.mapper.toDto
import com.example.dossierr.data.remote.services.WorkRemoteService
import com.example.dossierr.data.remote.supabase.database.PortfolioRemoteDataSource
import com.example.dossierr.domain.model.Portfolio
import com.example.dossierr.domain.repository.PortfolioRepository
import com.example.dossierr.domain.repository.UserRepository
import javax.inject.Inject

class PortfolioRepositoryImpl @Inject constructor(
    private val portfolioRemoteDataSource: PortfolioRemoteDataSource,
    private val userRepository: UserRepository,
    private val workRemoteService: WorkRemoteService
) : PortfolioRepository {


    // =================================================
    // Get Current User Portfolio
    // =================================================

    override suspend fun getCurrentUserPortfolio(): Result<Portfolio?> {

        return runCatching {

            // -----------------------------------------
            // Get Current User
            // -----------------------------------------

            val user =
                userRepository
                    .getCurrentUser()
                    .getOrThrow()

            if (user == null) {
                return@runCatching null
            }


            // -----------------------------------------
            // Get Portfolio
            // -----------------------------------------

            val portfolioDto =
                portfolioRemoteDataSource
                    .getPortfolio(
                        userId = user.id
                    )
                    ?: return@runCatching null


            // -----------------------------------------
            // Convert Portfolio DTO → Domain
            // -----------------------------------------

            val portfolio =
                portfolioDto.toDomain()


            // -----------------------------------------
            // Get Work Items
            // -----------------------------------------

            val workItems =
                workRemoteService
                    .getPortfolioWork(
                        portfolioId = portfolio.id
                    )
                    .map { workItemDto ->

                        workItemDto.toDomain()
                    }


            // -----------------------------------------
            // Attach Work Items To Portfolio
            // -----------------------------------------

            portfolio.copy(
                workItems = workItems
            )
        }
    }


    override suspend fun getPortfolioByUserId(userId: String): Result<Portfolio?> {
        return runCatching {
            portfolioRemoteDataSource.getPortfolio(userId)?.toDomain()
        }
    }

    override suspend fun recordPortfolioView(targetUserId: String): Result<Int> = runCatching {
        portfolioRemoteDataSource.recordPortfolioView(targetUserId)
    }

    override suspend fun likePortfolio(portfolioId: String, targetUserId: String): Result<Int> = runCatching {
        portfolioRemoteDataSource.likePortfolio(portfolioId, targetUserId)
    }

    override suspend fun createPortfolio(
        portfolio: Portfolio
    ): Result<Portfolio> {

        return runCatching {

            portfolioRemoteDataSource
                .createPortfolio(
                    portfolio = portfolio.toCreateDto()
                )
                .toDomain()
        }
    }


    // =================================================
    // Update Portfolio
    // =================================================

    override suspend fun updatePortfolio(
        portfolio: Portfolio
    ): Result<Portfolio> {

        return runCatching {

            portfolioRemoteDataSource
                .updatePortfolio(
                    portfolio = portfolio.toDto()
                )
                .toDomain()
        }
    }


    override suspend fun clearCoverImage(portfolioId: String): Result<Portfolio> =
        runCatching {
            portfolioRemoteDataSource.clearCoverImage(portfolioId).toDomain()
        }

    override suspend fun clearProfileImage(portfolioId: String): Result<Portfolio> =
        runCatching {
            portfolioRemoteDataSource.clearProfileImage(portfolioId).toDomain()
        }

    // =================================================
    // Delete Portfolio
    // =================================================

    override suspend fun deletePortfolio(
        portfolioId: String
    ): Result<Unit> {

        return runCatching {

            portfolioRemoteDataSource
                .deletePortfolio(
                    portfolioId = portfolioId
                )
        }
    }
}