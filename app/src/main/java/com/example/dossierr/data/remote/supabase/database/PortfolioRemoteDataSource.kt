package com.example.dossierr.data.remote.supabase.database

import com.example.dossierr.data.remote.dto.CreatePortfolioDto
import com.example.dossierr.data.remote.dto.PortfolioDto
import com.example.dossierr.data.remote.services.PortfolioRemoteService
import javax.inject.Inject

class PortfolioRemoteDataSource @Inject constructor(
    private val portfolioRemoteService: PortfolioRemoteService
) {

    suspend fun recordPortfolioView(targetUserId: String): Int =
        portfolioRemoteService.recordPortfolioView(targetUserId)

    suspend fun likePortfolio(portfolioId: String, targetUserId: String): Int =
        portfolioRemoteService.likePortfolio(portfolioId, targetUserId)

    // =================================================
    // Get Portfolio
    // =================================================

    suspend fun getPortfolio(
        userId: String
    ): PortfolioDto? {

        return portfolioRemoteService
            .getCurrentUserPortfolio(
                userId = userId
            )
    }

    // =================================================
    // Create Portfolio
    // =================================================
    //
    // CreatePortfolioDto does NOT contain an ID.
    // Supabase generates the UUID.
    //
    // =================================================

    suspend fun createPortfolio(
        portfolio: CreatePortfolioDto
    ): PortfolioDto {

        return portfolioRemoteService
            .createPortfolio(
                portfolio = portfolio
            )
    }

    // =================================================
    // Update Portfolio
    // =================================================
    //
    // PortfolioDto contains the existing ID.
    //
    // =================================================

    suspend fun updatePortfolio(
        portfolio: PortfolioDto
    ): PortfolioDto {

        return portfolioRemoteService
            .updatePortfolio(
                portfolio = portfolio
            )
    }

    suspend fun clearCoverImage(portfolioId: String): PortfolioDto =
        portfolioRemoteService.clearCoverImage(portfolioId)

    suspend fun clearProfileImage(portfolioId: String): PortfolioDto =
        portfolioRemoteService.clearProfileImage(portfolioId)

    // =================================================
    // Delete Portfolio
    // =================================================

    suspend fun deletePortfolio(
        portfolioId: String
    ) {

        portfolioRemoteService
            .deletePortfolio(
                portfolioId = portfolioId
            )
    }
}