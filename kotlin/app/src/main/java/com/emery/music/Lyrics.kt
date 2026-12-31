package com.emery.music

import androidx.compose.ui.text.style.BaselineShift
import android.Manifest
import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke as DrawStroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import coil.Coil
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.disk.DiskCache
import coil.request.ImageRequest
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt


/**
 * Fundo das letras: a capa do album bem desfocada, como o Emerson
 * pediu depois de desistir das manchas fluindo. O desfoque e feito
 * uma vez so, fora da thread principal: a capa e decodificada
 * pequena, reduzida a uma grade minuscula, borrada em varias
 * passadas e escurecida pixel a pixel. Na tela ela so e ampliada
 * com filtro, sem blur de tela inteira repintando a cada quadro e
 * sem competir com a troca de linha. Capa clara com letras brancas
 * gigantes vira uma massa de cor escura: nenhuma forma da arte
 * fica legivel atras e a letra branca continua legivel.
 */
internal val lyricsCoverCache = mutableMapOf<String, ImageBitmap?>()

/** BlurEffect reaproveitado por raio quantizado e densidade: cada
 *  linha tinha o seu mapa e criava efeito novo a cada passo. */
private val lyricBlurCache = mutableMapOf<Int, BlurEffect>()

internal fun lyricBlurEffect(radiusDp: Float, density: Float): BlurEffect? {
    if (radiusDp <= 0f || Build.VERSION.SDK_INT < 31) return null
    val radiusKey = (radiusDp * 2f).roundToInt().coerceIn(1, 16)
    val key = radiusKey * 1000 + (density * 100f).roundToInt()
    return lyricBlurCache.getOrPut(key) {
        val radius = radiusKey / 2f * density
        BlurEffect(radius, radius, TileMode.Decal)
    }
}

internal fun blurredLyricsCover(context: Context, song: Song): ImageBitmap? {
    synchronized(lyricsCoverCache) {
        if (lyricsCoverCache.containsKey(song.albumKey)) {
            return lyricsCoverCache[song.albumKey]
        }
    }
    var result: ImageBitmap? = null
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
            while (bounds.outWidth / (sample * 2) >= 128 &&
                bounds.outHeight / (sample * 2) >= 128
            ) sample *= 2
            val decoded = BitmapFactory.decodeByteArray(
                bytes, 0, bytes.size,
                BitmapFactory.Options().apply { inSampleSize = sample }
            )
            if (decoded != null) {
                // Grade minuscula: reduzir ja e o primeiro desfoque,
                // e ampliar depois com filtro nao traz detalhe de
                // volta. 40px no lado maior, proporcao mantida.
                val scale = 40f / maxOf(decoded.width, decoded.height)
                val w = maxOf(8, (decoded.width * scale).toInt())
                val h = maxOf(8, (decoded.height * scale).toInt())
                val small = Bitmap.createScaledBitmap(decoded, w, h, true)
                if (small !== decoded) decoded.recycle()
                // Borradas em caixa, varias passadas, sobre a grade
                // minuscula: custo desprezivel, feito uma vez so.
                var pixels = IntArray(w * h)
                small.getPixels(pixels, 0, w, 0, 0, w, h)
                small.recycle()
                repeat(4) {
                    pixels = boxBlurPass(pixels, w, h, horizontal = true)
                    pixels = boxBlurPass(pixels, w, h, horizontal = false)
                }
                // Escurece e satura um pouco: branco da arte vira
                // cinza escuro, cor continua cor, e a letra branca
                // le por cima em qualquer capa.
                val hsv = FloatArray(3)
                for (i in pixels.indices) {
                    val px = pixels[i]
                    android.graphics.Color.RGBToHSV(
                        android.graphics.Color.red(px),
                        android.graphics.Color.green(px),
                        android.graphics.Color.blue(px), hsv
                    )
                    hsv[1] = (hsv[1] * 1.15f).coerceAtMost(0.92f)
                    hsv[2] = (hsv[2] * 0.52f).coerceAtMost(0.42f)
                    pixels[i] = android.graphics.Color.HSVToColor(hsv)
                }
                val blurred = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                blurred.setPixels(pixels, 0, w, 0, 0, w, h)
                result = blurred.asImageBitmap()
            }
        }
    } catch (_: Exception) {
        result = null
    }
    synchronized(lyricsCoverCache) { lyricsCoverCache[song.albumKey] = result }
    return result
}

/** Uma passada de borrada em caixa, raio 4, com borda repetida. */
internal fun boxBlurPass(src: IntArray, w: Int, h: Int, horizontal: Boolean): IntArray {
    val radius = 4
    val out = IntArray(src.size)
    for (y in 0 until h) {
        for (x in 0 until w) {
            var r = 0; var g = 0; var b = 0; var n = 0
            for (d in -radius..radius) {
                val xx = if (horizontal) (x + d).coerceIn(0, w - 1) else x
                val yy = if (horizontal) y else (y + d).coerceIn(0, h - 1)
                val px = src[yy * w + xx]
                r += android.graphics.Color.red(px)
                g += android.graphics.Color.green(px)
                b += android.graphics.Color.blue(px)
                n++
            }
            out[y * w + x] = android.graphics.Color.rgb(r / n, g / n, b / n)
        }
    }
    return out
}

@Composable
internal fun LyricsCoverBackground(song: Song, contrast: Boolean) {
    val context = LocalContext.current
    val cover by produceState<ImageBitmap?>(
        synchronized(lyricsCoverCache) { lyricsCoverCache[song.albumKey] }, song.albumKey
    ) {
        value = withContext(Dispatchers.IO) { blurredLyricsCover(context, song) }
    }
    Box(modifier = Modifier.fillMaxSize().background(TintState.deep)) {
        // Troca de musica: a capa desfocada atravessa em fade,
        // sem corte seco. Ampliada com filtro, a grade minuscula
        // vira so cor macia, sem arte legivel.
        Crossfade(targetState = cover, animationSpec = tween(650), label = "letra-capa") { bmp ->
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(modifier = Modifier.fillMaxSize().background(TintState.deep))
            }
        }
        // Veu escuro por cima, mais forte nas bordas e no modo de
        // contraste: leitura garantida mesmo com capa clara.
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = if (contrast) 0.52f else 0.38f),
                    0.30f to Color.Black.copy(alpha = if (contrast) 0.34f else 0.20f),
                    0.70f to Color.Black.copy(alpha = if (contrast) 0.38f else 0.24f),
                    1f to Color.Black.copy(alpha = if (contrast) 0.66f else 0.50f)
                )
            )
        )
    }
}

/**
 * Letra no estilo Apple Music da previa aprovada pelo Emerson:
 * linha atual ancorada no terco superior e parada enquanto e
 * cantada, sem rolagem continua acompanhando a voz. Na troca, a
 * coluna desliza amortecida pela altura de uma linha, a seguinte
 * se encaixa no mesmo ponto e a que acabou sai por cima apagada e
 * desfocada. Dentro da linha a luz corre com borda macia e a
 * palavra sobe de leve; as linhas trocam em cascata, a atual um
 * pouco maior, e rolando na mao tudo fica nitido.
 */
@Composable
internal fun LyricsView(
    song: Song,
    pb: PlaybackState,
    contrast: Boolean,
    carMode: Boolean = false,
    // Altura real acima da caixa da letra, cabecalho medido mais
    // barra de status, para a ancora nascer no mesmo ponto da
    // tela no classico e no moderno.
    topOffsetPx: Int = 0,
    onSeek: (Long) -> Unit,
    onUserTouch: () -> Unit,
    onCloseLyrics: () -> Unit,
    modifier: Modifier = Modifier,
    // So aberta de verdade recebe toque: durante o fade de
    // fechamento a letra ainda esta na tela, mas linha tocada
    // nesse instante pulava a musica com a letra ja saindo.
    interactive: Boolean = true,
    // Fila por cima ou tela apagada: relogio e rolagem param sem
    // salto, e voltam do ponto certo quando a letra reaparece.
    active: Boolean = true
) {
    val context = LocalContext.current
    val result by produceState<LyricsResult?>(null, song.id) {
        // Letra da musica anterior sai na hora: tocar numa linha
        // antiga pulava para o tempo errado da musica nova.
        value = null
        value = withContext(Dispatchers.IO) { Lyrics.fetch(context, song) }
    }
    val lines = result?.lines
    // Pontinhos no instrumental de abertura e nos intervalos
    // longos, mesmo quando a fonte nao marca linha vazia nem o
    // cache antigo tem: antes a primeira linha ja nascia acesa
    // durante o intro e, quando o cantor entrava, a luz recomecava
    // do zero, como o Emerson viu. Com os pontinhos como linha
    // atual do trecho, a primeira frase espera apagada e desfocada
    // abaixo deles e so acende quando o canto comeca.
    val displayLines = remember(lines) {
        val raw = lines ?: return@remember null
        val out = mutableListOf<LyricLine>()
        for ((index, line) in raw.withIndex()) {
            val previous = raw.getOrNull(index - 1)
            if (line.text.isNotBlank()) {
                when {
                    previous == null && line.timeMs >= 4000 -> {
                        out += LyricLine(0L, "", endMs = line.timeMs)
                    }
                    previous != null && previous.text.isNotBlank() -> {
                        val previousEnd = when {
                            previous.endMs > previous.timeMs -> previous.endMs
                            previous.words.isNotEmpty() ->
                                previous.words.maxOf { it.endMs }
                            else -> previous.timeMs
                        }.coerceAtLeast(previous.timeMs)
                        if (line.timeMs - previousEnd >= 5000) {
                            out += LyricLine(previousEnd + 400, "", endMs = line.timeMs)
                        }
                    }
                }
            }
            out += line
        }
        out
    }
    // Letras com tempo proprio, repartindo o tempo de cada palavra
    // pelas suas letras. Palavra por palavra quando a fonte marca;
    // quando so marca a linha, o tempo da linha e repartido pelas
    // palavras pelo tamanho, como na previa.
    val blocks = remember(displayLines) {
        displayLines?.let { buildLyricBlocks(it) } ?: emptyList()
    }
    // Estado da lista por musica: trocar de faixa com a letra aberta
    // nao herda a rolagem da anterior, a nova nasce no comeco.
    val listState = remember(song.id) { LazyListState() }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current.density
    var viewportHeightPx by remember(song.id) { mutableIntStateOf(0) }
    // Ancora a 32% da altura da TELA, como na previa, nao da caixa
    // abaixo do cabecalho: desconta a altura real acima da caixa,
    // medida por quem chama. Antes o desconto era fixo em 44dp,
    // que pressupunha cabecalho de 64dp: no moderno ele e mesmo
    // 64dp, mas no classico a miniatura da letra faz 74dp e a
    // linha atual nascia uns 7dp mais baixa que no moderno. Sem
    // piso fixo tambem: no paisagem a ancora dentro da caixa fica
    // perto do topo dela, e o piso antigo de 72dp empurrava a
    // linha para baixo do ponto da previa justamente ali.
    fun anchorPx(): Float = if (carMode) {
        // Painel do modo carro ocupa a altura inteira da direita:
        // a linha atual ancora a 34% dele, como na previa, e as
        // vizinhas passam por tras dos controles sem corte.
        viewportHeightPx * 0.34f
    } else {
        ((viewportHeightPx + topOffsetPx) * 0.32f - topOffsetPx)
            .coerceAtLeast(0f)
    }

    // Posicao interpolada quadro a quadro: a posicao do reprodutor
    // so chega a cada 100ms e a luz letra por letra ficaria em
    // degraus. Quem le este estado e so a linha cantada; a lista
    // inteira nao redesenha por quadro.
    // Ajuste de sincronia desta musica, somado ao relogio da letra.
    val offsetKey = remember(song.id) { songReserveKey(song) }
    val offsetMs = LyricOffsets.get(context, offsetKey, legacySongReserveKey(song))
    val offsetNow by rememberUpdatedState(offsetMs)
    val framePosition = remember(song.id) { mutableLongStateOf(pb.positionMs + offsetMs) }
    val interactiveNow by rememberUpdatedState(interactive)
    val activeNow by rememberUpdatedState(active)
    LaunchedEffect(song.id, active) {
        if (!active) return@LaunchedEffect
        var anchorPos = pb.positionMs.toFloat()
        var anchorFrame = 0L
        var lastSample = pb.positionMs
        while (true) {
            if (!pb.playing) {
                framePosition.value = pb.positionMs + offsetNow
                anchorPos = pb.positionMs.toFloat()
                anchorFrame = 0L
                lastSample = pb.positionMs
                delay(150)
                continue
            }
            withFrameNanos { frame ->
                if (anchorFrame == 0L) {
                    anchorFrame = frame
                    anchorPos = pb.positionMs.toFloat()
                    lastSample = pb.positionMs
                }
                var extrapolated = anchorPos + (frame - anchorFrame) / 1_000_000f
                val sample = pb.positionMs
                if (sample != lastSample) {
                    val diff = sample - extrapolated
                    if (kotlin.math.abs(diff) > 300f) {
                        // Salto de verdade, busca na barra ou troca de
                        // faixa: ancora direto no tempo novo.
                        anchorPos = sample.toFloat()
                        anchorFrame = frame
                        extrapolated = sample.toFloat()
                    } else {
                        // Correcao suave da amostra nova, sem a luz
                        // andar para tras em degrau.
                        anchorPos += diff * 0.35f
                        extrapolated += diff * 0.35f
                    }
                    lastSample = sample
                }
                framePosition.value = extrapolated.toLong() + offsetNow
            }
        }
    }
    // Quando cada linha vira a atual. Nao e so o tempo que a fonte
    // marca para a linha: medido nos dados reais de 12 musicas da
    // Paxsenix, em 50 de 683 trocas a proxima linha comeca antes de
    // a anterior terminar de cantar, mediana de 266ms e maximo de
    // 1708ms, e a troca pelo tempo da linha punha a proxima ja
    // iluminando com o cantor ainda na anterior, como o Emerson
    // relatou. A linha atual segura ate o canto principal dela
    // terminar e a proxima so entra quando o canto dela comeca,
    // pelo tempo da primeira palavra. A espera tem teto de 700ms,
    // o percentil 90 das sobreposicoes medidas: sobreposicao maior
    // que isso e nota segurada ou eco por cima do verso seguinte,
    // e segurar tudo atrasaria a linha nova ja cantada. Nas trocas
    // sem sobreposicao, a grande maioria, nada muda.
    val activationMs = remember(displayLines) {
        lyricActivationMs(displayLines ?: emptyList())
    }
    // So muda quando a linha muda: a posicao quadro a quadro nao
    // redesenha a lista.
    val currentIndex by remember(displayLines, activationMs, framePosition) {
        derivedStateOf {
            val list = displayLines ?: return@derivedStateOf -1
            val pos = framePosition.value
            var index = -1
            for (i in list.indices) {
                if (activationMs.getOrElse(i) { list[i].timeMs } <= pos) {
                    index = i
                } else break
            }
            index
        }
    }
    val effectiveIndex = if (currentIndex >= 0) currentIndex else 0
    val currentIndexNow by rememberUpdatedState(currentIndex)

    // Rolagem da previa: alvo discreto, so muda na troca de linha.
    // Mola amortecida com os mesmos valores da previa, rigidez 52 e
    // amortecimento 0,92 do critico, acelera no inicio, desacelera
    // ao assentar e nao passa do ponto. A velocidade mora fora da
    // composicao e atravessa trocas seguidas sem recomecar do zero.
    val scrollVelocity = remember(song.id) { floatArrayOf(0f) }
    val scrollJobRef = remember(song.id) { arrayOfNulls<Job>(1) }
    var manual by remember(song.id) { mutableStateOf(false) }
    // So o arrasto de verdade tira o desfoque, toque numa linha nao.
    var browsing by remember(song.id) { mutableStateOf(false) }
    val trail = remember(song.id) { ScrollTrail() }
    val trailTick = remember(song.id) { mutableLongStateOf(0L) }
    var manualToken by remember(song.id) { mutableIntStateOf(0) }
    var lastManualMs by remember(song.id) { mutableLongStateOf(0L) }
    // Dedo encostado na letra: o retorno automatico espera ele
    // sair, em vez de deslizar a coluna por baixo do dedo parado
    // e a soltura cair como toque numa linha que nem era a dele.
    var pointerDown by remember(song.id) { mutableStateOf(false) }
    var downAtMs by remember(song.id) { mutableLongStateOf(0L) }
    var suppressTap by remember(song.id) { mutableStateOf(false) }
    suspend fun scrollToLine(index: Int, force: Boolean = false) {
        if (displayLines.isNullOrEmpty() || index < 0 || viewportHeightPx <= 0) return
        var item = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
        if (item == null) {
            // Linha fora da tela, busca longe ou volta do arrasto:
            // perto em linhas desliza, longe assenta direto no ponto.
            // Deslocamento zero: o respiro de cima da lista ja e a
            // ancora, e o item assenta logo abaixo dele. Antes o
            // alvo somava a ancora de novo e a linha atual parava a
            // dois tercos da tela, como no print da 0.3.29.
            if (listState.layoutInfo.visibleItemsInfo.isNotEmpty() &&
                kotlin.math.abs(index - listState.firstVisibleItemIndex) <= 30
            ) {
                listState.animateScrollToItem(index, 0)
            } else {
                listState.scrollToItem(index, 0)
            }
        }
        var lastFrame = 0L
        var frames = 0
        trail.baseIndex = listState.firstVisibleItemIndex
        while (frames++ < 240) {
            if ((manual && !force) || !activeNow) break
            item = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
            if (item == null) {
                // Item ainda fora da lista visivel, abertura da letra
                // ja no fim da musica ou busca longe: assenta direto
                // no ponto e tenta de novo no quadro seguinte, sem
                // desistir com a coluna embaixo, como no print.
                listState.scrollToItem(index, 0)
                withFrameNanos { }
                continue
            }
            // O deslocamento do item e medido a partir do fim do
            // respiro de cima, que ja e a ancora: alvo zero, nao a
            // ancora de novo. Era a soma dupla do print.
            val remaining = item.offset.toFloat()
            if (kotlin.math.abs(remaining) < 0.6f &&
                kotlin.math.abs(scrollVelocity[0]) < 6f
            ) {
                if (remaining != 0f) listState.scrollBy(remaining)
                scrollVelocity[0] = 0f
                break
            }
            var step = 0f
            withFrameNanos { frame ->
                val dt = if (lastFrame == 0L) 0.016f
                else ((frame - lastFrame) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastFrame = frame
                val stiffness = 100f
                val damping = 2f * kotlin.math.sqrt(stiffness) * 0.83f
                scrollVelocity[0] +=
                    (stiffness * remaining - damping * scrollVelocity[0]) * dt
                step = scrollVelocity[0] * dt
            }
            if (step != 0f) {
                val consumed = listState.scrollBy(step)
                trail.add(lastFrame, consumed)
                trailTick.longValue = lastFrame
                if (kotlin.math.abs(consumed) < kotlin.math.abs(step) * 0.25f &&
                    kotlin.math.abs(remaining) > 2f
                ) {
                    // Borda da lista: o respiro de cima e de baixo
                    // deixa a primeira e a ultima chegarem ao ponto,
                    // entao isto so evita giro infinito se algo mudar.
                    scrollVelocity[0] = 0f
                    break
                }
            }
        }
        // As linhas de baixo chegam depois: segue marcando o tempo
        // ate a ultima alcancar a lista.
        var tail = 0L
        var start = 0L
        while (tail < 500_000_000L && activeNow) {
            withFrameNanos { frame ->
                if (start == 0L) start = frame
                tail = frame - start
                trail.add(frame, 0f)
                trailTick.longValue = frame
            }
        }
    }
    fun launchScroll(index: Int, force: Boolean = false) {
        scrollJobRef[0]?.cancel()
        scrollJobRef[0] = scope.launch { scrollToLine(index, force) }
    }
    // O dedo manda quando arrasta, com inercia da propria lista, e
    // depois de 2,8s sem tocar a letra volta assentando pela mola.
    // Rolagem automatica nao conta como toque: era isso que fazia os
    // controles reaparecerem do nada a cada linha.
    LaunchedEffect(manual, manualToken, active) {
        if (manual && active) {
            delay(2800)
            while (listState.isScrollInProgress || pointerDown) delay(200)
            manual = false
            browsing = false
            if (displayLines?.isNotEmpty() == true) {
                launchScroll(if (currentIndexNow >= 0) currentIndexNow else 0)
            }
        }
    }
    LaunchedEffect(currentIndex, manual, displayLines, viewportHeightPx, active) {
        if (active && !manual && !displayLines.isNullOrEmpty() && viewportHeightPx > 0) {
            launchScroll(effectiveIndex)
        }
    }
    // Arrastar pra baixo alem do topo da letra fecha a letra, sem
    // brigar com a rolagem normal: so entra quando a lista ja esta
    // no topo e o dedo continua descendo.
    var overscroll by remember(song.id) { mutableStateOf(0f) }
    val closeConnection = remember(song.id) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.Drag) {
                    // Dedo na letra cancela o deslize automatico na
                    // hora, sem a coluna brigar com o arrasto.
                    scrollJobRef[0]?.cancel()
                    scrollVelocity[0] = 0f
                    manual = true
                    browsing = true
                    trail.clear()
                    trailTick.longValue += 1L
                    val now = System.currentTimeMillis()
                    if (now - lastManualMs > 350) {
                        lastManualMs = now
                        manualToken++
                        onUserTouch()
                    }
                }
                val atTop = listState.firstVisibleItemIndex == 0 &&
                    listState.firstVisibleItemScrollOffset == 0
                if (interactiveNow && available.y > 0 && atTop &&
                    source == NestedScrollSource.Drag
                ) {
                    overscroll += available.y
                    if (overscroll > 260f) {
                        overscroll = 0f
                        onCloseLyrics()
                    }
                    return Offset(0f, available.y)
                }
                if (available.y < 0) overscroll = 0f
                return Offset.Zero
            }
        }
    }

    val loaded = displayLines
    when {
        loaded == null -> Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color.White)
        }
        loaded.isEmpty() -> Box(
            modifier.fillMaxWidth().padding(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    when {
                        result?.offline == true -> "Sem internet para buscar a letra."
                        result?.noSources == true -> "Nenhuma fonte de letras está ligada."
                        else -> "Letra não encontrada para esta música."
                    },
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 18.sp, fontFamily = EmeryFont,
                    textAlign = TextAlign.Center
                )
                if (result?.offline == true) {
                    Text(
                        "Confira a conexão e abra a letra de novo.",
                        color = Color.White.copy(alpha = 0.62f),
                        fontSize = 14.5.sp, fontFamily = EmeryFont,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
        else -> {
            // Respiro de cima igual ao ponto de ancoragem, para a
            // primeira linha nascer nele, e de baixo para a ultima
            // tambem conseguir subir ate ele, sem corte em borda
            // nenhuma. Texto a 30dp da borda, como na previa: 22dp
            // da lista mais 8dp dentro da linha, que dao folga para
            // o desfoque das vizinhas nao cortar na lateral.
            val screenHeightDp = LocalConfiguration.current.screenHeightDp
            val anchorDp = if (viewportHeightPx > 0) {
                (anchorPx() / density).dp
            } else maxOf(
                0.dp,
                (screenHeightDp * 0.32f - topOffsetPx / density).dp
            )
            val bottomDp = if (viewportHeightPx > 0) {
                ((viewportHeightPx - anchorPx()) / density).dp
            } else (screenHeightDp * 0.68f).dp
            LazyColumn(
                state = listState,
                // No modo carro quem manda no deslize e o gesto:
                // cima e baixo volume, lados trocam de musica.
                // Rolar a letra na mao fica fora, como na previa,
                // e tocar numa linha continua pulando para ela.
                userScrollEnabled = !carMode && interactive,
                modifier = modifier.fillMaxWidth()
                    .onSizeChanged { viewportHeightPx = it.height }
                    .nestedScroll(closeConnection)
                    .pointerInput(song.id) {
                        // Observa o toque sem consumir: traz os
                        // controles de volta sem roubar o gesto da
                        // rolagem nem do toque na linha.
                        awaitPointerEventScope {
                            var lastPokeMs = 0L
                            while (true) {
                                val event = awaitPointerEvent(
                                    androidx.compose.ui.input.pointer.PointerEventPass.Initial
                                )
                                val down = event.changes.firstOrNull {
                                    it.pressed && !it.previousPressed
                                }
                                if (down != null) {
                                    pointerDown = true
                                    downAtMs = down.uptimeMillis
                                    suppressTap = false
                                    if (!carMode && interactiveNow) {
                                        onUserTouch()
                                    }
                                }
                                val pressedChange = event.changes.firstOrNull {
                                    it.pressed
                                }
                                if (pressedChange != null && interactiveNow &&
                                    pressedChange.uptimeMillis - lastPokeMs > 900
                                ) {
                                    // Segurando ou arrastando a letra
                                    // por mais de 5s, os controles nao
                                    // somem no meio do gesto.
                                    lastPokeMs = pressedChange.uptimeMillis
                                    onUserTouch()
                                }
                                if (event.changes.none { it.pressed }) {
                                    // Fim do gesto zera o puxao do topo:
                                    // sem isto, puxoes curtos separados
                                    // somavam e fechavam a letra do nada.
                                    overscroll = 0f
                                    val up = event.changes.firstOrNull()
                                    if (pointerDown && up != null &&
                                        up.uptimeMillis - downAtMs > 700
                                    ) {
                                        // Segurar parado e soltar nao e
                                        // toque na linha.
                                        suppressTap = true
                                    }
                                    pointerDown = false
                                    if (manual) {
                                        // Conta os 2,8s a partir da
                                        // soltura, nao do encostar.
                                        manualToken++
                                    }
                                }
                            }
                        }
                    },
                contentPadding = PaddingValues(
                    start = if (carMode) 0.dp else 22.dp,
                    end = if (carMode) 0.dp else 22.dp,
                    top = anchorDp, bottom = bottomDp
                ),
                verticalArrangement = Arrangement.spacedBy(if (carMode) 22.dp else 26.dp)
            ) {
                itemsIndexed(
                    loaded,
                    key = { index, line -> "${song.id}-$index-${line.timeMs}" }
                ) { index, line ->
                    val nextTime = loaded.getOrNull(index + 1)?.timeMs
                        ?: (line.timeMs + 4000)
                    // Brilho e desfoque por distancia, valores da
                    // previa: seguinte legivel e moderadamente
                    // desfocada, segunda bem borrada, longe quase
                    // ilegivel fundindo ao fundo, anterior apagada
                    // saindo por cima. Escala igual, sem zoom.
                    // Antes da primeira linha comecar, ela espera
                    // como seguinte, apagada e desfocada, nunca
                    // como atual acesa.
                    val signed = if (currentIndex >= 0) index - currentIndex
                    else index + 1
                    val targetOpacity = when {
                        signed == 0 -> 1f
                        signed == 1 -> 0.62f
                        signed == 2 -> 0.40f
                        signed > 2 -> maxOf(0.12f, 0.40f - (signed - 2) * 0.09f)
                        signed == -1 -> 0.34f
                        else -> maxOf(0.08f, 0.34f + (signed + 1) * 0.10f)
                    }.let {
                        if (browsing && signed != 0) 0.55f else it
                    }.let { if (contrast && signed != 0) minOf(1f, it + 0.18f) else it }
                    // Raios pelo desenho do Apple Music no video de
                    // referencia, um pouco menores que os de antes a
                    // pedido do Emerson: atual nitida, seguinte
                    // moderadamente desfocada e legivel com esforco
                    // 1,7dp, segunda bem borrada 3,4dp, seguintes
                    // quase ilegiveis 4dp, anterior saindo 2,3dp.
                    // Profundidade por distancia mantida, com menos
                    // peso na GPU e sem travar na troca de linha.
                    val targetBlur = when {
                        signed == 0 || browsing -> 0f
                        signed == 1 -> 1.7f
                        signed == 2 -> 3.4f
                        signed > 2 -> 4f
                        signed == -1 -> 2.3f
                        else -> 4f
                    }
                    val smooth = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
                    val opacityAnim = animateFloatAsState(
                        targetValue = targetOpacity,
                        animationSpec = tween(650, easing = smooth),
                        label = "letra-brilho"
                    )
                    // Desfoque escalonado por distancia, como a
                    // correcao medida na previa: as linhas ao redor
                    // nao mudam o desfoque todas no mesmo quadro,
                    // que era a travada sentida na troca de linha.
                    // Longe da atual o raio assenta direto, sem
                    // animacao propria disputando quadro: o desenho
                    // final e o mesmo, so as vizinhas animam.
                    val nearCurrent = signed in -2..3
                    val blurAnim = animateFloatAsState(
                        targetValue = targetBlur,
                        animationSpec = if (nearCurrent) {
                            tween(
                                650,
                                delayMillis = kotlin.math.abs(signed) * 70,
                                easing = smooth
                            )
                        } else tween(0),
                        label = "letra-desfoque"
                    )
                    // Linha atual um pouco maior que as outras, com a
                    // mola do Apple Music.
                    val scaleAnim = animateFloatAsState(
                        targetValue = if (signed == 0 || browsing) 1f else 0.97f,
                        animationSpec = spring(dampingRatio = 0.88f, stiffness = 50f),
                        label = "letra-escala"
                    )
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .tap(enabled = interactive) {
                                if (suppressTap) {
                                    suppressTap = false
                                    return@tap
                                }
                                // Tocar numa linha do meio pula pra
                                // aquele ponto, como no Apple Music,
                                // com os controles na tela ou ocultos:
                                // o observador da lista traz os
                                // controles de volta no mesmo toque.
                                // Quem so mostra os controles e o
                                // toque nas faixas de cima e de baixo,
                                // interceptado no reprodutor antes de
                                // chegar aqui.
                                manual = true
                                manualToken++
                                browsing = false
                                // Pula para onde a linha vira a
                                // atual: pelo tempo cru da fonte,
                                // linha sobreposta a anterior
                                // ainda nao seria a atual depois
                                // do toque.
                                onSeek(
                                    (activationMs.getOrElse(index) { line.timeMs } + 10 - offsetNow)
                                        .coerceAtLeast(0)
                                )
                                launchScroll(index, force = true)
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .graphicsLayer {
                                // Lido na camada grafica: brilho e
                                // desfoque animam sem recompor a
                                // linha, efeito de renderizacao na
                                // GPU sobre a camada ja desenhada.
                                alpha = opacityAnim.value
                                scaleX = scaleAnim.value
                                scaleY = scaleAnim.value
                                transformOrigin = TransformOrigin(0f, 0.5f)
                                val now = trailTick.longValue
                                val order = (index - trail.baseIndex).coerceIn(0, 8)
                                translationY = trail.lag(order * 45, now)
                                // Passos de meio dp: raio inteiro
                                // arredondava o desenho de volta para
                                // cima e apagava a diferenca entre
                                // seguinte, segunda e longe.
                                val radiusKey = (blurAnim.value * 2f).roundToInt().coerceIn(0, 8)
                                renderEffect = lyricBlurEffect(radiusKey / 2f, density)
                            }
                    ) {
                        LyricLineText(
                            block = blocks.getOrElse(index) { LyricBlock(emptyList(), emptyList(), null, true) },
                            state = when {
                                index == currentIndex -> 1
                                index < currentIndex -> 2
                                else -> 0
                            },
                            positionState = if (index == currentIndex) framePosition else null,
                            startMs = line.timeMs,
                            endMs = nextTime,
                            contrast = contrast,
                            carMode = carMode
                        )
                    }
                }
                if (!result?.credit.isNullOrBlank()) {
                    item {
                        Text(
                            result?.credit.orEmpty(),
                            color = Color.White.copy(alpha = 0.45f),
                            fontSize = 13.sp, fontWeight = FontWeight.Medium,
                            fontFamily = EmeryFont,
                            modifier = Modifier.padding(start = 8.dp, top = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Rastro da rolagem automatica, para as linhas subirem em cascata
 * como no Apple Music: cada uma repete o movimento da lista com um
 * pequeno atraso, a de cima primeiro.
 */
internal class ScrollTrail {
    private val size = 160
    private val times = LongArray(size)
    private val totals = FloatArray(size)
    private var head = 0
    private var count = 0
    private var total = 0f
    /** Primeira linha visivel quando a rolagem comecou. */
    var baseIndex = 0

    fun add(now: Long, step: Float) {
        // Depois de uma pausa, marca o ponto parado antes do passo,
        // para o atraso nao interpolar pelo tempo parado.
        if (count == 0 || now - times[(head - 1 + size) % size] > 60_000_000L) {
            push(now - 16_000_000L, total)
        }
        total += step
        push(now, total)
    }

    private fun push(time: Long, value: Float) {
        times[head] = time
        totals[head] = value
        head = (head + 1) % size
        if (count < size) count++
    }

    /** Quanto a linha com este atraso ainda esta para tras, em px. */
    fun lag(delayMs: Int, now: Long): Float {
        if (count == 0 || delayMs <= 0) return 0f
        val wanted = now - delayMs * 1_000_000L
        var newer = -1
        for (back in 1..count) {
            val i = (head - back + size) % size
            if (times[i] <= wanted) {
                if (newer < 0) return total - totals[i]
                val span = (times[newer] - times[i]).coerceAtLeast(1L)
                val t = (wanted - times[i]).toFloat() / span.toFloat()
                return total - (totals[i] + (totals[newer] - totals[i]) * t)
            }
            newer = i
        }
        return total - totals[newer]
    }

    fun clear() {
        head = 0
        count = 0
        total = 0f
    }
}

/** Letra com tempo proprio dentro da palavra. */
internal class LyricLetter(
    val text: String,
    val startMs: Long,
    val endMs: Long,
    val wordStartMs: Long,
    val wordEndMs: Long,
    val spaceBefore: Boolean
)

/**
 * Uma linha da letra: principal em cima e vocal de fundo
 * pequenininho colado logo abaixo, dentro do mesmo bloco. As duas
 * fazem parte da mesma linha e so saem juntas na troca.
 */
internal class LyricBlock(
    val main: List<LyricLetter>,
    val backing: List<LyricLetter>,
    val backingStartMs: Long?,
    val dots: Boolean,
    val smallMain: Boolean = false
)

/**
 * Instante em que cada linha vira a atual, pelo canto e nao so
 * pelo tempo da linha. Comeco do canto e a primeira palavra
 * principal marcada pela fonte, que as vezes vem depois do tempo
 * da linha, e fim do canto e o fim da ultima palavra principal.
 * Vocal de fundo nao segura a troca: ele costuma seguir cantando
 * por cima do verso seguinte, mais de um segundo em Welcome to
 * the Jungle, e segurar por ele atrasaria a linha nova. Linha de
 * pontinhos e linha so por linha, sem palavra marcada, entram
 * pelo tempo que tem. O resultado nunca anda para tras.
 */
internal fun lyricActivationMs(lines: List<LyricLine>): List<Long> {
    val out = mutableListOf<Long>()
    var previousSingEnd = 0L
    for (line in lines) {
        val mainWords = line.words.filter { !it.backing && it.startMs >= 0 }
        val anyWords = line.words.filter { it.startMs >= 0 }
        val singStart = (mainWords.firstOrNull() ?: anyWords.firstOrNull())
            ?.startMs ?: line.timeMs
        var activation = maxOf(line.timeMs, singStart)
        if (previousSingEnd > activation) {
            activation = minOf(previousSingEnd, activation + 700L)
        }
        activation = maxOf(activation, out.lastOrNull() ?: 0L)
        out += activation
        val singEnd = (mainWords.ifEmpty { anyWords })
            .maxOfOrNull { it.endMs } ?: 0L
        // Pontinhos nao cantam: depois deles a proxima entra pelo
        // proprio comeco, sem herdar espera da linha de antes.
        previousSingEnd = if (line.text.isBlank() && line.words.isEmpty()) {
            0L
        } else singEnd
    }
    return out
}

internal fun buildLyricBlocks(lines: List<LyricLine>): List<LyricBlock> {
    return lines.mapIndexed { index, line ->
        val lineEnd = when {
            line.endMs > line.timeMs -> line.endMs
            index + 1 < lines.size -> lines[index + 1].timeMs
            else -> line.timeMs + 4000
        }.coerceAtLeast(line.timeMs + 400)
        var mainWords = line.words.filter { !it.backing }
        var backingWords = line.words.filter { it.backing }
        if (mainWords.isEmpty() && backingWords.isEmpty() && line.text.isNotBlank()) {
            mainWords = line.text.split(" ").filter { it.isNotBlank() }
                .map { LyricWord(it, -1L, -1L) }
        }
        var smallMain = line.backing
        if (mainWords.isEmpty() && backingWords.isNotEmpty()) {
            // So fundo na linha: ele vira a principal pequenininha,
            // sem bloco vazio em cima.
            mainWords = backingWords
            backingWords = emptyList()
            smallMain = true
        }
        if (mainWords.isEmpty()) {
            LyricBlock(emptyList(), emptyList(), null, dots = true)
        } else {
            val main = lyricLetters(mainWords, line.timeMs, lineEnd, backing = false)
            val backing = lyricLetters(backingWords, line.timeMs, lineEnd, backing = true)
            LyricBlock(
                main = main,
                backing = backing,
                backingStartMs = backing.firstOrNull()?.startMs,
                dots = false,
                smallMain = smallMain
            )
        }
    }
}

internal fun lyricLetters(
    words: List<LyricWord>,
    lineStartMs: Long,
    lineEndMs: Long,
    backing: Boolean
): List<LyricLetter> {
    if (words.isEmpty()) return emptyList()
    val timed = words.any { it.startMs >= 0 }
    // Sem tempo de palavra, reparte o tempo da linha pelas palavras
    // pelo tamanho, nos valores da previa aprovada: a luz comeca
    // 120ms depois do tempo da linha e percorre 88% do intervalo
    // dela. Antes comecava no tempo cru da linha e ia ate quase a
    // proxima, iluminando a frente da voz nas fontes so por linha.
    // O fundo sem tempo entra cantando ainda durante a principal e
    // termina com ela, como ja era.
    val synthStart = if (backing) {
        lineStartMs + ((lineEndMs - lineStartMs) * 0.55f).toLong()
    } else lineStartMs + 120L
    val synthEnd = if (backing) {
        lineEndMs - 150L
    } else {
        lineStartMs + ((lineEndMs - lineStartMs) * 0.88f).toLong()
    }.coerceAtLeast(synthStart + 200)
    val totalWeight = words.sumOf { it.text.length + 1.6 }
    var cursor = synthStart.toFloat()
    val letters = mutableListOf<LyricLetter>()
    words.forEachIndexed { wordIndex, word ->
        val wordStart: Long
        val wordEnd: Long
        if (timed && word.startMs >= 0) {
            wordStart = word.startMs
            wordEnd = if (word.endMs > word.startMs) word.endMs else word.startMs + 300
        } else if (timed) {
            wordStart = lineStartMs
            wordEnd = lineEndMs
        } else {
            val duration = (synthEnd - synthStart) *
                ((word.text.length + 1.6) / totalWeight).toFloat()
            wordStart = cursor.toLong()
            cursor += duration
            wordEnd = cursor.toLong().coerceAtLeast(wordStart + 60)
        }
        // Tempo da palavra repartido letra a letra, na ordem de
        // leitura, respeitando caractere composto.
        val parts = mutableListOf<String>()
        var i = 0
        while (i < word.text.length) {
            val length = Character.charCount(word.text.codePointAt(i))
            parts += word.text.substring(i, i + length)
            i += length
        }
        if (parts.isEmpty()) return@forEachIndexed
        val letterDuration = (wordEnd - wordStart).toFloat() / parts.size
        parts.forEachIndexed { letterIndex, part ->
            var start = wordStart + (letterIndex * letterDuration).toLong()
            var end = wordStart + ((letterIndex + 1) * letterDuration).toLong()
            // Pontuacao nao e cantada: herda o tempo da letra
            // anterior e acende junto com ela, no mesmo trecho.
            // Com tempo proprio, a fronteira da luz cruzava a
            // virgula sozinha e ela se afastava rapidinho e
            // voltava, como o Emerson viu.
            val previous = letters.lastOrNull()
            if (previous != null && part.none { it.isLetterOrDigit() }) {
                start = previous.startMs
                end = previous.endMs
            }
            letters += LyricLetter(
                text = part,
                startMs = start,
                endMs = end.coerceAtLeast(start + 20),
                wordStartMs = wordStart,
                wordEndMs = wordEnd,
                // Espaco so onde a fonte marcou palavra nova.
                // Silaba que continua a palavra, o "ney" de
                // "money", entra colada, sem partir a palavra.
                spaceBefore = wordIndex > 0 && letterIndex == 0 &&
                    word.spaceBefore && !word.text.startsWith(" ")
            )
        }
    }
    return letters
}

internal fun lyricSmooth(x: Float): Float {
    val t = x.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

@Composable
internal fun LyricLineText(
    block: LyricBlock,
    state: Int,
    positionState: State<Long>?,
    startMs: Long,
    endMs: Long,
    contrast: Boolean,
    carMode: Boolean = false
) {
    val isCurrent = state == 1
    // Unica linha que le a posicao: as vizinhas nao redesenham por
    // quadro, so mudam brilho e desfoque na troca, pela camada.
    val positionMs = if (isCurrent && positionState != null) positionState.value else -1L
    if (block.dots) {
        // Trecho instrumental: tres pontinhos acendendo em
        // sequencia, discretos, dentro da margem.
        val progress = when {
            state == 2 -> 1f
            isCurrent && endMs > startMs ->
                ((positionMs - startMs).toFloat() / (endMs - startMs).toFloat())
                    .coerceIn(0f, 1f)
            else -> 0f
        }
        Row(
            modifier = Modifier.height(38.dp).graphicsLayer {
                val breathe = if (isCurrent) {
                    1f + 0.08f * kotlin.math.sin(positionMs / 2000f * 6.28318f)
                } else 1f
                scaleX = breathe
                scaleY = breathe
                transformOrigin = TransformOrigin(0f, 0.5f)
            },
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) { dot ->
                val lit = when {
                    state == 2 -> 0.85f
                    !isCurrent -> 0.18f
                    else -> 0.18f + 0.77f * lyricSmooth((progress * 3f - dot) / 0.7f)
                }
                Box(
                    modifier = Modifier.size(13.dp).clip(CircleShape)
                        .background(Color.White.copy(alpha = lit))
                )
            }
        }
        return
    }
    Column {
        LyricLettersText(
            letters = block.main,
            state = state,
            positionMs = positionMs,
            contrast = contrast,
            // No painel de paisagem do carro a linha principal
            // era de 25 na previa; o Emerson pediu maior para
            // ler dirigindo, agora 30, igual ao reprodutor.
            fontSize = if (carMode) {
                if (block.smallMain) 20 else 30
            } else if (block.smallMain) 20 else 30,
            backing = block.smallMain
        )
        if (block.backing.isNotEmpty()) {
            // Fundo pequenininho colado abaixo da principal. Nao
            // nasce aceso junto: antes de ser chamado fica apagado
            // e desfocado igual as linhas vizinhas. Quando o canto
            // de fundo entra, ganha nitidez numa rampa suave e
            // ilumina letra por letra junto com a principal.
            val callProgress = when {
                state == 2 -> 1f
                isCurrent && block.backingStartMs != null ->
                    lyricSmooth((positionMs - block.backingStartMs).toFloat() / 450f)
                else -> 0f
            }
            val density = LocalDensity.current.density
            Box(
                modifier = Modifier.padding(top = 6.dp).graphicsLayer {
                    alpha = 0.78f + 0.22f * callProgress
                    val radiusDp = ((1.8f * (1f - callProgress)) * 2f).roundToInt() / 2f
                    renderEffect = lyricBlurEffect(radiusDp, density)
                }
            ) {
                LyricLettersText(
                    letters = block.backing,
                    state = state,
                    positionMs = positionMs,
                    contrast = contrast,
                    fontSize = 20,
                    backing = true
                )
            }
        }
    }
}

/** Texto anotado guardado da linha: enquanto o brilho quantizado
 *  de cada letra nao muda, o mesmo objeto volta e o layout do
 *  texto nao e refeito a cada quadro. */
private class LyricTextCache {
    var key: IntArray? = null
    var text: AnnotatedString? = null
}

@Composable
internal fun LyricLettersText(
    letters: List<LyricLetter>,
    state: Int,
    positionMs: Long,
    contrast: Boolean,
    fontSize: Int,
    backing: Boolean
) {
    val isCurrent = state == 1
    // Luz de borda macia: cada letra clareia ao longo de pouco mais
    // que duas letras, e a frente vira um degrade que corre a frase.
    // Nada acende antes da hora. A palavra sobe de leve enquanto e
    // cantada e fica em cima; palavra curta e segurada ainda ganha
    // um salto e brilho.
    val base = if (contrast) 0.58f else 0.42f
    val cache = remember(letters, state, contrast, backing) { LyricTextCache() }
    val wordSizes = remember(letters) {
        letters.groupingBy { it.wordStartMs to it.wordEndMs }.eachCount()
    }
    // Cada letra vira um numero: brilho em 64 passos, brilho da
    // palavra segurada no bit 7 e altura acima dele. Quadro em que
    // nada muda reaproveita o texto pronto, sem relayout.
    val alphas = IntArray(letters.size)
    for ((index, letter) in letters.withIndex()) {
        var glow = false
        var lift = if (state == 2) 8 else 0
        val alpha = when {
            !isCurrent -> 0.85f
            else -> {
                val length = (letter.endMs - letter.startMs).toFloat()
                val ramp = maxOf(120f, length * 2.2f)
                val wordLength = (letter.wordEndMs - letter.wordStartMs).toFloat()
                val rise = ((positionMs - letter.wordStartMs) / maxOf(1000f, wordLength))
                    .coerceIn(0f, 1f)
                lift = ((1f - (1f - rise) * (1f - rise)) * 8f).roundToInt()
                val held = !backing && wordLength >= 1000f &&
                    (wordSizes[letter.wordStartMs to letter.wordEndMs] ?: 0) in 2..7
                if (held) {
                    val q = (positionMs - letter.startMs) / maxOf(1000f, wordLength)
                    if (q > 0f && q < 1f) {
                        val wave = kotlin.math.sin(q * 3.14159f)
                        lift += (wave * 8f).roundToInt()
                        glow = wave > 0.15f
                    }
                }
                base + (1f - base) *
                    ((positionMs - letter.startMs) / ramp).coerceIn(0f, 1f)
            }
        }
        alphas[index] = (alpha * 64f).roundToInt() or
            (if (glow) 128 else 0) or (lift shl 8)
    }
    val cached = cache.text
    val annotated = if (cached != null && cache.key?.contentEquals(alphas) == true) {
        cached
    } else {
        buildAnnotatedString {
            // Letras vizinhas com o mesmo brilho entram num trecho
            // so: a parte cantada e a que vem viram dois trechos e
            // so as letras da frente da luz sao individuais.
            var runText = StringBuilder()
            var runCode = -1
            fun flush() {
                if (runText.isEmpty()) return
                withStyle(
                    SpanStyle(
                        color = Color.White.copy(alpha = (runCode and 127) / 64f),
                        baselineShift = BaselineShift((runCode shr 8) * 0.008f),
                        shadow = if (runCode and 128 != 0) Shadow(
                            color = Color.White.copy(alpha = 0.35f),
                            blurRadius = 36f
                        ) else null
                    )
                ) { append(runText.toString()) }
                runText = StringBuilder()
            }
            for ((index, letter) in letters.withIndex()) {
                if (alphas[index] != runCode) {
                    flush()
                    runCode = alphas[index]
                }
                if (letter.spaceBefore) runText.append(' ')
                runText.append(letter.text)
            }
            flush()
        }.also {
            cache.key = alphas
            cache.text = it
        }
    }
    Text(
        annotated,
        fontSize = fontSize.sp,
        lineHeight = if (fontSize > 20) 38.sp else 26.sp,
        // Sem letterSpacing e sem kerning nem ligadura: a largura
        // de cada letra fica identica nao importa onde a fronteira
        // dos trechos da luz esteja. Com kerning e espacamento, a
        // virgula mudava de largura quando o trecho quebrava nela
        // e pulava rapidinho.
        style = TextStyle(fontFeatureSettings = "kern off, liga off, clig off"),
        fontWeight = if (backing) FontWeight.SemiBold else FontWeight.Bold,
        fontFamily = EmeryFont
    )
}

// 0.3.16
