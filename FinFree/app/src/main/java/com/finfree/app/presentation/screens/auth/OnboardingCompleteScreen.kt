package com.finfree.app.presentation.screens.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.*
import com.finfree.app.presentation.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun OnboardingCompleteScreen(
    userName: String = "User",
    onNavigateToHome: () -> Unit = {}
) {
    // ===== ANIMATIONS =====
    val checkScale = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val cardsAlpha = remember { Animatable(0f) }
    val buttonAlpha = remember { Animatable(0f) }

    val glowPulse = rememberInfiniteTransition(label = "glow")
    val glowScale by glowPulse.animateFloat(
        initialValue = 1f, targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ), label = "glowScale"
    )
    val glowAlpha by glowPulse.animateFloat(
        initialValue = 0.35f, targetValue = 0.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ), label = "glowAlpha"
    )

    LaunchedEffect(Unit) {
        checkScale.animateTo(
            1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
        )
        delay(250)
        textAlpha.animateTo(1f, tween(500))
        delay(150)
        cardsAlpha.animateTo(1f, tween(400))
        delay(150)
        buttonAlpha.animateTo(1f, tween(350))
    }

    // Readable name: capitalize first letter, use "there" if blank
    val displayName = userName.trim().ifEmpty { "there" }
        .replaceFirstChar { it.uppercase() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(DarkBackground, Color(0xFF0A1628), DarkSurface)
                )
            )
    ) {
        // Subtle decorative background
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(EmeraldPrimary.copy(alpha = 0.03f), 280f, Offset(size.width * 0.85f, size.height * 0.15f))
            drawCircle(Color(0xFF667EEA).copy(alpha = 0.025f), 220f, Offset(size.width * 0.15f, size.height * 0.75f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(0.6f))

            // ===== SUCCESS ICON — compact, no overlap =====
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(160.dp) // Fixed bounding box prevents overlap
            ) {
                val composition by rememberLottieComposition(LottieCompositionSpec.Asset("onboarding_success.json"))
                val progress by animateLottieCompositionAsState(
                    composition,
                    iterations = 1 // Play once for success
                )
                
                if (composition != null) {
                    LottieAnimation(
                        composition = composition,
                        progress = { progress },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Pulsating glow ring
                    Surface(
                        modifier = Modifier.size(110.dp).scale(glowScale).alpha(glowAlpha),
                        shape = CircleShape,
                        color = EmeraldPrimary.copy(alpha = 0.12f)
                    ) {}

                    // Inner glow
                    Surface(
                        modifier = Modifier.size(90.dp).scale(checkScale.value),
                        shape = CircleShape,
                        color = EmeraldPrimary.copy(alpha = 0.08f)
                    ) {}

                    // Main check circle
                    Surface(
                        modifier = Modifier.size(72.dp).scale(checkScale.value),
                        shape = CircleShape,
                        color = Color.Transparent
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.background(
                                Brush.linearGradient(listOf(EmeraldPrimary, Color(0xFF00C853))),
                                CircleShape
                            )
                        ) {
                            Icon(
                                Icons.Default.Check,
                                "Success",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ===== SINGLE STRONG HEADLINE — no redundant titles =====
            Column(
                modifier = Modifier.alpha(textAlpha.value),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "You're All Set, $displayName! 🎉",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    letterSpacing = (-0.3).sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Your journey to financial freedom\nstarts right now.",
                    fontSize = 15.sp,
                    color = Color.White.copy(alpha = 0.7f), // ← Higher contrast than TextSecondary
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ===== FEATURE CARDS — consistent emoji style =====
            Column(
                modifier = Modifier.alpha(cardsAlpha.value),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FeatureHighlightCard(
                    emoji = "💸",
                    title = "Smart Expense Tracking",
                    subtitle = "Auto-detect expenses from SMS & bank notifications",
                    accentColor = Color(0xFF42A5F5)
                )
                FeatureHighlightCard(
                    emoji = "📊",
                    title = "Budgets & Analytics",
                    subtitle = "Set spending limits and see where your money goes",
                    accentColor = EmeraldPrimary
                )
                FeatureHighlightCard(
                    emoji = "🎯",
                    title = "Goals & Savings",
                    subtitle = "Track your saving targets with visual progress",
                    accentColor = Color(0xFFFF7043)
                )
            }

            Spacer(modifier = Modifier.weight(0.8f))

            // ===== CTA BUTTON — tighter spacing =====
            Button(
                onClick = onNavigateToHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .alpha(buttonAlpha.value),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(listOf(EmeraldPrimary, Color(0xFF00C853))),
                            RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Let's Go! 🚀",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FeatureHighlightCard(
    emoji: String,
    title: String,
    subtitle: String,
    accentColor: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(accentColor.copy(alpha = 0.1f), Color.Transparent)
                    ),
                    RoundedCornerShape(14.dp)
                )
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(12.dp),
                color = accentColor.copy(alpha = 0.15f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = emoji, fontSize = 22.sp)
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.65f), // ← Better contrast
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
