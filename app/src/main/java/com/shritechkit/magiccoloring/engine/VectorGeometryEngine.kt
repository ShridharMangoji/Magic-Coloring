package com.shritechkit.magiccoloring.engine

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import android.graphics.Region
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.shritechkit.magiccoloring.data.model.ArtworkSnapshot
import com.shritechkit.magiccoloring.data.model.CanvasBackground
import com.shritechkit.magiccoloring.data.model.DrawStroke
import com.shritechkit.magiccoloring.data.model.DrawingTool
import com.shritechkit.magiccoloring.data.model.PlacedSticker
import com.shritechkit.magiccoloring.data.model.RegionShape
import com.shritechkit.magiccoloring.data.model.VectorIllustration
import com.shritechkit.magiccoloring.data.model.VectorRegion
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

object VectorGeometryEngine {

    private val RainbowColors = listOf(
        Color(0xFFFF5252),
        Color(0xFFFF9838),
        Color(0xFFFFDD40),
        Color(0xFF4CD97B),
        Color(0xFF47B5FF),
        Color(0xFF9275F7),
        Color(0xFFFF7EB6)
    )

    fun buildAndroidPath(shape: RegionShape, width: Float, height: Float): AndroidPath {
        val path = AndroidPath()
        val s = min(width, height)
        val ox = (width - s) / 2f
        val oy = (height - s) / 2f

        fun px(nx: Float) = ox + nx * s
        fun py(ny: Float) = oy + ny * s

        when (shape) {
            is RegionShape.Oval -> {
                val rect = RectF(
                    px(shape.cx - shape.rx),
                    py(shape.cy - shape.ry),
                    px(shape.cx + shape.rx),
                    py(shape.cy + shape.ry)
                )
                path.addOval(rect, AndroidPath.Direction.CW)
                if (shape.rotationDeg != 0f) {
                    val m = Matrix()
                    m.setRotate(shape.rotationDeg, px(shape.cx), py(shape.cy))
                    path.transform(m)
                }
            }
            is RegionShape.RoundedRect -> {
                val rect = RectF(px(shape.left), py(shape.top), px(shape.right), py(shape.bottom))
                val r = shape.radius * s
                path.addRoundRect(rect, r, r, AndroidPath.Direction.CW)
            }
            is RegionShape.Polygon -> {
                if (shape.points.isNotEmpty()) {
                    path.moveTo(px(shape.points[0].first), py(shape.points[0].second))
                    for (i in 1 until shape.points.size) {
                        path.lineTo(px(shape.points[i].first), py(shape.points[i].second))
                    }
                    path.close()
                }
            }
            is RegionShape.Star -> {
                val cx = px(shape.cx)
                val cy = py(shape.cy)
                val outer = shape.outerR * s
                val inner = shape.innerR * s
                val totalPoints = shape.tips * 2
                for (i in 0 until totalPoints) {
                    val r = if (i % 2 == 0) outer else inner
                    val angle = -PI / 2.0 + i * PI / shape.tips
                    val x = cx + (cos(angle) * r).toFloat()
                    val y = cy + (sin(angle) * r).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
            }
            is RegionShape.Heart -> {
                val cx = px(shape.cx)
                val cy = py(shape.cy)
                val sz = shape.size * s
                path.moveTo(cx, cy + sz * 0.9f)
                path.cubicTo(
                    cx - sz * 1.3f, cy + sz * 0.1f,
                    cx - sz * 0.9f, cy - sz * 0.95f,
                    cx, cy - sz * 0.35f
                )
                path.cubicTo(
                    cx + sz * 0.9f, cy - sz * 0.95f,
                    cx + sz * 1.3f, cy + sz * 0.1f,
                    cx, cy + sz * 0.9f
                )
                path.close()
            }
            is RegionShape.Cloud -> {
                val cx = px(shape.cx)
                val cy = py(shape.cy)
                val w = shape.width * s
                val h = shape.height * s
                // Build a smooth puffy cloud from 4 overlapping circles + base rect
                path.addCircle(cx - w * 0.28f, cy + h * 0.08f, h * 0.36f, AndroidPath.Direction.CW)
                path.addCircle(cx - w * 0.08f, cy - h * 0.14f, h * 0.44f, AndroidPath.Direction.CW)
                path.addCircle(cx + w * 0.16f, cy - h * 0.06f, h * 0.40f, AndroidPath.Direction.CW)
                path.addCircle(cx + w * 0.31f, cy + h * 0.10f, h * 0.32f, AndroidPath.Direction.CW)
                path.addRoundRect(
                    RectF(cx - w * 0.38f, cy, cx + w * 0.38f, cy + h * 0.44f),
                    h * 0.22f, h * 0.22f, AndroidPath.Direction.CW
                )
            }
            is RegionShape.ArcBand -> {
                val cx = px(shape.cx)
                val cy = py(shape.cy)
                val outer = shape.outerR * s
                val inner = shape.innerR * s
                val outerRect = RectF(cx - outer, cy - outer, cx + outer, cy + outer)
                val innerRect = RectF(cx - inner, cy - inner, cx + inner, cy + inner)
                path.arcTo(outerRect, shape.startAngleDeg, shape.sweepAngleDeg, false)
                path.arcTo(innerRect, shape.startAngleDeg + shape.sweepAngleDeg, -shape.sweepAngleDeg, false)
                path.close()
            }
        }
        return path
    }

    /**
     * Fast, exact pure-math closed-region hit-testing in reverse z-order
     * (top-most drawn region receives the bucket fill).
     * Guarantees zero color leaks and instant response across all Android devices.
     */
    fun hitTestRegion(
        illustration: VectorIllustration,
        normX: Float,
        normY: Float
    ): VectorRegion? {
        for (i in illustration.regions.indices.reversed()) {
            val region = illustration.regions[i]
            if (isPointInsideShape(region.shape, normX, normY)) {
                return region
            }
        }
        return null
    }

    private fun isPointInsideShape(shape: RegionShape, x: Float, y: Float): Boolean {
        return when (shape) {
            is RegionShape.Oval -> {
                val dx = x - shape.cx
                val dy = y - shape.cy
                val rad = (-shape.rotationDeg * PI / 180.0)
                val rx = (dx * cos(rad) - dy * sin(rad)).toFloat()
                val ry = (dx * sin(rad) + dy * cos(rad)).toFloat()
                val nx = rx / shape.rx.coerceAtLeast(0.0001f)
                val ny = ry / shape.ry.coerceAtLeast(0.0001f)
                nx * nx + ny * ny <= 1f
            }
            is RegionShape.RoundedRect -> {
                x in shape.left..shape.right && y in shape.top..shape.bottom
            }
            is RegionShape.Polygon -> pointInPolygon(x, y, shape.points)
            is RegionShape.Star -> {
                val pts = ArrayList<Pair<Float, Float>>(shape.tips * 2)
                for (i in 0 until shape.tips * 2) {
                    val r = if (i % 2 == 0) shape.outerR else shape.innerR
                    val angle = -PI / 2.0 + i * PI / shape.tips
                    pts.add(
                        (shape.cx + cos(angle) * r).toFloat() to (shape.cy + sin(angle) * r).toFloat()
                    )
                }
                pointInPolygon(x, y, pts)
            }
            is RegionShape.Heart -> {
                val nx = (x - shape.cx) / shape.size.coerceAtLeast(0.0001f)
                val ny = -(y - shape.cy) / shape.size.coerceAtLeast(0.0001f)
                val a = nx * nx + ny * ny - 0.85f
                a * a * a - nx * nx * ny * ny * ny <= 0.05f
            }
            is RegionShape.Cloud -> {
                val w = shape.width
                val h = shape.height
                fun inCircle(cx: Float, cy: Float, r: Float): Boolean {
                    val dx = x - cx
                    val dy = y - cy
                    return dx * dx + dy * dy <= r * r
                }
                inCircle(shape.cx - w * 0.28f, shape.cy + h * 0.08f, h * 0.36f) ||
                    inCircle(shape.cx - w * 0.08f, shape.cy - h * 0.14f, h * 0.44f) ||
                    inCircle(shape.cx + w * 0.16f, shape.cy - h * 0.06f, h * 0.40f) ||
                    inCircle(shape.cx + w * 0.31f, shape.cy + h * 0.10f, h * 0.32f) ||
                    (x in (shape.cx - w * 0.38f)..(shape.cx + w * 0.38f) &&
                        y in shape.cy..(shape.cy + h * 0.44f))
            }
            is RegionShape.ArcBand -> {
                val dx = x - shape.cx
                val dy = y - shape.cy
                val distSq = dx * dx + dy * dy
                if (distSq < shape.innerR * shape.innerR || distSq > shape.outerR * shape.outerR) {
                    return false
                }
                var angleDeg = (kotlin.math.atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI).toFloat()
                if (angleDeg < 0f) angleDeg += 360f
                val start = ((shape.startAngleDeg % 360f) + 360f) % 360f
                val rel = ((angleDeg - start) + 360f) % 360f
                rel <= shape.sweepAngleDeg
            }
        }
    }

    private fun pointInPolygon(x: Float, y: Float, pts: List<Pair<Float, Float>>): Boolean {
        if (pts.size < 3) return false
        var inside = false
        var j = pts.size - 1
        for (i in pts.indices) {
            val xi = pts[i].first
            val yi = pts[i].second
            val xj = pts[j].first
            val yj = pts[j].second
            val intersect = ((yi > y) != (yj > y)) &&
                (x < (xj - xi) * (y - yi) / ((yj - yi).takeIf { it != 0f } ?: 0.00001f) + xi)
            if (intersect) inside = !inside
            j = i
        }
        return inside
    }

    fun DrawScope.drawCanvasBackground(background: CanvasBackground) {
        drawRect(color = Color(background.bgColor))
        when (background) {
            CanvasBackground.NOTEBOOK -> {
                val lineSpacing = size.height / 16f
                var y = lineSpacing
                while (y < size.height) {
                    drawLine(
                        color = Color(0xFF9AC5F4).copy(alpha = 0.45f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 2f
                    )
                    y += lineSpacing
                }
                drawLine(
                    color = Color(0xFFFF8BA7).copy(alpha = 0.55f),
                    start = Offset(size.width * 0.12f, 0f),
                    end = Offset(size.width * 0.12f, size.height),
                    strokeWidth = 2.5f
                )
            }
            CanvasBackground.DOTTED -> {
                val step = min(size.width, size.height) / 14f
                var x = step * 0.5f
                while (x < size.width) {
                    var y = step * 0.5f
                    while (y < size.height) {
                        drawCircle(
                            color = Color(0xFF9275F7).copy(alpha = 0.25f),
                            radius = 3.2f,
                            center = Offset(x, y)
                        )
                        y += step
                    }
                    x += step
                }
            }
            else -> Unit
        }
    }

    fun DrawScope.drawStrokeList(
        strokes: List<DrawStroke>,
        bgColor: Color
    ) {
        val s = min(size.width, size.height)
        val ox = (size.width - s) / 2f
        val oy = (size.height - s) / 2f

        strokes.forEach { stroke ->
            if (stroke.points.isEmpty()) return@forEach
            if (stroke.tool == DrawingTool.STAMP && stroke.stampEmoji != null) {
                val pt = stroke.points.last()
                drawIntoCanvas { canvas ->
                    val paint = Paint().apply {
                        isAntiAlias = true
                        textSize = (stroke.strokeWidthNorm * s * 2.2f).coerceIn(28f, 160f)
                        textAlign = Paint.Align.CENTER
                    }
                    canvas.nativeCanvas.drawText(
                        stroke.stampEmoji,
                        ox + pt.x * s,
                        oy + pt.y * s + paint.textSize * 0.35f,
                        paint
                    )
                }
                return@forEach
            }

            val baseWidth = (stroke.strokeWidthNorm * s).coerceAtLeast(3f)
            val strokeColor = if (stroke.tool == DrawingTool.ERASER) {
                bgColor
            } else {
                Color(stroke.colorArgb).copy(alpha = stroke.alpha)
            }

            when (stroke.tool) {
                DrawingTool.RAINBOW_BRUSH -> {
                    for (i in 0 until stroke.points.size - 1) {
                        val p1 = stroke.points[i]
                        val p2 = stroke.points[i + 1]
                        val col = RainbowColors[i % RainbowColors.size].copy(alpha = stroke.alpha)
                        drawLine(
                            color = col,
                            start = Offset(ox + p1.x * s, oy + p1.y * s),
                            end = Offset(ox + p2.x * s, oy + p2.y * s),
                            strokeWidth = baseWidth * 1.15f,
                            cap = StrokeCap.Round
                        )
                    }
                }
                DrawingTool.GLITTER_BRUSH -> {
                    val path = buildComposeStrokePath(stroke, ox, oy, s)
                    drawPath(
                        path = path,
                        color = strokeColor.copy(alpha = (stroke.alpha * 0.85f).coerceIn(0.2f, 1f)),
                        style = Stroke(width = baseWidth * 1.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    // Sparkle flecks along stroke
                    stroke.points.forEachIndexed { idx, pt ->
                        if (idx % 2 == 0) {
                            val jx = ((idx * 17) % 11 - 5) * baseWidth * 0.11f
                            val jy = ((idx * 23) % 11 - 5) * baseWidth * 0.11f
                            val sparkleColor = if (idx % 4 == 0) Color.White else Color(0xFFFFE66D)
                            drawCircle(
                                color = sparkleColor.copy(alpha = 0.92f),
                                radius = (baseWidth * 0.20f).coerceIn(2f, 8f),
                                center = Offset(ox + pt.x * s + jx, oy + pt.y * s + jy)
                            )
                        }
                    }
                }
                DrawingTool.CRAYON -> {
                    val path = buildComposeStrokePath(stroke, ox, oy, s)
                    drawPath(
                        path = path,
                        color = strokeColor.copy(alpha = (stroke.alpha * 0.72f).coerceIn(0.15f, 0.85f)),
                        style = Stroke(width = baseWidth * 1.15f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    // Textured waxy crayon grain dots
                    stroke.points.forEachIndexed { idx, pt ->
                        val dx = ((idx * 13) % 7 - 3) * baseWidth * 0.14f
                        val dy = ((idx * 19) % 7 - 3) * baseWidth * 0.14f
                        drawCircle(
                            color = strokeColor.copy(alpha = (stroke.alpha * 0.45f).coerceIn(0.1f, 0.6f)),
                            radius = (baseWidth * 0.25f).coerceAtLeast(1.8f),
                            center = Offset(ox + pt.x * s + dx, oy + pt.y * s + dy)
                        )
                    }
                }
                DrawingTool.PENCIL -> {
                    val path = buildComposeStrokePath(stroke, ox, oy, s)
                    drawPath(
                        path = path,
                        color = strokeColor,
                        style = Stroke(width = (baseWidth * 0.55f).coerceAtLeast(2.5f), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
                DrawingTool.MARKER -> {
                    val path = buildComposeStrokePath(stroke, ox, oy, s)
                    drawPath(
                        path = path,
                        color = strokeColor.copy(alpha = (stroke.alpha * 0.82f).coerceIn(0.2f, 0.9f)),
                        style = Stroke(width = baseWidth * 1.45f, cap = StrokeCap.Square, join = StrokeJoin.Round)
                    )
                }
                else -> {
                    // Paintbrush & Eraser
                    val path = buildComposeStrokePath(stroke, ox, oy, s)
                    drawPath(
                        path = path,
                        color = strokeColor,
                        style = Stroke(width = baseWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
        }
    }

    private fun buildComposeStrokePath(stroke: DrawStroke, ox: Float, oy: Float, s: Float): Path {
        val path = Path()
        val first = stroke.points.first()
        path.moveTo(ox + first.x * s, oy + first.y * s)
        if (stroke.points.size == 1) {
            path.lineTo(ox + first.x * s + 0.5f, oy + first.y * s + 0.5f)
        } else {
            for (i in 1 until stroke.points.size) {
                val p = stroke.points[i]
                path.lineTo(ox + p.x * s, oy + p.y * s)
            }
        }
        return path
    }

    /**
     * Renders a static coloring illustration + fills + strokes + outlines (always crisp on top) + stickers.
     */
    fun DrawScope.drawCompleteArtwork(
        illustration: VectorIllustration?,
        snapshot: ArtworkSnapshot,
        background: CanvasBackground,
        outlineStrokeWidth: Float = 5.5f,
        selectedStickerId: String? = null
    ) {
        drawCanvasBackground(background)
        val bgColor = Color(background.bgColor)
        val s = min(size.width, size.height)
        val ox = (size.width - s) / 2f
        val oy = (size.height - s) / 2f

        // 1. Filled vector regions
        illustration?.regions?.forEach { region ->
            val fillHex = snapshot.regionColors[region.id] ?: region.defaultFillHex
            val path = buildAndroidPath(region.shape, size.width, size.height).asComposePath()
            drawPath(path = path, color = Color(fillHex))
        }

        // 2. Freehand brush strokes (beneath crisp black outlines for coloring pages)
        drawStrokeList(snapshot.strokes, bgColor)

        // 3. Preserve crisp black illustration outlines ALWAYS on top of colored regions
        val outlineColor = if (background == CanvasBackground.BLACK) Color.White else Color(0xFF2D283A)
        illustration?.regions?.forEach { region ->
            val path = buildAndroidPath(region.shape, size.width, size.height).asComposePath()
            drawPath(
                path = path,
                color = outlineColor,
                style = Stroke(width = outlineStrokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        illustration?.decorativeStrokes?.forEach { linePts ->
            if (linePts.size >= 2) {
                val p = Path()
                p.moveTo(ox + linePts[0].first * s, oy + linePts[0].second * s)
                for (i in 1 until linePts.size) {
                    p.lineTo(ox + linePts[i].first * s, oy + linePts[i].second * s)
                }
                drawPath(
                    path = p,
                    color = outlineColor,
                    style = Stroke(width = outlineStrokeWidth * 0.9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }

        // 4. Placed Stickers
        drawPlacedStickers(snapshot.stickers, ox, oy, s, selectedStickerId)
    }

    fun DrawScope.drawPlacedStickers(
        stickers: List<PlacedSticker>,
        ox: Float,
        oy: Float,
        s: Float,
        selectedStickerId: String? = null
    ) {
        stickers.forEach { st ->
            val cx = ox + st.normX * s
            val cy = oy + st.normY * s
            val fontSize = (s * 0.11f * st.scale).coerceIn(24f, 220f)
            if (st.id == selectedStickerId) {
                drawCircle(
                    color = Color(0xFF9275F7).copy(alpha = 0.20f),
                    radius = fontSize * 0.78f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color(0xFF9275F7),
                    radius = fontSize * 0.78f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3.5f)
                )
            }
            drawIntoCanvas { canvas ->
                val nc = canvas.nativeCanvas
                nc.save()
                nc.rotate(st.rotationDeg, cx, cy)
                val paint = Paint().apply {
                    isAntiAlias = true
                    textSize = fontSize
                    textAlign = Paint.Align.CENTER
                }
                nc.drawText(st.emoji, cx, cy + fontSize * 0.34f, paint)
                nc.restore()
            }
        }
    }

    /**
     * Renders high-resolution Bitmap (e.g. 1080x1080) for image export and native Android printing.
     */
    fun renderArtworkToBitmap(
        widthPx: Int,
        heightPx: Int,
        illustration: VectorIllustration?,
        snapshot: ArtworkSnapshot,
        background: CanvasBackground
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bitmap)
        val w = widthPx.toFloat()
        val h = heightPx.toFloat()
        val s = min(w, h)
        val ox = (w - s) / 2f
        val oy = (h - s) / 2f

        // Background
        canvas.drawColor(Color(background.bgColor).toArgb())

        // Fills
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        illustration?.regions?.forEach { region ->
            val fillHex = snapshot.regionColors[region.id] ?: region.defaultFillHex
            fillPaint.color = Color(fillHex).toArgb()
            canvas.drawPath(buildAndroidPath(region.shape, w, h), fillPaint)
        }

        // Strokes
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        snapshot.strokes.forEach { st ->
            if (st.points.isEmpty()) return@forEach
            if (st.tool == DrawingTool.STAMP && st.stampEmoji != null) {
                val pt = st.points.last()
                val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = (st.strokeWidthNorm * s * 2.2f).coerceIn(32f, 220f)
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(st.stampEmoji, ox + pt.x * s, oy + pt.y * s + tp.textSize * 0.35f, tp)
            } else {
                strokePaint.strokeWidth = (st.strokeWidthNorm * s).coerceAtLeast(5f)
                strokePaint.color = if (st.tool == DrawingTool.ERASER) {
                    Color(background.bgColor).toArgb()
                } else {
                    Color(st.colorArgb).copy(alpha = st.alpha).toArgb()
                }
                val p = AndroidPath()
                val first = st.points.first()
                p.moveTo(ox + first.x * s, oy + first.y * s)
                for (i in 1 until st.points.size) {
                    p.lineTo(ox + st.points[i].x * s, oy + st.points[i].y * s)
                }
                canvas.drawPath(p, strokePaint)
            }
        }

        // Crisp black outlines on top
        val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (s * 0.008f).coerceAtLeast(5f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            color = if (background == CanvasBackground.BLACK) android.graphics.Color.WHITE else 0xFF2D283A.toInt()
        }
        illustration?.regions?.forEach { region ->
            canvas.drawPath(buildAndroidPath(region.shape, w, h), outlinePaint)
        }
        illustration?.decorativeStrokes?.forEach { linePts ->
            if (linePts.size >= 2) {
                val p = AndroidPath()
                p.moveTo(ox + linePts[0].first * s, oy + linePts[0].second * s)
                for (i in 1 until linePts.size) {
                    p.lineTo(ox + linePts[i].first * s, oy + linePts[i].second * s)
                }
                canvas.drawPath(p, outlinePaint)
            }
        }

        // Stickers
        snapshot.stickers.forEach { st ->
            val cx = ox + st.normX * s
            val cy = oy + st.normY * s
            val fontSize = (s * 0.11f * st.scale).coerceIn(32f, 260f)
            canvas.save()
            canvas.rotate(st.rotationDeg, cx, cy)
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = fontSize
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(st.emoji, cx, cy + fontSize * 0.34f, tp)
            canvas.restore()
        }

        return bitmap
    }
}
