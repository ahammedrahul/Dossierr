package com.example.dossierr.features.splash

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.PeopleAlt
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds

private data class SplashFeatureItem(
    val title: String,
    val icon: ImageVector,
    val description: String,
)

@Composable
fun SplashScreen(
    @Suppress("UNUSED_PARAMETER") viewModel: SplashViewModel = hiltViewModel(),
) {
    val features = remember {
        listOf(
            SplashFeatureItem("CV", Icons.Outlined.Description, "Preparing Resume & Bio"),
            SplashFeatureItem("Projects", Icons.Outlined.Folder, "Showcasing Works"),
            SplashFeatureItem("Education", Icons.Outlined.School, "Academic Background"),
            SplashFeatureItem("Certificates", Icons.Default.CardMembership, "Verified Credentials"),
            SplashFeatureItem("Skills", Icons.Outlined.Lightbulb, "Core Competencies"),
            SplashFeatureItem("Connections", Icons.Outlined.PeopleAlt, "Professional Network"),
            SplashFeatureItem("Contact", Icons.Outlined.AlternateEmail, "Reaching Out"),
        )
    }

    var activeFeatureIndex by remember { mutableIntStateOf(0) }
    var startAnimation by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        startAnimation = true
        while (true) {
            delay(2200.milliseconds)
            activeFeatureIndex = (activeFeatureIndex + 1) % features.size
        }
    }

    val darkAquaGradient = remember {
        Brush.horizontalGradient(
            colors = listOf(
                Color(0xFF005C97),
                Color(0xFF0083B0),
                Color(0xFF00B4DB),
            ),
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "SplashOrbit")

    // Continuous smooth circular rotation around Dossier logo
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "OrbitAngle",
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "PulseScale",
    )

    val logoScale by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.4f,
        animationSpec = tween(
            durationMillis = 800,
            easing = FastOutSlowInEasing,
        ),
        label = "LogoScale",
    )



    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Center Circulating Logo & Feature Orbit Showcase
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(330.dp)
                    .padding(8.dp),
            ) {
                // Background Orbit Track Ring
                Canvas(modifier = Modifier.size(250.dp)) {
                    drawCircle(
                        color = Color(0xFF0083B0).copy(alpha = 0.25f),
                        style = Stroke(
                            width = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f),
                        ),
                    )
                }

                // Central Brand Identity (Logo + Name)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .scale(logoScale)
                            .size(92.dp),
                    ) {
                        // Pulsing glow border
                        Box(
                            modifier = Modifier
                                .scale(pulseScale)
                                .size(92.dp)
                                .clip(CircleShape)
                                .background(darkAquaGradient),
                        )

                        // Inner Badge
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.background),
                        ) {
                            Text(
                                text = "D",
                                fontSize = 44.sp,
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(brush = darkAquaGradient),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    AnimatedVisibility(
                        visible = startAnimation,
                        enter = fadeIn(tween(600)) + slideInVertically(tween(600)),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "DOSSIERR",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp,
                                style = TextStyle(brush = darkAquaGradient),
                            )

                            Text(
                                text = "Build • Connect • Grow",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Circulating Icons (CV to Contact) with Title Badges orbiting around Logo
                val radiusDp = 125.dp
                features.forEachIndexed { index, item ->
                    val isActive = index == activeFeatureIndex
                    val currentAngleDegrees = orbitAngle + index * (360f / features.size) - 90f
                    val angleRad = Math.toRadians(currentAngleDegrees.toDouble())
                    val xOffset = (radiusDp.value * cos(angleRad)).dp
                    val yOffset = (radiusDp.value * sin(angleRad)).dp

                    val itemScale by animateFloatAsState(
                        targetValue = if (isActive) 1.25f else 0.95f,
                        animationSpec = tween(300),
                        label = "ItemScale_$index",
                    )

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset(x = xOffset, y = yOffset)
                            .scale(itemScale),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isActive) Color(0xFF0083B0) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                                contentColor = if (isActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                shadowElevation = if (isActive) 6.dp else 2.dp,
                                border = BorderStroke(
                                    width = if (isActive) 2.dp else 1.dp,
                                    brush = if (isActive) darkAquaGradient else Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFF0083B0).copy(alpha = 0.4f),
                                            Color(0xFF00B4DB).copy(alpha = 0.4f),
                                        )
                                    ),
                                ),
                                modifier = Modifier.size(if (isActive) 40.dp else 32.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title,
                                        modifier = Modifier.size(if (isActive) 20.dp else 16.dp),
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isActive) Color(0xFF0083B0) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                border = if (isActive) BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)) else null,
                            ) {
                                Text(
                                    text = item.title,
                                    fontSize = if (isActive) 10.sp else 9.sp,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Active Feature Title & Subtitle Info Badge
            AnimatedContent(
                targetState = features[activeFeatureIndex],
                transitionSpec = {
                    (fadeIn(tween(300)) + slideInVertically { it / 2 }) togetherWith (fadeOut(tween(200)))
                },
                label = "ActiveFeatureText",
            ) { activeItem ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, Color(0xFF0083B0).copy(alpha = 0.3f)),
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF00B4DB)),
                        )
                        Text(
                            text = "${activeItem.title}  •  ${activeItem.description}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }


    }
}

