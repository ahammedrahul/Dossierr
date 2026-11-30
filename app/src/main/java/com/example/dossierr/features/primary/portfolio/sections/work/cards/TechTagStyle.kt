package com.example.dossierr.features.primary.portfolio.sections.work.cards

import androidx.compose.ui.graphics.Color

internal data class TechTagStyle(
    val backgroundColor: Color,
    val borderColor: Color,
    val textColor: Color
)

internal fun getTechTagStyle(tech: String): TechTagStyle {
    val name = tech.lowercase().trim()
    return when {
        name.contains("kotlin") -> TechTagStyle(
            backgroundColor = Color(0xFFE6F9F6),
            borderColor = Color(0xFFB2EBF2),
            textColor = Color(0xFF00838F)
        )
        name.contains("java") -> TechTagStyle(
            backgroundColor = Color(0xFFE8F5E9),
            borderColor = Color(0xFFC8E6C9),
            textColor = Color(0xFF2E7D32)
        )
        name.contains("compose") || name.contains("jetpack") -> TechTagStyle(
            backgroundColor = Color(0xFFF3E5F5),
            borderColor = Color(0xFFE1BEE7),
            textColor = Color(0xFF7B1FA2)
        )
        name.contains("android") -> TechTagStyle(
            backgroundColor = Color(0xFFE8F5E9),
            borderColor = Color(0xFFA5D6A7),
            textColor = Color(0xFF1B5E20)
        )
        name.contains("python") -> TechTagStyle(
            backgroundColor = Color(0xFFFFF8E1),
            borderColor = Color(0xFFFFE082),
            textColor = Color(0xFFF57F17)
        )
        name.contains("react") || name.contains("flutter") || name.contains("swift") || name.contains("js") -> TechTagStyle(
            backgroundColor = Color(0xFFE3F2FD),
            borderColor = Color(0xFF90CAF9),
            textColor = Color(0xFF1565C0)
        )
        else -> {
            val palettes = listOf(
                TechTagStyle(Color(0xFFE6F9F6), Color(0xFFB2EBF2), Color(0xFF00838F)),
                TechTagStyle(Color(0xFFE8F5E9), Color(0xFFC8E6C9), Color(0xFF2E7D32)),
                TechTagStyle(Color(0xFFF3E5F5), Color(0xFFE1BEE7), Color(0xFF7B1FA2)),
                TechTagStyle(Color(0xFFFFF8E1), Color(0xFFFFE082), Color(0xFFF57F17)),
                TechTagStyle(Color(0xFFE3F2FD), Color(0xFF90CAF9), Color(0xFF1565C0)),
                TechTagStyle(Color(0xFFFBE9E7), Color(0xFFFFAB91), Color(0xFFD84315))
            )
            val index = kotlin.math.abs(tech.hashCode()) % palettes.size
            palettes[index]
        }
    }
}
