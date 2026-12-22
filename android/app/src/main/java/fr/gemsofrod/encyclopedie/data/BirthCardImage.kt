package fr.gemsofrod.encyclopedie.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.graphics.asAndroidColorFilter
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.PathParser
import androidx.core.content.res.ResourcesCompat
import fr.gemsofrod.encyclopedie.R
import fr.gemsofrod.encyclopedie.ui.components.frontGem
import fr.gemsofrod.encyclopedie.ui.components.gemColorFilter
import fr.gemsofrod.encyclopedie.ui.components.zodiacGlyph
import java.io.File
import java.io.FileOutputStream
import kotlin.random.Random

/** Textes de la carte, déjà dans la langue de l'app. */
class BirthCardTexts(
    val date: String,
    val sign: String,
    val period: String,
    val monthLabel: String,
    val monthStones: String,
    val signLabel: String,
    val signStones: String
)

/**
 * Image « Ma pierre de naissance » à partager : format portrait 4:5 des réseaux
 * sociaux, au nom de Gems of Rod, entièrement dessinée. Elle ne contient ni nom ni année.
 */
object BirthCardImage {
    private const val WIDTH = 1080
    private const val HEIGHT = 1350
    private const val GOLD = 0xFFD6B872.toInt()
    private const val IVORY = 0xFFEFE9DD.toInt()
    private const val SAGE = 0xFFB9C9BD.toInt()

    fun write(context: Context, sign: String, stones: List<Gem>, texts: BirthCardTexts): File {
        val bitmap = draw(context, sign, stones, texts)
        val dir = File(context.cacheDir, "birth_cards").apply { mkdirs() }
        return File(dir, "gems-of-rod-pierre-de-naissance.png").also { file ->
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            bitmap.recycle()
        }
    }

    fun draw(context: Context, sign: String, stones: List<Gem>, texts: BirthCardTexts): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val display = ResourcesCompat.getFont(context, R.font.fraunces_italic_semibold) ?: Typeface.SERIF
        val body = ResourcesCompat.getFont(context, R.font.manrope_medium) ?: Typeface.DEFAULT
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val middle = WIDTH / 2f

        paint.shader = LinearGradient(
            0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(),
            intArrayOf(0xFF2F4838.toInt(), 0xFF18241C.toInt(), 0xFF0D1511.toInt()), null, Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), paint)
        paint.shader = null
        paint.style = Paint.Style.STROKE
        paint.color = GOLD
        paint.strokeWidth = 5f
        canvas.drawRoundRect(36f, 36f, WIDTH - 36f, HEIGHT - 36f, 46f, 46f, paint)
        paint.strokeWidth = 1.5f
        canvas.drawRoundRect(52f, 52f, WIDTH - 52f, HEIGHT - 52f, 34f, 34f, paint)
        paint.style = Paint.Style.FILL

        // Écrit un texte centré, rapetissé s'il le faut pour tenir en [lines] lignes ; renvoie le bas du texte.
        fun text(value: String, top: Float, size: Float, color: Int, face: Typeface, lines: Int = 1, width: Int = WIDTH - 200): Float {
            val pen = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color
                typeface = face
                textSize = size
            }
            fun layout() = StaticLayout.Builder.obtain(value, 0, value.length, pen, width)
                .setAlignment(Layout.Alignment.ALIGN_CENTER).build()
            var block = layout()
            while (block.lineCount > lines && pen.textSize > 18f) {
                pen.textSize *= 0.94f
                block = layout()
            }
            canvas.save()
            canvas.translate((WIDTH - width) / 2f, top)
            block.draw(canvas)
            canvas.restore()
            return top + block.height
        }

        text(texts.date, 88f, 34f, SAGE, body)

        zodiacGlyph(sign)?.let { (path, color) ->
            val y = 222f
            val radius = 72f
            paint.shader = RadialGradient(
                middle - 24f, y - 30f, radius * 1.7f,
                intArrayOf(mix(color.toArgb(), Color.WHITE, 0.2f), color.toArgb(), mix(color.toArgb(), Color.BLACK, 0.5f)), null, Shader.TileMode.CLAMP
            )
            canvas.drawCircle(middle, y, radius, paint)
            paint.shader = null
            paint.style = Paint.Style.STROKE
            paint.strokeCap = Paint.Cap.ROUND
            paint.strokeJoin = Paint.Join.ROUND
            paint.color = GOLD
            paint.strokeWidth = 3f
            canvas.drawCircle(middle, y, radius, paint)
            val scale = radius * 1.16f / 24f
            canvas.save()
            canvas.translate(middle - 12f * scale, y - 12f * scale)
            canvas.scale(scale, scale)
            paint.color = 0xFFFBEBC4.toInt()
            paint.strokeWidth = 1.9f
            canvas.drawPath(PathParser().parsePathString(path).toPath().asAndroidPath(), paint)
            canvas.restore()
            paint.style = Paint.Style.FILL
        }
        val signBottom = text(texts.sign, 306f, 84f, IVORY, display)
        text(texts.period, signBottom - 4f, 32f, SAGE, body)

        // Pierre(s) du mois : jamais une photo du catalogue, dont la licence exige un crédit que l'image partagée perdrait.
        val front = frontGem(context)
        val centreY = 652f
        val radius = if (stones.size > 1) 154f else 172f
        val spacing = radius * 2 + 44f
        stones.take(2).forEachIndexed { index, gem ->
            val x = middle + (index - (stones.take(2).size - 1) / 2f) * spacing
            paint.shader = RadialGradient(
                x, centreY, radius * 1.4f, intArrayOf(gem.couleur.swatch.copy(alpha = 0.55f).toArgb(), Color.TRANSPARENT), null, Shader.TileMode.CLAMP
            )
            canvas.drawCircle(x, centreY, radius * 1.4f, paint)
            paint.shader = null
            paint.color = 0xFF101A15.toInt()
            canvas.drawCircle(x, centreY, radius, paint)
            if (BirthStones.isRounded(gem)) roundedStone(canvas, gem, x, centreY, radius * 0.72f) else front?.let {
                paint.colorFilter = gemColorFilter(gem.couleur).asAndroidColorFilter()
                val half = radius * 0.94f
                canvas.drawBitmap(it, null, RectF(x - half, centreY - half, x + half, centreY + half), paint)
                paint.colorFilter = null
            }
            paint.style = Paint.Style.STROKE
            paint.color = GOLD
            paint.strokeWidth = 6f
            canvas.drawCircle(x, centreY, radius, paint)
            paint.style = Paint.Style.FILL
        }

        val monthBottom = text(texts.monthLabel, 858f, 30f, GOLD, body)
        val stoneBottom = text(texts.monthStones, monthBottom + 2f, 62f, IVORY, display)
        val labelBottom = text(texts.signLabel, stoneBottom + 18f, 30f, GOLD, body)
        text(texts.signStones, labelBottom + 4f, 36f, IVORY, body, lines = 2)

        paint.color = GOLD
        canvas.drawRect(middle - 60f, 1206f, middle + 60f, 1208f, paint)
        text("Gems of Rod", 1216f, 46f, GOLD, display)
        return bitmap
    }

    /** Perle ou cabochon poli : volume, reflet, et jeu de couleurs pour l'opale. */
    private fun roundedStone(canvas: Canvas, gem: Gem, x: Float, y: Float, radius: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val base = when (gem.id) {
            "perle" -> 0xFFF3E9DC.toInt()
            "pierre-de-lune" -> 0xFFB9CDE6.toInt()
            "opale-noire" -> 0xFF1C2440.toInt()
            else -> gem.couleur.swatch.toArgb()
        }
        paint.shader = RadialGradient(
            x - radius * 0.35f, y - radius * 0.4f, radius * 1.6f,
            intArrayOf(mix(base, Color.WHITE, 0.55f), base, mix(base, Color.BLACK, 0.6f)), floatArrayOf(0f, 0.45f, 1f), Shader.TileMode.CLAMP
        )
        canvas.save()
        // la perle est ronde, un cabochon est ovale
        if (gem.id != "perle") canvas.scale(1.16f, 0.84f, x, y)
        canvas.drawCircle(x, y, radius, paint)
        if (gem.id == "pierre-de-lune") {
            // l'adularescence : une lueur bleue qui flotte sous la surface
            paint.shader = RadialGradient(
                x + radius * 0.15f, y + radius * 0.1f, radius * 0.75f, 0xCC5FA8FF.toInt(), 0x005FA8FF, Shader.TileMode.CLAMP
            )
            canvas.drawCircle(x, y, radius, paint)
        }
        if (gem.id == "opale-noire") {
            val fire = intArrayOf(0xFF2BD9A0.toInt(), 0xFF2F7BFF.toInt(), 0xFFFF7A3C.toInt(), 0xFFE94BC0.toInt(), 0xFFB7F04A.toInt())
            val random = Random(7)
            canvas.save()
            canvas.clipPath(Path().apply { addCircle(x, y, radius, Path.Direction.CW) })
            repeat(46) {
                val at = radius * kotlin.math.sqrt(random.nextFloat())
                val angle = random.nextFloat() * 6.283f
                val size = radius * (0.1f + 0.16f * random.nextFloat())
                val cx = x + at * kotlin.math.cos(angle)
                val cy = y + at * kotlin.math.sin(angle)
                val color = fire[random.nextInt(fire.size)]
                paint.shader = RadialGradient(cx, cy, size, (color and 0xFFFFFF) or 0x99000000.toInt(), color and 0xFFFFFF, Shader.TileMode.CLAMP)
                canvas.drawCircle(cx, cy, size, paint)
            }
            canvas.restore()
        }
        paint.shader = RadialGradient(
            x - radius * 0.38f, y - radius * 0.44f, radius * 0.42f, 0xE6FFFFFF.toInt(), 0x00FFFFFF, Shader.TileMode.CLAMP
        )
        canvas.drawCircle(x - radius * 0.38f, y - radius * 0.44f, radius * 0.42f, paint)
        canvas.restore()
    }

    private fun mix(a: Int, b: Int, t: Float): Int = Color.rgb(
        (Color.red(a) * (1 - t) + Color.red(b) * t).toInt(),
        (Color.green(a) * (1 - t) + Color.green(b) * t).toInt(),
        (Color.blue(a) * (1 - t) + Color.blue(b) * t).toInt()
    )
}
