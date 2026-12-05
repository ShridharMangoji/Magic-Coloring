package com.shritechkit.magiccoloring.engine

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream

/**
 * Privacy-safe, zero-broad-permission image exporter & native Android PrintManager helper.
 */
object ExportAndPrintHelper {

    fun exportBitmapAsPng(context: Context, bitmap: Bitmap, title: String): Result<String> {
        return runCatching {
            val safeName = title.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(32).ifEmpty { "MagicArt" }
            val fileName = "${safeName}_${System.currentTimeMillis()}.png"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/MagicColoring")
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("Could not create MediaStore entry")
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                } ?: error("Could not open output stream")
                "Pictures/MagicColoring/$fileName"
            } else {
                val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "MagicColoring")
                dir.mkdirs()
                val file = File(dir, fileName)
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                file.absolutePath
            }
        }
    }

    fun printBitmapNatively(context: Context, bitmap: Bitmap, jobName: String): Result<Unit> {
        return runCatching {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                ?: error("Printing is not supported on this device")

            val adapter = object : PrintDocumentAdapter() {
                private var pdfDocument: PrintedPdfDocument? = null

                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback,
                    extras: Bundle?
                ) {
                    pdfDocument = PrintedPdfDocument(context, newAttributes)
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onLayoutCancelled()
                        return
                    }
                    val info = PrintDocumentInfo.Builder("$jobName.pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_PHOTO)
                        .setPageCount(1)
                        .build()
                    callback.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>,
                    destination: ParcelFileDescriptor,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback
                ) {
                    val doc = pdfDocument ?: return
                    val page = doc.startPage(0)
                    val canvas = page.canvas
                    val margin = 36
                    val availW = (canvas.width - margin * 2).coerceAtLeast(100)
                    val availH = (canvas.height - margin * 2).coerceAtLeast(100)
                    val side = minOf(availW, availH)
                    val left = (canvas.width - side) / 2
                    val top = (canvas.height - side) / 2
                    canvas.drawBitmap(bitmap, null, Rect(left, top, left + side, top + side), null)
                    doc.finishPage(page)

                    try {
                        FileOutputStream(destination.fileDescriptor).use { out ->
                            doc.writeTo(out)
                        }
                        callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback.onWriteFailed(e.message)
                    } finally {
                        doc.close()
                        pdfDocument = null
                    }
                }
            }
            printManager.print("MagicColoring_$jobName", adapter, PrintAttributes.Builder().build())
        }
    }

    fun exportParentDataSummary(context: Context, summaryJson: String): Result<String> {
        return runCatching {
            val file = File(context.filesDir, "magic_coloring_data_export_${System.currentTimeMillis()}.json")
            file.writeText(summaryJson)
            file.name
        }
    }
}
