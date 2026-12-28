package io.github.information89.solstice

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsNode
import java.io.File
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.pow
import org.json.JSONObject

internal fun writeForecastSnapshot(
    directory: File,
    filename: String,
    bitmap: Bitmap,
    viewport: SemanticsNode,
    elements: Map<String, SemanticsNode>,
    actions: Set<String>,
    metadata: JSONObject,
    skyInk: Int?,
) {
    val origin = viewport.boundsInRoot.topLeft
    val crop = Rect(0f, 0f, bitmap.width.toFloat(), bitmap.height.toFloat())
    val density = viewport.layoutInfo.density.density
    val visible = elements.mapValues { (_, node) -> node.boundsInRoot.translate(-origin).intersect(crop) }
        .filterValues { !it.isEmpty }
    require(visible.keys.containsAll(actions)) { "Missing toolbar action in $filename" }
    val bounds = JSONObject()
    visible.forEach { (name, rect) ->
        val entry = JSONObject().put("visible", rect.units(density))
        if (name in actions) {
            val touch = elements.getValue(name).touchBoundsInRoot.translate(-origin)
            entry.put("touch", touch.units(density))
            val visibleTouch = touch.intersect(crop)
            if (!visibleTouch.isEmpty) entry.put("touchInViewport", visibleTouch.units(density))
        }
        bounds.put(name, entry)
    }

    val spacing = JSONObject()
    fun measure(name: String, pixels: Float) {
        spacing.put(name, JSONObject().put("px", pixels.toDouble()).put("dp", (pixels / density).toDouble()))
    }
    fun verticalGap(name: String, above: String, below: String) {
        val top = visible[above] ?: return
        val bottom = visible[below] ?: return
        measure(name, bottom.top - top.bottom)
    }
    if (!metadata.getBoolean("scrolled")) {
        visible["sample"]?.let { measure("viewportTopToSample", it.top) }
        val firstHeader = listOf("visiting", "clock", "city").firstOrNull { it in visible }
        firstHeader?.let { verticalGap("sampleToHeader", "sample", it) }
    }
    verticalGap("cityToRegion", "city", "region")
    verticalGap("heroToActual", "hero", "actual")
    verticalGap("actualToRange", "actual", "range")
    verticalGap("summaryToHourlyHeading", "summary", "hourlyHeading")
    visible["hourlyStrip"]?.let {
        measure("hourlyStripLeftMargin", it.left)
        measure("hourlyStripRightMargin", crop.right - it.right)
    }
    val (left, right) = actions.map(visible::getValue).sortedBy(Rect::left)
    measure("toolbarActionGap", right.left - left.right)
    measure("toolbarBottomMargin", crop.bottom - maxOf(left.bottom, right.bottom))

    val contrast = JSONObject()
    if (skyInk != null) {
        val labels = listOf("sample", "city", "heroLabel", "numeral") +
            if ("summary" in visible) listOf("summary") else emptyList()
        for (name in labels) {
            val threshold = if (name == "numeral") 3.0 else 4.5
            val rect = visible[name]
            contrast.put(name, if (rect != null) screenContrast(bitmap, rect, skyInk, threshold)
                else unknownContrast(threshold, "No visible text bounds in this crop."))
        }
    }

    metadata.put("image", filename)
        .put("viewport", crop.units(density))
        .put("cropOriginInRootPx", JSONObject().put("x", origin.x.toDouble()).put("y", origin.y.toDouble()))
        .put("density", density.toDouble())
        .put("elements", bounds)
        .put("spacing", spacing)
        .put("contrast", contrast)
    File(directory, filename).outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
    File(directory, filename.removeSuffix(".png") + ".json").writeText(metadata.toString(2))
}

private fun Rect.units(density: Float) = JSONObject()
    .put("px", coordinates(1f))
    .put("dp", coordinates(density))

private fun Rect.coordinates(divisor: Float) = JSONObject()
    .put("left", (left / divisor).toDouble()).put("top", (top / divisor).toDouble())
    .put("right", (right / divisor).toDouble()).put("bottom", (bottom / divisor).toDouble())
    .put("width", (width / divisor).toDouble()).put("height", (height / divisor).toDouble())

private fun unknownContrast(threshold: Double, reason: String) =
    JSONObject().put("threshold", threshold).put("status", "unknown").put("reason", reason)

private fun screenContrast(bitmap: Bitmap, rect: Rect, ink: Int, threshold: Double): JSONObject {
    val result = JSONObject().put("threshold", threshold).put("status", "unknown")
    val left = floor(rect.left).toInt()
    val right = ceil(rect.right).toInt()
    val top = floor(rect.top).toInt()
    val bottom = ceil(rect.bottom).toInt()
    if (top < 2 || bottom > bitmap.height - 2 || right - left < 4) {
        return result.put("reason", "Both nearby sky strips must fit inside the crop.")
    }
    val glyphs = IntArray(right - left)
    var inkCount = 0
    for (y in top until bottom) {
        bitmap.getPixels(glyphs, 0, glyphs.size, left, y, glyphs.size, 1)
        inkCount += glyphs.count { it == ink }
    }
    result.put("exactInkPixels", inkCount)
    if (inkCount < 5) return result.put("reason", "Fewer than five pixels matched the expected opaque ink.")

    fun stripMedian(y: Int): Double {
        val samples = IntArray(glyphs.size * 2)
        bitmap.getPixels(samples, 0, glyphs.size, left, y, glyphs.size, 2)
        val values = samples.map(::luminance).sorted()
        return values[values.size / 2]
    }
    val foreground = luminance(ink)
    val above = stripMedian(top - 2)
    val below = stripMedian(bottom)
    val background = if (foreground < 0.5) minOf(above, below) else maxOf(above, below)
    if ((foreground < 0.5 && background <= foreground) || (foreground >= 0.5 && background >= foreground)) {
        return result.put("reason", "Nearby strips did not have the expected sky polarity.")
    }
    val ratio = (maxOf(foreground, background) + 0.05) / (minOf(foreground, background) + 0.05)
    return result.put("ratio", ratio)
        .put("inkLuminance", foreground).put("skyAboveMedian", above).put("skyBelowMedian", below)
        .put("status", if (ratio >= threshold) "meets sampled threshold" else "below sampled threshold")
}

private fun luminance(argb: Int): Double {
    fun linear(shift: Int): Double {
        val channel = ((argb ushr shift) and 0xff) / 255.0
        return if (channel <= 0.04045) channel / 12.92 else ((channel + 0.055) / 1.055).pow(2.4)
    }
    return 0.2126 * linear(16) + 0.7152 * linear(8) + 0.0722 * linear(0)
}
