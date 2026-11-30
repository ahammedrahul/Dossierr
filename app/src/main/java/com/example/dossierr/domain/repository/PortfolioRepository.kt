package com.example.dossierr.domain.repository

import com.example.dossierr.domain.model.Portfolio

interface PortfolioRepository {

    suspend fun getCurrentUserPortfolio(): Result<Portfolio?>

    suspend fun getPortfolioByUserId(userId: String): Result<Portfolio?>

    suspend fun recordPortfolioView(targetUserId: String): Result<Int>

    suspend fun likePortfolio(portfolioId: String, targetUserId: String): Result<Int>

    suspend fun createPortfolio(
        portfolio: Portfolio
    ): Result<Portfolio>

    suspend fun updatePortfolio(
        portfolio: Portfolio
    ): Result<Portfolio>

    suspend fun clearCoverImage(portfolioId: String): Result<Portfolio>

    suspend fun clearProfileImage(portfolioId: String): Result<Portfolio>

    suspend fun deletePortfolio(
        portfolioId: String
    ): Result<Unit>
}