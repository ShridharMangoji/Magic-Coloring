package com.shritechkit.magiccoloring.engine

import android.graphics.Bitmap
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.shritechkit.magiccoloring.data.model.AgeGroup
import com.shritechkit.magiccoloring.data.model.AnimationType
import com.shritechkit.magiccoloring.data.model.ArtworkSnapshot
import com.shritechkit.magiccoloring.data.model.CanvasBackground
import com.shritechkit.magiccoloring.data.model.ColoringPage
import com.shritechkit.magiccoloring.data.model.Difficulty
import com.shritechkit.magiccoloring.data.model.MagicEffectType
import com.shritechkit.magiccoloring.data.model.VectorIllustration
import com.shritechkit.magiccoloring.engine.VectorGeometryEngine.drawCanvasBackground
import com.shritechkit.magiccoloring.engine.VectorGeometryEngine.drawPlacedStickers
import com.shritechkit.magiccoloring.engine.VectorGeometryEngine.drawStrokeList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Signature Magic Animation & Effects Canvas.
 * Preserves EVERY color, stroke, and sticker created by the child while animating
 * semantic partGroups per AnimationType, with full replay/stop and reduced-motion support.
 */
@Composable
fun MagicAnimatedArtworkCanvas(
    illustration: VectorIllustration?,
    snapshot: ArtworkSnapshot,
    background: CanvasBackground,
    animationType: AnimationType,
    magicEffect: MagicEffectType,
    isPlaying: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    pdfPageIndex: Int = -1
) {
    val context = LocalContext.current
    val pdfAnimatedBitmap by produceState<Bitmap?>(
        initialValue = null,
        key1 = pdfPageIndex,
        key2 = snapshot,
        key3 = background
    ) {
        value = if (pdfPageIndex >= 0) {
            withContext(Dispatchers.IO) {
                val tempPage = ColoringPage(
                    id = "anim_$pdfPageIndex",
                    title = "",
                    categoryId = "",
                    templateId = illustration?.templateId ?: "unicorn",
                    difficulty = Difficulty.EASY,
                    ageGroup = AgeGroup.AGES_3_5,
                    isPremium = false,
                    animationType = animationType,
                    pdfPageIndex = pdfPageIndex
                )
                PdfSketchEngine.renderCompositeArtworkBitmap(
                    context = context,
                    page = tempPage,
                    snapshot = snapshot,
                    background = background,
                    sizePx = 640
                )
            }
        } else {
            null
        }
    }

    val infinite = rememberInfiniteTransition(label = "magic_life")
    val rawPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "magic_phase"
    )
    val phase = if (isPlaying && !reducedMotion) rawPhase else 0f
    val rad = phase * 2f * PI.toFloat()

    Canvas(modifier = modifier.fillMaxSize()) {
        drawCanvasBackground(background)
        val s = min(size.width, size.height)
        val ox = (size.width - s) / 2f
        val oy = (size.height - s) / 2f
        val cx = ox + s * 0.5f
        val cy = oy + s * 0.5f

        // Global scene motion per animation template
        val globalDx: Float
        val globalDy: Float
        val globalScaleX: Float
        val globalScaleY: Float
        val globalRotDeg: Float
        when {
            !isPlaying || reducedMotion -> {
                globalDx = 0f
                globalDy = 0f
                globalScaleX = 1f
                globalScaleY = 1f
                globalRotDeg = 0f
            }
            animationType == AnimationType.BUTTERFLY -> {
                globalDx = sin(rad) * s * 0.045f
                globalDy = sin(rad * 2f) * s * 0.045f
                globalScaleX = if (pdfAnimatedBitmap != null) 0.90f + 0.10f * cos(rad * 5f) else 1f
                globalScaleY = 1f
                globalRotDeg = sin(rad) * 4.5f
            }
            animationType == AnimationType.ROCKET -> {
                globalDx = sin(rad * 6f) * s * 0.008f
                globalDy = -((phase * 0.12f) % 0.12f) * s + sin(rad) * s * 0.02f
                globalScaleX = 1f
                globalScaleY = 1f + sin(rad * 6f) * 0.015f
                globalRotDeg = sin(rad * 4f) * 1.8f
            }
            animationType == AnimationType.FISH -> {
                globalDx = sin(rad) * s * 0.055f
                globalDy = cos(rad * 2f) * s * 0.028f
                globalScaleX = 1f + sin(rad * 3f) * 0.025f
                globalScaleY = 1f
                globalRotDeg = cos(rad) * 3.5f
            }
            animationType == AnimationType.DINOSAUR -> {
                globalDx = 0f
                globalDy = -kotlin.math.abs(sin(rad * 2f)) * s * 0.038f
                globalScaleX = 1f + kotlin.math.abs(sin(rad * 2f)) * 0.02f
                globalScaleY = 1f - kotlin.math.abs(sin(rad * 2f)) * 0.015f
                globalRotDeg = sin(rad * 2f) * 3f
            }
            animationType == AnimationType.FLOWER -> {
                globalDx = 0f
                globalDy = sin(rad) * s * 0.012f
                val bloom = 1f + sin(rad * 2f) * 0.04f
                globalScaleX = bloom
                globalScaleY = bloom
                globalRotDeg = sin(rad) * 3.2f
            }
            else -> {
                globalDx = 0f
                globalDy = sin(rad) * s * 0.016f
                val pulse = 1f + sin(rad) * 0.022f
                globalScaleX = pulse
                globalScaleY = pulse
                globalRotDeg = sin(rad) * 2.2f
            }
        }

        // Background magic aura for Unicorn / Sun / Rainbow / Rocket
        if (isPlaying) {
            drawSceneMagicBackdrop(animationType, phase, rad, ox, oy, s)
        }

        withTransform({
            translate(globalDx, globalDy)
            rotate(globalRotDeg, Offset(cx, cy))
            scale(globalScaleX, globalScaleY, Offset(cx, cy))
        }) {
            val bmp = pdfAnimatedBitmap
            if (bmp != null) {
                drawImage(
                    image = bmp.asImageBitmap(),
                    dstOffset = IntOffset(ox.toInt(), oy.toInt()),
                    dstSize = IntSize(s.toInt().coerceAtLeast(1), s.toInt().coerceAtLeast(1))
                )
            } else {
                val outlineColor = if (background == CanvasBackground.BLACK) Color.White else Color(0xFF2D283A)
                val isBlinking = isPlaying && !reducedMotion && (phase in 0.44f..0.49f || phase in 0.90f..0.94f)

                // Draw regions with per-partGroup authentic animations
                illustration?.regions?.forEach { region ->
                    val fillColor = Color(snapshot.regionColors[region.id] ?: region.defaultFillHex)
                    val path = VectorGeometryEngine.buildAndroidPath(region.shape, size.width, size.height).asComposePath()

                    val partTransform: androidx.compose.ui.graphics.drawscope.DrawTransform.() -> Unit = {
                    if (isPlaying && !reducedMotion) {
                        when {
                            animationType == AnimationType.BUTTERFLY && region.partGroup == "left_wing" -> {
                                val flap = 0.72f + 0.28f * cos(rad * 4f)
                                scale(flap, 1f, Offset(cx, cy))
                            }
                            animationType == AnimationType.BUTTERFLY && region.partGroup == "right_wing" -> {
                                val flap = 0.72f + 0.28f * cos(rad * 4f)
                                scale(flap, 1f, Offset(cx, cy))
                            }
                            animationType == AnimationType.UNICORN && region.partGroup == "mane" -> {
                                translate(sin(rad * 2f) * s * 0.015f, cos(rad * 2f) * s * 0.008f)
                            }
                            animationType == AnimationType.UNICORN && region.partGroup == "horn" -> {
                                val glowScale = 1f + 0.08f * sin(rad * 3f)
                                scale(glowScale, glowScale, Offset(ox + s * 0.72f, oy + s * 0.22f))
                            }
                            (animationType == AnimationType.UNICORN || animationType == AnimationType.DINOSAUR) &&
                                region.partGroup == "tail" -> {
                                rotate(sin(rad * 3f) * 10f, Offset(ox + s * 0.30f, oy + s * 0.65f))
                            }
                            animationType == AnimationType.FLOWER && region.partGroup == "petal" -> {
                                val bloom = 0.94f + 0.09f * sin(rad * 2f)
                                scale(bloom, bloom, Offset(ox + s * 0.50f, oy + s * 0.38f))
                            }
                            animationType == AnimationType.FLOWER && region.partGroup == "leaf" -> {
                                rotate(sin(rad * 2f) * 6f, Offset(ox + s * 0.50f, oy + s * 0.70f))
                            }
                            animationType == AnimationType.ROCKET && region.partGroup == "flame" -> {
                                val flicker = 0.85f + 0.28f * sin(rad * 8f)
                                scale(1f, flicker, Offset(ox + s * 0.50f, oy + s * 0.69f))
                            }
                            animationType == AnimationType.FISH && (region.partGroup == "tail" || region.partGroup == "fin") -> {
                                rotate(sin(rad * 4f) * 11f, Offset(ox + s * 0.40f, oy + s * 0.52f))
                            }
                            animationType == AnimationType.FISH && region.partGroup == "bubble" -> {
                                translate(sin(rad * 2f) * s * 0.015f, -((phase * 0.16f) % 0.16f) * s)
                            }
                            animationType == AnimationType.SUN && region.partGroup == "ray" -> {
                                rotate(phase * 36f, Offset(ox + s * 0.50f, oy + s * 0.46f))
                            }
                            (animationType == AnimationType.SUN || animationType == AnimationType.RAINBOW) &&
                                region.partGroup == "cloud" -> {
                                translate(sin(rad) * s * 0.035f, cos(rad * 2f) * s * 0.01f)
                            }
                            region.partGroup == "eye" && isBlinking -> {
                                scale(1f, 0.12f, Offset(cx, cy))
                            }
                        }
                    }
                }

                withTransform(partTransform) {
                    drawPath(path = path, color = fillColor)
                    // Rainbow shimmer highlight or Unicorn horn glow
                    if (isPlaying && animationType == AnimationType.UNICORN && region.partGroup == "horn") {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFFFFE66D).copy(alpha = 0.65f), Color.Transparent),
                                center = Offset(ox + s * 0.74f, oy + s * 0.18f),
                                radius = s * 0.14f
                            ),
                            radius = s * 0.14f,
                            center = Offset(ox + s * 0.74f, oy + s * 0.18f)
                        )
                    }
                    if (isPlaying && animationType == AnimationType.RAINBOW && region.partGroup == "rainbow") {
                        drawPath(
                            path = path,
                            color = Color.White.copy(alpha = 0.14f + 0.14f * sin(rad * 2f))
                        )
                    }
                    drawPath(
                        path = path,
                        color = outlineColor,
                        style = Stroke(width = 5.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }

            // Freehand strokes preserved
            drawStrokeList(snapshot.strokes, Color(background.bgColor))

            // Decorative facial strokes preserved on top
            illustration?.decorativeStrokes?.forEach { pts ->
                if (pts.size >= 2) {
                    val p = Path()
                    p.moveTo(ox + pts[0].first * s, oy + pts[0].second * s)
                    for (i in 1 until pts.size) {
                        p.lineTo(ox + pts[i].first * s, oy + pts[i].second * s)
                    }
                    drawPath(
                        path = p,
                        color = outlineColor,
                        style = Stroke(width = 4.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }

                // Placed Stickers preserved
                drawPlacedStickers(snapshot.stickers, ox, oy, s)
            }
        }

        // Built-in signature animation particles (smoke puffs for Rocket, butterflies for Flower, sparkles for all)
        if (isPlaying) {
            drawSignatureAnimationParticles(animationType, phase, rad, ox, oy, s, reducedMotion)
        }

        // Optional User-Selected Magic Effect Overlay
        if (magicEffect != MagicEffectType.NONE) {
            drawMagicEffectOverlay(magicEffect, phase, rad, ox, oy, s, reducedMotion)
        }
    }
}

private fun DrawScope.drawSceneMagicBackdrop(
    animationType: AnimationType,
    phase: Float,
    rad: Float,
    ox: Float,
    oy: Float,
    s: Float
) {
    val glowColor = when (animationType) {
        AnimationType.SUN -> Color(0xFFFFD76D)
        AnimationType.UNICORN -> Color(0xFF9275F7)
        AnimationType.FISH -> Color(0xFF79C9F5)
        AnimationType.FLOWER -> Color(0xFFFFB5D2)
        AnimationType.ROCKET -> Color(0xFF5352ED)
        else -> Color(0xFFFFE66D)
    }
    val pulseRadius = s * (0.42f + 0.04f * sin(rad))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glowColor.copy(alpha = 0.22f), Color.Transparent),
            center = Offset(ox + s * 0.5f, oy + s * 0.5f),
            radius = pulseRadius
        ),
        radius = pulseRadius,
        center = Offset(ox + s * 0.5f, oy + s * 0.5f)
    )
}

private fun DrawScope.drawSignatureAnimationParticles(
    animationType: AnimationType,
    phase: Float,
    rad: Float,
    ox: Float,
    oy: Float,
    s: Float,
    reducedMotion: Boolean
) {
    val sparkleColors = listOf(Color(0xFFFFD76D), Color(0xFF9275F7), Color(0xFFFF7EB6), Color(0xFF79C9F5))
    when (animationType) {
        AnimationType.ROCKET -> {
            // Friendly engine smoke puffs below rocket
            for (i in 0 until 6) {
                val p = if (reducedMotion) i * 0.15f else (phase + i / 6f) % 1f
                val sx = ox + s * (0.44f + (i % 3) * 0.06f)
                val sy = oy + s * (0.78f + p * 0.18f)
                drawCircle(
                    color = Color(0xFFE0DAF2).copy(alpha = (1f - p) * 0.7f),
                    radius = s * (0.025f + p * 0.035f),
                    center = Offset(sx, sy)
                )
            }
        }
        AnimationType.FISH -> {
            // Rising ocean bubbles
            for (i in 0 until 8) {
                val p = if (reducedMotion) i * 0.12f else (phase + i / 8f) % 1f
                val bx = ox + s * (0.14f + (i * 0.105f)) + sin(rad + i) * s * 0.015f
                val by = oy + s * (0.90f - p * 0.78f)
                drawCircle(
                    color = Color(0xFF79C9F5).copy(alpha = 0.55f),
                    radius = s * (0.015f + (i % 3) * 0.008f),
                    center = Offset(bx, by),
                    style = Stroke(width = 3f)
                )
            }
        }
        AnimationType.FLOWER -> {
            // Two tiny fluttering mini butterflies visiting the blooming flower
            for (b in 0 until 2) {
                val angle = rad + b * PI.toFloat()
                val bx = ox + s * 0.5f + cos(angle) * s * 0.34f
                val by = oy + s * 0.30f + sin(angle * 2f) * s * 0.10f
                val wingScale = if (reducedMotion) 1f else 0.5f + 0.5f * kotlin.math.abs(sin(rad * 6f))
                val color = if (b == 0) Color(0xFFFF7EB6) else Color(0xFF79C9F5)
                drawCircle(color = color, radius = s * 0.024f * wingScale, center = Offset(bx - s * 0.018f, by))
                drawCircle(color = color, radius = s * 0.024f * wingScale, center = Offset(bx + s * 0.018f, by))
                drawCircle(color = Color(0xFF39344B), radius = s * 0.008f, center = Offset(bx, by))
            }
        }
        else -> Unit
    }

    // Delightful twinkling sparkles around every animated artwork
    for (i in 0 until 10) {
        val angle = (i / 10f) * 2f * PI.toFloat() + if (reducedMotion) 0f else rad * 0.5f
        val dist = s * (0.37f + (i % 3) * 0.045f)
        val x = ox + s * 0.5f + cos(angle) * dist
        val y = oy + s * 0.5f + sin(angle) * dist
        val twinkle = if (reducedMotion) 0.85f else 0.35f + 0.65f * kotlin.math.abs(sin(rad * 2f + i))
        drawFourPointStar(
            center = Offset(x, y),
            radius = s * 0.025f * twinkle,
            color = sparkleColors[i % sparkleColors.size].copy(alpha = twinkle)
        )
    }
}

fun DrawScope.drawMagicEffectOverlay(
    effect: MagicEffectType,
    phase: Float,
    rad: Float,
    ox: Float,
    oy: Float,
    s: Float,
    reducedMotion: Boolean
) {
    val rainbow = listOf(
        Color(0xFFFF5252), Color(0xFFFF9838), Color(0xFFFFDD40),
        Color(0xFF4CD97B), Color(0xFF47B5FF), Color(0xFF9275F7), Color(0xFFFF7EB6)
    )
    when (effect) {
        MagicEffectType.NONE -> Unit
        MagicEffectType.GLITTER_EXPLOSION -> {
            for (i in 0 until 18) {
                val p = if (reducedMotion) 0.5f else (phase + (i % 6) / 6f) % 1f
                val a = (i / 18f) * 2f * PI.toFloat()
                val r = s * (0.08f + p * 0.40f)
                drawFourPointStar(
                    center = Offset(ox + s * 0.5f + cos(a) * r, oy + s * 0.5f + sin(a) * r),
                    radius = s * 0.026f * (1f - p * 0.5f),
                    color = rainbow[i % rainbow.size].copy(alpha = (1f - p).coerceIn(0.25f, 1f))
                )
            }
        }
        MagicEffectType.FLOATING_STARS -> {
            for (i in 0 until 12) {
                val p = if (reducedMotion) (i / 12f) else (phase + i / 12f) % 1f
                val x = ox + s * (0.10f + (i * 0.072f))
                val y = oy + s * (0.92f - p * 0.84f)
                drawFourPointStar(
                    center = Offset(x, y),
                    radius = s * 0.03f,
                    color = Color(0xFFFFD76D).copy(alpha = 0.9f)
                )
            }
        }
        MagicEffectType.RAINBOW_SHIMMER -> {
            val shift = if (reducedMotion) 0f else phase * s
            drawRect(
                brush = Brush.linearGradient(
                    colors = rainbow.map { it.copy(alpha = 0.16f) },
                    start = Offset(shift - s * 0.5f, 0f),
                    end = Offset(shift + s * 0.8f, s)
                )
            )
        }
        MagicEffectType.MAGIC_DUST -> {
            for (i in 0 until 20) {
                val a = (i / 20f) * 2f * PI.toFloat() + if (reducedMotion) 0f else rad
                val r = s * (0.22f + (i % 4) * 0.075f)
                drawCircle(
                    color = Color(0xFFFFE66D).copy(alpha = 0.72f),
                    radius = s * (0.008f + (i % 3) * 0.005f),
                    center = Offset(ox + s * 0.5f + cos(a) * r, oy + s * 0.5f + sin(a) * r)
                )
            }
        }
        MagicEffectType.FIREFLIES -> {
            for (i in 0 until 10) {
                val x = ox + s * (0.15f + (i * 0.078f)) + sin(rad + i * 1.3f) * s * 0.05f
                val y = oy + s * (0.20f + ((i * 37) % 60) / 100f) + cos(rad + i) * s * 0.04f
                val alpha = if (reducedMotion) 0.75f else 0.35f + 0.65f * kotlin.math.abs(sin(rad * 2f + i))
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFF176).copy(alpha = alpha), Color.Transparent),
                        center = Offset(x, y),
                        radius = s * 0.04f
                    ),
                    radius = s * 0.04f,
                    center = Offset(x, y)
                )
            }
        }
        MagicEffectType.BUBBLES -> {
            for (i in 0 until 12) {
                val p = if (reducedMotion) i / 12f else (phase + i / 12f) % 1f
                val x = ox + s * (0.12f + i * 0.07f) + sin(rad + i) * s * 0.02f
                val y = oy + s * (0.95f - p * 0.90f)
                val radB = s * (0.018f + (i % 3) * 0.010f)
                drawCircle(color = Color(0xFF79C9F5).copy(alpha = 0.22f), radius = radB, center = Offset(x, y))
                drawCircle(color = Color(0xFF79C9F5).copy(alpha = 0.65f), radius = radB, center = Offset(x, y), style = Stroke(2.5f))
            }
        }
        MagicEffectType.FLOWER_PETALS -> {
            for (i in 0 until 12) {
                val p = if (reducedMotion) i / 12f else (phase + i / 12f) % 1f
                val x = ox + s * (0.12f + i * 0.072f) + sin(rad + i) * s * 0.04f
                val y = oy + s * (0.05f + p * 0.90f)
                val petalColor = if (i % 2 == 0) Color(0xFFFFB5D2) else Color(0xFFFFD76D)
                drawCircle(color = petalColor.copy(alpha = 0.8f), radius = s * 0.018f, center = Offset(x, y))
            }
        }
        MagicEffectType.CONFETTI -> {
            for (i in 0 until 18) {
                val p = if (reducedMotion) i / 18f else (phase + i / 18f) % 1f
                val x = ox + s * (0.08f + (i * 0.048f))
                val y = oy + s * (0.05f + p * 0.90f)
                drawCircle(
                    color = rainbow[i % rainbow.size].copy(alpha = 0.88f),
                    radius = s * 0.014f,
                    center = Offset(x, y)
                )
            }
        }
        MagicEffectType.GLOW -> {
            val alpha = if (reducedMotion) 0.25f else 0.18f + 0.14f * sin(rad * 2f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFD76D).copy(alpha = alpha), Color.Transparent),
                    center = Offset(ox + s * 0.5f, oy + s * 0.5f),
                    radius = s * 0.52f
                ),
                radius = s * 0.52f,
                center = Offset(ox + s * 0.5f, oy + s * 0.5f)
            )
        }
    }
}

private fun DrawScope.drawFourPointStar(center: Offset, radius: Float, color: Color) {
    val inner = radius * 0.35f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path = path, color = color)
}
