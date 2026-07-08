package com.kiladarbar.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kiladarbar.R
import com.kiladarbar.ui.components.GoldParticleCanvas
import com.kiladarbar.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {

    /* ── Entrance animation ── */
    val bgAlpha        = remember { Animatable(0f) }
    val medallionScale = remember { Animatable(0.72f) }
    val medallionAlpha = remember { Animatable(0f) }
    val dividerScaleX  = remember { Animatable(0f) }
    val taglineAlpha   = remember { Animatable(0f) }

    /* ── Continuous ambient motion ── */
    val loop = rememberInfiniteTransition(label = "loop")
    val arcRotation by loop.animateFloat(
        initialValue  = 0f,
        targetValue   = 360f,
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing)),
        label         = "arc",
    )
    val glowPulse by loop.animateFloat(
        initialValue  = 0.35f,
        targetValue   = 0.6f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label         = "glow",
    )

    LaunchedEffect(Unit) {
        bgAlpha.animateTo(1f, tween(450))
        medallionAlpha.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        medallionScale.animateTo(1f, spring(Spring.DampingRatioLowBouncy, Spring.StiffnessLow))
        delay(250)
        dividerScaleX.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
        taglineAlpha.animateTo(1f, tween(500))
        delay(1500)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Obsidian, Color(0xFF17090B), Obsidian),
                )
            )
            .alpha(bgAlpha.value),
        contentAlignment = Alignment.Center,
    ) {
        /* Ambient gold particles */
        GoldParticleCanvas(
            modifier     = Modifier.fillMaxSize(),
            count        = 40,
            canvasWidth  = 400.dp,
            canvasHeight = 800.dp,
        )

        /* Warm radial glow anchoring the composition */
        Box(
            modifier = Modifier
                .size(520.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Maroon.copy(alpha = 0.30f), Color.Transparent),
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(36.dp),
        ) {
            /* ── Royal medallion ── */
            Box(
                modifier = Modifier
                    .size(230.dp)
                    .scale(medallionScale.value)
                    .alpha(medallionAlpha.value),
                contentAlignment = Alignment.Center,
            ) {
                /* Soft gold halo */
                Box(
                    modifier = Modifier
                        .size(230.dp)
                        .alpha(glowPulse)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Gold.copy(alpha = 0.5f), Color.Transparent),
                            )
                        )
                )

                /* Rotating gold arc — doubles as the loader */
                Canvas(
                    modifier = Modifier
                        .size(214.dp)
                        .rotate(arcRotation),
                ) {
                    drawArc(
                        brush      = Brush.sweepGradient(
                            colors = listOf(Color.Transparent, GoldLight, Gold, Color.Transparent),
                        ),
                        startAngle = 0f,
                        sweepAngle = 270f,
                        useCenter  = false,
                        style      = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                    )
                }

                /* Faint static ring */
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(CircleShape)
                        .border(1.dp, Gold.copy(alpha = 0.22f), CircleShape)
                )

                /* Ivory disc holding the full-colour logo */
                Box(
                    modifier = Modifier
                        .size(176.dp)
                        .clip(CircleShape)
                        .background(Ivory)
                        .border(1.5.dp, Gold.copy(alpha = 0.75f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter            = painterResource(R.drawable.logo_two),
                        contentDescription = "Kila Darbar",
                        modifier           = Modifier.size(150.dp),
                        contentScale       = ContentScale.Fit,
                    )
                }
            }

            /* ── Divider + tagline ── */
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier
                        .scale(scaleX = dividerScaleX.value, scaleY = 1f)
                        .alpha(dividerScaleX.value),
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(Modifier.width(48.dp).height(1.dp).background(
                        Brush.horizontalGradient(listOf(Color.Transparent, Gold.copy(alpha = 0.7f)))
                    ))
                    Box(
                        Modifier
                            .size(6.dp)
                            .rotate(45f)
                            .background(Gold)
                    )
                    Box(Modifier.width(48.dp).height(1.dp).background(
                        Brush.horizontalGradient(listOf(Gold.copy(alpha = 0.7f), Color.Transparent))
                    ))
                }

                Text(
                    text          = "ROYAL MUGHAL CUISINE",
                    fontSize      = 12.sp,
                    fontWeight    = FontWeight.Medium,
                    color         = Gold.copy(alpha = 0.85f),
                    letterSpacing = 4.sp,
                    modifier      = Modifier.alpha(taglineAlpha.value),
                )
            }
        }
    }
}
