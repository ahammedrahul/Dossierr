package com.example.dossierr.features.primary.home

data class ProjectUiModel(
    val id: String,
    val title: String,
    val heading: String,
    val description: String,
    val imageUrl: String,
    val techStack: List<String>,
    val likeCount: Int = 0,
    val isLiked: Boolean = false,
    val category: String
)

data class HomeUiState(
    val isLoading: Boolean = false,
    val projects: List<ProjectUiModel> = emptyList(),
    val categories: List<String> = listOf("All Projects", "Android", "Web App", "Full Stack", "UI/UX"),
    val selectedCategory: String = "All Projects",
    val errorMessage: String? = null
) {
    val filteredProjects: List<ProjectUiModel>
        get() = if (selectedCategory == "All Projects") {
            projects
        } else {
            projects.filter { it.category == selectedCategory }
        }
}