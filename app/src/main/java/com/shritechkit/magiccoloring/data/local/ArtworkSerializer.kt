package com.shritechkit.magiccoloring.data.local

import com.shritechkit.magiccoloring.data.model.ArtworkSnapshot
import com.shritechkit.magiccoloring.data.model.DrawStroke
import com.shritechkit.magiccoloring.data.model.DrawingTool
import com.shritechkit.magiccoloring.data.model.FloodFillPoint
import com.shritechkit.magiccoloring.data.model.PlacedSticker
import com.shritechkit.magiccoloring.data.model.StrokePoint
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lightweight, dependency-free JSON serializer for ArtworkSnapshot (fills, floodFills, strokes, stickers)
 * so unfinished artwork automatically restores cleanly after app closure.
 */
object ArtworkSerializer {
    fun encode(snapshot: ArtworkSnapshot): String {
        val root = JSONObject()

        val fillsObj = JSONObject()
        snapshot.regionColors.forEach { (k, v) -> fillsObj.put(k, v) }
        root.put("fills", fillsObj)

        val floodArr = JSONArray()
        snapshot.floodFills.forEach { ff ->
            val fObj = JSONObject()
            fObj.put("x", ff.normX.toDouble())
            fObj.put("y", ff.normY.toDouble())
            fObj.put("c", ff.colorArgb)
            floodArr.put(fObj)
        }
        root.put("floodFills", floodArr)

        val strokesArr = JSONArray()
        snapshot.strokes.forEach { s ->
            val sObj = JSONObject()
            sObj.put("id", s.id)
            sObj.put("tool", s.tool.name)
            sObj.put("color", s.colorArgb)
            sObj.put("width", s.strokeWidthNorm.toDouble())
            sObj.put("alpha", s.alpha.toDouble())
            if (s.stampEmoji != null) sObj.put("stamp", s.stampEmoji)
            val pts = JSONArray()
            s.points.forEach { p ->
                pts.put(p.x.toDouble())
                pts.put(p.y.toDouble())
            }
            sObj.put("pts", pts)
            strokesArr.put(sObj)
        }
        root.put("strokes", strokesArr)

        val stickersArr = JSONArray()
        snapshot.stickers.forEach { st ->
            val stObj = JSONObject()
            stObj.put("id", st.id)
            stObj.put("stickerId", st.stickerId)
            stObj.put("emoji", st.emoji)
            stObj.put("x", st.normX.toDouble())
            stObj.put("y", st.normY.toDouble())
            stObj.put("scale", st.scale.toDouble())
            stObj.put("rot", st.rotationDeg.toDouble())
            stickersArr.put(stObj)
        }
        root.put("stickers", stickersArr)

        return root.toString()
    }

    fun decode(json: String): ArtworkSnapshot {
        if (json.isBlank()) return ArtworkSnapshot()
        return try {
            val root = JSONObject(json)
            val fills = mutableMapOf<String, Long>()
            root.optJSONObject("fills")?.let { fObj ->
                val keys = fObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    fills[key] = fObj.optLong(key, 0xFFFFFFFF)
                }
            }

            val floodFills = mutableListOf<FloodFillPoint>()
            root.optJSONArray("floodFills")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val fObj = arr.optJSONObject(i) ?: continue
                    floodFills.add(
                        FloodFillPoint(
                            normX = fObj.optDouble("x", 0.5).toFloat(),
                            normY = fObj.optDouble("y", 0.5).toFloat(),
                            colorArgb = fObj.optLong("c", 0xFF9275F7)
                        )
                    )
                }
            }

            val strokes = mutableListOf<DrawStroke>()
            root.optJSONArray("strokes")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val sObj = arr.optJSONObject(i) ?: continue
                    val tool = DrawingTool.entries.firstOrNull { it.name == sObj.optString("tool") }
                        ?: DrawingTool.PAINTBRUSH
                    val ptsArr = sObj.optJSONArray("pts")
                    val pts = mutableListOf<StrokePoint>()
                    if (ptsArr != null) {
                        var j = 0
                        while (j + 1 < ptsArr.length()) {
                            pts.add(
                                StrokePoint(
                                    x = ptsArr.optDouble(j).toFloat(),
                                    y = ptsArr.optDouble(j + 1).toFloat()
                                )
                            )
                            j += 2
                        }
                    }
                    strokes.add(
                        DrawStroke(
                            id = sObj.optString("id", "s_$i"),
                            tool = tool,
                            colorArgb = sObj.optLong("color", 0xFF9275F7),
                            strokeWidthNorm = sObj.optDouble("width", 0.025).toFloat(),
                            alpha = sObj.optDouble("alpha", 1.0).toFloat(),
                            points = pts,
                            stampEmoji = sObj.optString("stamp").takeIf { it.isNotEmpty() }
                        )
                    )
                }
            }

            val stickers = mutableListOf<PlacedSticker>()
            root.optJSONArray("stickers")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val stObj = arr.optJSONObject(i) ?: continue
                    stickers.add(
                        PlacedSticker(
                            id = stObj.optString("id", "st_$i"),
                            stickerId = stObj.optString("stickerId", "star_1"),
                            emoji = stObj.optString("emoji", "⭐"),
                            normX = stObj.optDouble("x", 0.5).toFloat(),
                            normY = stObj.optDouble("y", 0.5).toFloat(),
                            scale = stObj.optDouble("scale", 1.0).toFloat(),
                            rotationDeg = stObj.optDouble("rot", 0.0).toFloat()
                        )
                    )
                }
            }

            ArtworkSnapshot(
                regionColors = fills,
                floodFills = floodFills,
                strokes = strokes,
                stickers = stickers
            )
        } catch (_: Exception) {
            ArtworkSnapshot()
        }
    }
}
