package com.shritechkit.magiccoloring.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.LruCache
import com.shritechkit.magiccoloring.data.catalog.VectorIllustrationLibrary
import com.shritechkit.magiccoloring.data.model.ArtworkSnapshot
import com.shritechkit.magiccoloring.data.model.CanvasBackground
import com.shritechkit.magiccoloring.data.model.ColoringPage
import com.shritechkit.magiccoloring.data.model.DrawingTool
import com.shritechkit.magiccoloring.data.model.FloodFillPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min

/**
 * High-performance offline PDF Sketch Renderer & Zero-Leak Scanline Flood-Fill Engine.
 * Renders all 1,070 named sketches directly from the bundled assets PDF (`magic_coloring_1070_sketches.pdf`),
 * cleanly cropped inside the exact inner sketch frame, with:
 * - Thread-safe lazy PdfRenderer & LRU bitmap caches (silky 60fps grid scrolling)
 * - Anti-aliased transparent line-art extraction (outlines always render crisp ON TOP of colors)
 * - Fast zero-allocation iterative scanline flood-fill with zero white-halo edge bleed
 * - Graceful JVM/Robolectric fallback to VectorIllustrationLibrary when native PdfRenderer is unavailable
 */
object PdfSketchEngine {

    private const val ASSET_PDF_NAME = "magic_coloring_1070_sketches.pdf"
    private const val LOCAL_PDF_NAME = "magic_coloring_1070_sketches_v1.pdf"

    // Exact A4 PDF MediaBox & Inner Sketch Box measured from all 1,070 sketch pages (pages 12..1081):
    // MediaBox: 595.2756 x 841.8898 pt
    // Outer frame border: x = 48..547.2756, y_pdf = 118..713.8898 (2.5pt stroke, 18pt rounded corner)
    // Inner clip box (top-left origin): left = 51, top = 131, right = 544.2756, bottom = 720.8898
    // Inset slightly inside the frame border so zero outer border or header/footer pixels ever appear.
    private const val PDF_PAGE_W = 595.2756f
    private const val PDF_PAGE_H = 841.8898f
    private const val CROP_LEFT = 54f
    private const val CROP_TOP = 134f
    private const val CROP_RIGHT = 541.2756f
    private const val CROP_BOTTOM = 717.8898f
    private const val CROP_W = CROP_RIGHT - CROP_LEFT
    private const val CROP_H = CROP_BOTTOM - CROP_TOP

    private val pdfLock = Any()
    private var cachedFileDescriptor: ParcelFileDescriptor? = null
    private var cachedRenderer: PdfRenderer? = null
    private var pdfUnavailableOnDevice = false

    // Thumbnail cache (~16 MB max) for smooth 1,070-sketch grid scrolling
    private val thumbCache = object : LruCache<String, Bitmap>(16 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
    }

    // Active editor line-art mask cache (keeps up to 4 full-res sketches ready)
    private val maskCache = object : LruCache<String, SketchMaskData>(4) {}

    data class SketchMaskData(
        val width: Int,
        val height: Int,
        val lineMaskBitmap: Bitmap,
        val barrierMask: ByteArray, // 1 = black ink wall, 0 = fillable region
        val edgeMask: ByteArray     // 1 = soft anti-alias halo pixel tucked beneath outline
    )

    private fun ensureRendererLocked(context: Context): PdfRenderer? {
        if (pdfUnavailableOnDevice) return null
        cachedRenderer?.let { return it }
        return try {
            val outFile = File(context.filesDir, LOCAL_PDF_NAME)
            val assetSize = runCatching {
                context.assets.openFd(ASSET_PDF_NAME).use { it.length }
            }.getOrDefault(-1L)

            if (!outFile.exists() || (assetSize > 0 && outFile.length() != assetSize) || outFile.length() < 100_000L) {
                context.assets.open(ASSET_PDF_NAME).use { input ->
                    FileOutputStream(outFile).use { output ->
                        input.copyTo(output, bufferSize = 32 * 1024)
                    }
                }
            }
            val pfd = ParcelFileDescriptor.open(outFile, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(pfd)
            cachedFileDescriptor = pfd
            cachedRenderer = renderer
            renderer
        } catch (_: Throwable) {
            pdfUnavailableOnDevice = true
            null
        }
    }

    /**
     * Renders a crisp, white-background thumbnail bitmap for library grid & preview cards.
     */
    suspend fun getThumbnailBitmap(
        context: Context,
        pdfPageIndex: Int,
        sizePx: Int = 280
    ): Bitmap? = withContext(Dispatchers.IO) {
        if (pdfPageIndex < 0) return@withContext null
        val key = "${pdfPageIndex}_$sizePx"
        thumbCache.get(key)?.let { return@withContext it }

        val rendered = renderCroppedPageInternal(context, pdfPageIndex, sizePx, transparentBg = false)
        if (rendered != null) {
            thumbCache.put(key, rendered)
        }
        rendered
    }

    /**
     * Loads or renders the full-resolution transparent line-art mask + flood-fill barrier array
     * for the interactive Coloring Editor or High-Res Export.
     */
    suspend fun getSketchMaskData(
        context: Context,
        pdfPageIndex: Int,
        sizePx: Int = 640
    ): SketchMaskData? = withContext(Dispatchers.IO) {
        getSketchMaskDataSync(context, pdfPageIndex, sizePx)
    }

    fun getSketchMaskDataSync(
        context: Context,
        pdfPageIndex: Int,
        sizePx: Int = 640
    ): SketchMaskData? {
        if (pdfPageIndex < 0) return null
        val key = "mask_${pdfPageIndex}_$sizePx"
        maskCache.get(key)?.let { return it }

        val rawBmp = renderCroppedPageInternal(context, pdfPageIndex, sizePx, transparentBg = false)
            ?: return null
        val maskData = extractLineArtMask(rawBmp)
        if (rawBmp !== maskData.lineMaskBitmap) {
            rawBmp.recycle()
        }
        maskCache.put(key, maskData)
        return maskData
    }

    private fun renderCroppedPageInternal(
        context: Context,
        pdfPageIndex: Int,
        sizePx: Int,
        transparentBg: Boolean
    ): Bitmap? {
        synchronized(pdfLock) {
            val renderer = ensureRendererLocked(context) ?: return null
            if (pdfPageIndex < 0 || pdfPageIndex >= renderer.pageCount) return null
            return try {
                val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
                bmp.eraseColor(if (transparentBg) Color.TRANSPARENT else Color.WHITE)

                renderer.openPage(pdfPageIndex).use { page ->
                    // Map the inner sketch frame centered inside the square canvas with clean 4% margin
                    val pad = sizePx * 0.04f
                    val avail = sizePx - pad * 2f
                    val scale = min(avail / CROP_W, avail / CROP_H)
                    val destW = CROP_W * scale
                    val destH = CROP_H * scale
                    val offsetX = (sizePx - destW) * 0.5f
                    val offsetY = (sizePx - destH) * 0.5f

                    val matrix = Matrix().apply {
                        postTranslate(-CROP_LEFT, -CROP_TOP)
                        postScale(scale, scale)
                        postTranslate(offsetX, offsetY)
                    }

                    // Restrict destination clip to exact inner frame so outer border & header/footer never draw
                    val clipRect = Rect(
                        offsetX.toInt().coerceIn(0, sizePx),
                        offsetY.toInt().coerceIn(0, sizePx),
                        (offsetX + destW).toInt().coerceIn(0, sizePx),
                        (offsetY + destH).toInt().coerceIn(0, sizePx)
                    )
                    page.render(bmp, clipRect, matrix, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

                    // Clear 4 tiny corner triangles where the 18pt rounded PDF border arc might brush the clip corners
                    val cornerPx = (16f * scale).toInt().coerceAtLeast(2)
                    clearOuterRoundedCornerResiduals(bmp, clipRect, cornerPx)
                }
                bmp
            } catch (_: Throwable) {
                null
            }
        }
    }

    private fun clearOuterRoundedCornerResiduals(bmp: Bitmap, rect: Rect, cornerPx: Int) {
        val canvas = Canvas(bmp)
        val clearPaint = Paint().apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val c = cornerPx.toFloat()
        // Tiny 4 corner squares strictly outside the sketch center (where only the outer border arc exists)
        canvas.drawRect(rect.left.toFloat(), rect.top.toFloat(), rect.left + c, rect.top + c, clearPaint)
        canvas.drawRect(rect.right - c, rect.top.toFloat(), rect.right.toFloat(), rect.top + c, clearPaint)
        canvas.drawRect(rect.left.toFloat(), rect.bottom - c, rect.left + c, rect.bottom.toFloat(), clearPaint)
        canvas.drawRect(rect.right - c, rect.bottom - c, rect.right.toFloat(), rect.bottom.toFloat(), clearPaint)
    }

    /**
     * Converts a black-on-white sketch bitmap into:
     * 1. A crisp transparent-background line-art overlay bitmap
     * 2. A fast binary barrier mask for leak-free scanline flood-fill
     */
    fun extractLineArtMask(source: Bitmap): SketchMaskData {
        val w = source.width
        val h = source.height
        val total = w * h
        val pixels = IntArray(total)
        source.getPixels(pixels, 0, w, 0, 0, w, h)

        val maskPixels = IntArray(total)
        val barrier = ByteArray(total)
        val edge = ByteArray(total)

        for (i in 0 until total) {
            val px = pixels[i]
            val r = (px shr 16) and 0xFF
            val g = (px shr 8) and 0xFF
            val b = px and 0xFF
            val lum = (r * 77 + g * 150 + b * 29) shr 8

            if (lum < 195) {
                // Solid ink pixel -> barrier wall + opaque crisp outline
                barrier[i] = 1
                val alpha = (((240 - lum) * 255) / 160).coerceIn(110, 255)
                maskPixels[i] = (alpha shl 24) or 0x00242030
            } else if (lum < 238) {
                // Soft anti-aliased edge pixel -> fillable edge so there's zero white halo
                edge[i] = 1
                val alpha = (((238 - lum) * 180) / 43).coerceIn(0, 180)
                maskPixels[i] = (alpha shl 24) or 0x00242030
            } else {
                maskPixels[i] = Color.TRANSPARENT
            }
        }

        val lineBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        lineBitmap.setPixels(maskPixels, 0, w, 0, 0, w, h)

        return SketchMaskData(
            width = w,
            height = h,
            lineMaskBitmap = lineBitmap,
            barrierMask = barrier,
            edgeMask = edge
        )
    }

    /**
     * Pure-Kotlin iterative scanline flood-fill over a barrier mask.
     * Guaranteed zero stack overflow, zero color leak through black outlines,
     * and clean anti-alias edge tucking underneath the outline layer.
     */
    fun computeFloodFillPixels(
        width: Int,
        height: Int,
        barrierMask: ByteArray,
        edgeMask: ByteArray,
        floodFills: List<FloodFillPoint>,
        baseBackgroundColor: Int = Color.WHITE
    ): IntArray {
        val total = width * height
        val pixels = IntArray(total) { baseBackgroundColor }
        if (floodFills.isEmpty()) return pixels

        val stack = IntArray(total * 2)
        val visited = ByteArray(total)

        for (fill in floodFills) {
            val sx0 = (fill.normX * (width - 1)).toInt().coerceIn(0, width - 1)
            val sy0 = (fill.normY * (height - 1)).toInt().coerceIn(0, height - 1)
            val seed = findNearestFillablePixel(sx0, sy0, width, height, barrierMask) ?: continue

            val seedX = seed % width
            val seedY = seed / width
            val newColor = fill.colorArgb.toInt()
            val targetColor = pixels[seed]
            if (targetColor == newColor) continue

            // Clear visited marker for this pass
            visited.fill(0)

            var sp = 0
            stack[sp++] = seedX
            stack[sp++] = seedY

            while (sp > 0) {
                val y = stack[--sp]
                var x = stack[--sp]
                val rowOffset = y * width

                // Move left to span start
                while (x > 0 && barrierMask[rowOffset + x - 1].toInt() == 0 &&
                    visited[rowOffset + x - 1].toInt() == 0 &&
                    pixels[rowOffset + x - 1] == targetColor
                ) {
                    x--
                }

                var spanAbove = false
                var spanBelow = false

                while (x < width && barrierMask[rowOffset + x].toInt() == 0 &&
                    visited[rowOffset + x].toInt() == 0 &&
                    pixels[rowOffset + x] == targetColor
                ) {
                    val idx = rowOffset + x
                    pixels[idx] = newColor
                    visited[idx] = 1

                    // Tuck fill color 1px into adjacent barrier/edge pixels so outlines have zero white halo
                    if (x > 0 && (barrierMask[idx - 1].toInt() == 1 || edgeMask[idx - 1].toInt() == 1)) {
                        pixels[idx - 1] = newColor
                    }
                    if (x + 1 < width && (barrierMask[idx + 1].toInt() == 1 || edgeMask[idx + 1].toInt() == 1)) {
                        pixels[idx + 1] = newColor
                    }
                    if (y > 0 && (barrierMask[idx - width].toInt() == 1 || edgeMask[idx - width].toInt() == 1)) {
                        pixels[idx - width] = newColor
                    }
                    if (y + 1 < height && (barrierMask[idx + width].toInt() == 1 || edgeMask[idx + width].toInt() == 1)) {
                        pixels[idx + width] = newColor
                    }

                    // Check row above
                    if (y > 0) {
                        val upIdx = idx - width
                        val canUp = barrierMask[upIdx].toInt() == 0 &&
                            visited[upIdx].toInt() == 0 &&
                            pixels[upIdx] == targetColor
                        if (!spanAbove && canUp) {
                            if (sp + 2 <= stack.size) {
                                stack[sp++] = x
                                stack[sp++] = y - 1
                            }
                            spanAbove = true
                        } else if (spanAbove && !canUp) {
                            spanAbove = false
                        }
                    }

                    // Check row below
                    if (y + 1 < height) {
                        val dnIdx = idx + width
                        val canDn = barrierMask[dnIdx].toInt() == 0 &&
                            visited[dnIdx].toInt() == 0 &&
                            pixels[dnIdx] == targetColor
                        if (!spanBelow && canDn) {
                            if (sp + 2 <= stack.size) {
                                stack[sp++] = x
                                stack[sp++] = y + 1
                            }
                            spanBelow = true
                        } else if (spanBelow && !canDn) {
                            spanBelow = false
                        }
                    }
                    x++
                }
            }
        }
        return pixels
    }

    private fun findNearestFillablePixel(
        sx: Int,
        sy: Int,
        width: Int,
        height: Int,
        barrierMask: ByteArray
    ): Int? {
        val centerIdx = sy * width + sx
        if (barrierMask[centerIdx].toInt() == 0) return centerIdx
        // If child tapped right on a thin outline, check up to 3px away to still helpfully fill the region
        for (r in 1..3) {
            for (dy in -r..r) {
                for (dx in -r..r) {
                    val nx = sx + dx
                    val ny = sy + dy
                    if (nx in 0 until width && ny in 0 until height) {
                        val idx = ny * width + nx
                        if (barrierMask[idx].toInt() == 0) return idx
                    }
                }
            }
        }
        return null
    }

    /**
     * Renders a flood-filled color layer bitmap for the Coloring Editor or Magic Animation canvas.
     */
    fun buildFloodFillBitmap(
        maskData: SketchMaskData,
        floodFills: List<FloodFillPoint>,
        background: CanvasBackground
    ): Bitmap {
        val pixels = computeFloodFillPixels(
            width = maskData.width,
            height = maskData.height,
            barrierMask = maskData.barrierMask,
            edgeMask = maskData.edgeMask,
            floodFills = floodFills,
            baseBackgroundColor = background.bgColor.toInt()
        )
        return Bitmap.createBitmap(maskData.width, maskData.height, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, maskData.width, 0, 0, maskData.width, maskData.height)
        }
    }

    /**
     * Renders a complete composite artwork bitmap (Background + Flood Fills + Freehand Strokes +
     * Crisp PDF Sketch Outlines ON TOP + Placed Stickers) for Gallery, Animation, PNG Export & Printing.
     */
    fun renderCompositeArtworkBitmap(
        context: Context,
        page: ColoringPage?,
        snapshot: ArtworkSnapshot,
        background: CanvasBackground,
        sizePx: Int = 1080
    ): Bitmap {
        if (page == null || page.pdfPageIndex < 0) {
            val illustration = page?.let { VectorIllustrationLibrary.getIllustration(it.templateId, it.variantSeed) }
            return VectorGeometryEngine.renderArtworkToBitmap(sizePx, sizePx, illustration, snapshot, background)
        }

        val maskData = getSketchMaskDataSync(context, page.pdfPageIndex, sizePx)
        if (maskData == null) {
            val illustration = VectorIllustrationLibrary.getIllustration(page.templateId, page.variantSeed)
            return VectorGeometryEngine.renderArtworkToBitmap(sizePx, sizePx, illustration, snapshot, background)
        }

        val outBitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(outBitmap)

        // Layer 1 & 2: Canvas Background + Scanline Flood Fills
        val fillBmp = buildFloodFillBitmap(maskData, snapshot.floodFills, background)
        canvas.drawBitmap(fillBmp, 0f, 0f, null)
        fillBmp.recycle()

        // Optional subtle paper pattern (notebook lines / dot grid)
        drawPaperOverlayOnAndroidCanvas(canvas, sizePx, background)

        // Layer 3: Freehand Drawing Strokes (pencil, crayon, paintbrush, marker, glitter, rainbow, eraser, stamps)
        drawStrokesOnAndroidCanvas(canvas, sizePx, snapshot, background)

        // Layer 4: Crisp PDF Sketch Outlines composited ON TOP so lines stay sharp and clean
        val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        if (background == CanvasBackground.BLACK) {
            // Invert dark outlines to crisp white on Night Canvas
            outlinePaint.colorFilter = ColorMatrixColorFilter(
                ColorMatrix(
                    floatArrayOf(
                        -1f, 0f, 0f, 0f, 255f,
                        0f, -1f, 0f, 0f, 255f,
                        0f, 0f, -1f, 0f, 255f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        }
        canvas.drawBitmap(maskData.lineMaskBitmap, 0f, 0f, outlinePaint)

        // Layer 5: Placed Stickers on top
        val stickerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
        snapshot.stickers.forEach { st ->
            canvas.save()
            val sx = st.normX * sizePx
            val sy = st.normY * sizePx
            canvas.translate(sx, sy)
            canvas.rotate(st.rotationDeg)
            stickerPaint.textSize = sizePx * 0.11f * st.scale
            canvas.drawText(st.emoji, 0f, stickerPaint.textSize * 0.35f, stickerPaint)
            canvas.restore()
        }

        return outBitmap
    }

    private fun drawPaperOverlayOnAndroidCanvas(canvas: Canvas, sizePx: Int, bg: CanvasBackground) {
        when (bg) {
            CanvasBackground.NOTEBOOK -> {
                val p = Paint().apply {
                    color = Color.argb(120, 198, 226, 255)
                    strokeWidth = (sizePx / 360f).coerceAtLeast(1.5f)
                }
                val step = sizePx / 16f
                var y = step
                while (y < sizePx) {
                    canvas.drawLine(0f, y, sizePx.toFloat(), y, p)
                    y += step
                }
            }
            CanvasBackground.DOTTED -> {
                val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(130, 197, 207, 232) }
                val step = sizePx / 14f
                val r = (sizePx / 260f).coerceAtLeast(2f)
                var y = step
                while (y < sizePx) {
                    var x = step
                    while (x < sizePx) {
                        canvas.drawCircle(x, y, r, p)
                        x += step
                    }
                    y += step
                }
            }
            else -> Unit
        }
    }

    private fun drawStrokesOnAndroidCanvas(
        canvas: Canvas,
        sizePx: Int,
        snapshot: ArtworkSnapshot,
        background: CanvasBackground
    ) {
        val rainbowColors = intArrayOf(
            Color.rgb(255, 82, 82),
            Color.rgb(255, 152, 56),
            Color.rgb(255, 221, 64),
            Color.rgb(76, 217, 123),
            Color.rgb(71, 181, 255),
            Color.rgb(146, 117, 247),
            Color.rgb(255, 126, 182)
        )
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }

        snapshot.strokes.forEach { st ->
            if (st.points.isEmpty()) return@forEach
            val widthPx = (st.strokeWidthNorm * sizePx).coerceAtLeast(4f)
            if (st.tool == DrawingTool.STAMP && st.stampEmoji != null) {
                textPaint.textSize = widthPx * 2.4f
                st.points.forEach { pt ->
                    canvas.drawText(st.stampEmoji, pt.x * sizePx, pt.y * sizePx + textPaint.textSize * 0.35f, textPaint)
                }
            } else {
                val baseColor = if (st.tool == DrawingTool.ERASER) background.bgColor.toInt() else st.colorArgb.toInt()
                strokePaint.color = baseColor
                strokePaint.alpha = when (st.tool) {
                    DrawingTool.MARKER -> (st.alpha * 165).toInt()
                    DrawingTool.CRAYON -> (st.alpha * 225).toInt()
                    else -> (st.alpha * 255).toInt()
                }.coerceIn(25, 255)
                strokePaint.strokeWidth = when (st.tool) {
                    DrawingTool.PENCIL -> widthPx * 0.55f
                    DrawingTool.MARKER -> widthPx * 1.35f
                    DrawingTool.ERASER -> widthPx * 1.45f
                    else -> widthPx
                }

                if (st.points.size == 1) {
                    val p0 = st.points.first()
                    val dotPaint = Paint(strokePaint).apply { style = Paint.Style.FILL }
                    canvas.drawCircle(p0.x * sizePx, p0.y * sizePx, strokePaint.strokeWidth * 0.5f, dotPaint)
                } else if (st.tool == DrawingTool.RAINBOW_BRUSH) {
                    for (i in 0 until st.points.size - 1) {
                        strokePaint.color = rainbowColors[i % rainbowColors.size]
                        val a = st.points[i]
                        val b = st.points[i + 1]
                        canvas.drawLine(a.x * sizePx, a.y * sizePx, b.x * sizePx, b.y * sizePx, strokePaint)
                    }
                } else {
                    val path = android.graphics.Path().apply {
                        moveTo(st.points[0].x * sizePx, st.points[0].y * sizePx)
                        for (i in 1 until st.points.size) {
                            lineTo(st.points[i].x * sizePx, st.points[i].y * sizePx)
                        }
                    }
                    canvas.drawPath(path, strokePaint)
                    if (st.tool == DrawingTool.GLITTER_BRUSH) {
                        val sparklePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 244, 179) }
                        st.points.forEachIndexed { idx, pt ->
                            if (idx % 2 == 0) {
                                canvas.drawCircle(pt.x * sizePx, pt.y * sizePx, widthPx * 0.24f, sparklePaint)
                            }
                        }
                    }
                }
            }
        }
    }
}
