package com.xbox.hype.ui.theme

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.DrawResult
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Fills the area with the theme's backdrop. [dim] darkens it (menus use the theme's menuDim so text
 * stays readable). Everything is drawn once per size, so a static backdrop costs nothing per frame.
 */
fun Modifier.themedBackground(theme: PadTheme, dim: Float = 0f): Modifier = drawWithCache {
    if (size.width < 1f || size.height < 1f) return@drawWithCache onDrawBehind { }
    when (theme.backdrop) {
        Backdrop.Matte -> matte(dim)
        else -> {
            val image = render {
                when (theme.backdrop) {
                    Backdrop.PixelSky -> pixelSky()
                    Backdrop.Halftone -> halftone()
                    Backdrop.Synthwave -> synthwave()
                    Backdrop.Polka -> polka()
                    Backdrop.Matte -> Unit
                }
            }
            onDrawBehind {
                drawImage(image)
                if (dim > 0f) drawRect(Color.Black.copy(alpha = dim))
            }
        }
    }
}

/** Background for menu screens: the backdrop dimmed for readability (Classic keeps its plain black). */
fun Modifier.menuBackground(theme: PadTheme): Modifier =
    if (theme.backdrop == Backdrop.Matte) background(theme.base) else themedBackground(theme, theme.menuDim)

/** Draws [block] once into a bitmap the size of the area. */
private fun CacheDrawScope.render(block: DrawScope.() -> Unit): ImageBitmap {
    val image = ImageBitmap(size.width.toInt(), size.height.toInt())
    CanvasDrawScope().draw(this, layoutDirection, Canvas(image), size, block)
    return image
}

// ---- Classic: near-black backdrop with a fine, matte grain like textured controller plastic ----

private fun CacheDrawScope.matte(dim: Float): DrawResult {
    val tile = 256
    val rnd = java.util.Random(7)
    val px = IntArray(tile * tile) {
        val v = rnd.nextInt(100)
        when {
            v < 38 -> ((rnd.nextInt(26) + 6) shl 24) or 0xFFFFFF   // light speck
            v < 70 -> (rnd.nextInt(90) + 30) shl 24                // dark speck
            else -> 0
        }
    }
    val bmp = android.graphics.Bitmap.createBitmap(px, tile, tile, android.graphics.Bitmap.Config.ARGB_8888)
    val grain = ShaderBrush(ImageShader(bmp.asImageBitmap(), TileMode.Repeated, TileMode.Repeated))
    val base = Brush.radialGradient(
        listOf(Color(0xFF1A1A1A), Color(0xFF0B0B0B), Color(0xFF020202)),
        center = Offset(size.width / 2f, size.height * 0.4f),
        radius = size.maxDimension * 0.75f,
    )
    return onDrawBehind {
        drawRect(base)
        drawRect(grain)
        if (dim > 0f) drawRect(Color.Black.copy(alpha = dim))
    }
}

// ---- Retro 8-bit: daytime sky, blocky clouds, stepped hills and a checkered ground strip ----

private fun DrawScope.pixelSky() {
    val p = 6.dp.toPx()
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFF6FA8FF), Color(0xFFB9DCFF))))

    // Clouds: rows of (start, width) in pixel units.
    val cloud = listOf(3 to 5, 1 to 10, 0 to 13, 1 to 11)
    fun drawCloud(fx: Float, fy: Float, scale: Int) {
        val q = p * scale
        val x0 = floor(w * fx / q) * q
        val y0 = floor(h * fy / q) * q
        cloud.forEachIndexed { row, (start, len) ->
            val c = if (row == cloud.lastIndex) Color(0xFFDDEBFF) else Color.White
            drawRect(c, Offset(x0 + start * q, y0 + row * q), Size(len * q, q))
        }
    }
    drawCloud(0.08f, 0.12f, 2)
    drawCloud(0.42f, 0.06f, 1)
    drawCloud(0.66f, 0.2f, 2)
    drawCloud(0.88f, 0.08f, 1)

    val groundTop = floor(h * 0.9f / p) * p
    // Stepped hills: one column of pixels at a time.
    fun hill(cxF: Float, radius: Float, color: Color, edge: Color) {
        val cx = w * cxF
        val path = Path()
        val outline = Path()
        var x = floor((cx - radius) / p) * p
        while (x < cx + radius) {
            val dx = x + p / 2f - cx
            val hh = sqrt(max(0f, radius * radius - dx * dx))
            val top = groundTop - floor(hh / p) * p
            path.addRect(androidx.compose.ui.geometry.Rect(x, top, x + p, groundTop))
            outline.addRect(androidx.compose.ui.geometry.Rect(x, top, x + p, top + p))
            x += p
        }
        drawPath(path, color)
        drawPath(outline, edge)
    }
    hill(0.22f, h * 0.32f, Color(0xFF6CC46E), Color(0xFF4FA352))
    hill(0.8f, h * 0.26f, Color(0xFF6CC46E), Color(0xFF4FA352))
    hill(0.5f, h * 0.18f, Color(0xFF3E9A48), Color(0xFF2E7A37))

    // Ground: grass edge, then a checkered dirt strip.
    drawRect(Color(0xFF3E9A48), Offset(0f, groundTop), Size(w, p))
    drawRect(Color(0xFFC77B30), Offset(0f, groundTop + p), Size(w, h - groundTop - p))
    val tiles = Path()
    val t = p * 2
    var row = 0
    var y = groundTop + p
    while (y < h) {
        var x = if (row % 2 == 0) 0f else t
        while (x < w) {
            tiles.addRect(androidx.compose.ui.geometry.Rect(x, y, x + t, y + t))
            x += 2 * t
        }
        y += t
        row++
    }
    drawPath(tiles, Color(0xFFA65E1E))
}

// ---- Comic Hero: cream paper, a red/yellow sunburst and halftone dots ----

private fun DrawScope.halftone() {
    val w = size.width
    val h = size.height
    drawRect(Color(0xFFFFF4D6))
    val c = Offset(w * 0.5f, h * 0.42f)
    val reach = size.maxDimension * 1.2f
    val rays = 18
    val step = 2 * PI / rays
    val red = Path()
    val yellow = Path()
    for (i in 0 until rays) {
        val a0 = i * step
        val a1 = a0 + step
        val path = if (i % 2 == 0) red else yellow
        path.moveTo(c.x, c.y)
        path.lineTo(c.x + reach * cos(a0).toFloat(), c.y + reach * sin(a0).toFloat())
        path.lineTo(c.x + reach * cos(a1).toFloat(), c.y + reach * sin(a1).toFloat())
        path.close()
    }
    drawPath(red, Color(0x1FD7261E))
    drawPath(yellow, Color(0x33FFC400))

    // Halftone: dots grow toward the edges, like a printed vignette.
    val s = 13.dp.toPx()
    val far = hypot(w / 2f, h / 2f)
    var y = 0f
    var row = 0
    while (y < h + s) {
        var x = if (row % 2 == 0) 0f else s / 2f
        while (x < w + s) {
            val d = hypot(x - w / 2f, y - h / 2f) / far
            val r = s * (0.08f + 0.3f * d * d)
            drawCircle(Color(0x33D7261E), r, Offset(x, y))
            x += s
        }
        y += s * 0.87f
        row++
    }
    drawRect(Color(0xFF111111), style = Stroke(6.dp.toPx())) // panel border
}

// ---- Vice Sunset: neon sunset sky, striped sun and a perspective grid floor ----

private fun DrawScope.synthwave() {
    val w = size.width
    val h = size.height
    val horizon = h * 0.62f
    val sky = Brush.verticalGradient(
        listOf(Color(0xFF1A0533), Color(0xFF5B0F6E), Color(0xFFC2276E), Color(0xFFFF7A59)),
        startY = 0f, endY = horizon,
    )
    drawRect(sky, size = Size(w, horizon))

    val rnd = java.util.Random(11)
    repeat(60) {
        val x = rnd.nextFloat() * w
        val y = rnd.nextFloat() * horizon * 0.55f
        drawCircle(Color.White.copy(alpha = 0.3f + rnd.nextFloat() * 0.5f), (0.6f + rnd.nextFloat()) * 1.dp.toPx(), Offset(x, y))
    }

    // Sun sitting on the horizon, with sky-colored stripes across its lower half.
    val r = h * 0.26f
    val sc = Offset(w / 2f, horizon)
    drawCircle(
        Brush.verticalGradient(listOf(Color(0xFFFFE066), Color(0xFFFF4F8B)), startY = horizon - r, endY = horizon),
        r, sc,
    )
    var stripe = 2.dp.toPx()
    var sy = horizon - r * 0.55f
    while (sy < horizon) {
        drawRect(sky, Offset(sc.x - r, sy), Size(2 * r, stripe))
        sy += stripe * 3.2f
        stripe *= 1.25f
    }

    // Floor and grid.
    drawRect(Color(0xFF120320), Offset(0f, horizon), Size(w, h - horizon))
    val line = Color(0xFFFF2E88)
    val sw = 1.5.dp.toPx()
    for (i in 1..14) {
        val f = i / 14f
        val y = horizon + (h - horizon) * f * f
        drawLine(line.copy(alpha = 0.25f + 0.6f * f), Offset(0f, y), Offset(w, y), sw)
    }
    for (k in -18..18) {
        val top = Offset(w / 2f + k * w * 0.025f, horizon)
        val bottom = Offset(w / 2f + k * w * 0.11f, h)
        drawLine(line.copy(alpha = 0.6f), top, bottom, sw)
    }
    drawLine(Color(0xFF2EF2E0).copy(alpha = 0.25f), Offset(0f, horizon), Offset(w, horizon), 6.dp.toPx())
    drawLine(Color(0xFF2EF2E0), Offset(0f, horizon), Offset(w, horizon), 2.dp.toPx())
}

// ---- Kawaii Pink: pastel pink with polka dots, little hearts and stars ----

private fun DrawScope.polka() {
    val w = size.width
    val h = size.height
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFE0EE), Color(0xFFFFC7DF))))
    val s = 34.dp.toPx()
    val dot = 5.dp.toPx()
    val heart = 9.dp.toPx()
    val star = 7.dp.toPx()
    var row = 0
    var y = s / 2f
    while (y < h + s) {
        var col = 0
        var x = if (row % 2 == 0) s / 2f else s
        while (x < w + s) {
            val c = Offset(x, y)
            when ((row * 7 + col * 3) % 5) {
                0 -> drawPath(heartPath(c, heart), Color(0xFFFF8FC1).copy(alpha = 0.55f))
                3 -> drawPath(starPath(c, star), Color(0xFF9EE6D5).copy(alpha = 0.8f))
                else -> drawCircle(Color.White.copy(alpha = 0.6f), dot, c)
            }
            x += s
            col++
        }
        y += s
        row++
    }
}

internal fun heartPath(c: Offset, size: Float): Path = Path().apply {
    val s = size
    moveTo(c.x, c.y + s * 0.45f)
    cubicTo(c.x - s * 1.1f, c.y - s * 0.2f, c.x - s * 0.5f, c.y - s * 0.95f, c.x, c.y - s * 0.35f)
    cubicTo(c.x + s * 0.5f, c.y - s * 0.95f, c.x + s * 1.1f, c.y - s * 0.2f, c.x, c.y + s * 0.45f)
    close()
}

internal fun starPath(c: Offset, r: Float): Path = Path().apply {
    for (i in 0 until 10) {
        val radius = if (i % 2 == 0) r else r * 0.45f
        val a = -PI / 2 + i * PI / 5
        val x = c.x + radius * cos(a).toFloat()
        val y = c.y + radius * sin(a).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}
