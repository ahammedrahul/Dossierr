package com.example.dossierr.domain.repository

import com.example.dossierr.domain.model.Portfolio

interface PortfolioRepository {

    suspend fun getCurrentUserPortfolio(): Result<Portfolio?>

    suspend fun createPortfolio(
        portfolio: Portfolio
    ): Result<Portfolio>

    suspend fun updatePortfolio(
        portfolio: Portfolio
    ): Result<Portfolio>

    suspend fun deletePortfolio(
        portfolioId: String
    ): Result<Unit>
}