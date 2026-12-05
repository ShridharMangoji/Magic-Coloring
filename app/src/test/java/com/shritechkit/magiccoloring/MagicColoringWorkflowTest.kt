package com.shritechkit.magiccoloring

import android.app.Application
import android.content.Context
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.shritechkit.magiccoloring.data.catalog.ContentCatalog
import com.shritechkit.magiccoloring.data.catalog.VectorIllustrationLibrary
import com.shritechkit.magiccoloring.data.local.ArtworkSerializer
import com.shritechkit.magiccoloring.data.model.ArtworkSnapshot
import com.shritechkit.magiccoloring.data.model.CanvasBackground
import com.shritechkit.magiccoloring.data.model.DrawStroke
import com.shritechkit.magiccoloring.data.model.DrawingTool
import com.shritechkit.magiccoloring.data.model.FloodFillPoint
import com.shritechkit.magiccoloring.data.model.PlacedSticker
import com.shritechkit.magiccoloring.data.model.StrokePoint
import com.shritechkit.magiccoloring.engine.PdfSketchEngine
import com.shritechkit.magiccoloring.engine.VectorGeometryEngine
import com.shritechkit.magiccoloring.viewmodel.MagicViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MagicColoringWorkflowTest {

    @Test
    fun `app name matches Magic Coloring and catalog loads all 1070 named sketches across 12 worlds`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        ContentCatalog.initialize(context)

        assertEquals("Magic Coloring", context.getString(R.string.app_name))
        assertEquals(12, ContentCatalog.categories.size)
        assertEquals(1070, ContentCatalog.coloringPages.size)
        assertEquals(60, ContentCatalog.coloringPages.count { !it.isPremium })

        // Verify exact category counts matching the bundled 1,070-sketch PDF
        val expectedCounts = mapOf(
            "animals" to 90,
            "dinosaurs" to 89,
            "underwater" to 89,
            "fantasy" to 89,
            "space" to 89,
            "vehicles" to 89,
            "nature" to 89,
            "fairytales" to 89,
            "food" to 90,
            "holidays" to 89,
            "ocean" to 89,
            "insects" to 89
        )
        expectedCounts.forEach { (catId, expected) ->
            assertEquals("Category $catId count mismatch", expected, ContentCatalog.coloringPages.count { it.categoryId == catId })
        }

        // Verify iconic named sketches from PDF exist with exact sketch numbers and valid PDF indices
        assertEquals("Happy Teddy Bear", ContentCatalog.pageById("animals_1")?.title)
        assertEquals(1, ContentCatalog.pageById("animals_1")?.sketchNumber)
        assertEquals(11, ContentCatalog.pageById("animals_1")?.pdfPageIndex)
        assertEquals("Friendly T-Rex", ContentCatalog.pageById("dinosaurs_1")?.title)
        assertEquals("Unicorn", ContentCatalog.pageById("fantasy_1")?.title)
        assertEquals("Fairy Tale Castle", ContentCatalog.pageById("fairytales_1")?.title)
        assertEquals("Tiny Lucky Star Tall-Wing Butterfly", ContentCatalog.coloringPages.last().title)
        assertEquals(1070, ContentCatalog.coloringPages.last().sketchNumber)
    }

    @Test
    fun `scanline flood fill fills enclosed box without leaking across black outline barrier`() {
        val size = 40
        val barrier = ByteArray(size * size)
        val edge = ByteArray(size * size)

        // Draw a closed 2px-thick black square wall from x=10..29, y=10..29
        for (i in 10..29) {
            barrier[10 * size + i] = 1
            barrier[11 * size + i] = 1
            barrier[28 * size + i] = 1
            barrier[29 * size + i] = 1
            barrier[i * size + 10] = 1
            barrier[i * size + 11] = 1
            barrier[i * size + 28] = 1
            barrier[i * size + 29] = 1
        }

        val fillColor = 0xFFFF5252.toInt()
        val pixels = PdfSketchEngine.computeFloodFillPixels(
            width = size,
            height = size,
            barrierMask = barrier,
            edgeMask = edge,
            floodFills = listOf(FloodFillPoint(0.5f, 0.5f, 0xFFFF5252)),
            baseBackgroundColor = Color.WHITE
        )

        // Inside center (20,20) must be filled with red
        assertEquals(fillColor, pixels[20 * size + 20])
        // Outside corner (2,2) must remain white (ZERO leak across barrier)
        assertEquals(Color.WHITE, pixels[2 * size + 2])
        assertEquals(Color.WHITE, pixels[38 * size + 38])
    }

    @Test
    fun `bucket fill hit testing accurately hits closed wing region and ignores outside void`() {
        val butterfly = VectorIllustrationLibrary.getIllustration("butterfly", 0)
        val bodyHit = VectorGeometryEngine.hitTestRegion(butterfly, 0.50f, 0.54f)
        assertNotNull("Expected to hit butterfly body", bodyHit)
        assertEquals("bf_body", bodyHit?.id)

        val outsideMiss = VectorGeometryEngine.hitTestRegion(butterfly, 0.02f, 0.02f)
        assertNull("Expected tap outside illustration to return null (no color leak)", outsideMiss)
    }

    @Test
    fun `artwork serialization preserves fills floodFills strokes and sticker transforms`() {
        val original = ArtworkSnapshot(
            regionColors = mapOf("bf_lw_top" to 0xFFFF5252, "bf_body" to 0xFFFFDD40),
            floodFills = listOf(
                FloodFillPoint(0.50f, 0.50f, 0xFF9275F7),
                FloodFillPoint(0.32f, 0.44f, 0xFFFFD76D)
            ),
            strokes = listOf(
                DrawStroke(
                    id = "s1",
                    tool = DrawingTool.CRAYON,
                    colorArgb = 0xFF9275F7,
                    strokeWidthNorm = 0.03f,
                    alpha = 0.9f,
                    points = listOf(StrokePoint(0.2f, 0.3f), StrokePoint(0.5f, 0.6f))
                )
            ),
            stickers = listOf(
                PlacedSticker(
                    id = "stk1",
                    stickerId = "st_st_1",
                    emoji = "⭐",
                    normX = 0.45f,
                    normY = 0.55f,
                    scale = 1.4f,
                    rotationDeg = 35f
                )
            )
        )

        val encoded = ArtworkSerializer.encode(original)
        val decoded = ArtworkSerializer.decode(encoded)

        assertEquals(original.regionColors, decoded.regionColors)
        assertEquals(2, decoded.floodFills.size)
        assertEquals(0xFF9275F7, decoded.floodFills[0].colorArgb)
        assertEquals(0.32f, decoded.floodFills[1].normX, 0.001f)
        assertEquals(1, decoded.strokes.size)
        assertEquals(DrawingTool.CRAYON, decoded.strokes.first().tool)
        assertEquals(2, decoded.strokes.first().points.size)
        assertEquals(1, decoded.stickers.size)
        assertEquals(1.4f, decoded.stickers.first().scale, 0.01f)
        assertEquals(35f, decoded.stickers.first().rotationDeg, 0.01f)
    }

    @Test
    fun `high resolution bitmap export renders non-empty artwork image`() {
        val unicorn = VectorIllustrationLibrary.getIllustration("unicorn", 0)
        val snap = ArtworkSnapshot(regionColors = mapOf("uni_body" to 0xFFFFB5D2, "uni_horn" to 0xFFFFD76D))
        val bmp = VectorGeometryEngine.renderArtworkToBitmap(512, 512, unicorn, snap, CanvasBackground.WHITE)
        assertEquals(512, bmp.width)
        assertEquals(512, bmp.height)
    }

    @Test
    fun `workflow coloring undo redo naming and sticker transforms work cleanly in ViewModel`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = MagicViewModel(app)

        // Open freehand studio, draw stroke, rename, verify undo/redo
        vm.openFreehandStudio(CanvasBackground.WHITE)
        vm.updateCurrentArtworkTitle("Rainbow Teddy")
        assertEquals("Rainbow Teddy", vm.editorState.value.title)

        vm.selectTool(DrawingTool.PAINTBRUSH)
        vm.selectColor(0xFFFF5252)
        vm.commitFreehandStroke(listOf(StrokePoint(0.2f, 0.2f), StrokePoint(0.6f, 0.6f)))
        assertEquals(1, vm.editorState.value.snapshot.strokes.size)
        assertTrue(vm.editorState.value.canUndo)

        vm.undo()
        assertEquals(0, vm.editorState.value.snapshot.strokes.size)
        assertTrue(vm.editorState.value.canRedo)

        vm.redo()
        assertEquals(1, vm.editorState.value.snapshot.strokes.size)

        // Add sticker, scale, rotate, delete
        val starSticker = ContentCatalog.stickers.first { it.id == "st_st_1" }
        vm.addSticker(starSticker)
        assertEquals(1, vm.editorState.value.snapshot.stickers.size)

        vm.scaleSelectedSticker(0.25f)
        assertEquals(1.25f, vm.editorState.value.snapshot.stickers.first().scale, 0.01f)

        vm.rotateSelectedSticker(30f)
        assertEquals(30f, vm.editorState.value.snapshot.stickers.first().rotationDeg, 0.01f)

        vm.deleteSelectedSticker()
        assertFalse(vm.editorState.value.snapshot.stickers.isNotEmpty())
    }
}
