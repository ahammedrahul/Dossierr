package com.example.dossierr.features.primary.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage

// =========================================================
// Dark Aqua Theme Palette & Gradients
// =========================================================

private val DarkAquaPrimary = Color(0xFF0083B0)
private val DarkAquaSecondary = Color(0xFF00B4DB)
private val DarkAquaBadgeBg = Color(0xFFE0F7FA)

private val DarkAquaGradient = Brush.horizontalGradient(
    colors = listOf(
        DarkAquaPrimary,
        DarkAquaSecondary
    )
)

// =========================================================
// Project Data Model
// =========================================================

data class ProjectItem(
    val id: String,
    val title: String,
    val heading: String,
    val description: String,
    val imageUrl: String,
    val techStack: List<String>,
    val initialLikeCount: Int = 0,
    val category: String
)

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val projects = remember {
        listOf(
            ProjectItem(
                id = "1",
                title = "Dossier App",
                heading = "Turn Work into Organizational Impact",
                description = "SaaS workspace application for managing engineering portfolios, project metrics, and team contributions seamlessly.",
                imageUrl = "https://images.unsplash.com/photo-1507238691740-187a5b1d37b8?w=800",
                techStack = listOf("Kotlin", "Jetpack Compose", "Hilt", "Coroutines"),
                initialLikeCount = 142,
                category = "Android"
            ),
            ProjectItem(
                id = "2",
                title = "VedaHead",
                heading = "Next-Gen Productivity Planner & Timer",
                description = "Comprehensive study planner featuring Pomodoro analytics, custom task boards, and dynamic habit tracking.",
                imageUrl = "https://images.unsplash.com/photo-1517842645767-c639042777db?w=800",
                techStack = listOf("React", "Node.js", "MongoDB", "Tailwind CSS"),
                initialLikeCount = 98,
                category = "Web App"
            ),
            ProjectItem(
                id = "3",
                title = "ZoomDish",
                heading = "Real-time Food Delivery & Discovery",
                description = "Modern food discovery web app with live order tracking, interactive menus, and sleek cart management.",
                imageUrl = "https://images.unsplash.com/photo-1526367790999-0150786686a2?w=800",
                techStack = listOf("MERN Stack", "Express", "Redux Toolkit"),
                initialLikeCount = 215,
                category = "Full Stack"
            )
        )
    }

    val categories = remember { listOf("All Projects", "Android", "Web App", "Full Stack", "UI/UX") }
    var selectedCategory by remember { mutableStateOf("All Projects") }

    val listState = rememberLazyListState()

    val filteredProjects = remember(selectedCategory) {
        projects.filter { selectedCategory == "All Projects" || it.category == selectedCategory }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // =================================================
        // Category Filter Horizontal Row
        // =================================================

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(categories) { index, category ->
                    val isSelected = selectedCategory == category

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .then(
                                if (isSelected) {
                                    Modifier.background(DarkAquaGradient)
                                } else {
                                    Modifier
                                        .background(Color(0xFFF8FAFC))
                                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(50.dp))
                                }
                            )
                            .clickable { selectedCategory = category }
                            .padding(horizontal = 18.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = category,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) Color.White else Color(0xFF475569)
                        )
                    }
                }
            }
        }

        // =================================================
        // Animated Project Cards Listing
        // =================================================

        itemsIndexed(
            items = filteredProjects,
            key = { _, project -> project.id }
        ) { index, project ->

            // Calculate scrolling progress ratio for dynamic animation
            val itemInfo = remember {
                derivedStateOf {
                    listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == project.id }
                }
            }

            val animationProgress by remember {
                derivedStateOf {
                    val info = itemInfo.value ?: return@derivedStateOf 1f
                    val viewportHeight = listState.layoutInfo.viewportSize.height.toFloat()
                    if (viewportHeight == 0f) return@derivedStateOf 1f

                    val itemTop = info.offset.toFloat()
                    // Progressive entry calculation from bottom to top
                    ((viewportHeight - itemTop) / (viewportHeight * 0.35f)).coerceIn(0f, 1f)
                }
            }

            val alphaAnim by animateFloatAsState(
                targetValue = animationProgress,
                animationSpec = tween(durationMillis = 300),
                label = "CardAlphaAnimation"
            )

            val scaleAnim by animateFloatAsState(
                targetValue = 0.92f + (0.08f * animationProgress),
                animationSpec = tween(durationMillis = 300),
                label = "CardScaleAnimation"
            )

            val translationYAnim by animateFloatAsState(
                targetValue = (1f - animationProgress) * 60f,
                animationSpec = tween(durationMillis = 300),
                label = "CardTranslationYAnimation"
            )

            ProjectCard(
                project = project,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .graphicsLayer {
                        alpha = alphaAnim
                        scaleX = scaleAnim
                        scaleY = scaleAnim
                        translationY = translationYAnim
                    }
            )
        }
    }
}

// =========================================================
// Individual Project Card Composable
// =========================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProjectCard(
    project: ProjectItem,
    modifier: Modifier = Modifier
) {
    var isLiked by remember { mutableStateOf(false) }
    var likeCount by remember { mutableStateOf(project.initialLikeCount) }
    var showMenu by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = Color(0xFFE2E8F0),
                shape = RoundedCornerShape(20.dp)
            ),
        color = Color.White,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {

            // Image Banner Area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(Color(0xFFF1F5F9))
            ) {
                AsyncImage(
                    model = project.imageUrl,
                    contentDescription = project.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.TopStart)
                        .background(
                            brush = DarkAquaGradient,
                            shape = RoundedCornerShape(50.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = project.category,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // Card Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = project.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = project.heading,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DarkAquaPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MoreVert,
                                contentDescription = "More Options",
                                tint = Color(0xFF64748B)
                            )
                        }

                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("View Details") },
                                onClick = { showMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Share Project") },
                                onClick = { showMenu = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Bookmark") },
                                onClick = { showMenu = false }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = project.description,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF475569),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    project.techStack.forEach { tech ->
                        Box(
                            modifier = Modifier
                                .background(DarkAquaBadgeBg, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = tech,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = DarkAquaPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Footer Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .clickable {
                                isLiked = !isLiked
                                if (isLiked) likeCount++ else likeCount--
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Like Project",
                            tint = if (isLiked) Color(0xFFE11D48) else Color(0xFF64748B),
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = "$likeCount",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF475569)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(
                                brush = DarkAquaGradient,
                                shape = RoundedCornerShape(50.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Explore",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}