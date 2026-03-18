package com.finfree.app.presentation.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.navigation.NavBackStackEntry

/**
 * Navigation transition animations for FinFree.
 *
 * Usage in AppNavGraph:
 *   composable(
 *       route = Screen.MainHome.route,
 *       enterTransition = { NavAnimations.slideInRight() },
 *       exitTransition = { NavAnimations.slideOutLeft() },
 *       popEnterTransition = { NavAnimations.slideInLeft() },
 *       popExitTransition = { NavAnimations.slideOutRight() }
 *   ) { ... }
 */
object NavAnimations {
    private const val DURATION = 300

    // ===== Slide Transitions =====
    fun slideInRight(): EnterTransition = slideInHorizontally(
        initialOffsetX = { it },
        animationSpec = tween(DURATION)
    ) + fadeIn(animationSpec = tween(DURATION))

    fun slideOutLeft(): ExitTransition = slideOutHorizontally(
        targetOffsetX = { -it / 3 },
        animationSpec = tween(DURATION)
    ) + fadeOut(animationSpec = tween(DURATION))

    fun slideInLeft(): EnterTransition = slideInHorizontally(
        initialOffsetX = { -it },
        animationSpec = tween(DURATION)
    ) + fadeIn(animationSpec = tween(DURATION))

    fun slideOutRight(): ExitTransition = slideOutHorizontally(
        targetOffsetX = { it },
        animationSpec = tween(DURATION)
    ) + fadeOut(animationSpec = tween(DURATION))

    // ===== Vertical Slide (for bottom sheets, modals) =====
    fun slideInUp(): EnterTransition = slideInVertically(
        initialOffsetY = { it },
        animationSpec = tween(DURATION)
    ) + fadeIn(animationSpec = tween(DURATION))

    fun slideOutDown(): ExitTransition = slideOutVertically(
        targetOffsetY = { it },
        animationSpec = tween(DURATION)
    ) + fadeOut(animationSpec = tween(DURATION))

    // ===== Fade (for tab switching) =====
    fun fadeInTab(): EnterTransition = fadeIn(
        animationSpec = tween(200)
    )

    fun fadeOutTab(): ExitTransition = fadeOut(
        animationSpec = tween(200)
    )

    // ===== Scale + Fade (for detail screens) =====
    fun scaleIn(): EnterTransition = scaleIn(
        initialScale = 0.92f,
        animationSpec = tween(DURATION)
    ) + fadeIn(animationSpec = tween(DURATION))

    fun scaleOut(): ExitTransition = scaleOut(
        targetScale = 0.92f,
        animationSpec = tween(DURATION)
    ) + fadeOut(animationSpec = tween(DURATION))
}
