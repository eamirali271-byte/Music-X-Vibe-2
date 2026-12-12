package com.musicxvibe.app.ui.theme

import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Applies smooth smart unblur when the user touches/scrolls behind the centered player card
 * and re-blurs automatically after the configured delay.
 */
@Composable
fun SmartBackdropContainer(
    baseBlurDp: Float,
    isTemporarilyUnblurred: Boolean,
    unblurWhileTouching: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val targetBlur = if (unblurWhileTouching && isTemporarilyUnblurred) {
        (baseBlurDp * 0.12f).coerceAtLeast(1.5f)
    } else {
        baseBlurDp
    }

    val animatedBlur by animateFloatAsState(
        targetValue = targetBlur,
        animationSpec = tween(durationMillis = 280),
        label = "smart_backdrop_blur"
    )

    val animatedAlpha by animateFloatAsState(
        targetValue = if (unblurWhileTouching && isTemporarilyUnblurred) 0.92f else 0.45f,
        animationSpec = tween(durationMillis = 280),
        label = "smart_backdrop_alpha"
    )

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(radius = animatedBlur.dp)
    } else {
        Modifier
    }

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier)
                .alpha(animatedAlpha)
        ) {
            content()
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (isTemporarilyUnblurred) 0.35f else 0.72f))
            )
        }
    }
}
