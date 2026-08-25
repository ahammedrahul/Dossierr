package com.example.dossierr.domain.template

import com.example.dossierr.domain.model.Category
import com.example.dossierr.domain.model.CategoryPreference
import com.example.dossierr.domain.model.Profession

/**
 * Defines the recommendation template for
 * a broad professional category.
 *
 * CategoryTemplate is responsible only for
 * recommendation logic.
 *
 * It does NOT contain the user's actual
 * portfolio data.
 *
 * Example:
 *
 * Technology
 *     -> Software Engineer
 *     -> Android Developer
 *     -> Data Scientist
 *
 * Engineering
 *     -> Civil Engineer
 *     -> Mechanical Engineer
 *     -> Electrical Engineer
 */
interface CategoryTemplate {

    /**
     * Broad professional category handled
     * by this template.
     */
    val category: Category

    /**
     * Returns the portfolio recommendations
     * for the supplied profession.
     *
     * The returned CategoryPreference contains:
     *
     * - Recommended work item types
     * - Default work item type
     * - Recommended portfolio sections
     * - Suggested skills
     * - Experience recommendation
     * - Education recommendation
     * - Certification recommendation
     * - Integration recommendation
     */
    fun getPreference(
        profession: Profession
    ): CategoryPreference
}