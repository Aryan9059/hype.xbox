package com.xbox.hype.ui.theme

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.sqrt

// Drawing for each Finish. The Glossy branches are the original Classic drawing, unchanged.

private fun Color.darken(f: Float) = lerp(this, Color.Black, f)
private fun Color.lighten(f: Float) = lerp(this, Color.White, f)
private val NeonGlass = Color(0xCC0E0420)

/** A disc made of square pixels of size [p], one rectangle per row. */
private fun DrawScope.pixelDisc(c: Offset, r: Float, p: Float, color: Color) {
    if (r <= 0f) return
    val n = ceil(r / p).toInt()
    for (j in -n until n) {
        val cy = (j + 0.5f) * p
        if (abs(cy) > r) continue
        val cells = floor(sqrt(r * r - cy * cy) / p + 0.5f).toInt()
        if (cells <= 0) continue
        drawRect(color, Offset(c.x - cells * p, c.y + j * p), Size(2 * cells * p, p))
    }
}

/** A rectangle with one-pixel notched corners. */
private fun DrawScope.pixelRect(topLeft: Offset, size: Size, p: Float, color: Color) {
    drawRect(color, Offset(topLeft.x + p, topLeft.y), Size(size.width - 2 * p, size.height))
    drawRect(color, Offset(topLeft.x, topLeft.y + p), Size(size.width, size.height - 2 * p))
}

/** Soft neon light: the same circle stroked several times, widest and faintest first. */
private fun DrawScope.glowCircle(c: Offset, r: Float, color: Color, intensity: Float) {
    for ((w, a) in GlowLayers) drawCircle(color.copy(alpha = (a * intensity).coerceIn(0f, 1f)), r, c, style = Stroke(w.dp.toPx()))
}

private fun DrawScope.glowRoundRect(topLeft: Offset, size: Size, cr: CornerRadius, color: Color, intensity: Float) {
    for ((w, a) in GlowLayers) {
        drawRoundRect(color.copy(alpha = (a * intensity).coerceIn(0f, 1f)), topLeft, size, cr, style = Stroke(w.dp.toPx()))
    }
}

private val GlowLayers = listOf(10f to 0.10f, 6f to 0.2f, 3f to 0.45f, 1.5f to 1f)

/** Round button ([color] is its face color). [press] is 0..1; [ring] draws a colored rim (Guide). */
fun DrawScope.drawKey(t: PadTheme, color: Color, press: Float, ring: Color?) {
    val r = size.minDimension / 2f
    when (t.finish) {
        Finish.Glossy -> {
            drawCircle(Brush.verticalGradient(listOf(Color(0xFF2E2E2E), Color(0xFF050505))), r)
            if (ring != null) {
                drawCircle(ring.copy(alpha = 0.85f + 0.15f * press), r - 2.dp.toPx(), style = Stroke(3.dp.toPx()))
            }
            val ir = r * 0.8f
            drawCircle(
                Brush.radialGradient(
                    listOf(color.lighten(0.4f), color, color.darken(0.4f)),
                    center = Offset(center.x - ir * 0.3f, center.y - ir * 0.4f),
                    radius = ir * 1.6f,
                ),
                ir,
            )
            drawCircle(Color.Black.copy(alpha = 0.3f * press), ir)
        }
        Finish.Pixel -> {
            val p = r / 5.5f
            pixelDisc(center, r, p, ring ?: t.outline)
            pixelDisc(center, r - p, p, color.darken(0.3f))
            pixelDisc(center - Offset(p, p) * 0.5f, r - 2 * p, p, color)
            drawRect(Color.White.copy(alpha = 0.8f), center + Offset(-3 * p, -2 * p), Size(p, p))
            drawRect(Color.White.copy(alpha = 0.8f), center + Offset(-2 * p, -3 * p), Size(p, p))
            pixelDisc(center, r - p, p, Color.Black.copy(alpha = 0.3f * press))
        }
        Finish.Ink -> {
            val line = 3.dp.toPx()
            val rr = r - line
            val shadow = line * (1f - press)
            drawCircle(t.outline, rr, center + Offset(shadow, shadow))
            val c = center + Offset(line, line) * (press * 0.5f)
            drawCircle(color, rr, c)
            // Halftone highlight in the top-left.
            val s = rr / 4f
            var y = -rr
            while (y < 0f) {
                var x = -rr
                while (x < 0f) {
                    if (x * x + y * y < rr * rr * 0.8f && x + y < -rr * 0.55f) {
                        drawCircle(Color.White.copy(alpha = 0.55f), s * 0.22f, c + Offset(x, y))
                    }
                    x += s
                }
                y += s
            }
            drawCircle(Color.Black.copy(alpha = 0.15f * press), rr, c)
            if (ring != null) drawCircle(ring, rr - line, c, style = Stroke(line * 1.3f))
            drawCircle(t.outline, rr, c, style = Stroke(line))
        }
        Finish.Neon -> {
            val rr = r * 0.78f
            drawCircle(NeonGlass, rr)
            drawCircle(color.copy(alpha = 0.15f + 0.3f * press), rr)
            if (ring != null) glowCircle(center, r * 0.93f, ring, 0.7f + 0.3f * press)
            glowCircle(center, rr, color, 0.7f + 0.3f * press)
        }
        Finish.Soft -> {
            drawCircle(Color(0xFFB05A80).copy(alpha = 0.18f), r * 0.95f, center + Offset(0f, 2.5.dp.toPx() * (1f - press)))
            drawCircle(Color.White, r * 0.92f)
            if (ring != null) drawCircle(ring, r * 0.92f - 1.5.dp.toPx(), style = Stroke(3.dp.toPx()))
            val inner = r * 0.76f
            drawCircle(Brush.verticalGradient(listOf(color.lighten(0.2f), color), center.y - inner, center.y + inner), inner)
            drawOval(
                Color.White.copy(alpha = 0.45f),
                topLeft = center + Offset(-inner * 0.5f, -inner * 0.82f),
                size = Size(inner, inner * 0.5f),
            )
            drawCircle(Color.Black.copy(alpha = 0.12f * press), inner)
        }
    }
}

/** Shoulder button / trigger body filling the whole area. [value] is 0..1 pressed. */
fun DrawScope.drawTrigger(t: PadTheme, value: Float) {
    val cr = CornerRadius(14.dp.toPx())
    val fill = lerp(t.body, t.bodyLit, value)
    when (t.finish) {
        Finish.Glossy -> {
            drawRoundRect(Color.Black, cornerRadius = cr)
            val inset = 2.dp.toPx()
            val inner = Size(size.width - 2 * inset, size.height - 2 * inset)
            drawRoundRect(
                Brush.verticalGradient(
                    listOf(lerp(Color(0xFF666666), Color(0xFF9A9A9A), value), lerp(Color(0xFF343434), Color(0xFF5A5A5A), value)),
                ),
                topLeft = Offset(inset, inset),
                size = inner,
                cornerRadius = cr,
            )
            drawRoundRect(Color.White.copy(alpha = 0.45f), Offset(inset, inset), inner, cr, style = Stroke(1.dp.toPx()))
        }
        Finish.Pixel -> {
            val p = 4.dp.toPx()
            pixelRect(Offset.Zero, size, p, t.outline)
            val inner = Size(size.width - 2 * p, size.height - 2 * p)
            pixelRect(Offset(p, p), inner, p, fill)
            drawRect(Color.White.copy(alpha = 0.3f), Offset(2 * p, p), Size(size.width - 4 * p, p))
            drawRect(Color.Black.copy(alpha = 0.25f), Offset(2 * p, size.height - 2 * p), Size(size.width - 4 * p, p))
        }
        Finish.Ink -> {
            val line = 3.dp.toPx()
            val body = Size(size.width - line * 2, size.height - line * 2)
            val shadow = line * (1f - value)
            drawRoundRect(t.outline, Offset(line + shadow, line + shadow), body, cr)
            val at = Offset(line, line) + Offset(line, line) * (value * 0.5f)
            drawRoundRect(fill, at, body, cr)
            drawRoundRect(Color.White.copy(alpha = 0.35f), at + Offset(line * 2, line * 1.5f), Size(body.width - line * 4, line * 1.6f), CornerRadius(line))
            drawRoundRect(t.outline, at, body, cr, style = Stroke(line))
        }
        Finish.Neon -> {
            val inset = 5.dp.toPx()
            val inner = Size(size.width - 2 * inset, size.height - 2 * inset)
            drawRoundRect(NeonGlass, Offset(inset, inset), inner, cr)
            drawRoundRect(t.glow.copy(alpha = 0.1f + 0.35f * value), Offset(inset, inset), inner, cr)
            glowRoundRect(Offset(inset, inset), inner, cr, t.glow, 0.6f + 0.4f * value)
        }
        Finish.Soft -> {
            val inset = 3.dp.toPx()
            val outer = Size(size.width - 2 * inset, size.height - 2 * inset)
            drawRoundRect(Color(0xFFB05A80).copy(alpha = 0.18f), Offset(inset, inset + 2.5.dp.toPx() * (1f - value)), outer, cr)
            drawRoundRect(Color.White, Offset(inset, inset), outer, cr)
            val pad = inset + 4.dp.toPx()
            val inner = Size(size.width - 2 * pad, size.height - 2 * pad)
            drawRoundRect(
                Brush.verticalGradient(listOf(fill.lighten(0.25f), fill), pad, pad + inner.height),
                Offset(pad, pad), inner, CornerRadius(cr.x * 0.7f),
            )
            drawRoundRect(Color.White.copy(alpha = 0.4f), Offset(pad * 1.6f, pad * 1.2f), Size(inner.width * 0.6f, inner.height * 0.22f), CornerRadius(cr.x))
        }
    }
}

/**
 * Thumbstick: the well of radius [r] at [c] and the cap of radius [cap] at [k].
 * [a] is 0..1, how active (touched) the stick is.
 */
fun DrawScope.drawStick(t: PadTheme, c: Offset, r: Float, k: Offset, cap: Float, a: Float) {
    val active = a.coerceIn(0f, 1f)
    when (t.finish) {
        Finish.Glossy -> {
            drawCircle(Brush.verticalGradient(listOf(Color(0xFF1A1A1A), Color(0xFF4A4A4A)), c.y - r, c.y + r), r, c)
            drawCircle(Color(0xFF9A9A9A).copy(alpha = 0.6f + 0.4f * active), r, c, style = Stroke(2.dp.toPx()))
            drawCircle(Color.Black, cap * 1.1f, k + Offset(0f, 3.dp.toPx()))
            drawCircle(
                Brush.radialGradient(
                    listOf(Color(0xFF7A7A7A), Color(0xFF444444), Color(0xFF222222)),
                    center = k - Offset(cap * 0.25f, cap * 0.3f),
                    radius = cap * 1.4f,
                ),
                cap, k,
            )
            drawCircle(Color.Black.copy(alpha = 0.6f), cap * 0.78f, k, style = Stroke(1.5.dp.toPx()))
            drawCircle(Color.Black.copy(alpha = 0.5f), cap * 0.5f, k, style = Stroke(1.5.dp.toPx()))
            drawCircle(Color.White.copy(alpha = 0.3f + 0.15f * active), cap, k, style = Stroke(1.dp.toPx()))
        }
        Finish.Pixel -> {
            val p = r / 7f
            pixelDisc(c, r, p, t.rim)
            pixelDisc(c, r - p, p, t.well)
            pixelDisc(k, cap, p, t.outline)
            pixelDisc(k, cap - p, p, lerp(t.body, t.bodyLit, active))
            pixelDisc(k - Offset(p, p), cap - 3 * p, p, t.bodyLit.lighten(0.2f))
        }
        Finish.Ink -> {
            val line = 3.dp.toPx()
            drawCircle(t.well, r, c)
            drawCircle(t.outline, r, c, style = Stroke(line))
            drawCircle(t.outline, cap, k + Offset(line, line))
            drawCircle(lerp(t.body, t.bodyLit, active), cap, k)
            drawCircle(t.outline.copy(alpha = 0.5f), cap * 0.55f, k, style = Stroke(line * 0.6f))
            drawCircle(t.outline, cap, k, style = Stroke(line))
        }
        Finish.Neon -> {
            drawCircle(t.well.copy(alpha = 0.85f), r, c)
            glowCircle(c, r, t.rim, 0.45f + 0.55f * active)
            drawCircle(NeonGlass, cap, k)
            glowCircle(k, cap, t.glow, 0.7f + 0.3f * active)
        }
        Finish.Soft -> {
            drawCircle(Color.White, r, c)
            drawCircle(t.well, r - 4.dp.toPx(), c)
            drawCircle(Color(0xFFB05A80).copy(alpha = 0.2f), cap, k + Offset(0f, 3.dp.toPx()))
            drawCircle(Color.White, cap, k)
            val inner = cap * 0.8f
            val fill = lerp(t.body, t.bodyLit, active)
            drawCircle(Brush.verticalGradient(listOf(fill.lighten(0.25f), fill), k.y - inner, k.y + inner), inner, k)
            drawOval(Color.White.copy(alpha = 0.45f), k + Offset(-inner * 0.45f, -inner * 0.8f), Size(inner * 0.9f, inner * 0.45f))
        }
    }
}

/** D-pad round well of radius [mid] centred in the area. */
fun DrawScope.drawDpadWell(t: PadTheme, mid: Float) {
    when (t.finish) {
        Finish.Glossy -> {
            drawCircle(Brush.verticalGradient(listOf(Color(0xFF1A1A1A), Color(0xFF4A4A4A))), mid)
            drawCircle(Color(0xFF9A9A9A).copy(alpha = 0.8f), mid - 1.dp.toPx(), style = Stroke(2.dp.toPx()))
        }
        Finish.Pixel -> {
            val p = mid / 10f
            pixelDisc(center, mid, p, t.rim)
            pixelDisc(center, mid - p, p, t.well)
        }
        Finish.Ink -> {
            val line = 3.dp.toPx()
            drawCircle(t.well, mid - line / 2f)
            drawCircle(t.outline, mid - line / 2f, style = Stroke(line))
        }
        Finish.Neon -> {
            drawCircle(t.well.copy(alpha = 0.85f), mid - 4.dp.toPx())
            glowCircle(center, mid - 4.dp.toPx(), t.rim, 0.5f)
        }
        Finish.Soft -> {
            drawCircle(Color.White, mid)
            drawCircle(t.well, mid - 4.dp.toPx())
        }
    }
}

/** One D-pad arm; [lit] is 0..1 while that direction is held. */
fun DrawScope.drawDpadArm(t: PadTheme, topLeft: Offset, sz: Size, corner: CornerRadius, lit: Float) {
    val fill = lerp(t.body, t.bodyLit, lit)
    when (t.finish) {
        Finish.Glossy -> {
            drawRoundRect(Color.Black, topLeft, sz, corner)
            drawRoundRect(
                Brush.verticalGradient(
                    listOf(lerp(Color(0xFF666666), Color(0xFF8A8A8A), lit), lerp(Color(0xFF383838), Color(0xFF555555), lit)),
                    topLeft.y, topLeft.y + sz.height,
                ),
                topLeft + Offset(1.5.dp.toPx(), 1.5.dp.toPx()),
                Size(sz.width - 3.dp.toPx(), sz.height - 3.dp.toPx()),
                corner,
            )
        }
        Finish.Pixel -> {
            val p = sz.width / 8f
            pixelRect(topLeft, sz, p, t.outline)
            pixelRect(topLeft + Offset(p, p), Size(sz.width - 2 * p, sz.height - 2 * p), p, fill)
        }
        Finish.Ink -> {
            drawRoundRect(fill, topLeft, sz, corner)
            drawRoundRect(t.outline, topLeft, sz, corner, style = Stroke(2.5.dp.toPx()))
        }
        Finish.Neon -> {
            drawRoundRect(NeonGlass, topLeft, sz, corner)
            drawRoundRect(t.glow.copy(alpha = 0.35f * lit), topLeft, sz, corner)
            glowRoundRect(topLeft, sz, corner, lerp(t.rim, t.glow, lit), 0.35f + 0.65f * lit)
        }
        Finish.Soft -> {
            drawRoundRect(Color.White, topLeft, sz, corner)
            val pad = 3.dp.toPx()
            drawRoundRect(fill, topLeft + Offset(pad, pad), Size(sz.width - 2 * pad, sz.height - 2 * pad), corner)
        }
    }
}

/** The D-pad's centre square, drawn after the arms so it joins them into one cross. */
fun DrawScope.drawDpadCenter(t: PadTheme, topLeft: Offset, sz: Size, corner: CornerRadius) {
    val fill = when (t.finish) {
        Finish.Glossy -> Color(0xFF444444)
        Finish.Neon -> NeonGlass
        else -> t.body
    }
    // How far each arm's border reaches in; the centre spills over it so the arms join seamlessly.
    val e = when (t.finish) {
        Finish.Pixel -> sz.width / 8f
        Finish.Ink -> 2.5.dp.toPx()
        Finish.Soft -> 3.dp.toPx()
        else -> 0f
    }
    if (e == 0f) {
        drawRoundRect(fill, topLeft, sz, corner)
    } else {
        drawRect(fill, topLeft, sz)
        drawRect(fill, topLeft + Offset(-e, e), Size(sz.width + 2 * e, sz.height - 2 * e))
        drawRect(fill, topLeft + Offset(e, -e), Size(sz.width - 2 * e, sz.height + 2 * e))
    }
    drawCircle(t.outline.copy(alpha = 0.7f), sz.width * 0.3f, topLeft + Offset(sz.width / 2f, sz.height / 2f), style = Stroke(1.5.dp.toPx()))
}
