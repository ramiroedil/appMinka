package com.example.likenotion.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.navigation.NavBackStackEntry

object NavigationAnimations {
    private const val ANIMATION_DURATION = 200

    fun slideHorizontal(): AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        slideInHorizontally(
            initialOffsetX = { it },
            animationSpec = tween(ANIMATION_DURATION)
        ) + androidx.compose.animation.fadeIn(animationSpec = tween(ANIMATION_DURATION))
    }

    fun slideHorizontalExit(): AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        slideOutHorizontally(
            targetOffsetX = { -it },
            animationSpec = tween(ANIMATION_DURATION)
        ) + androidx.compose.animation.fadeOut(animationSpec = tween(ANIMATION_DURATION))
    }

    fun slideHorizontalPop(): AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        slideInHorizontally(
            initialOffsetX = { -it },
            animationSpec = tween(ANIMATION_DURATION)
        ) + androidx.compose.animation.fadeIn(animationSpec = tween(ANIMATION_DURATION))
    }

    fun slideHorizontalPopExit(): AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        slideOutHorizontally(
            targetOffsetX = { it },
            animationSpec = tween(ANIMATION_DURATION)
        ) + androidx.compose.animation.fadeOut(animationSpec = tween(ANIMATION_DURATION))
    }

    fun slideVertical(): AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        slideInVertically(
            initialOffsetY = { it },
            animationSpec = tween(ANIMATION_DURATION)
        ) + androidx.compose.animation.fadeIn(animationSpec = tween(ANIMATION_DURATION))
    }

    fun slideVerticalExit(): AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        slideOutVertically(
            targetOffsetY = { it },
            animationSpec = tween(ANIMATION_DURATION)
        ) + androidx.compose.animation.fadeOut(animationSpec = tween(ANIMATION_DURATION))
    }

    fun fadeIn(): AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        androidx.compose.animation.fadeIn(animationSpec = tween(150))
    }

    fun fadeOut(): AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        androidx.compose.animation.fadeOut(animationSpec = tween(150))
    }
}
