package com.example.nutrisport.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.navigation3.ui.NavDisplay

private const val SLIDE_OFFSET_PX = 300
private const val SLIDE_DURATION_MS = 300
private const val FADE_DURATION_MS = 200

/** Navigation metadata for a screen that slides in when opened and back out when closed. */
val slideTransitions: Map<String, Any> = NavDisplay.transitionSpec {
    slideInHorizontally(
        initialOffsetX = { SLIDE_OFFSET_PX },
        animationSpec = tween(SLIDE_DURATION_MS)
    ) togetherWith fadeOut(tween(FADE_DURATION_MS))
} + NavDisplay.popTransitionSpec {
    slideInHorizontally(
        initialOffsetX = { -SLIDE_OFFSET_PX },
        animationSpec = tween(SLIDE_DURATION_MS)
    ) + fadeIn(tween(FADE_DURATION_MS)) togetherWith
        slideOutHorizontally(
            targetOffsetX = { -SLIDE_OFFSET_PX },
            animationSpec = tween(SLIDE_DURATION_MS)
        ) + fadeOut(tween(FADE_DURATION_MS))
}
