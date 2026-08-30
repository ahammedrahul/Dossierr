package com.example.dossierr.features.primary.portfolio.navigation

object PortfolioRoutes {

    // =================================================
    // Portfolio Main
    // =================================================

    const val MAIN =
        "portfolio"


    // =================================================
    // Create Portfolio
    // =================================================

    const val CREATE =
        "portfolio/create"


    // =================================================
    // Edit Portfolio
    // =================================================

    const val EDIT =
        "portfolio/edit/{portfolioId}"


    // =================================================
    // Create Work
    // =================================================

    const val CREATE_WORK =
        "portfolio/create-work/{portfolioId}"


    // =================================================
    // Edit Work
    // =================================================

    /**
     * Route used when an existing WorkItem
     * is being edited.
     *
     * portfolioId
     *      identifies the portfolio.
     *
     * workItemId
     *      identifies the existing project/work.
     */
    const val EDIT_WORK =
        "portfolio/edit-work/{portfolioId}/{workItemId}"


    // =================================================
    // Create Education
    // =================================================

    const val CREATE_EDUCATION =
        "portfolio/create-education/{portfolioId}"


    // =================================================
    // Edit Education
    // =================================================

    const val EDIT_EDUCATION =
        "portfolio/edit-education/{portfolioId}/{educationId}"


    // =================================================
    // Document Preview
    // =================================================

    const val DOCUMENT_PREVIEW =
        "portfolio/document-preview/{documentId}"


    // =================================================
    // Edit Portfolio Route Builder
    // =================================================

    fun edit(
        portfolioId: String
    ): String {

        return "portfolio/edit/$portfolioId"
    }


    // =================================================
    // Create Work Route Builder
    // =================================================

    fun createWork(
        portfolioId: String
    ): String {

        return "portfolio/create-work/$portfolioId"
    }


    // =================================================
    // Edit Work Route Builder
    // =================================================

    /**
     * Builds the navigation route for editing
     * an existing WorkItem.
     */
    fun editWork(
        portfolioId: String,
        workItemId: String
    ): String {

        return "portfolio/edit-work/$portfolioId/$workItemId"
    }


    // =================================================
    // Create Education Route Builder
    // =================================================

    fun createEducation(
        portfolioId: String
    ): String {

        return "portfolio/create-education/$portfolioId"
    }


    // =================================================
    // Edit Education Route Builder
    // =================================================

    fun editEducation(
        portfolioId: String,
        educationId: String
    ): String {

        return "portfolio/edit-education/$portfolioId/$educationId"
    }


    // =================================================
    // Document Preview Route Builder
    // =================================================

    fun documentPreview(
        documentId: String
    ): String {

        return "portfolio/document-preview/$documentId"
    }
}