package com.emery.music

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/*
 * Fundo do tema classico no jeito Apple Music: a propria capa em
 * quatro copias que giram e passeiam, torcidas em volta de um
 * ponto e muito desfocadas. As formas nascem da imagem, sem
 * manchas redondas. Cada quadro e calculado pequeno, fora da
 * thread principal, e ampliado na tela, entao vale em qualquer
 * Android.
 */

private const val SRC = 40
private const val LONG_SIDE = 160

/** Capa reduzida e suavizada, um vetor por canal. */
private class CoverSource(val r: FloatArray, val g: FloatArray, val b: FloatArray)

private val coverCache = mutableMapOf<String, CoverSource?>()

private fun coverSource(context: Context, song: Song): CoverSource? {
    synchronized(coverCache) {
        if (coverCache.containsKey(song.albumKey)) return coverCache[song.albumKey]
    }
    var result: CoverSource? = null
    try {
        val bytes: ByteArray? = song.albumArtUri?.let { uri ->
            context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        } ?: run {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, song.uri)
                retriever.embeddedPicture
            } catch (_: Exception) { null } finally {
                try { retriever.release() } catch (_: Exception) {}
            }
        }
        if (bytes != null) {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= 160 &&
                bounds.outHeight / (sample * 2) >= 160
            ) sample *= 2
            val decoded = BitmapFactory.decodeByteArray(
                bytes, 0, bytes.size,
                BitmapFactory.Options().apply { inSampleSize = sample }
            )
            if (decoded != null) {
                val small = Bitmap.createScaledBitmap(decoded, SRC, SRC, true)
                val pixels = IntArray(SRC * SRC)
                small.getPixels(pixels, 0, SRC, 0, 0, SRC, SRC)
                if (small !== decoded) small.recycle()
                decoded.recycle()
                val r = FloatArray(pixels.size) { ((pixels[it] shr 16) and 255).toFloat() }
                val g = FloatArray(pixels.size) { ((pixels[it] shr 8) and 255).toFloat() }
                val b = FloatArray(pixels.size) { (pixels[it] and 255).toFloat() }
                val temp = FloatArray(pixels.size)
                boxBlur(r, temp, SRC, SRC, 2, 2)
                boxBlur(g, temp, SRC, SRC, 2, 2)
                boxBlur(b, temp, SRC, SRC, 2, 2)
                result = CoverSource(r, g, b)
            }
        }
    } catch (_: Exception) {
        result = null
    }
    synchronized(coverCache) {
        if (coverCache.size > 24) coverCache.clear()
        coverCache[song.albumKey] = result
    }
    return result
}

/** Desfoque de caixa por soma corrente, nas duas direcoes. */
private fun boxBlur(
    data: FloatArray, temp: FloatArray, w: Int, h: Int, radius: Int, passes: Int
) {
    val norm = 1f / (2 * radius + 1)
    repeat(passes) {
        for (y in 0 until h) {
            val row = y * w
            var sum = 0f
            for (k in -radius..radius) sum += data[row + k.coerceIn(0, w - 1)]
            for (x in 0 until w) {
                temp[row + x] = sum * norm
                sum += data[row + minOf(x + radius + 1, w - 1)] -
                    data[row + maxOf(x - radius, 0)]
            }
        }
        for (x in 0 until w) {
            var sum = 0f
            for (k in -radius..radius) sum += temp[k.coerceIn(0, h - 1) * w + x]
            for (y in 0 until h) {
                data[y * w + x] = sum * norm
                sum += temp[minOf(y + radius + 1, h - 1) * w + x] -
                    temp[maxOf(y - radius, 0) * w + x]
            }
        }
    }
}

// Copia da capa: lado em relacao ao maior lado da tela, centro em
// fracao da tela, giro em radianos por segundo, fase, tamanho do
// passeio e periodo dele. A primeira cobre tudo, espelhada.
private class CoverCopy(
    val size: Float, val x: Float, val y: Float, val spin: Float,
    val phase: Float, val orbit: Float, val period: Float
)

private val coverCopies = listOf(
    CoverCopy(1.55f, 0.50f, 0.50f, 0.050f, 0f, 0f, 1f),
    CoverCopy(1.20f, 0.85f, 0.22f, -0.085f, 2f, 0.06f, 31f),
    CoverCopy(0.95f, 0.10f, 0.72f, 0.120f, 4f, 0.14f, 23f),
    CoverCopy(0.70f, 0.70f, 0.62f, -0.160f, 1f, 0.20f, 19f)
)

/** Quadros do fundo. Tres imagens em rodizio: a que esta na tela
 *  nunca e reescrita. */
private class BackgroundRenderer(val width: Int, val height: Int) {
    private val count = width * height
    private val r = FloatArray(count)
    private val g = FloatArray(count)
    private val b = FloatArray(count)
    private val temp = FloatArray(count)
    private val pixels = IntArray(count)
    private val bitmaps = List(3) {
        Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    }
    private val images = bitmaps.map { it.asImageBitmap() }
    private var next = 0

    fun render(
        src: CoverSource, t: Float, detail: Float, saturation: Float
    ): ImageBitmap {
        val long = maxOf(width, height).toFloat()
        val aspectX = width / long
        val aspectY = height / long
        val copies = coverCopies.size
        val originX = FloatArray(copies)
        val originY = FloatArray(copies)
        val cosA = FloatArray(copies)
        val sinA = FloatArray(copies)
        for (i in 0 until copies) {
            val c = coverCopies[i]
            val turn = 6.2831855f * t / c.period + c.phase
            originX[i] = c.x * aspectX + c.orbit * aspectX * 2f * sin(turn)
            originY[i] = c.y * aspectY + c.orbit * cos(turn)
            val angle = c.phase + c.spin * t
            cosA[i] = cos(angle)
            sinA[i] = sin(angle)
        }
        // Torcao em volta de um ponto que tambem anda devagar.
        val twistX = aspectX * (0.5f + 0.25f * sin(t * 0.07f))
        val twistY = aspectY * (0.45f + 0.12f * cos(t * 0.05f))
        val twistR = 0.75f
        for (py in 0 until height) {
            for (px in 0 until width) {
                var x = (px + 0.5f) / long
                var y = (py + 0.5f) / long
                val dx = x - twistX
                val dy = y - twistY
                val distance = sqrt(dx * dx + dy * dy)
                if (distance < twistR) {
                    val f = (twistR - distance) / twistR
                    val angle = 2.3f * f * f
                    val ca = cos(angle)
                    val sa = sin(angle)
                    x = twistX + dx * ca - dy * sa
                    y = twistY + dx * sa + dy * ca
                }
                var red = 0f
                var green = 0f
                var blue = 0f
                for (i in 0 until copies) {
                    val size = coverCopies[i].size
                    val lx = x - originX[i]
                    val ly = y - originY[i]
                    var u = (lx * cosA[i] + ly * sinA[i]) / size + 0.5f
                    var v = (-lx * sinA[i] + ly * cosA[i]) / size + 0.5f
                    var mix = 1f
                    if (i == 0) {
                        u = 1f - abs(1f - u.mod(2f))
                        v = 1f - abs(1f - v.mod(2f))
                    } else {
                        // Borda macia da copia.
                        val edge = minOf(u, 1f - u, minOf(v, 1f - v))
                        if (edge <= 0f) continue
                        mix = minOf(edge / 0.08f, 1f)
                    }
                    val sx = (u * (SRC - 1)).coerceIn(0f, SRC - 1f)
                    val sy = (v * (SRC - 1)).coerceIn(0f, SRC - 1f)
                    val x0 = sx.toInt()
                    val y0 = sy.toInt()
                    val x1 = minOf(x0 + 1, SRC - 1)
                    val y1 = minOf(y0 + 1, SRC - 1)
                    val fx = sx - x0
                    val fy = sy - y0
                    val a = y0 * SRC + x0
                    val bb = y0 * SRC + x1
                    val c = y1 * SRC + x0
                    val d = y1 * SRC + x1
                    val wa = (1f - fx) * (1f - fy)
                    val wb = fx * (1f - fy)
                    val wc = (1f - fx) * fy
                    val wd = fx * fy
                    val sr = src.r[a] * wa + src.r[bb] * wb + src.r[c] * wc + src.r[d] * wd
                    val sg = src.g[a] * wa + src.g[bb] * wb + src.g[c] * wc + src.g[d] * wd
                    val sb = src.b[a] * wa + src.b[bb] * wb + src.b[c] * wc + src.b[d] * wd
                    red += (sr - red) * mix
                    green += (sg - green) * mix
                    blue += (sb - blue) * mix
                }
                val at = py * width + px
                r[at] = red
                g[at] = green
                b[at] = blue
            }
        }
        val radius = (long * 11f / 156f).roundToInt()
        boxBlur(r, temp, width, height, radius, 3)
        boxBlur(g, temp, width, height, radius, 3)
        boxBlur(b, temp, width, height, radius, 3)
        var meanR = 0f
        var meanG = 0f
        var meanB = 0f
        for (i in 0 until count) {
            meanR += r[i]; meanG += g[i]; meanB += b[i]
        }
        meanR /= count; meanG /= count; meanB /= count
        for (py in 0 until height) {
            // Um pouco mais fechado embaixo, onde ficam os controles.
            val shade = 1f - 0.12f * (0.6f + py / (height - 1f))
            for (px in 0 until width) {
                val at = py * width + px
                // No reprodutor a cor fica mais junta da media, com
                // a letra aberta as formas aparecem por inteiro.
                var red = meanR + (r[at] - meanR) * detail
                var green = meanG + (g[at] - meanG) * detail
                var blue = meanB + (b[at] - meanB) * detail
                val luma = 0.299f * red + 0.587f * green + 0.114f * blue
                red = luma + (red - luma) * saturation
                green = luma + (green - luma) * saturation
                blue = luma + (blue - luma) * saturation
                // Teto de luz: capa clara nao apaga o texto branco.
                val scale = if (luma > 150f) {
                    shade * (150f + (luma - 150f) * 0.25f) / luma
                } else shade
                pixels[at] = (0xFF shl 24) or
                    ((red * scale).toInt().coerceIn(0, 255) shl 16) or
                    ((green * scale).toInt().coerceIn(0, 255) shl 8) or
                    (blue * scale).toInt().coerceIn(0, 255)
            }
        }
        val index = next
        next = (next + 1) % bitmaps.size
        bitmaps[index].setPixels(pixels, 0, width, 0, 0, width, height)
        return images[index]
    }
}

private class FrameRequest(val time: Float, val detail: Float, val saturation: Float)

@Composable
internal fun ClassicAlbumBackground(
    song: Song,
    lyricsOpen: Boolean,
    queueOpen: Boolean,
    playing: Boolean,
    visible: Boolean,
    contrast: Boolean
) {
    val context = LocalContext.current
    // A cena anterior fica ate a nova estar pronta, e o crossfade
    // atravessa de uma capa para a outra sem corte seco.
    var scene by remember { mutableStateOf<Pair<String, CoverSource?>?>(null) }
    LaunchedEffect(song.albumKey) {
        val source = withContext(Dispatchers.IO) { coverSource(context, song) }
        scene = song.albumKey to source
    }
    // Comeca num ponto em que as copias ja estao espalhadas.
    val sceneTime = remember { mutableFloatStateOf(8f) }
    val sceneSpeed = remember { mutableFloatStateOf(1.6f) }
    // Pausado, o fundo ainda anda por 20 segundos e depois
    // descansa, para nao gastar bateria com a tela parada.
    LaunchedEffect(playing, lyricsOpen, visible) {
        if (!visible) return@LaunchedEffect
        val target = if (lyricsOpen) 2.6f else 1.6f
        var last = System.nanoTime()
        val stopAt = last + 20_000_000_000L
        while (playing || last < stopAt) {
            delay(40)
            val now = System.nanoTime()
            val dt = ((now - last) / 1_000_000_000f).coerceAtMost(0.1f)
            last = now
            sceneSpeed.floatValue += (target - sceneSpeed.floatValue) *
                (1f - exp(-dt * 2f))
            sceneTime.floatValue += dt * sceneSpeed.floatValue
        }
    }
    val detail = animateFloatAsState(
        targetValue = if (lyricsOpen) 1f else 0.72f,
        animationSpec = tween(1100), label = "fundo-formas"
    )
    val saturation = animateFloatAsState(
        targetValue = if (lyricsOpen) 1.6f else 1.45f,
        animationSpec = tween(1100), label = "fundo-cor"
    )
    val veilOpacityState = animateFloatAsState(
        // Quase sem veu, como na Apple. So o modo de alto
        // contraste da letra escurece de verdade.
        targetValue = when {
            lyricsOpen && contrast -> 0.75f
            queueOpen -> 0.2f
            else -> 0.12f
        },
        animationSpec = tween(1100), label = "fundo-veu"
    )
    var area by remember { mutableStateOf(IntSize.Zero) }
    Box(
        modifier = Modifier.fillMaxSize().liveBackground { TintState.deep }
            .onSizeChanged { area = it }
    ) {
        Crossfade(
            targetState = scene,
            animationSpec = tween(750),
            label = "fundo-ambiente"
        ) { current ->
            val source = current?.second
            if (source != null && area.width > 0 && area.height > 0) {
                val long = maxOf(area.width, area.height).toFloat()
                val width = (LONG_SIDE * area.width / long).roundToInt().coerceAtLeast(24)
                val height = (LONG_SIDE * area.height / long).roundToInt().coerceAtLeast(24)
                val renderer = remember(width, height) { BackgroundRenderer(width, height) }
                var frame by remember(renderer) { mutableStateOf<ImageBitmap?>(null) }
                LaunchedEffect(renderer, source) {
                    snapshotFlow {
                        FrameRequest(sceneTime.floatValue, detail.value, saturation.value)
                    }.conflate().collect { request ->
                        frame = withContext(Dispatchers.Default) {
                            renderer.render(
                                source, request.time, request.detail, request.saturation
                            )
                        }
                    }
                }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    frame?.let {
                        drawImage(
                            it,
                            dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                            filterQuality = FilterQuality.Low
                        )
                    }
                }
            }
        }
        // Veu para leitura, so de leve.
        Box(
            modifier = Modifier.fillMaxSize()
                .graphicsLayer { alpha = veilOpacityState.value }
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.30f),
                        0.52f to Color.Black.copy(alpha = 0.38f),
                        1f to Color.Black.copy(alpha = 0.66f)
                    )
                )
        )
    }
}
