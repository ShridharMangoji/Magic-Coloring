package com.shritechkit.magiccoloring.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.LayersClear
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RotateLeft
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shritechkit.magiccoloring.data.catalog.ContentCatalog
import com.shritechkit.magiccoloring.data.catalog.VectorIllustrationLibrary
import com.shritechkit.magiccoloring.data.model.CanvasBackground
import com.shritechkit.magiccoloring.data.model.DrawStroke
import com.shritechkit.magiccoloring.data.model.DrawingTool
import com.shritechkit.magiccoloring.data.model.StickerCategory
import com.shritechkit.magiccoloring.data.model.StrokePoint
import com.shritechkit.magiccoloring.engine.PdfSketchEngine
import com.shritechkit.magiccoloring.engine.VectorGeometryEngine.drawCanvasBackground
import com.shritechkit.magiccoloring.engine.VectorGeometryEngine.drawCompleteArtwork
import com.shritechkit.magiccoloring.engine.VectorGeometryEngine.drawPlacedStickers
import com.shritechkit.magiccoloring.engine.VectorGeometryEngine.drawStrokeList
import com.shritechkit.magiccoloring.ui.theme.CoreColorPalette
import com.shritechkit.magiccoloring.ui.theme.ExtendedColorPalette
import com.shritechkit.magiccoloring.ui.theme.MagicPurple
import com.shritechkit.magiccoloring.ui.theme.MintGreenDark
import com.shritechkit.magiccoloring.ui.theme.MintGreenSoft
import com.shritechkit.magiccoloring.ui.theme.SoftPinkDark
import com.shritechkit.magiccoloring.ui.theme.SunshineYellow
import com.shritechkit.magiccoloring.viewmodel.EditorUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.min

/**
 * Full-screen Interactive Coloring Canvas & Freehand Drawing Editor.
 * Supports:
 * - Zero-leak Bucket Fill (vector closed-region hit-testing)
 * - Pencil, Crayon, Paintbrush, Marker, Glitter Brush, Rainbow Brush, Eraser, Stamp Tool
 * - Multi-touch Zoom & Pan + Reset Zoom
 * - Interactive Sticker Placement, Dragging, Resizing, Rotating & Deleting
 * - Brush Size & Opacity Controls + Color Picker Sheet + Sticker Library Sheet
 * - Undo, Redo, Clear Layer, Reset Canvas, Auto-Save, Help, and "BRING IT TO LIFE ✨"
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColoringEditorScreen(
    editorState: EditorUiState,
    isPremiumUnlocked: Boolean,
    onBack: () -> Unit,
    onSelectTool: (DrawingTool) -> Unit,
    onSelectColor: (Long) -> Unit,
    onBrushSizeChange: (Float) -> Unit,
    onBrushAlphaChange: (Float) -> Unit,
    onSelectStamp: (String) -> Unit,
    onSelectBackground: (CanvasBackground) -> Unit,
    onTapBucketFill: (Float, Float) -> Unit,
    onCommitStroke: (List<StrokePoint>) -> Unit,
    onAddSticker: (com.shritechkit.magiccoloring.data.model.StickerItem) -> Unit,
    onSelectStickerAt: (Float, Float) -> Boolean,
    onMoveSelectedSticker: (Float, Float) -> Unit,
    onCommitStickerTransform: () -> Unit,
    onScaleSticker: (Float) -> Unit,
    onRotateSticker: (Float) -> Unit,
    onDeleteSticker: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onClearLayer: () -> Unit,
    onResetCanvas: () -> Unit,
    onSaveDraft: () -> Unit,
    onFinishAndCelebrate: () -> Unit,
    onBringToLife: () -> Unit,
    onRenameTitle: (String) -> Unit = {}
) {
    BackHandler {
        onSaveDraft()
        onBack()
    }

    val context = LocalContext.current
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }

    var showColorPickerSheet by remember { mutableStateOf(false) }
    var showBrushSheet by remember { mutableStateOf(false) }
    var showStickerSheet by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showNameDialog by remember { mutableStateOf(false) }
    var draftName by remember(editorState.title) { mutableStateOf(editorState.title) }

    val activePoints = remember { mutableStateListOf<StrokePoint>() }

    val illustration = remember(editorState.coloringPage?.id) {
        editorState.coloringPage?.let {
            VectorIllustrationLibrary.getIllustration(it.templateId, it.variantSeed)
        }
    }

    val pdfPageIndex = editorState.coloringPage?.pdfPageIndex ?: -1
    val pdfMaskData by produceState<PdfSketchEngine.SketchMaskData?>(
        initialValue = null,
        key1 = pdfPageIndex
    ) {
        value = if (pdfPageIndex >= 0) {
            PdfSketchEngine.getSketchMaskData(context, pdfPageIndex, sizePx = 640)
        } else {
            null
        }
    }

    val floodFillBitmap by produceState<Bitmap?>(
        initialValue = null,
        key1 = pdfMaskData,
        key2 = editorState.snapshot.floodFills,
        key3 = editorState.canvasBackground
    ) {
        val mask = pdfMaskData
        value = if (mask != null) {
            withContext(Dispatchers.Default) {
                PdfSketchEngine.buildFloodFillBitmap(
                    maskData = mask,
                    floodFills = editorState.snapshot.floodFills,
                    background = editorState.canvasBackground
                )
            }
        } else {
            null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // TOP TOOLBAR: Back, Undo, Redo, Save, Reset, Help
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                EditorRoundAction(
                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDesc = "Back",
                    testTag = "editor_back",
                    onClick = {
                        onSaveDraft()
                        onBack()
                    }
                )
                EditorRoundAction(
                    icon = Icons.AutoMirrored.Rounded.Undo,
                    contentDesc = "Undo",
                    testTag = "editor_undo",
                    enabled = editorState.canUndo,
                    onClick = onUndo
                )
                EditorRoundAction(
                    icon = Icons.AutoMirrored.Rounded.Redo,
                    contentDesc = "Redo",
                    testTag = "editor_redo",
                    enabled = editorState.canRedo,
                    onClick = onRedo
                )
            }

            // Center-right Save, Reset, Help + Bring It To Life
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                EditorRoundAction(
                    icon = Icons.Rounded.Save,
                    contentDesc = "Save",
                    testTag = "editor_save",
                    containerColor = if (editorState.isSavedRecently) MintGreenSoft else MaterialTheme.colorScheme.surface,
                    tint = if (editorState.isSavedRecently) MintGreenDark else MaterialTheme.colorScheme.onSurface,
                    onClick = onSaveDraft
                )
                EditorRoundAction(
                    icon = Icons.Rounded.Refresh,
                    contentDesc = "Reset canvas",
                    testTag = "editor_reset",
                    onClick = { showResetConfirm = true }
                )
                EditorRoundAction(
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    contentDesc = "Help",
                    testTag = "editor_help",
                    onClick = { showHelpDialog = true }
                )
                // Signature BRING IT TO LIFE button right in reach
                Surface(
                    onClick = onBringToLife,
                    shape = RoundedCornerShape(22.dp),
                    color = MagicPurple,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("bring_to_life_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = "Bring It to Life",
                            tint = SunshineYellow,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Magic!",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Compact "Color it. Name it. Love it!" Title & Sketch Number Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Surface(
                onClick = {
                    draftName = editorState.title
                    showNameDialog = true
                },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.testTag("editor_name_artwork_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val sketchNum = editorState.coloringPage?.sketchNumber ?: 0
                    val prefix = if (sketchNum > 0) "#$sketchNum • " else ""
                    Text(
                        text = "$prefix${editorState.title}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Name your artwork",
                        tint = MagicPurple,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        // Paper background selector strip for Drawing Studio (freehand mode)
        if (editorState.isFreehand) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                items(CanvasBackground.entries) { bg ->
                    val selected = editorState.canvasBackground == bg
                    val locked = bg.isPremium && !isPremiumUnlocked
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectBackground(bg) },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(bg.displayName, style = MaterialTheme.typography.labelMedium)
                                if (locked) {
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Rounded.Lock, contentDescription = "Premium", modifier = Modifier.size(13.dp))
                                }
                            }
                        }
                    )
                }
            }
        }

        // CENTER INTERACTIVE COLORING CANVAS
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            val side = minOf(maxWidth, maxHeight)
            Box(
                modifier = Modifier
                    .size(side)
                    .shadow(8.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(editorState.canvasBackground.bgColor))
                    .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                    .testTag("coloring_canvas")
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .onSizeChanged { canvasSize = it }
                        .graphicsLayer {
                            scaleX = zoomScale
                            scaleY = zoomScale
                            translationX = panOffset.x
                            translationY = panOffset.y
                        }
                        .pointerInput(
                            editorState.selectedTool,
                            editorState.selectedColorHex,
                            editorState.selectedStickerId,
                            editorState.isFreehand,
                            zoomScale,
                            panOffset
                        ) {
                            awaitEachGesture {
                                val firstDown = awaitFirstDown(requireUnconsumed = false)
                                val w = canvasSize.width.toFloat().coerceAtLeast(1f)
                                val h = canvasSize.height.toFloat().coerceAtLeast(1f)
                                val s = min(w, h)
                                val ox = (w - s) / 2f
                                val oy = (h - s) / 2f

                                fun screenToNorm(pos: Offset): StrokePoint {
                                    // Invert graphicsLayer transform around center
                                    val cx = w / 2f
                                    val cy = h / 2f
                                    val unX = (pos.x - cx - panOffset.x) / zoomScale + cx
                                    val unY = (pos.y - cy - panOffset.y) / zoomScale + cy
                                    return StrokePoint(
                                        x = ((unX - ox) / s).coerceIn(0f, 1f),
                                        y = ((unY - oy) / s).coerceIn(0f, 1f)
                                    )
                                }

                                val startNorm = screenToNorm(firstDown.position)
                                val hitSticker = onSelectStickerAt(startNorm.x, startNorm.y)
                                var draggingSticker = hitSticker
                                var multiTouchActive = false

                                if (!draggingSticker && editorState.selectedTool != DrawingTool.BUCKET_FILL &&
                                    editorState.selectedTool != DrawingTool.STAMP
                                ) {
                                    activePoints.clear()
                                    activePoints.add(startNorm)
                                }

                                var lastPos = firstDown.position
                                var totalDragDist = 0f

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val pressed = event.changes.filter { it.pressed }
                                    if (pressed.isEmpty()) break

                                    if (pressed.size >= 2) {
                                        // Multi-touch zoom & pan
                                        multiTouchActive = true
                                        activePoints.clear()
                                        val zoomDelta = event.calculateZoom()
                                        val panDelta = event.calculatePan()
                                        zoomScale = (zoomScale * zoomDelta).coerceIn(1f, 3.5f)
                                        if (zoomScale > 1.02f) {
                                            val maxPan = w * (zoomScale - 1f) * 0.55f
                                            panOffset = Offset(
                                                (panOffset.x + panDelta.x).coerceIn(-maxPan, maxPan),
                                                (panOffset.y + panDelta.y).coerceIn(-maxPan, maxPan)
                                            )
                                        } else {
                                            panOffset = Offset.Zero
                                        }
                                        event.changes.forEach { it.consume() }
                                    } else if (!multiTouchActive) {
                                        val change = pressed.first()
                                        val delta = change.position - lastPos
                                        totalDragDist += delta.getDistance()
                                        lastPos = change.position

                                        if (draggingSticker) {
                                            onMoveSelectedSticker(
                                                delta.x / (s * zoomScale),
                                                delta.y / (s * zoomScale)
                                            )
                                            change.consume()
                                        } else if (editorState.selectedTool != DrawingTool.BUCKET_FILL &&
                                            editorState.selectedTool != DrawingTool.STAMP
                                        ) {
                                            val pt = screenToNorm(change.position)
                                            val prev = activePoints.lastOrNull()
                                            if (prev == null || (pt.x - prev.x) * (pt.x - prev.x) + (pt.y - prev.y) * (pt.y - prev.y) > 0.00004f) {
                                                activePoints.add(pt)
                                            }
                                            change.consume()
                                        }
                                    }
                                }

                                if (!multiTouchActive) {
                                    if (draggingSticker) {
                                        onCommitStickerTransform()
                                    } else if (editorState.selectedTool == DrawingTool.BUCKET_FILL && !editorState.isFreehand) {
                                        if (totalDragDist < 28f) {
                                            onTapBucketFill(startNorm.x, startNorm.y)
                                        }
                                    } else if (editorState.selectedTool == DrawingTool.STAMP) {
                                        onCommitStroke(listOf(startNorm))
                                    } else if (activePoints.isNotEmpty()) {
                                        onCommitStroke(activePoints.toList())
                                        activePoints.clear()
                                    }
                                }
                            }
                        }
                ) {
                    val activeMask = pdfMaskData
                    val activeFillBmp = floodFillBitmap
                    if (activeMask != null && !editorState.isFreehand) {
                        val s = min(size.width, size.height)
                        val ox = (size.width - s) / 2f
                        val oy = (size.height - s) / 2f
                        val dstOff = IntOffset(ox.toInt(), oy.toInt())
                        val dstSz = IntSize(s.toInt().coerceAtLeast(1), s.toInt().coerceAtLeast(1))

                        drawCanvasBackground(editorState.canvasBackground)
                        if (activeFillBmp != null) {
                            drawImage(
                                image = activeFillBmp.asImageBitmap(),
                                dstOffset = dstOff,
                                dstSize = dstSz
                            )
                        }
                        // Freehand strokes rendered cleanly underneath the crisp sketch outlines
                        drawStrokeList(editorState.snapshot.strokes, Color(editorState.canvasBackground.bgColor))
                        if (activePoints.isNotEmpty()) {
                            val previewStroke = DrawStroke(
                                id = "live",
                                tool = editorState.selectedTool,
                                colorArgb = editorState.selectedColorHex,
                                strokeWidthNorm = editorState.brushSizeNorm,
                                alpha = editorState.brushAlpha,
                                points = activePoints.toList()
                            )
                            drawStrokeList(listOf(previewStroke), Color(editorState.canvasBackground.bgColor))
                        }
                        // Crisp PDF black sketch outlines composited ON TOP so lines stay razor sharp!
                        drawImage(
                            image = activeMask.lineMaskBitmap.asImageBitmap(),
                            dstOffset = dstOff,
                            dstSize = dstSz,
                            colorFilter = if (editorState.canvasBackground == CanvasBackground.BLACK) {
                                ColorFilter.tint(Color.White)
                            } else {
                                null
                            }
                        )
                        // Stickers on top of outlines
                        drawPlacedStickers(
                            stickers = editorState.snapshot.stickers,
                            ox = ox,
                            oy = oy,
                            s = s,
                            selectedStickerId = editorState.selectedStickerId
                        )
                    } else {
                        drawCompleteArtwork(
                            illustration = illustration,
                            snapshot = editorState.snapshot,
                            background = editorState.canvasBackground,
                            selectedStickerId = editorState.selectedStickerId
                        )
                        // Live in-progress stroke preview
                        if (activePoints.isNotEmpty()) {
                            val previewStroke = DrawStroke(
                                id = "live",
                                tool = editorState.selectedTool,
                                colorArgb = editorState.selectedColorHex,
                                strokeWidthNorm = editorState.brushSizeNorm,
                                alpha = editorState.brushAlpha,
                                points = activePoints.toList()
                            )
                            drawStrokeList(listOf(previewStroke), Color(editorState.canvasBackground.bgColor))
                        }
                    }
                }

                // Floating Zoom Controls (top-right inside canvas frame)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SmallCanvasPillButton(
                        icon = Icons.Rounded.ZoomIn,
                        desc = "Zoom in",
                        onClick = { zoomScale = (zoomScale + 0.4f).coerceAtMost(3.5f) }
                    )
                    if (zoomScale > 1.05f) {
                        SmallCanvasPillButton(
                            icon = Icons.Rounded.ZoomOut,
                            desc = "Reset zoom",
                            onClick = {
                                zoomScale = 1f
                                panOffset = Offset.Zero
                            }
                        )
                    }
                }

                // Floating Selected Sticker Controls (Resize, Rotate, Delete)
                androidx.compose.animation.AnimatedVisibility(
                    visible = editorState.selectedStickerId != null,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        shadowElevation = 6.dp,
                        border = BorderStroke(1.5.dp, MagicPurple)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(onClick = { onScaleSticker(-0.18f) }, modifier = Modifier.size(40.dp)) {
                                Text("A-", fontWeight = FontWeight.Bold, color = MagicPurple)
                            }
                            IconButton(onClick = { onScaleSticker(0.18f) }, modifier = Modifier.size(40.dp)) {
                                Text("A+", fontWeight = FontWeight.Bold, color = MagicPurple)
                            }
                            IconButton(onClick = { onRotateSticker(-20f) }, modifier = Modifier.size(40.dp)) {
                                Icon(Icons.Rounded.RotateLeft, contentDescription = "Rotate left", tint = MagicPurple)
                            }
                            IconButton(onClick = { onRotateSticker(20f) }, modifier = Modifier.size(40.dp)) {
                                Icon(Icons.Rounded.RotateRight, contentDescription = "Rotate right", tint = MagicPurple)
                            }
                            IconButton(
                                onClick = onDeleteSticker,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("delete_selected_sticker")
                            ) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete sticker", tint = SoftPinkDark)
                            }
                        }
                    }
                }
            }
        }

        // BOTTOM TOOLBAR: Tools + Palette + Stickers + Done
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            shadowElevation = 8.dp,
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 10.dp)
            ) {
                // Row 1: Drawing Tools Strip + Stickers + Brush Settings + Finish Button
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val tools = if (editorState.isFreehand) {
                        DrawingTool.entries.filter { it != DrawingTool.BUCKET_FILL }
                    } else {
                        DrawingTool.entries
                    }
                    items(tools) { tool ->
                        val selected = editorState.selectedTool == tool
                        val locked = tool.isPremium && !isPremiumUnlocked
                        ToolChipButton(
                            tool = tool,
                            selected = selected,
                            locked = locked,
                            onClick = { onSelectTool(tool) }
                        )
                    }
                    item {
                        Surface(
                            onClick = { showStickerSheet = true },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("open_stickers_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.EmojiEmotions,
                                    contentDescription = "Stickers",
                                    tint = SoftPinkDark,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Stickers", style = MaterialTheme.typography.labelMedium, color = SoftPinkDark)
                            }
                        }
                    }
                    item {
                        Surface(
                            onClick = { showBrushSheet = true },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("open_brush_controls")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.Brush,
                                    contentDescription = "Brush size and opacity",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Size", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Row 2: Kid-friendly 10-color Palette + Color Picker + Done button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LazyRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(CoreColorPalette) { (name, color) ->
                            val argb = color.toArgb().toLong() and 0xFFFFFFFFL
                            val isSelected = (editorState.selectedColorHex and 0xFFFFFFFFL) == argb
                            ColorSwatchDot(
                                color = color,
                                label = name,
                                selected = isSelected,
                                onClick = { onSelectColor(argb) }
                            )
                        }
                        item {
                            // Extended Color Picker button
                            Surface(
                                onClick = { showColorPickerSheet = true },
                                shape = CircleShape,
                                color = Color.White,
                                border = BorderStroke(2.dp, MagicPurple),
                                modifier = Modifier
                                    .size(46.dp)
                                    .testTag("open_color_picker")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.background(
                                        Brush.sweepGradient(
                                            listOf(
                                                Color(0xFFFF5252), Color(0xFFFFDD40),
                                                Color(0xFF4CD97B), Color(0xFF47B5FF),
                                                Color(0xFF9275F7), Color(0xFFFF5252)
                                            )
                                        )
                                    )
                                ) {
                                    Surface(shape = CircleShape, color = Color.White, modifier = Modifier.size(28.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Rounded.ColorLens,
                                                contentDescription = "More colors",
                                                tint = MagicPurple,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    Surface(
                        onClick = onFinishAndCelebrate,
                        shape = RoundedCornerShape(20.dp),
                        color = MintGreenDark,
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("editor_done_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = "Done", tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Done", style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // SCREEN 10: COLOR PICKER SHEET
    if (showColorPickerSheet) {
        ModalBottomSheet(onDismissRequest = { showColorPickerSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .navigationBarsPadding()
            ) {
                Text("Magic Color Picker", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Pick any shade from our rainbow palette!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(6),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(220.dp)
                ) {
                    items(ExtendedColorPalette) { (name, color) ->
                        val argb = color.toArgb().toLong() and 0xFFFFFFFFL
                        val selected = (editorState.selectedColorHex and 0xFFFFFFFFL) == argb
                        ColorSwatchDot(
                            color = color,
                            label = name,
                            selected = selected,
                            onClick = {
                                onSelectColor(argb)
                                showColorPickerSheet = false
                            }
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // SCREEN 11: BRUSH SELECTION & CONTROLS SHEET
    if (showBrushSheet) {
        val stamps = listOf("⭐", "💖", "🌸", "🦋", "🌈", "👑", "🚀", "🦄", "☀️", "🐾")
        ModalBottomSheet(onDismissRequest = { showBrushSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .navigationBarsPadding()
            ) {
                Text("Brush & Stamp Controls", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(14.dp))

                Text("Brush Size", style = MaterialTheme.typography.titleSmall)
                Slider(
                    value = editorState.brushSizeNorm,
                    onValueChange = onBrushSizeChange,
                    valueRange = 0.010f..0.072f
                )

                Text("Opacity (${(editorState.brushAlpha * 100).toInt()}%)", style = MaterialTheme.typography.titleSmall)
                Slider(
                    value = editorState.brushAlpha,
                    onValueChange = onBrushAlphaChange,
                    valueRange = 0.25f..1f
                )

                Spacer(Modifier.height(8.dp))
                Text("Quick Stamp Shapes", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(stamps) { emoji ->
                        val active = editorState.selectedStampEmoji == emoji && editorState.selectedTool == DrawingTool.STAMP
                        Surface(
                            onClick = {
                                onSelectStamp(emoji)
                                showBrushSheet = false
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (active) BorderStroke(2.dp, MagicPurple) else null,
                            modifier = Modifier.size(52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(emoji, fontSize = 26.sp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Surface(
                    onClick = {
                        onClearLayer()
                        showBrushSheet = false
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.LayersClear, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(8.dp))
                        Text("Clear Drawing Strokes Layer", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelLarge)
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }

    // SCREEN 12: STICKER LIBRARY SHEET
    if (showStickerSheet) {
        var activeStickerCat by remember { mutableStateOf(StickerCategory.STARS) }
        val filteredStickers = remember(activeStickerCat) {
            ContentCatalog.stickers.filter { it.category == activeStickerCat }
        }
        ModalBottomSheet(onDismissRequest = { showStickerSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .navigationBarsPadding()
            ) {
                Text("Sticker Studio", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Tap a sticker to add it, then drag, resize, or spin it on your artwork!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(StickerCategory.entries) { cat ->
                        FilterChip(
                            selected = activeStickerCat == cat,
                            onClick = { activeStickerCat = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(210.dp)
                ) {
                    items(filteredStickers) { st ->
                        val locked = st.isPremium && !isPremiumUnlocked
                        Surface(
                            onClick = {
                                onAddSticker(st)
                                if (!locked) showStickerSheet = false
                            },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .aspectRatio(1f)
                                .testTag("sticker_item_${st.id}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(st.emoji, fontSize = 32.sp)
                                    Text(
                                        st.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                                if (locked) {
                                    Icon(
                                        Icons.Rounded.Lock,
                                        contentDescription = "Premium",
                                        tint = Color(0xFFB57C00),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(5.dp)
                                            .size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("How to Color ✨", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    "• Tap Bucket Fill and tap any shape to fill it cleanly without spilling!\n" +
                        "• Try Pencil, Crayon, Paintbrush, Marker, Glitter, or Rainbow brush to draw.\n" +
                        "• Pinch with two fingers to zoom in and pan around.\n" +
                        "• Add Stickers and drag, resize, or rotate them!\n" +
                        "• Tap 'Magic!' anytime to bring your artwork to life!"
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("Got it!") }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Start Fresh?", style = MaterialTheme.typography.headlineSmall) },
            text = { Text("This clears your colors and stickers on this canvas. You can always press Undo!") },
            confirmButton = {
                TextButton(onClick = {
                    onResetCanvas()
                    showResetConfirm = false
                }) { Text("Clear Canvas", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Keep Coloring") }
            }
        )
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Name Your Artwork ✨", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Color it. Name it. Love it! Give your masterpiece a fun name:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = draftName,
                        onValueChange = { draftName = it.take(36) },
                        label = { Text("My Creation's Name") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onRenameTitle(draftName)
                    showNameDialog = false
                }) { Text("Save Name") }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun EditorRoundAction(
    icon: ImageVector,
    contentDesc: String,
    testTag: String,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = if (enabled) containerColor else containerColor.copy(alpha = 0.45f),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = if (enabled) 2.dp else 0.dp,
        modifier = Modifier
            .size(44.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDesc,
                tint = if (enabled) tint else tint.copy(alpha = 0.35f),
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun SmallCanvasPillButton(icon: ImageVector, desc: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.White.copy(alpha = 0.90f),
        shadowElevation = 3.dp,
        modifier = Modifier.size(40.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = desc, tint = MagicPurple, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun ToolChipButton(
    tool: DrawingTool,
    selected: Boolean,
    locked: Boolean,
    onClick: () -> Unit
) {
    val icon = when (tool) {
        DrawingTool.BUCKET_FILL -> Icons.Rounded.FormatColorFill
        DrawingTool.PENCIL -> Icons.Rounded.Create
        DrawingTool.CRAYON -> Icons.Rounded.Draw
        DrawingTool.PAINTBRUSH -> Icons.Rounded.Brush
        DrawingTool.MARKER -> Icons.Rounded.Palette
        DrawingTool.GLITTER_BRUSH -> Icons.Rounded.AutoAwesome
        DrawingTool.RAINBOW_BRUSH -> Icons.Rounded.ColorLens
        DrawingTool.ERASER -> Icons.Rounded.CleaningServices
        DrawingTool.STAMP -> Icons.Rounded.Star
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MagicPurple else MaterialTheme.colorScheme.surfaceVariant,
        border = if (selected) BorderStroke(2.dp, Color(0xFF5D3FD3)) else null,
        modifier = Modifier
            .height(48.dp)
            .testTag("tool_${tool.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = tool.displayName,
                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(19.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = tool.displayName,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
            )
            if (locked) {
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.Rounded.Lock,
                    contentDescription = "Premium",
                    tint = if (selected) SunshineYellow else Color(0xFFB57C00),
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun ColorSwatchDot(
    color: Color,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(if (selected) 48.dp else 44.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 4.dp else 2.dp,
                color = if (selected) MagicPurple else Color(0xFFD9D0E8),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .testTag("swatch_${label.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            val checkTint = if (color == Color.White || color == Color(0xFFFFDD40)) Color(0xFF39344B) else Color.White
            Icon(Icons.Rounded.Check, contentDescription = "Selected $label", tint = checkTint, modifier = Modifier.size(20.dp))
        }
    }
}
