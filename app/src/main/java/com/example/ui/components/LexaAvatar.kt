package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.LexaThemeAccess

@Composable
fun LexaAvatar(
    size: Dp,
    modifier: Modifier = Modifier,
    isAnimated: Boolean = false,
    ringWidth: Dp = 2.5.dp
) {
    val lexaColors = LexaThemeAccess.colors
    val infiniteTransition = rememberInfiniteTransition(label = "avatar_halo")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isAnimated) 2200 else 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "halo_rotation"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isAnimated) 1.07f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_pulse"
    )

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_lexa_avatar)
    } else {
        null
    }

    val ringColors = if (lexaColors.gradientColors.size >= 2) {
        lexaColors.gradientColors + lexaColors.gradientColors.first()
    } else {
        listOf(lexaColors.glowPrimary, lexaColors.glowSecondary, lexaColors.glowPrimary)
    }

    Box(
        modifier = modifier
            .size(size)
            .scale(if (isAnimated) pulse else 1f),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .rotate(if (isAnimated || lexaColors.isMulticolor) rotation else 0f)
                .clip(CircleShape)
                .background(Brush.sweepGradient(ringColors))
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(ringWidth)
                .clip(CircleShape)
        ) {
            AsyncImage(
                model = R.drawable.img_lexa_avatar,
                contentDescription = stringResource(R.string.cd_lexa_avatar),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
