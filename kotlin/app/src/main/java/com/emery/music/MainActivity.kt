package com.emery.music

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

private val Blue = Color(0xFF0066FF)

/** Paleta aprovada, escura e clara, trocavel nas configuracoes. */
@androidx.compose.runtime.Immutable
private data class EmeryColors(
    val bg: Color, val bg2: Color, val card: Color,
    val surface: Color, val surface2: Color,
    val text: Color, val muted: Color, val faint: Color,
    val line: Color, val glass: Color
)
private val DarkColors = EmeryColors(
    bg = Color(0xFF08090B), bg2 = Color(0xFF101216), card = Color(0xFF14161B),
    surface = Color.White.copy(alpha = 0.055f), surface2 = Color.White.copy(alpha = 0.10f),
    text = Color(0xFFF5F6F8), muted = Color(0xFFF5F6F8).copy(alpha = 0.62f),
    faint = Color.White.copy(alpha = 0.42f), line = Color.White.copy(alpha = 0.09f),
    glass = Color(0xFF0E1014).copy(alpha = 0.82f)
)
private val LightColors = EmeryColors(
    bg = Color(0xFFF4F5F7), bg2 = Color(0xFFFFFFFF), card = Color(0xFFFFFFFF),
    surface = Color(0xFF0A0E16).copy(alpha = 0.05f), surface2 = Color(0xFF0A0E16).copy(alpha = 0.09f),
    text = Color(0xFF101318), muted = Color(0xFF101318).copy(alpha = 0.62f),
    faint = Color(0xFF101318).copy(alpha = 0.42f), line = Color(0xFF0A0E16).copy(alpha = 0.09f),
    glass = Color(0xFFF8F9FB).copy(alpha = 0.86f)
)
private fun lerpColors(a: EmeryColors, b: EmeryColors, t: Float) = EmeryColors(
    bg = lerp(a.bg, b.bg, t), bg2 = lerp(a.bg2, b.bg2, t), card = lerp(a.card, b.card, t),
    surface = lerp(a.surface, b.surface, t), surface2 = lerp(a.surface2, b.surface2, t),
    text = lerp(a.text, b.text, t), muted = lerp(a.muted, b.muted, t),
    faint = lerp(a.faint, b.faint, t), line = lerp(a.line, b.line, t),
    glass = lerp(a.glass, b.glass, t)
)
/**
 * Respiros do conteudo que rola por baixo do cabecalho e da barra:
 * as listas usam como contentPadding, sem recorte seco na borda.
 */
private object LayoutState {
    var topPad by mutableStateOf(104.dp)
    var bottomPad by mutableStateOf(92.dp)
    // Altura reservada para o titulo fixo da aba. Com a busca
    // aberta o titulo some, entao a reserva some junto: sem isso
    // as listas guardavam 92dp de um titulo invisivel e abria um
    // vao enorme entre a barra de pesquisa e o conteudo.
    var fixedBlock by mutableStateOf(92.dp)
    // Forca do veu longo do topo, guiada pela rolagem da tela atual:
    // zero em repouso, para a primeira fileira nascer inteira e o
    // titulo legivel, e cheia ao rolar, para os cartoes derreterem
    // por baixo do cabecalho sem corte seco, como na previa aprovada.
    var topVeil by mutableFloatStateOf(0f)
}

/** A tela que rola avisa o veu do topo: materializa nos primeiros
 *  44dp de rolagem, a mesma curva da previa aprovada. */
@Composable
private fun ReportTopVeil(state: LazyListState) {
    val density = LocalDensity.current
    val fade by remember(state, density) {
        derivedStateOf {
            if (state.firstVisibleItemIndex > 0) 1f
            else with(density) {
                (state.firstVisibleItemScrollOffset.toDp().value / 44f).coerceIn(0f, 1f)
            }
        }
    }
    LaunchedEffect(fade) { LayoutState.topVeil = fade }
    DisposableEffect(Unit) { onDispose { LayoutState.topVeil = 0f } }
}

@Composable
private fun ReportTopVeil(state: LazyGridState) {
    val density = LocalDensity.current
    val fade by remember(state, density) {
        derivedStateOf {
            if (state.firstVisibleItemIndex > 0) 1f
            else with(density) {
                (state.firstVisibleItemScrollOffset.toDp().value / 44f).coerceIn(0f, 1f)
            }
        }
    }
    LaunchedEffect(fade) { LayoutState.topVeil = fade }
    DisposableEffect(Unit) { onDispose { LayoutState.topVeil = 0f } }
}

/** Titulo da aba e contagem fixos no cabecalho, acima do veu: ao
 *  rolar eles ficam legiveis e os cartoes derretem por baixo deles,
 *  sem sumir como na 0.3.26, em que moravam dentro da rolagem.
 *  A altura do bloco e o respiro reservado no topo de cada lista,
 *  para a primeira fileira nascer inteira, como na previa aprovada. */
private val FixedTitleBlock = 92.dp
private val FixedGreetingBlock = 49.dp
private data class FixedTabTitle(val title: String, val subtitle: String?, val greeting: Boolean = false)

private object ThemeState {
    var colors by mutableStateOf(DarkColors)
    var light by mutableStateOf(false)
}
// Padrao da identidade emery.: azul, nao o laranja de antes.
private val EmeryDeep = Color(0xFF0047B3)
private val EmeryLight = Color(0xFF4D94FF)

/**
 * Cor predominante do album tocando, estilo Samsung Music: o app inteiro
 * e tingido por ela, fundo, destaques, barra de baixo, mini player e
 * opcoes de destaque, com transicao suave ao trocar de musica. Sem
 * musica, com capa cinza ou preta, ou ao fechar o mini player, o
 * padrao e o azul emery nos dois temas.
 * A marca ry continua azul: identidade nao muda com o album.
 */
private object TintState {
    var accent by mutableStateOf(EmeryLight)
    var deep by mutableStateOf(EmeryDeep)
    var active by mutableStateOf(false)
}

private val albumTintCache = mutableMapOf<String, Color?>()

/** Extrai a cor predominante da capa amostrando pixels saturados. */
private fun extractAlbumColor(context: Context, song: Song): Color? {
    synchronized(albumTintCache) {
        if (albumTintCache.containsKey(song.albumKey)) return albumTintCache[song.albumKey]
    }
    var result: Color? = null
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
            while (bounds.outWidth / (sample * 2) >= 96 && bounds.outHeight / (sample * 2) >= 96) sample *= 2
            val bitmap = BitmapFactory.decodeByteArray(
                bytes, 0, bytes.size,
                BitmapFactory.Options().apply { inSampleSize = sample }
            )
            if (bitmap != null) {
                var rSum = 0.0; var gSum = 0.0; var bSum = 0.0; var wSum = 0.0
                val hsv = FloatArray(3)
                var y = 0
                while (y < bitmap.height) {
                    var x = 0
                    while (x < bitmap.width) {
                        val pixel = bitmap.getPixel(x, y)
                        val r = android.graphics.Color.red(pixel)
                        val g = android.graphics.Color.green(pixel)
                        val b = android.graphics.Color.blue(pixel)
                        android.graphics.Color.RGBToHSV(r, g, b, hsv)
                        if (hsv[1] > 0.18f && hsv[2] in 0.12f..0.97f) {
                            val w = hsv[1] * hsv[1] * (1f - kotlin.math.abs(hsv[2] - 0.55f))
                            rSum += r * w; gSum += g * w; bSum += b * w; wSum += w
                        }
                        x += 2
                    }
                    y += 2
                }
                bitmap.recycle()
                if (wSum > 1.0) {
                    result = Color(
                        (rSum / wSum).toInt().coerceIn(0, 255),
                        (gSum / wSum).toInt().coerceIn(0, 255),
                        (bSum / wSum).toInt().coerceIn(0, 255)
                    )
                }
            }
        }
    } catch (_: Exception) {
        result = null
    }
    synchronized(albumTintCache) { albumTintCache[song.albumKey] = result }
    return result
}

private fun adjustedTint(raw: Color?, light: Boolean, deep: Boolean): Color {
    if (raw == null) {
        return if (deep) EmeryDeep else if (light) Blue else EmeryLight
    }
    val hsv = FloatArray(3)
    android.graphics.Color.RGBToHSV(
        (raw.red * 255).toInt(), (raw.green * 255).toInt(), (raw.blue * 255).toInt(), hsv
    )
    if (hsv[1] < 0.14f) return if (deep) EmeryDeep else if (light) Blue else EmeryLight
    hsv[1] = if (deep) hsv[1].coerceIn(0.45f, 0.80f) else hsv[1].coerceIn(0.50f, 0.85f)
    hsv[2] = when {
        deep && light -> hsv[2].coerceIn(0.62f, 0.86f)
        deep -> hsv[2].coerceIn(0.30f, 0.52f)
        light -> hsv[2].coerceIn(0.48f, 0.70f)
        else -> hsv[2].coerceIn(0.78f, 0.96f)
    }
    return Color(android.graphics.Color.HSVToColor(hsv))
}
// Manrope, a mesma fonte da versao aprovada, baixada uma vez pelo Google Fonts.
private val ManropeProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)
private val Manrope = GoogleFont("Manrope")
private val EmeryFont = FontFamily(
    Font(googleFont = Manrope, fontProvider = ManropeProvider, weight = FontWeight.ExtraLight),
    Font(googleFont = Manrope, fontProvider = ManropeProvider, weight = FontWeight.Light),
    Font(googleFont = Manrope, fontProvider = ManropeProvider, weight = FontWeight.Normal),
    Font(googleFont = Manrope, fontProvider = ManropeProvider, weight = FontWeight.Medium),
    Font(googleFont = Manrope, fontProvider = ManropeProvider, weight = FontWeight.SemiBold),
    Font(googleFont = Manrope, fontProvider = ManropeProvider, weight = FontWeight.Bold),
    Font(googleFont = Manrope, fontProvider = ManropeProvider, weight = FontWeight.ExtraBold)
)

/**
 * Estado de reproducao isolado: quem le a posicao e so a barra de progresso,
 * o mini player e a linha cantada. Antes a posicao morava na raiz e cada
 * atualizacao redesenhava a tela inteira, lista incluida, 2 a 10 vezes por segundo.
 */
private class PlaybackState {
    var currentId by mutableLongStateOf(Long.MIN_VALUE)
    var playing by mutableStateOf(false)
    var positionMs by mutableLongStateOf(0L)
    var durationMs by mutableLongStateOf(0L)
    var shuffle by mutableStateOf(false)
    var repeat by mutableIntStateOf(Player.REPEAT_MODE_OFF)
}

/** Imagem sempre com tamanho alvo: capa de 3000px nao e decodificada
 *  inteira para uma linha de 52dp. */
@Composable
private fun SizedImage(
    model: Any?, sizePx: Int, modifier: Modifier = Modifier, description: String? = null,
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center
) {
    val context = LocalContext.current
    val request = remember(model, sizePx) {
        ImageRequest.Builder(context)
            .data(model)
            .size(sizePx, sizePx)
            .crossfade(false)
            .memoryCacheKey("$model@$sizePx")
            .diskCacheKey("$model@$sizePx")
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = description,
        contentScale = contentScale,
        alignment = alignment,
        modifier = modifier
    )
}


private val photoAspectCache = mutableMapOf<String, Float>()

private fun photoAspect(file: File): Float {
    val cacheKey = file.absolutePath + "@" + file.length()
    synchronized(photoAspectCache) { photoAspectCache[cacheKey]?.let { return it } }
    val aspect = try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outHeight > 0) bounds.outWidth.toFloat() / bounds.outHeight else 1f
    } catch (_: Exception) { 1f }
    synchronized(photoAspectCache) { photoAspectCache[cacheKey] = aspect }
    return aspect
}

/** Galeria do reprodutor: fotos horizontais e quadradas nas duas
 *  orientacoes, sem separar por retrato e paisagem. Foto em pe so
 *  entra se nao houver nenhuma horizontal ou quadrada, para o
 *  reprodutor nao ficar sem foto do artista. */
private fun photosForRotation(photos: List<File>): List<File> {
    if (photos.isEmpty()) return photos
    val eligible = photos.filter { photoAspect(it) >= 0.62f }
    val base = eligible.ifEmpty { photos }
    // Mesma imagem em arquivos diferentes nao gira duas vezes:
    // galeria guardada antes da deduplicacao das fontes tambem
    // entra limpa na rotacao. Sobrando uma foto de verdade, o
    // movimento de ida e volta suave continua, sem fade dela
    // para ela mesma.
    return base.fold(mutableListOf<File>()) { acc, file ->
        val repeated = acc.any { kept ->
            kept.absolutePath == file.absolutePath ||
                samePhotoFingerprint(photoFingerprint(kept), photoFingerprint(file))
        }
        if (!repeated) acc += file
        acc
    }
}



/** Toque instantaneo sem o ripple cinzento do Material, que vazava como
 *  circulo generico em cima de cada botao e linha. */
@Composable
private fun Modifier.tap(enabled: Boolean = true, onClick: () -> Unit): Modifier =
    this.clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        enabled = enabled,
        onClick = onClick
    )

/**
 * Icones de linha portados dos SVG aprovados do WebView, mesmo viewBox 24,
 * mesmo traco. Nada de icone Material preenchido nem glifo de texto:
 * era isso que deixava a barra de baixo e as configuracoes genericas.
 * Prefixos: C = circulo cx cy r, R = retangulo x y w h raio, F = caminho preenchido.
 */
private object LineIcons {
    val home = listOf("M4 10.8 12 3.6l8 7.2", "M6 9.4V20a1 1 0 0 0 1 1h3.4v-6h3.2v6H17a1 1 0 0 0 1-1V9.4")
    val music = listOf("M9 18.2V6l10-2v11.6", "C 6.4 18.2 2.6", "C 16.4 15.6 2.6")
    val album = listOf("R 3.5 3.5 17 17 3.5", "C 12 12 3.4", "F M12 11.4a.6.6 0 1 0 0 1.2.6.6 0 1 0 0-1.2Z")
    val person = listOf("C 12 8 3.8", "M4.8 20.2c1.4-3.4 4-5 7.2-5s5.8 1.6 7.2 5")
    // Generos: quatro cartoes de categorias em grade, mesmo traco e
    // cantos arredondados do icone de album. A etiqueta antiga lia
    // como etiqueta de roupa na barra.
    val genres = listOf(
        "R 3.8 3.8 7 7 2.2", "R 13.2 3.8 7 7 2.2",
        "R 3.8 13.2 7 7 2.2", "R 13.2 13.2 7 7 2.2"
    )
    val search = listOf("C 11 11 7", "m20.5 20.5-4.6-4.6")
    val settings = listOf("C 12 12 3.2", "M19.4 15a1.7 1.7 0 0 0 .34 1.87l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06A1.7 1.7 0 0 0 15 19.4a1.7 1.7 0 0 0-1 1.55V21a2 2 0 1 1-4 0v-.09A1.7 1.7 0 0 0 9 19.4a1.7 1.7 0 0 0-1.87.34l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06A1.7 1.7 0 0 0 4.6 15a1.7 1.7 0 0 0-1.55-1H3a2 2 0 1 1 0-4h.09A1.7 1.7 0 0 0 4.6 9a1.7 1.7 0 0 0-.34-1.87l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06A1.7 1.7 0 0 0 9 4.6a1.7 1.7 0 0 0 1-1.55V3a2 2 0 1 1 4 0v.09c.24.72.84 1.32 1.55 1.51.62.16 1.29.02 1.87-.34l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06A1.7 1.7 0 0 0 19.4 9c.24.72.84 1.32 1.51 1.49H21a2 2 0 1 1 0 4h-.09c-.72.24-1.32.84-1.51 1.49Z")
    val chevronDown = listOf("m5 9 7 7 7-7")
    val chevronRight = listOf("m9 5 7 7-7 7")
    val chevronLeft = listOf("m15 5-7 7 7 7")
    val book = listOf("M5 5.5C6.8 5.1 8.6 5.6 10 7v11.6c-1.4-1.4-3.2-1.9-5-1.5Z", "M19 5.5c-1.8-.4-3.6.1-5 1.5v11.6c1.4-1.4 3.2-1.9 5-1.5Z", "M10 7c.6-.6 1.4-.6 2 0M10 18.6c.6-.6 1.4-.6 2 0")
    val heart = listOf("M19.5 12.6 12 20l-7.5-7.4A5 5 0 1 1 12 6.2a5 5 0 1 1 7.5 6.4Z")
    val heartFill = listOf("F M19.5 12.6 12 20l-7.5-7.4A5 5 0 1 1 12 6.2a5 5 0 1 1 7.5 6.4Z")
    val shuffle = listOf("M3 6.5h3.6L17 17.5h4", "m18.2 14.8 2.8 2.7-2.8 2.7", "M3 17.5h3.6l2.4-2.6", "M14.4 9.1 17 6.5h4", "m18.2 3.8 2.8 2.7-2.8 2.7")
    val repeat = listOf("m16.8 3.2 3.4 3.3-3.4 3.3", "M4 12.8v-.8A4.6 4.6 0 0 1 8.6 7.4h11.6", "m7.2 20.8-3.4-3.3 3.4-3.3", "M20 11.2v.8a4.6 4.6 0 0 1-4.6 4.6H3.8")
    val playFill = listOf("F M8 5.2v13.6c0 .8.9 1.3 1.6.9l10.2-6.8a1.05 1.05 0 0 0 0-1.8L9.6 4.3C8.9 3.9 8 4.4 8 5.2Z")
    val sun = listOf("C 12 12 4", "M12 2.5v2.4M12 19.1v2.4M2.5 12h2.4M19.1 12h2.4M5 5l1.7 1.7M17.3 17.3 19 19M19 5l-1.7 1.7M6.7 17.3 5 19")
    val photo = listOf("R 3.5 5 17 14 3", "C 9 10 1.6", "m4.5 17.5 4.8-4.3 3.4 3 3-2.6 4.3 3.9")
    val contrast = listOf("C 12 12 8.5", "F M12 3.5a8.5 8.5 0 0 1 0 17Z")
    val equalizer = listOf("M5 6v12M12 4v16M19 9v6", "C 5 10 1.8", "C 12 15 1.8", "C 19 7 1.8")
    val timer = listOf("C 12 13 7.5", "M12 9.5V13l2.6 1.8M9.5 3h5")
    val folder = listOf("M3 7a2 2 0 0 1 2-2h4l2 2h8a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2Z")
    val points = listOf("F M12 3.4a1.6 1.6 0 1 0 0 3.2 1.6 1.6 0 1 0 0-3.2ZM12 10.4a1.6 1.6 0 1 0 0 3.2 1.6 1.6 0 1 0 0-3.2ZM12 17.4a1.6 1.6 0 1 0 0 3.2 1.6 1.6 0 1 0 0-3.2Z")
    val check = listOf("m4.5 12.5 5 5 10-11")
    val plus = listOf("M12 5v14M5 12h14")
    val listPlay = listOf("M4 6h13M4 12h9M4 18h9", "m16.5 14.5 4.5 2.8-4.5 2.7Z")
    // Fila e opcoes da musica, mesmos caminhos da folha aprovada
    // na WebView: adicionar a fila, compartilhar e tocar agora.
    val queueAdd = listOf("M4 6h13M4 12h9M4 18h7", "M18 15v6M15 18h6")
    val share = listOf("C 6 12 2.6", "C 17.5 5.5 2.6", "C 17.5 18.5 2.6", "m8.4 10.8 6.7-3.9M8.4 13.2l6.7 3.9")
    val playNow = listOf("M8 5.4v13.2L18.6 12Z")
    val close = listOf("M6 6l12 12M18 6L6 18")
    // Pegada de arrastar: seis pontinhos em duas colunas.
    val grip = listOf(
        "F M8.6 5.2a1.5 1.5 0 1 0 0 3 1.5 1.5 0 1 0 0-3ZM15.4 5.2a1.5 1.5 0 1 0 0 3 1.5 1.5 0 1 0 0-3Z" +
            "M8.6 10.5a1.5 1.5 0 1 0 0 3 1.5 1.5 0 1 0 0-3ZM15.4 10.5a1.5 1.5 0 1 0 0 3 1.5 1.5 0 1 0 0-3Z" +
            "M8.6 15.8a1.5 1.5 0 1 0 0 3 1.5 1.5 0 1 0 0-3ZM15.4 15.8a1.5 1.5 0 1 0 0 3 1.5 1.5 0 1 0 0-3Z"
    )
}

@Composable
private fun LineIcon(
    paths: List<String>,
    color: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Float = 1.8f
) {
    val parsed = remember(paths) {
        paths.map { spec ->
            when {
                spec.startsWith("C ") || spec.startsWith("R ") -> null
                spec.startsWith("F ") -> PathParser().parsePathString(spec.drop(2)).toPath()
                else -> PathParser().parsePathString(spec).toPath()
            }
        }
    }
    Canvas(modifier = modifier) {
        val scale = size.minDimension / 24f
        val dx = (size.width - size.minDimension) / 2f
        val dy = (size.height - size.minDimension) / 2f
        // O traco ja vive no viewBox 24: dentro do transform ele e
        // strokeWidth puro, porque o transform escala o desenho inteiro.
        // Antes era strokeWidth * scale dentro do transform, escalado de
        // novo: em 23dp no Samsung o traco saia 2,5x mais grosso e todo
        // icone virava borrao, enquanto circulo e retangulo, desenhados
        // fora do transform, ficavam finos. Era o icone bugado da 0.3.3.
        val pathStroke = DrawStroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val shapeStroke = DrawStroke(width = strokeWidth * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
        paths.forEachIndexed { index, spec ->
            when {
                spec.startsWith("C ") -> {
                    val v = spec.drop(2).split(" ").map { it.toFloat() }
                    drawCircle(color, radius = v[2] * scale, center = Offset(dx + v[0] * scale, dy + v[1] * scale), style = shapeStroke)
                }
                spec.startsWith("R ") -> {
                    val v = spec.drop(2).split(" ").map { it.toFloat() }
                    drawRoundRect(
                        color,
                        topLeft = Offset(dx + v[0] * scale, dy + v[1] * scale),
                        size = androidx.compose.ui.geometry.Size(v[2] * scale, v[3] * scale),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(v[4] * scale, v[4] * scale),
                        style = shapeStroke
                    )
                }
                spec.startsWith("F ") -> {
                    val path = parsed[index] ?: return@forEachIndexed
                    withTransform({ translate(dx, dy); scale(scale, scale, pivot = Offset.Zero) }) { drawPath(path, color) }
                }
                else -> {
                    val path = parsed[index] ?: return@forEachIndexed
                    withTransform({ translate(dx, dy); scale(scale, scale, pivot = Offset.Zero) }) { drawPath(path, color, style = pathStroke) }
                }
            }
        }
    }
}

class MainActivity : ComponentActivity() {
    private var controllerFuture: ListenableFuture<MediaController>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Downloads antigos saem dos dados para o cache do Android,
        // uma unica vez. Renomear arquivo no mesmo aparelho e
        // instantaneo, nao segura a abertura.
        CacheStore.migrate(this)
        // Cache de imagens do Coil com teto proprio, no cache do
        // Android: sem isto ele crescia sem limite combinado.
        Coil.setImageLoader(
            ImageLoader.Builder(this)
                .diskCache {
                    DiskCache.Builder()
                        .directory(cacheDir.resolve("image_cache"))
                        .maxSizeBytes(24L * 1024 * 1024)
                        .build()
                }
                .build()
        )
        val token = SessionToken(this, ComponentName(this, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(this, token).buildAsync()
        setContent {
            MaterialTheme(
                typography = Typography().let { base ->
                    Typography(
                        displayLarge = base.displayLarge.copy(fontFamily = EmeryFont),
                        displayMedium = base.displayMedium.copy(fontFamily = EmeryFont),
                        displaySmall = base.displaySmall.copy(fontFamily = EmeryFont),
                        headlineLarge = base.headlineLarge.copy(fontFamily = EmeryFont),
                        headlineMedium = base.headlineMedium.copy(fontFamily = EmeryFont),
                        headlineSmall = base.headlineSmall.copy(fontFamily = EmeryFont),
                        titleLarge = base.titleLarge.copy(fontFamily = EmeryFont),
                        titleMedium = base.titleMedium.copy(fontFamily = EmeryFont),
                        titleSmall = base.titleSmall.copy(fontFamily = EmeryFont),
                        bodyLarge = base.bodyLarge.copy(fontFamily = EmeryFont),
                        bodyMedium = base.bodyMedium.copy(fontFamily = EmeryFont),
                        bodySmall = base.bodySmall.copy(fontFamily = EmeryFont),
                        labelLarge = base.labelLarge.copy(fontFamily = EmeryFont),
                        labelMedium = base.labelMedium.copy(fontFamily = EmeryFont),
                        labelSmall = base.labelSmall.copy(fontFamily = EmeryFont)
                    )
                },
                colorScheme = if (ThemeState.light) lightColorScheme(
                    background = ThemeState.colors.bg, surface = ThemeState.colors.bg2,
                    primary = Blue, onBackground = ThemeState.colors.text, onSurface = ThemeState.colors.text
                ) else darkColorScheme(
                    background = ThemeState.colors.bg, surface = ThemeState.colors.bg2,
                    primary = Blue, onBackground = ThemeState.colors.text, onSurface = ThemeState.colors.text
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize(), color = ThemeState.colors.bg) {
                    EmeryApp(controllerFuture)
                }
            }
        }
    }

    override fun onDestroy() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onDestroy()
    }
}

private enum class Tab(val label: String) {
    Inicio("Início"), Musicas("Músicas"), Albuns("Álbuns"),
    Artistas("Artistas"), Generos("Gêneros")
}

private sealed interface Detail {
    data class Artist(val name: String) : Detail
    data class Album(val key: String) : Detail
    data class Genre(val name: String) : Detail
    data object Settings : Detail
    data object LyricSources : Detail
    data object Favorites : Detail
    data class Playlist(val id: Long) : Detail
}

private data class UserPlaylist(val id: Long, val name: String, val songIds: List<Long>)

private class AppConfig {
    var theme by mutableStateOf("escuro")
    var photos by mutableStateOf(true)
    var lyrics by mutableStateOf(true)
    var contrast by mutableStateOf(false)
    var eqPreset by mutableStateOf("Plano")
    var eqBands by mutableStateOf(listOf(0, 0, 0, 0, 0))
    var timerMinutes by mutableIntStateOf(0)
    var timerEndOfSong by mutableStateOf(false)
    var timerEndsAt by mutableLongStateOf(0L)
    var lyricSources by mutableStateOf(Lyrics.defaultConfig())
}

@Composable
private fun EmeryApp(controllerFuture: ListenableFuture<MediaController>?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var controller by remember { mutableStateOf<MediaController?>(null) }
    var songs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var tab by remember { mutableStateOf(Tab.Inicio) }
    // Pilha de navegacao de verdade: artista -> album -> artista
    // volta um degrau de cada vez, nao fecha o aplicativo.
    var detailStack by remember { mutableStateOf<List<Detail>>(emptyList()) }
    val detail: Detail? = detailStack.lastOrNull()
    fun pushDetail(d: Detail) { detailStack = detailStack + d }
    fun popDetail() { detailStack = detailStack.dropLast(1) }
    fun clearDetail() { detailStack = emptyList() }
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var playerOpen by remember { mutableStateOf(false) }
    // Estado da galeria do reprodutor mora fora dele: minimizar e
    // voltar pelo mini na mesma musica continua a foto que estava
    // rolando, no mesmo ponto do movimento, sem voltar a primeira.
    val grooveGalleryState = remember { GrooveGalleryState() }
    var miniClosed by remember { mutableStateOf(false) }
    var playerDrag by remember { mutableStateOf(0f) }
    var lyricsOpen by remember { mutableStateOf(false) }
    val pb = remember { PlaybackState() }
    // Aviso em pilula: notice dispara, lastNotice guarda o texto
    // durante a saida, quando notice ja voltou a null.
    var notice by remember { mutableStateOf<String?>(null) }
    var lastNotice by remember { mutableStateOf("") }
    LaunchedEffect(notice) {
        if (notice != null) {
            lastNotice = notice!!
            delay(2300); notice = null
        }
    }
    LaunchedEffect(pb.currentId, pb.playing) { if (pb.playing) miniClosed = false }
    val prefs = remember { context.getSharedPreferences("emery", Context.MODE_PRIVATE) }
    var favorites by remember {
        mutableStateOf(prefs.getStringSet("favoritos", emptySet())?.mapNotNull { it.toLongOrNull() }?.toSet() ?: emptySet())
    }

    var playlists by remember {
        mutableStateOf<List<UserPlaylist>>(try {
            val arr = JSONArray(prefs.getString("playlists-v1", "[]") ?: "[]")
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val ids = o.optJSONArray("musicas") ?: JSONArray()
                UserPlaylist(o.getLong("id"), o.getString("nome"),
                    (0 until ids.length()).map { ids.getLong(it) })
            }
        } catch (_: Exception) { emptyList() })
    }
    var recents by remember {
        mutableStateOf<List<Long>>(prefs.getString("recentes-v1", "")?.split(",")
            ?.mapNotNull { it.toLongOrNull() } ?: emptyList())
    }
    var usingFolder by remember { mutableStateOf(prefs.getString("pasta", null) != null) }
    var pickerSong by remember { mutableStateOf<Song?>(null) }
    var optionsSong by remember { mutableStateOf<Song?>(null) }
    var queueOpen by remember { mutableStateOf(false) }
    // Fila na ordem fisica que o reprodutor segue e fila de origem,
    // a ordem da lista de onde ela nasceu. O aleatorio embaralha a
    // fisica de verdade: o aleatorio do Media3 sorteia uma ordem e
    // comeca no meio dela, entao as musicas antes do ponto de
    // partida na ordem sorteada nunca tocavam e a fila morria na
    // ultima posicao da lista mesmo com musicas sobrando.
    var queueSongs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var queueSource by remember { mutableStateOf<List<Song>>(emptyList()) }
    var createForSong by remember { mutableStateOf<Song?>(null) }
    var creatingPlaylist by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<UserPlaylist?>(null) }
    var deleteTarget by remember { mutableStateOf<UserPlaylist?>(null) }
    fun savePlaylists() {
        val arr = JSONArray()
        playlists.forEach { pl ->
            arr.put(JSONObject().put("id", pl.id).put("nome", pl.name)
                .put("musicas", JSONArray(pl.songIds)))
        }
        prefs.edit().putString("playlists-v1", arr.toString()).apply()
    }
    fun addToPlaylist(pl: UserPlaylist, song: Song) {
        if (song.id in pl.songIds) return
        playlists = playlists.map { if (it.id == pl.id) it.copy(songIds = it.songIds + song.id) else it }
        savePlaylists()
    }

    // Voltar do Android na ordem certa: folha, letra, reprodutor,
    // busca, pagina de detalhe, aba inicial. So fecha o aplicativo
    // na tela inicial sem nada aberto.
    BackHandler(
        enabled = pickerSong != null || optionsSong != null || queueOpen ||
            creatingPlaylist || renameTarget != null ||
            deleteTarget != null || lyricsOpen || playerOpen || searchOpen ||
            detailStack.isNotEmpty() || tab != Tab.Inicio
    ) {
        when {
            pickerSong != null -> pickerSong = null
            optionsSong != null -> optionsSong = null
            queueOpen -> queueOpen = false
            creatingPlaylist -> { creatingPlaylist = false; createForSong = null }
            renameTarget != null -> renameTarget = null
            deleteTarget != null -> deleteTarget = null
            lyricsOpen -> lyricsOpen = false
            playerOpen -> { playerOpen = false; playerDrag = 0f }
            // Pagina aberta a partir da busca volta para a busca, com o
            // texto mantido. Fechar a busca vem depois do detalhe.
            detailStack.isNotEmpty() -> popDetail()
            searchOpen -> { searchOpen = false; query = "" }
            tab != Tab.Inicio -> tab = Tab.Inicio
        }
    }

    val config = remember {
        AppConfig().apply {
            theme = prefs.getString("tema", "escuro") ?: "escuro"
            photos = prefs.getBoolean("fotosFundo", true)
            lyrics = prefs.getBoolean("letras", true)
            contrast = prefs.getBoolean("contrasteLetra", false)
            eqPreset = prefs.getString("eqPreset", "Plano") ?: "Plano"
            eqBands = (prefs.getString("eqBandas", null)?.split(",")?.mapNotNull { it.toIntOrNull() }
                ?.takeIf { it.size == 5 }) ?: listOf(0, 0, 0, 0, 0)
            // Padrao antigo gravado sem o usuario mexer vira Plano
            // uma vez. Depois disso a escolha dele fica.
            if (!prefs.getBoolean("eq-padrao-plano-v1", false)) {
                if (eqPreset == "Personalizado" && eqBands == listOf(4, 2, 0, 1, 3)) {
                    eqPreset = "Plano"
                    eqBands = listOf(0, 0, 0, 0, 0)
                    prefs.edit().putString("eqPreset", eqPreset)
                        .putString("eqBandas", eqBands.joinToString(",")).apply()
                }
                prefs.edit().putBoolean("eq-padrao-plano-v1", true).apply()
            }
            timerMinutes = prefs.getInt("timer-minutos", 0)
            timerEndOfSong = prefs.getBoolean("timer-fim-musica", false)
            timerEndsAt = prefs.getLong("timer-termina-em", 0)
            lyricSources = Lyrics.loadConfig(prefs.getString("fontes-letra-v1", null))
        }
    }
    fun saveConfig() {
        prefs.edit()
            .putString("tema", config.theme)
            .putBoolean("fotosFundo", config.photos)
            .putBoolean("letras", config.lyrics)
            .putBoolean("contrasteLetra", config.contrast)
            .putString("eqPreset", config.eqPreset)
            .putString("eqBandas", config.eqBands.joinToString(","))
            .putInt("timer-minutos", config.timerMinutes)
            .putBoolean("timer-fim-musica", config.timerEndOfSong)
            .putLong("timer-termina-em", config.timerEndsAt)
            .putString("fontes-letra-v1", Lyrics.saveConfig(config.lyricSources))
            .apply()
    }
    val systemDark = isSystemInDarkTheme()
    var themeInitialized by remember { mutableStateOf(false) }
    LaunchedEffect(config.theme, systemDark) {
        val light = config.theme == "claro" || (config.theme == "sistema" && !systemDark)
        val target = if (light) LightColors else DarkColors
        ThemeState.light = light
        if (!themeInitialized) {
            ThemeState.colors = target
            themeInitialized = true
        } else {
            // Troca de tema com transicao suave de cor, sem corte seco.
            val from = ThemeState.colors
            Animatable(0f).animateTo(1f, tween(560)) {
                ThemeState.colors = lerpColors(from, target, value)
            }
        }
    }
    // Timer de sono mora no PlaybackService, gravado nas preferencias
    // pelo saveConfig: na tela ele parava com a tela apagada.
    // Recentes tambem sao gravados no servico. A tela so escuta as
    // preferencias e reflete o que o servico gravou em segundo plano.
    DisposableEffect(prefs) {
        val listener = android.content.SharedPreferences
            .OnSharedPreferenceChangeListener { _, key ->
                when (key) {
                    "recentes-v1" -> recents =
                        prefs.getString("recentes-v1", "")?.split(",")
                            ?.mapNotNull { it.toLongOrNull() } ?: emptyList()
                    "timer-minutos" ->
                        config.timerMinutes = prefs.getInt("timer-minutos", 0)
                    "timer-fim-musica" ->
                        config.timerEndOfSong = prefs.getBoolean("timer-fim-musica", false)
                    "timer-termina-em" ->
                        config.timerEndsAt = prefs.getLong("timer-termina-em", 0)
                }
            }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    fun toggleFavorite(song: Song) {
        favorites = if (song.id in favorites) favorites - song.id else favorites + song.id
        prefs.edit().putStringSet("favoritos", favorites.map { it.toString() }.toSet()).apply()
    }

    suspend fun loadLibrary() {
        loading = true
        val folder = prefs.getString("pasta", null)
        val loaded = withContext(Dispatchers.IO) {
            if (folder != null) {
                val fromFolder = Library.loadFromFolder(context, Uri.parse(folder))
                if (fromFolder.isNotEmpty()) fromFolder else Library.loadFromMediaStore(context)
            } else {
                Library.loadFromMediaStore(context)
            }
        }
        songs = loaded
        loading = false
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { scope.launch { loadLibrary() } }

    val folderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            prefs.edit().putString("pasta", uri.toString()).apply()
            usingFolder = true
            scope.launch { loadLibrary() }
        }
    }

    LaunchedEffect(Unit) {
        val needed = mutableListOf<String>()
        val audioPermission = if (Build.VERSION.SDK_INT >= 33) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        if (ContextCompat.checkSelfPermission(context, audioPermission) != PackageManager.PERMISSION_GRANTED) {
            needed += audioPermission
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            needed += Manifest.permission.POST_NOTIFICATIONS
        }
        if (needed.isNotEmpty() && prefs.getString("pasta", null) == null) {
            prefs.edit().putBoolean("permissao-pedida", true).apply()
            permissionLauncher.launch(needed.toTypedArray())
        } else {
            loadLibrary()
        }
    }

    // Tentar de novo pede a permissao de verdade. Negada em
    // definitivo, abre as configuracoes do aplicativo.
    fun retryLibrary() {
        val audioPermission = if (Build.VERSION.SDK_INT >= 33) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        val activity = context as? Activity
        when {
            ContextCompat.checkSelfPermission(context, audioPermission) ==
                PackageManager.PERMISSION_GRANTED ->
                scope.launch { loadLibrary() }
            prefs.getBoolean("permissao-pedida", false) && activity != null &&
                !activity.shouldShowRequestPermissionRationale(audioPermission) -> {
                try {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        )
                    )
                } catch (_: Exception) {}
            }
            else -> {
                prefs.edit().putBoolean("permissao-pedida", true).apply()
                permissionLauncher.launch(arrayOf(audioPermission))
            }
        }
    }

    // Volta do modo pasta para todas as musicas do aparelho.
    fun useAllSongs() {
        prefs.edit().remove("pasta").apply()
        usingFolder = false
        val audioPermission = if (Build.VERSION.SDK_INT >= 33) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        if (ContextCompat.checkSelfPermission(context, audioPermission) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            prefs.edit().putBoolean("permissao-pedida", true).apply()
            permissionLauncher.launch(arrayOf(audioPermission))
        } else {
            scope.launch { loadLibrary() }
        }
    }

    // Play no fim da fila recomeca do inicio em vez de nao fazer nada.
    fun togglePlay() {
        val c = controller ?: return
        if (pb.playing) {
            c.pause()
        } else {
            if (c.playbackState == Player.STATE_ENDED) c.seekTo(0, 0)
            c.play()
        }
    }

    DisposableEffect(controllerFuture) {
        val future = controllerFuture
        val listener = object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                pb.currentId = mediaItem?.mediaId?.toLongOrNull() ?: Long.MIN_VALUE
                pb.positionMs = 0
            }
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                pb.playing = isPlaying
                if (!isPlaying) controller?.let { c ->
                    prefs.edit()
                        .putLong("retomar-posicao", c.currentPosition.coerceAtLeast(0))
                        .putLong("retomar-musica", pb.currentId)
                        .apply()
                }
            }
            override fun onRepeatModeChanged(mode: Int) { pb.repeat = mode }
        }
        future?.addListener({
            try {
                val c = future.get()
                controller = c
                c.addListener(listener)
                pb.currentId = c.currentMediaItem?.mediaId?.toLongOrNull() ?: Long.MIN_VALUE
                pb.playing = c.isPlaying
                pb.repeat = c.repeatMode
            } catch (_: Exception) {}
        }, ContextCompat.getMainExecutor(context))
        onDispose { controller?.removeListener(listener) }
    }

    LaunchedEffect(playerOpen) {
        var ticks = 0
        while (true) {
            controller?.let {
                if (it.isPlaying || playerOpen) {
                    pb.positionMs = it.currentPosition.coerceAtLeast(0)
                    pb.durationMs = it.duration.takeIf { d -> d > 0 } ?: 0
                }
                // Retomar onde parou: posicao guardada a cada poucos
                // segundos e ao pausar, para fechar o app nao perder.
                if (++ticks % 10 == 0 && pb.currentId != Long.MIN_VALUE) {
                    prefs.edit()
                        .putLong("retomar-posicao", it.currentPosition.coerceAtLeast(0))
                        .putLong("retomar-musica", pb.currentId)
                        .putBoolean("retomar-aleatorio", pb.shuffle)
                        .putInt("retomar-repetir", pb.repeat)
                        .apply()
                }
            }
            delay(if (playerOpen) 100 else 500)
        }
    }

    fun mediaItemOf(song: Song): MediaItem = MediaItem.Builder()
        .setMediaId(song.id.toString())
        .setUri(song.uri)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(song.title)
                .setArtist(song.artist)
                .setAlbumTitle(song.album)
                .setArtworkUri(song.albumArtUri)
                .build()
        )
        .build()

    fun persistQueue() {
        prefs.edit()
            .putString("retomar-fila", queueSongs.joinToString(",") { it.id.toString() })
            .putString("retomar-fila-origem", queueSource.joinToString(",") { it.id.toString() })
            .putBoolean("retomar-aleatorio", pb.shuffle)
            .apply()
    }

    // shuffleStart nulo e toque numa faixa: mantem o aleatorio como
    // esta. Tocar passa false, Aleatorio passa true. No aleatorio a
    // fila fisica nasce embaralhada com a musica escolhida primeiro
    // e todas as outras depois, sem repetir ate esgotar: fim
    // natural e pulo manual rodam a fila inteira, de artista, album,
    // playlist, genero e musicas, sem morrer na ultima posicao da
    // lista. Repetir fila volta ao inicio da ordem embaralhada e
    // repetir uma continua no Media3, intactos.
    fun playQueue(queue: List<Song>, start: Song, shuffleStart: Boolean? = null) {
        val c = controller ?: return
        val shuffle = shuffleStart ?: pb.shuffle
        val source = queue.distinctBy { it.id }
        val physical = if (shuffle) {
            listOf(start) + source.filter { it.id != start.id }.shuffled()
        } else source
        // Montar a fila de 2.000 musicas fora da thread principal:
        // tocar numa musica travava a tela ate a fila ficar pronta.
        scope.launch {
            val items = withContext(Dispatchers.Default) { physical.map { mediaItemOf(it) } }
            val index = physical.indexOfFirst { it.id == start.id }.coerceAtLeast(0)
            queueSongs = physical
            queueSource = source
            pb.shuffle = shuffle
            prefs.edit()
                .putLong("retomar-musica", start.id)
                .putLong("retomar-posicao", 0)
                .apply()
            persistQueue()
            // O aleatorio e da fila fisica, nao do Media3.
            c.shuffleModeEnabled = false
            c.setMediaItems(items, index, 0)
            c.prepare()
            c.play()
            pb.currentId = start.id
            miniClosed = false
        }
    }

    // Ligar o aleatorio embaralha so o que vem depois da atual, sem
    // mexer no historico nem interromper a musica. Desligar volta a
    // ordem de origem, com a atual na posicao dela e o resto da
    // lista depois. Fila grande reconstroi de uma vez na mesma
    // posicao, em vez de centenas de movimentos um a um.
    fun toggleShuffle() {
        val c = controller
        val turningOn = !pb.shuffle
        pb.shuffle = turningOn
        if (c == null || queueSongs.isEmpty()) { persistQueue(); return }
        val currentIndex = queueSongs.indexOfFirst { it.id == pb.currentId }
        if (currentIndex < 0) { persistQueue(); return }
        val current = queueSongs[currentIndex]
        val newPhysical = if (turningOn) {
            queueSongs.take(currentIndex + 1) +
                queueSongs.drop(currentIndex + 1).shuffled()
        } else {
            val inQueue = queueSongs.map { it.id }.toSet()
            val restored = queueSource.filter { it.id in inQueue }
            val missing = queueSongs.filter { song -> restored.none { it.id == song.id } }
            restored + missing
        }
        val newIndex = newPhysical.indexOfFirst { it.id == current.id }
            .coerceAtLeast(0)
        if (newPhysical.map { it.id } == queueSongs.map { it.id }) {
            persistQueue(); return
        }
        val oldOrder = queueSongs.map { it.id }
        queueSongs = newPhysical
        persistQueue()
        val upcoming = newPhysical.size - currentIndex - 1
        if (upcoming in 1..120 && turningOn) {
            // Movimentos um a um nao interrompem a reproducao.
            val order = oldOrder.toMutableList()
            for (target in currentIndex + 1 until newPhysical.size) {
                val from = order.indexOf(newPhysical[target].id)
                if (from >= 0 && from != target) {
                    c.moveMediaItem(from, target)
                    order.removeAt(from)
                    order.add(target, newPhysical[target].id)
                }
            }
        } else if (newPhysical.size > 1) {
            val wasPlaying = c.isPlaying
            val position = c.currentPosition.coerceAtLeast(0)
            scope.launch {
                val items = withContext(Dispatchers.Default) {
                    newPhysical.map { mediaItemOf(it) }
                }
                c.shuffleModeEnabled = false
                c.setMediaItems(items, newIndex, position)
                c.prepare()
                if (wasPlaying) c.play() else c.pause()
            }
        }
    }

    // Tocar a seguir e adicionar a fila, como na folha aprovada da
    // WebView e nos players de referencia: sem duplicar, a musica
    // sai de onde estava na fila e entra no lugar pedido. A origem
    // acompanha, para desligar o aleatorio nao perder a escolha.
    fun queueInsert(song: Song, next: Boolean, announce: Boolean = true) {
        val c = controller
        if (c == null || queueSongs.isEmpty() || pb.currentId == Long.MIN_VALUE) {
            playQueue(listOf(song), song, false)
            return
        }
        if (song.id == pb.currentId) { notice = "Já está tocando"; return }
        val physical = queueSongs.toMutableList()
        val source = queueSource.toMutableList()
        val existing = physical.indexOfFirst { it.id == song.id }
        if (existing >= 0) {
            c.removeMediaItem(existing)
            physical.removeAt(existing)
        }
        source.removeAll { it.id == song.id }
        val currentIndex = physical.indexOfFirst { it.id == pb.currentId }
        val insertAt = if (next) currentIndex + 1 else physical.size
        c.addMediaItem(insertAt, mediaItemOf(song))
        physical.add(insertAt, song)
        val sourceCurrent = source.indexOfFirst { it.id == pb.currentId }
        source.add(if (next) sourceCurrent + 1 else source.size, song)
        queueSongs = physical
        queueSource = source
        persistQueue()
        if (announce) notice = if (next) "Tocará a seguir" else "Adicionada à fila"
    }

    fun playNow(song: Song) {
        val c = controller
        val index = queueSongs.indexOfFirst { it.id == song.id }
        when {
            c == null || queueSongs.isEmpty() ->
                playQueue(listOf(song), song, false)
            index >= 0 -> {
                c.seekTo(index, 0)
                c.play()
                pb.currentId = song.id
                miniClosed = false
            }
            else -> {
                // Fora da fila: entra a seguir e pula para ela, a
                // fila continua depois sem ser trocada.
                queueInsert(song, next = true, announce = false)
                val inserted = queueSongs.indexOfFirst { it.id == song.id }
                if (inserted >= 0) {
                    c.seekTo(inserted, 0)
                    c.play()
                    pb.currentId = song.id
                    miniClosed = false
                }
            }
        }
    }

    fun removeFromQueue(song: Song) {
        val c = controller ?: return
        val index = queueSongs.indexOfFirst { it.id == song.id }
        if (index < 0 || song.id == pb.currentId) return
        c.removeMediaItem(index)
        queueSongs = queueSongs.filter { it.id != song.id }
        queueSource = queueSource.filter { it.id != song.id }
        persistQueue()
        notice = "Removida da fila"
    }

    fun clearUpcoming() {
        val c = controller ?: return
        val currentIndex = queueSongs.indexOfFirst { it.id == pb.currentId }
        if (currentIndex < 0 || currentIndex >= queueSongs.lastIndex) return
        c.removeMediaItems(currentIndex + 1, queueSongs.size)
        queueSongs = queueSongs.take(currentIndex + 1)
        val kept = queueSongs.map { it.id }.toSet()
        queueSource = queueSource.filter { it.id in kept }
        persistQueue()
        notice = "Fila limpa"
    }

    fun moveInQueue(from: Int, to: Int) {
        val c = controller ?: return
        if (from !in queueSongs.indices || to !in queueSongs.indices) return
        c.moveMediaItem(from, to)
        val physical = queueSongs.toMutableList()
        val song = physical.removeAt(from)
        physical.add(to, song)
        queueSongs = physical
        persistQueue()
    }

    // Restaurar ao reabrir: fila, musica, posicao, aleatorio e
    // repetir, com o mini player pronto para tocar, sem tocar sozinho.
    var restored by remember { mutableStateOf(false) }
    LaunchedEffect(controller, songs) {
        val c = controller ?: return@LaunchedEffect
        if (restored || songs.isEmpty()) return@LaunchedEffect
        restored = true
        val songsById = songs.associateBy { it.id }
        val sourceIds = prefs.getString("retomar-fila-origem", null)?.split(",")
            ?.mapNotNull { it.toLongOrNull() }
        pb.shuffle = prefs.getBoolean("retomar-aleatorio", false)
        if (c.currentMediaItem != null) {
            // Servico seguiu tocando com a tela recriada: a fila vem
            // da linha do tempo do reprodutor, nao recomeca.
            val timeline = (0 until c.mediaItemCount).mapNotNull { i ->
                c.getMediaItemAt(i).mediaId.toLongOrNull()?.let { songsById[it] }
            }
            if (timeline.isNotEmpty()) {
                queueSongs = timeline
                queueSource = sourceIds?.mapNotNull { songsById[it] }
                    ?.takeIf { it.isNotEmpty() } ?: timeline
            }
            return@LaunchedEffect
        }
        val queueIds = prefs.getString("retomar-fila", "")?.split(",")
            ?.mapNotNull { it.toLongOrNull() } ?: emptyList()
        // Indice por id: varrer a biblioteca inteira para cada id da
        // fila, dos recentes e das playlists era quadratico.
        val savedQueue = queueIds.mapNotNull { id -> songsById[id] }
        val startId = prefs.getLong("retomar-musica", Long.MIN_VALUE)
        val start = savedQueue.firstOrNull { it.id == startId } ?: return@LaunchedEffect
        // Fila guardada antes da 0.3.39 era a ordem de origem com o
        // aleatorio do Media3: sem origem guardada e com aleatorio
        // ligado, embaralha o resto a partir da atual, para a fila
        // restaurada nao morrer na ultima posicao.
        val queue = if (sourceIds == null && pb.shuffle) {
            listOf(start) + savedQueue.filter { it.id != start.id }.shuffled()
        } else savedQueue
        val items = withContext(Dispatchers.Default) { queue.map { mediaItemOf(it) } }
        c.shuffleModeEnabled = false
        c.repeatMode = prefs.getInt("retomar-repetir", Player.REPEAT_MODE_OFF)
        c.setMediaItems(
            items, queue.indexOfFirst { it.id == start.id }.coerceAtLeast(0),
            prefs.getLong("retomar-posicao", 0)
        )
        c.prepare()
        c.pause()
        queueSongs = queue
        queueSource = sourceIds?.mapNotNull { songsById[it] }
            ?.takeIf { it.isNotEmpty() } ?: savedQueue
        pb.currentId = start.id
        pb.positionMs = prefs.getLong("retomar-posicao", 0)
        pb.durationMs = start.durationMs
        pb.repeat = c.repeatMode
        miniClosed = false
    }

    val currentSong = remember(songs, pb.currentId) { songs.firstOrNull { it.id == pb.currentId } }
    // Identidade local para conferir a foto do artista contra a
    // discografia da biblioteca, nao so pelo nome.
    val playerIdentity = remember(songs, currentSong?.artist) {
        currentSong?.let { artistIdentity(it.artist, songs) }
            ?: ArtistIdentity(emptyList(), emptyList(), emptyList())
    }
    // Tocadas recentemente sao gravadas no servico, em
    // onMediaItemTransition, inclusive com a tela apagada.
    val recentSongs = remember(songs, recents) {
        val songsById = songs.associateBy { it.id }
        recents.mapNotNull { id -> songsById[id] }
    }
    // Fechar o card limpa o destaque: sem mini player, nenhuma musica
    // fica iluminada como se ainda estivesse reproduzindo.
    val highlightId = if (miniClosed) Long.MIN_VALUE else pb.currentId

    // Tinta do album tocando: extrai fora da thread principal, guarda em
    // cache por album e anima a troca de cor do app inteiro. Fechar o
    // card volta a cor aprovada, como o destaque da musica.
    val tintSong = if (miniClosed) null else currentSong
    var rawTint by remember { mutableStateOf<Color?>(null) }
    LaunchedEffect(tintSong?.albumKey) {
        rawTint = tintSong?.let { song ->
            withContext(Dispatchers.IO) { extractAlbumColor(context, song) }
        }
    }
    val targetAccent = adjustedTint(if (tintSong == null) null else rawTint, ThemeState.light, deep = false)
    val targetDeep = adjustedTint(if (tintSong == null) null else rawTint, ThemeState.light, deep = true)
    LaunchedEffect(targetAccent, targetDeep) {
        TintState.active = tintSong != null && rawTint != null
        val fromAccent = TintState.accent
        val fromDeep = TintState.deep
        Animatable(0f).animateTo(1f, tween(720)) {
            TintState.accent = lerp(fromAccent, targetAccent, value)
            TintState.deep = lerp(fromDeep, targetDeep, value)
        }
    }

    // Busca por secoes da previa aprovada: artista primeiro, para ir
    // direto a pagina dele, depois albuns e musicas. Ranking de nome
    // exato primeiro, sem acento e sem caixa.
    val searchData = remember(songs, query, searchOpen) {
        if (!searchOpen || query.isBlank()) SearchData(emptyList(), emptyList(), emptyList())
        else buildSearch(songs, query)
    }
    val totalDuration = remember(songs) { formatTotalDuration(songs.sumOf { it.durationMs }) }
    // Titulo e contagem fixos de cada aba, desenhados no cabecalho
    // acima do veu. Busca, configuracoes e detalhes com voltar
    // proprio nao tem titulo fixo: o comportamento deles nao muda.
    val albumCount = remember(songs) { songs.distinctBy { it.albumKey }.size }
    val artistCount = remember(songs) { songs.distinctBy { it.artist }.size }
    val genreCount = remember(songs) { songs.distinctBy { it.genre }.size }
    val fixedTitle: FixedTabTitle? = when {
        loading || songs.isEmpty() || searchOpen -> null
        detail is Detail.Favorites ->
            FixedTabTitle("Favoritas", "${favorites.size} músicas")
        detail != null -> null
        else -> when (tab) {
            Tab.Inicio -> FixedTabTitle(
                when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
                    in 0..5 -> "Boa madrugada"
                    in 6..11 -> "Bom dia"
                    in 12..17 -> "Boa tarde"
                    else -> "Boa noite"
                }, null, greeting = true
            )
            Tab.Musicas -> FixedTabTitle("Músicas", "${songs.size} músicas · $totalDuration")
            Tab.Albuns -> FixedTabTitle("Álbuns", "$albumCount álbuns")
            Tab.Artistas -> FixedTabTitle("Artistas", "$artistCount artistas")
            Tab.Generos -> FixedTabTitle("Gêneros", "$genreCount gêneros · ${songs.size} músicas")
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(ThemeState.colors.bg)) {
        // Brilho tingido no topo, como na previa aprovada. Uma camada so:
        // duas radiais em tela cheia custavam desenho a cada rolagem.
        Box(modifier = Modifier.fillMaxWidth().height(420.dp)) {
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.radialGradient(
                        colors = listOf(TintState.deep.copy(alpha = if (ThemeState.light) 0.30f else 0.46f), Color.Transparent),
                        center = Offset(980f, -60f), radius = 780f
                    )
                )
            )
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.radialGradient(
                        colors = listOf(TintState.accent.copy(alpha = if (ThemeState.light) 0.16f else 0.22f), Color.Transparent),
                        center = Offset(40f, -90f), radius = 640f
                    )
                )
            )
        }
        // Veu da cor do album descendo pela tela, sem competir com o texto.
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to TintState.deep.copy(alpha = if (ThemeState.light) 0.10f else 0.16f),
                    0.42f to TintState.deep.copy(alpha = if (ThemeState.light) 0.04f else 0.06f),
                    0.75f to Color.Transparent
                )
            )
        )
        // Conteudo rola por baixo do cabecalho e da barra, como no aprovado.
        val screenKey = "${tab.name}|${detail?.toString() ?: ""}|$searchOpen"
        val screenEnter = remember(screenKey) { Animatable(0f) }
        LaunchedEffect(screenKey) {
            screenEnter.animateTo(1f, spring(dampingRatio = 0.86f, stiffness = 300f))
        }
        // Respiro do topo: o conteudo comeca abaixo do cabecalho com
        // margem harmonica, sem colar o titulo no logotipo. Embaixo, o
        // respiro acompanha o mini player: sem card, o conteudo flui
        // ate a barra, sem faixa vazia onde o card ficava.
        val topPad by animateDpAsState(
            targetValue = when {
                detail is Detail.Artist || detail is Detail.Album -> 0.dp
                searchOpen -> 156.dp
                else -> 104.dp
            },
            animationSpec = spring(dampingRatio = 0.9f, stiffness = 320f), label = "respiro-topo"
        )
        val bottomPad by animateDpAsState(
            targetValue = if (currentSong != null && !miniClosed) 156.dp else 82.dp,
            animationSpec = spring(dampingRatio = 0.9f, stiffness = 320f), label = "respiro-base"
        )
        val fixedBlock by animateDpAsState(
            targetValue = when {
                fixedTitle == null -> 0.dp
                fixedTitle.greeting -> FixedGreetingBlock
                else -> FixedTitleBlock
            },
            animationSpec = spring(dampingRatio = 0.9f, stiffness = 320f), label = "respiro-titulo"
        )
        LayoutState.topPad = topPad
        LayoutState.bottomPad = bottomPad
        LayoutState.fixedBlock = fixedBlock
        // Sem padding no conteiner: padding recortava a lista com corte
        // seco em cima e embaixo, e sobrava faixa branca acima da barra.
        // Agora o conteudo rola por baixo do cabecalho e da barra, com
        // respiro dentro das listas e desvanecimento nas bordas.
        Box(
            modifier = Modifier.fillMaxSize().graphicsLayer {
                alpha = screenEnter.value
                translationY = (1f - screenEnter.value) * 26f
            }
        ) {
            when {
                loading -> LoadingScreen()
                songs.isEmpty() -> EmptyLibrary(
                    onRetry = { retryLibrary() },
                    onFolder = { folderLauncher.launch(null) }
                )
                detail is Detail.Settings -> SettingsScreen(
                        config = config,
                        onChanged = { saveConfig() },
                    onBack = { popDetail() },
                    onFolder = { folderLauncher.launch(null) },
                    usingFolder = usingFolder,
                    onUseAll = { useAllSongs() },
                    songCount = songs.size,
                    onLyricSources = { pushDetail(Detail.LyricSources) }
                )
                detail is Detail.LyricSources -> LyricSourcesScreen(
                    config = config,
                    onChanged = { saveConfig() },
                    onBack = { popDetail() }
                )
                detail is Detail.Favorites -> SongList(
                    title = "Favoritas",
                    subtitle = "${favorites.size} músicas",
                    songs = songs.filter { it.id in favorites },
                    currentId = highlightId,
                    favorites = favorites,
                    onFavorite = { toggleFavorite(it) },
                    onPlay = { song -> playQueue(songs.filter { it.id in favorites }, song) },
                    onMore = { optionsSong = it }
                )
                detail is Detail.Playlist -> {
                    val pl = playlists.firstOrNull { it.id == (detail as Detail.Playlist).id }
                    if (pl == null) {
                        LaunchedEffect(Unit) { popDetail() }
                    } else {
                        PlaylistScreen(
                            playlist = pl,
                            songs = songs,
                            currentId = highlightId,
                            onBack = { popDetail() },
                            onPlay = { queue, song, sh -> playQueue(queue, song, sh) },
                            onMore = { optionsSong = it },
                            onRemove = { song ->
                                playlists = playlists.map {
                                    if (it.id == pl.id) it.copy(songIds = it.songIds - song.id) else it
                                }
                                savePlaylists()
                            },
                            onRename = { renameTarget = pl },
                            onDelete = { deleteTarget = pl }
                        )
                    }
                }
                detail is Detail.Artist -> ArtistScreen(
                    name = (detail as Detail.Artist).name,
                    songs = songs,
                    currentId = highlightId,
                    favorites = favorites,
                    onFavorite = { toggleFavorite(it) },
                    onBack = { popDetail() },
                    onPlay = { queue, song, sh -> playQueue(queue, song, sh) },
                    onAlbum = { pushDetail(Detail.Album(it)) },
                    onMore = { optionsSong = it }
                )
                detail is Detail.Album -> AlbumScreen(
                    albumKey = (detail as Detail.Album).key,
                    songs = songs,
                    currentId = highlightId,
                    onBack = { popDetail() },
                    onPlay = { queue, song, sh -> playQueue(queue, song, sh) },
                    onArtist = { pushDetail(Detail.Artist(it)) },
                    onMore = { optionsSong = it }
                )
                detail is Detail.Genre -> GenreScreen(
                    name = (detail as Detail.Genre).name,
                    songs = songs,
                    currentId = highlightId,
                    favorites = favorites,
                    onFavorite = { toggleFavorite(it) },
                    onBack = { popDetail() },
                    onPlay = { queue, song, sh -> playQueue(queue, song, sh) },
                    onMore = { optionsSong = it }
                )
                searchOpen && query.isNotBlank() -> SearchScreen(
                    query = query,
                    data = searchData,
                    songs = songs,
                    currentId = highlightId,
                    favorites = favorites,
                    onFavorite = { toggleFavorite(it) },
                    onArtist = { pushDetail(Detail.Artist(it)) },
                    onAlbum = { pushDetail(Detail.Album(it)) },
                    onPlay = { song -> playQueue(searchData.songs, song) },
                    onMore = { optionsSong = it }
                )
                else -> when (tab) {
                    Tab.Inicio -> HomeScreen(
                        songs = songs,
                        favorites = favorites,
                        currentId = highlightId,
                        onPlay = { queue, song, sh -> playQueue(queue, song, sh) },
                        onAlbum = { pushDetail(Detail.Album(it)) },
                        onArtist = { pushDetail(Detail.Artist(it)) },
                        onFavorite = { toggleFavorite(it) },
                        onSeeAll = { tab = it },
                        onFavorites = { pushDetail(Detail.Favorites) },
                        recents = recentSongs,
                        playlists = playlists,
                        onPlaylist = { pushDetail(Detail.Playlist(it)) },
                        onNewPlaylist = { createForSong = null; creatingPlaylist = true },
                        onMore = { optionsSong = it }
                    )
                    Tab.Musicas -> SongList(
                        title = "Músicas",
                        subtitle = "${songs.size} músicas · $totalDuration",
                        songs = songs,
                        currentId = highlightId,
                        favorites = favorites,
                        onFavorite = { toggleFavorite(it) },
                        onPlay = { song -> playQueue(songs, song) },
                        onPlayAll = { playQueue(songs, songs.first(), false) },
                        onShuffle = { playQueue(songs, songs.random(), true) },
                        onMore = { optionsSong = it }
                    )
                    Tab.Albuns -> AlbumsScreen(songs) { pushDetail(Detail.Album(it)) }
                    Tab.Artistas -> ArtistsScreen(songs) { pushDetail(Detail.Artist(it)) }
                    Tab.Generos -> GenresScreen(songs) { pushDetail(Detail.Genre(it)) }
                }
            }
        }
        if (detail !is Detail.Artist && detail !is Detail.Album) {
            // Veu unico do topo, nos dois temas: quase opaco so na zona
            // da marca e desvanecendo logo abaixo do cabecalho. A cauda
            // longa anterior descia 72dp alem do respiro e apagava o
            // titulo recem-nascido, Boa noite e os titulos das abas,
            // mesmo sem rolar. Agora o titulo nasce legivel e so
            // desvanece quando rola por baixo do cabecalho.
            val scrimBase = lerp(
                ThemeState.colors.bg, TintState.deep,
                if (ThemeState.light) 0.10f else 0.18f
            )
            Box(
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth()
                    .height(topPad + 16.dp)
                    .background(
                        Brush.verticalGradient(
                            0f to scrimBase.copy(alpha = 0.98f),
                            0.66f to scrimBase.copy(alpha = 0.96f),
                            0.78f to scrimBase.copy(alpha = 0.66f),
                            0.88f to scrimBase.copy(alpha = 0.26f),
                            0.96f to scrimBase.copy(alpha = 0.05f),
                            1f to Color.Transparent
                        )
                    )
            )
            // Veu longo da previa aprovada: 250dp derretendo, opaco na
            // zona da marca e sumindo embaixo, so materializa ao rolar.
            // Em repouso nao existe, a primeira fileira nasce inteira.
            if (LayoutState.topVeil > 0f) {
                val veilAlpha = LayoutState.topVeil
                // Com titulo fixo, o veu fica opaco ate abaixo da
                // contagem e derrete nos 120dp seguintes, para o
                // titulo ficar legivel e o cartao nao passar legivel
                // atras dele nem cortar seco. Sem titulo fixo, o veu
                // de 250dp da previa aprovada fica como estava.
                val veilHeight = if (fixedTitle != null) 320.dp else 250.dp
                val veilStops = if (fixedTitle != null) arrayOf(
                    0f to scrimBase.copy(alpha = veilAlpha),
                    0.55f to scrimBase.copy(alpha = 0.98f * veilAlpha),
                    0.625f to scrimBase.copy(alpha = 0.95f * veilAlpha),
                    0.75f to scrimBase.copy(alpha = 0.68f * veilAlpha),
                    0.875f to scrimBase.copy(alpha = 0.32f * veilAlpha),
                    1f to Color.Transparent
                ) else arrayOf(
                    0f to scrimBase.copy(alpha = veilAlpha),
                    0.52f to scrimBase.copy(alpha = 0.98f * veilAlpha),
                    0.64f to scrimBase.copy(alpha = 0.88f * veilAlpha),
                    0.77f to scrimBase.copy(alpha = 0.58f * veilAlpha),
                    0.89f to scrimBase.copy(alpha = 0.28f * veilAlpha),
                    1f to Color.Transparent
                )
                Box(
                    modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth()
                        .height(veilHeight)
                        .background(Brush.verticalGradient(*veilStops))
                )
            }
            Column(
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth()
            ) {
                Header(
                    searchOpen = searchOpen,
                    settingsOpen = detail is Detail.Settings,
                    onSearch = {
                        searchOpen = !searchOpen
                        if (!searchOpen) query = ""
                        clearDetail()
                    },
                    onSettings = { searchOpen = false; query = ""; pushDetail(Detail.Settings) }
                )
                AnimatedVisibility(
                    visible = searchOpen,
                    enter = fadeIn(spring(dampingRatio = 0.9f, stiffness = 320f)) +
                        slideInVertically(spring(dampingRatio = 0.86f, stiffness = 320f)) { -it / 3 },
                    exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { -it / 3 }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 14.dp)
                            .height(54.dp).clip(RoundedCornerShape(16.dp))
                            .background(ThemeState.colors.surface)
                            .border(
                                1.dp,
                                if (query.isNotEmpty()) TintState.accent.copy(alpha = 0.65f) else ThemeState.colors.line,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(start = 16.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LineIcon(LineIcons.search, ThemeState.colors.muted, Modifier.size(20.dp), 1.9f)
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = TextStyle(color = ThemeState.colors.text, fontSize = 16.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont),
                            cursorBrush = SolidColor(TintState.accent),
                            modifier = Modifier.weight(1f).padding(start = 11.dp),
                            decorationBox = { inner ->
                                if (query.isEmpty()) Text("Músicas, álbuns e artistas", color = ThemeState.colors.faint, fontSize = 16.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont)
                                inner()
                            }
                        )
                        if (query.isNotEmpty()) {
                            Box(
                                modifier = Modifier.size(38.dp).clip(CircleShape)
                                    .background(ThemeState.colors.surface2)
                                    .tap { query = "" },
                                contentAlignment = Alignment.Center
                            ) { LineIcon(LineIcons.close, ThemeState.colors.muted, Modifier.size(16.dp), 2.2f) }
                        }
                    }
                }
                // Titulo da aba e contagem fixos, acima do veu: ficam
                // ao rolar, os cartoes derretem por baixo. Largura so
                // do texto e toque consumido nele, para nao abrir o
                // cartao escondido atras do titulo; arrastar fora do
                // texto continua rolando a lista por baixo.
                AnimatedVisibility(
                    visible = fixedTitle != null,
                    enter = fadeIn(spring(dampingRatio = 0.9f, stiffness = 320f)) +
                        slideInVertically(spring(dampingRatio = 0.86f, stiffness = 320f)) { -it / 3 },
                    exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { -it / 3 }
                ) {
                    val ft = fixedTitle
                    if (ft != null) Column(
                        modifier = Modifier
                            .padding(
                                start = 20.dp, end = 20.dp,
                                top = if (ft.greeting) 10.dp else 12.dp,
                                bottom = if (ft.greeting) 0.dp else 6.dp
                            )
                            .pointerInput(Unit) { detectTapGestures { } }
                    ) {
                        Text(
                            ft.title, color = ThemeState.colors.text,
                            fontSize = if (ft.greeting) 32.sp else 38.sp,
                            lineHeight = if (ft.greeting) 39.sp else 46.sp,
                            letterSpacing = if (ft.greeting) (-0.96).sp else (-1.14).sp,
                            fontWeight = FontWeight.ExtraLight, fontFamily = EmeryFont,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        if (ft.subtitle != null) Text(
                            ft.subtitle, color = ThemeState.colors.muted,
                            fontSize = 14.sp, lineHeight = 20.sp,
                            fontWeight = FontWeight.Medium, fontFamily = EmeryFont,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
        // Desvanecimento da base: o conteudo some suave sob o mini
        // player e a barra, sem corte seco nem faixa branca vazia.
        val baseBase = lerp(
            ThemeState.colors.bg, TintState.deep,
            if (ThemeState.light) 0.08f else 0.14f
        )
        Box(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .height(bottomPad + 72.dp)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.38f to baseBase.copy(alpha = 0.42f),
                        0.62f to baseBase.copy(alpha = 0.78f),
                        0.82f to baseBase.copy(alpha = 0.96f),
                        1f to baseBase
                    )
                )
        )
        val screenHeightPx = with(LocalDensity.current) {
            LocalConfiguration.current.screenHeightDp.dp.toPx()
        }
        val playerFraction = (playerDrag / screenHeightPx).coerceIn(0f, 1f)
        Column(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .graphicsLayer {
                    if (playerOpen) {
                        alpha = (playerFraction * 2.4f).coerceIn(0f, 1f)
                        translationY = (1f - (playerFraction * 2.4f).coerceIn(0f, 1f)) * 46f
                    }
                }
        ) {
            AnimatedVisibility(
                visible = currentSong != null && !miniClosed && (!playerOpen || playerDrag > 0f),
                enter = fadeIn(spring(dampingRatio = 0.9f, stiffness = 320f)) +
                    slideInVertically(spring(dampingRatio = 0.82f, stiffness = 320f)) { it / 2 },
                exit = fadeOut(tween(220)) + slideOutVertically(tween(220)) { it / 2 }
            ) {
                if (currentSong != null) Box {
                    MiniPlayer(
                        song = currentSong,
                        pb = pb,
                        onToggle = { togglePlay() },
                        onNext = { controller?.seekToNextMediaItem() },
                        onPrevious = { controller?.seekToPreviousMediaItem() },
                        onOpen = { playerOpen = true },
                        onDismiss = { controller?.pause(); miniClosed = true }
                    )
                }
            }
            BottomBar(tab = tab, detailOpen = detail != null) { item ->
                tab = item; clearDetail(); searchOpen = false; query = ""
            }
        }

        if (playerOpen && currentSong != null) {
            val playerScrim by animateFloatAsState(
                targetValue = if (playerDrag > 0f) (1f - playerFraction * 1.5f).coerceIn(0f, 1f) else 1f,
                animationSpec = tween(320), label = "veu-reprodutor"
            )
            Box(
                modifier = Modifier.fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.38f * playerScrim))
            )
            PlayerScreen(
                song = currentSong,
                identity = playerIdentity,
                pb = pb,
                showPhotos = config.photos,
                lyricsEnabled = config.lyrics,
                contrast = config.contrast,
                favorite = currentSong.id in favorites,
                lyricsOpen = lyricsOpen,
                grooveState = grooveGalleryState,
                onClose = { playerOpen = false; lyricsOpen = false; playerDrag = 0f },
                onToggle = { togglePlay() },
                onNext = { controller?.seekToNextMediaItem() },
                onPrevious = { controller?.seekToPreviousMediaItem() },
                onSeek = { controller?.seekTo(it) },
                onShuffle = { toggleShuffle() },
                onQueue = { queueOpen = true },
                onRepeat = {
                    controller?.repeatMode = when (pb.repeat) {
                        Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                        Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                        else -> Player.REPEAT_MODE_OFF
                    }
                },
                onFavorite = { toggleFavorite(currentSong) },
                onLyrics = { lyricsOpen = !lyricsOpen },
                onArtist = { playerOpen = false; lyricsOpen = false; pushDetail(Detail.Artist(currentSong.artist)) },
                onAlbum = { playerOpen = false; lyricsOpen = false; pushDetail(Detail.Album(currentSong.albumKey)) },
                onDragChange = { playerDrag = it }
            )
        }
        // Menu completo da musica e folha da fila, no desenho da
        // WebView aprovada, por cima de tudo inclusive do reprodutor.
        val optSong = optionsSong
        if (optSong != null) {
            SongOptionsSheet(
                song = optSong,
                favorite = optSong.id in favorites,
                onDismiss = { optionsSong = null },
                onPlayNow = { optionsSong = null; playNow(optSong) },
                onPlayNext = { optionsSong = null; queueInsert(optSong, next = true) },
                onAddToQueue = { optionsSong = null; queueInsert(optSong, next = false) },
                onPlaylist = { optionsSong = null; pickerSong = optSong },
                onFavorite = { optionsSong = null; toggleFavorite(optSong) },
                onAlbum = {
                    optionsSong = null
                    if ((detail as? Detail.Album)?.key != optSong.albumKey) {
                        pushDetail(Detail.Album(optSong.albumKey))
                    }
                },
                onArtist = {
                    optionsSong = null
                    if ((detail as? Detail.Artist)?.name != optSong.artist) {
                        pushDetail(Detail.Artist(optSong.artist))
                    }
                },
                onShare = {
                    optionsSong = null
                    try {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "${optSong.title}, ${optSong.artist}")
                        }
                        context.startActivity(Intent.createChooser(send, null))
                    } catch (_: Exception) {}
                }
            )
        }
        if (queueOpen) {
            QueueSheet(
                queue = queueSongs,
                currentId = pb.currentId,
                repeatMode = pb.repeat,
                onDismiss = { queueOpen = false },
                onJump = { song -> playNow(song) },
                onRemove = { removeFromQueue(it) },
                onClear = { clearUpcoming() },
                onMove = { from, to -> moveInQueue(from, to) }
            )
        }
        // Folha de playlist por cima de tudo, no desenho do aprovado,
        // nada de dialogo generico do sistema.
        val sheetSong = pickerSong
        if (sheetSong != null) {
            PlaylistPickerSheet(
                song = sheetSong,
                playlists = playlists,
                onDismiss = { pickerSong = null },
                onNew = { createForSong = sheetSong; pickerSong = null; creatingPlaylist = true },
                onPick = { pl ->
                    notice = if (sheetSong.id in pl.songIds) "Já está em ${pl.name}"
                        else "Adicionada a ${pl.name}"
                    addToPlaylist(pl, sheetSong); pickerSong = null
                }
            )
        }
        if (creatingPlaylist) {
            PlaylistNameSheet(
                title = "Nova playlist",
                initial = "",
                existing = playlists.map { it.name },
                confirmLabel = "Criar",
                onDismiss = { creatingPlaylist = false; createForSong = null },
                onConfirm = { name ->
                    val pl = UserPlaylist(System.currentTimeMillis(), name,
                        createForSong?.let { listOf(it.id) } ?: emptyList())
                    playlists = playlists + pl
                    savePlaylists()
                    creatingPlaylist = false
                    createForSong = null
                }
            )
        }
        val renaming = renameTarget
        if (renaming != null) {
            PlaylistNameSheet(
                title = "Renomear playlist",
                initial = renaming.name,
                existing = playlists.filter { it.id != renaming.id }.map { it.name },
                confirmLabel = "Salvar",
                onDismiss = { renameTarget = null },
                onConfirm = { name ->
                    playlists = playlists.map { if (it.id == renaming.id) it.copy(name = name) else it }
                    savePlaylists()
                    renameTarget = null
                }
            )
        }
        AnimatedVisibility(
            visible = notice != null,
            enter = fadeIn(tween(300)) +
                slideInVertically(spring(dampingRatio = 0.82f, stiffness = 340f)) { it / 2 },
            exit = fadeOut(tween(240)) + slideOutVertically(tween(240)) { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter)
                .padding(bottom = if (playerOpen) 118.dp else bottomPad + 14.dp)
        ) {
            Row(
                modifier = Modifier.clip(RoundedCornerShape(999.dp))
                    .background(Color(0xEB16191F))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LineIcon(LineIcons.check, TintState.accent, Modifier.size(17.dp), 2.2f)
                Text(
                    lastNotice, color = Color.White, fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont,
                    modifier = Modifier.padding(start = 9.dp)
                )
            }
        }
        val deleting = deleteTarget
        if (deleting != null) {
            PlaylistDeleteSheet(
                playlist = deleting,
                onDismiss = { deleteTarget = null },
                onConfirm = {
                    playlists = playlists.filter { it.id != deleting.id }
                    savePlaylists()
                    deleteTarget = null
                    popDetail()
                }
            )
        }
    }
}

@Composable
private fun BottomBar(tab: Tab, detailOpen: Boolean, onSelect: (Tab) -> Unit) {
    // .barra-inferior + .nav-item do aprovado: vidro, linha no topo,
    // icone de linha 23dp, ativo sobe e cresce um fio na cor clara,
    // rotulo 11sp bold. Sem pilula do Material.
    Column(
        modifier = Modifier.fillMaxWidth()
            .background(lerp(ThemeState.colors.glass, TintState.deep.copy(alpha = 0.55f), if (TintState.active) 0.30f else 0f))
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(ThemeState.colors.line))
        Row(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 8.dp)
        ) {
            Tab.entries.forEach { item ->
                val active = tab == item && !detailOpen
                Column(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                        .tap { onSelect(item) }
                        .padding(top = 7.dp, bottom = 5.dp, start = 2.dp, end = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    val iconColor by animateColorAsState(
                        if (active) TintState.accent else ThemeState.colors.faint,
                        spring(dampingRatio = 0.9f, stiffness = 380f), label = "nav-icone"
                    )
                    val iconScale by animateFloatAsState(
                        if (active) 1.1f else 1f,
                        spring(dampingRatio = 0.62f, stiffness = 420f), label = "nav-escala"
                    )
                    val labelColor by animateColorAsState(
                        if (active) ThemeState.colors.text else ThemeState.colors.faint,
                        spring(dampingRatio = 0.9f, stiffness = 380f), label = "nav-rotulo"
                    )
                    LineIcon(
                        when (item) {
                            Tab.Inicio -> LineIcons.home
                            Tab.Musicas -> LineIcons.music
                            Tab.Albuns -> LineIcons.album
                            Tab.Artistas -> LineIcons.person
                            Tab.Generos -> LineIcons.genres
                        },
                        color = iconColor,
                        modifier = Modifier.size(23.dp).graphicsLayer {
                            scaleX = iconScale; scaleY = iconScale
                            translationY = if (active) -1f else 0f
                        }
                    )
                    Text(
                        item.label,
                        color = labelColor,
                        fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        letterSpacing = 0.11.sp, fontFamily = EmeryFont
                    )
                }
            }
        }
    }
}
@Composable
private fun Header(searchOpen: Boolean = false, settingsOpen: Boolean = false, onSearch: () -> Unit, onSettings: () -> Unit) {
    // .cabecalho + .marca + .icone-topo do aprovado.
    Row(
        modifier = Modifier.fillMaxWidth()
            .statusBarsPadding().height(62.dp).padding(start = 20.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            buildAnnotatedString {
                // Nome do aplicativo: e. music, e com o ponto azul
                // como no icone, music apagado.
                withStyle(SpanStyle(color = ThemeState.colors.text, fontWeight = FontWeight.Medium)) { append("e") }
                withStyle(SpanStyle(color = Blue, fontWeight = FontWeight.Medium)) { append(".") }
                withStyle(SpanStyle(color = ThemeState.colors.muted, fontWeight = FontWeight.Light, fontSize = 21.sp)) { append(" music") }
            },
            fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.91).sp, fontFamily = EmeryFont,
            modifier = Modifier.weight(1f)
        )
        // Ativo so iluminado na cor do album, sem circulo generico e
        // sem pontinho embaixo: iluminado ja basta.
        val accent = TintState.accent
        val searchColor by animateColorAsState(
            if (searchOpen) accent else ThemeState.colors.text,
            spring(dampingRatio = 0.9f, stiffness = 380f), label = "lupa-cor"
        )
        val searchScale by animateFloatAsState(
            if (searchOpen) 1.12f else 1f,
            spring(dampingRatio = 0.62f, stiffness = 420f), label = "lupa-escala"
        )
        val settingsColor by animateColorAsState(
            if (settingsOpen) accent else ThemeState.colors.text,
            spring(dampingRatio = 0.9f, stiffness = 380f), label = "engrenagem-cor"
        )
        val settingsScale by animateFloatAsState(
            if (settingsOpen) 1.12f else 1f,
            spring(dampingRatio = 0.62f, stiffness = 420f), label = "engrenagem-escala"
        )
        Box(
            modifier = Modifier.size(42.dp).clip(CircleShape).tap { onSearch() },
            contentAlignment = Alignment.Center
        ) {
            LineIcon(
                LineIcons.search, searchColor,
                Modifier.size(21.dp).graphicsLayer { scaleX = searchScale; scaleY = searchScale }, 1.9f
            )
        }
        Spacer(Modifier.size(4.dp))
        Box(
            modifier = Modifier.size(42.dp).clip(CircleShape).tap { onSettings() },
            contentAlignment = Alignment.Center
        ) {
            LineIcon(
                LineIcons.settings, settingsColor,
                Modifier.size(21.dp).graphicsLayer { scaleX = settingsScale; scaleY = settingsScale }, 1.8f
            )
        }
    }
}
@Composable
private fun LoadingScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = TintState.accent)
        Spacer(Modifier.height(18.dp))
        Text("Lendo suas músicas", color = ThemeState.colors.text, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text("Um instante, estamos olhando a biblioteca do aparelho.", color = ThemeState.colors.muted)
    }
}

@Composable
private fun EmptyLibrary(onRetry: () -> Unit, onFolder: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Nenhuma música encontrada", color = ThemeState.colors.text, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        Text(
            "Permita o acesso às músicas ou selecione a pasta onde elas estão.",
            color = ThemeState.colors.muted
        )
        Spacer(Modifier.height(22.dp))
        Button(onClick = onFolder, colors = ButtonDefaults.buttonColors(containerColor = ThemeState.colors.text, contentColor = ThemeState.colors.bg)) {
            Text("Selecionar pasta das músicas")
        }
        TextButton(onClick = onRetry) { Text("Tentar de novo", color = ThemeState.colors.text) }
    }
}

@Composable
private fun SettingsScreen(
    config: AppConfig,
    onChanged: () -> Unit,
    onBack: () -> Unit,
    onFolder: () -> Unit,
    usingFolder: Boolean = false,
    onUseAll: () -> Unit = {},
    songCount: Int,
    onLyricSources: () -> Unit = {}
) {
    var eqOpen by remember { mutableStateOf(false) }
    var timerOpen by remember { mutableStateOf(false) }
    val c = ThemeState.colors
    val topVeilState = rememberLazyListState()
    ReportTopVeil(topVeilState)
    LazyColumn(
        state = topVeilState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = LayoutState.topPad + 12.dp, bottom = LayoutState.bottomPad + 36.dp)
    ) {
        item {
            Row(
                modifier = Modifier.tap { onBack() }.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LineIcon(LineIcons.chevronLeft, c.muted, Modifier.size(19.dp), 2f)
                Text("Voltar", color = c.muted, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont)
            }
            Text(
                "Configurações", color = c.text, fontSize = 38.sp, lineHeight = 46.sp,
                letterSpacing = (-1.1).sp, fontWeight = FontWeight.ExtraLight, fontFamily = EmeryFont,
                modifier = Modifier.padding(top = 8.dp)
            )

            SettingsGroup("Aparência") {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SettingsIcon(Color(0xFF3A3F4A), LineIcons.sun)
                        Text("Tema", color = c.text, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.16).sp, fontFamily = EmeryFont)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 52.dp)
                            .clip(RoundedCornerShape(999.dp)).background(c.surface2)
                            .border(1.dp, c.line, RoundedCornerShape(999.dp)).padding(3.dp)
                    ) {
                        listOf("claro" to "Claro", "escuro" to "Escuro", "sistema" to "Sistema").forEach { (value, label) ->
                            val active = config.theme == value
                            val segBg by animateColorAsState(
                                if (active) c.text else Color.Transparent,
                                spring(dampingRatio = 0.9f, stiffness = 340f), label = "tema-fundo"
                            )
                            val segText by animateColorAsState(
                                if (active) c.bg else c.muted,
                                spring(dampingRatio = 0.9f, stiffness = 340f), label = "tema-texto"
                            )
                            Box(
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(999.dp))
                                    .background(segBg)
                                    .tap { config.theme = value; onChanged() }
                                    .padding(horizontal = 6.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    label,
                                    color = segText,
                                    fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                                )
                            }
                        }
                    }
                }
            }

            SettingsGroup("Reprodução") {
                SettingsSwitch(Color(0xFF7A3A20), LineIcons.photo, "Fotos do artista", config.photos) {
                    config.photos = it; onChanged()
                }
                SettingsDivider()
                SettingsRow(Color(0xFF8A3B54), LineIcons.equalizer, "Equalizador", config.eqPreset) { eqOpen = !eqOpen }
                AnimatedVisibility(
                    visible = eqOpen,
                    enter = fadeIn(spring(dampingRatio = 0.9f, stiffness = 320f)) +
                        expandVertically(spring(dampingRatio = 0.88f, stiffness = 320f)),
                    exit = fadeOut(tween(200)) + shrinkVertically(tween(200))
                ) { EqualizerPanel(config, onChanged) }
                SettingsDivider()
                val timerLabel = when {
                    config.timerEndOfSong -> "Fim da música"
                    config.timerMinutes > 0 -> {
                        val left = ((config.timerEndsAt - System.currentTimeMillis()) / 60000L).coerceAtLeast(1)
                        "Pausa em $left min"
                    }
                    else -> "Desligado"
                }
                SettingsRow(Color(0xFF5B4A8A), LineIcons.timer, "Timer de sono", timerLabel) { timerOpen = !timerOpen }
                AnimatedVisibility(
                    visible = timerOpen,
                    enter = fadeIn(spring(dampingRatio = 0.9f, stiffness = 320f)) +
                        expandVertically(spring(dampingRatio = 0.88f, stiffness = 320f)),
                    exit = fadeOut(tween(200)) + shrinkVertically(tween(200))
                ) {
                    Column {
                    val options = listOf(
                        0 to "Desligado", -1 to "No fim desta música",
                        15 to "15 minutos", 30 to "30 minutos", 45 to "45 minutos", 60 to "1 hora"
                    )
                    options.forEach { (value, label) ->
                        val chosen = if (config.timerEndOfSong) value == -1 else config.timerMinutes == value
                        Row(
                            modifier = Modifier.fillMaxWidth().tap {
                                when (value) {
                                    0 -> { config.timerMinutes = 0; config.timerEndOfSong = false; config.timerEndsAt = 0 }
                                    -1 -> { config.timerEndOfSong = true; config.timerMinutes = 0; config.timerEndsAt = 0 }
                                    else -> {
                                        config.timerEndOfSong = false
                                        config.timerMinutes = value
                                        config.timerEndsAt = System.currentTimeMillis() + value * 60000L
                                    }
                                }
                                onChanged()
                                timerOpen = false
                            }.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label, color = c.text, fontSize = 15.5.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont, modifier = Modifier.weight(1f))
                            if (chosen) LineIcon(LineIcons.check, TintState.accent, Modifier.size(18.dp), 2.2f)
                        }
                    }
                    }
                }
            }

            SettingsGroup("Letras") {
                SettingsSwitch(TintState.accent, LineIcons.book, "Letras", config.lyrics) {
                    config.lyrics = it; onChanged()
                }
                SettingsDivider()
                SettingsSwitch(Color(0xFF3A3F4A), LineIcons.contrast, "Contraste da letra", config.contrast) {
                    config.contrast = it; onChanged()
                }
                SettingsDivider()
                val firstSource = config.lyricSources.firstOrNull { it.enabled }?.source?.name
                SettingsRow(
                    Color(0xFF2E6E5E), LineIcons.listPlay, "Fontes de letras",
                    firstSource ?: "Desligadas"
                ) { onLyricSources() }
            }

            SettingsGroup("Biblioteca") {
                SettingsRow(TintState.accent, LineIcons.folder, "Pasta das músicas", "$songCount músicas") { onFolder() }
                if (usingFolder) {
                    SettingsDivider()
                    SettingsRow(Color(0xFF3A3F4A), LineIcons.music, "Usar todas as músicas do aparelho", "") { onUseAll() }
                }
            }

            SettingsGroup("Sobre") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 30.dp, bottom = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        buildAnnotatedString {
                            // Sobre mostra so a marca: emery. no
                            // desenho aprovado, eme leve, ry azul e
                            // o ponto preto no claro, branco no escuro.
                            withStyle(SpanStyle(color = c.text, fontWeight = FontWeight.Light)) { append("eme") }
                            withStyle(SpanStyle(color = Blue, fontWeight = FontWeight.Medium)) { append("ry") }
                            withStyle(SpanStyle(color = if (ThemeState.light) Color.Black else Color.White, fontWeight = FontWeight.Medium)) { append(".") }
                        },
                        fontSize = 34.sp, letterSpacing = (-1.19).sp, fontFamily = EmeryFont
                    )
                    Text("Versão " + BuildConfig.VERSION_NAME, color = c.muted, fontSize = 13.5.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont, modifier = Modifier.padding(top = 10.dp))
                }
            }
        }
    }
}


/** Interruptor azul emery. com mola, o mesmo das Configuracoes. */
@Composable
private fun EmerySwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    val c = ThemeState.colors
    val trackColor by animateColorAsState(
        if (checked) TintState.accent else c.surface2,
        spring(dampingRatio = 0.9f, stiffness = 380f), label = "interruptor-trilha"
    )
    val thumbX by animateDpAsState(
        if (checked) 21.dp else 0.dp,
        spring(dampingRatio = 0.68f, stiffness = 460f), label = "interruptor-bolinha"
    )
    Box(
        modifier = Modifier.size(width = 52.dp, height = 31.dp).clip(RoundedCornerShape(999.dp))
            .background(trackColor)
            .border(1.dp, if (checked) TintState.accent else c.line, RoundedCornerShape(999.dp))
            .tap { onChange(!checked) }
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier.offset(x = thumbX).size(25.dp)
                .shadow(4.dp, CircleShape).clip(CircleShape).background(Color.White)
        )
    }
}

/**
 * Fontes de letras em cascata, como na previa aprovada: arrastar
 * pelo icone reordena, o interruptor liga e desliga, e o emery.
 * tenta de cima para baixo parando na primeira que entrega. Ordem
 * e interruptores ficam guardados nas preferencias.
 */
@Composable
private fun LyricSourcesScreen(
    config: AppConfig,
    onChanged: () -> Unit,
    onBack: () -> Unit
) {
    val c = ThemeState.colors
    val topVeilState = rememberLazyListState()
    ReportTopVeil(topVeilState)
    var dragId by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val rowHeight = 80.dp
    fun swap(from: Int, to: Int) {
        val list = config.lyricSources.toMutableList()
        if (from !in list.indices || to !in list.indices) return
        val item = list.removeAt(from)
        list.add(to, item)
        config.lyricSources = list
        onChanged()
    }
    LazyColumn(
        state = topVeilState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp, end = 20.dp,
            top = LayoutState.topPad + 12.dp, bottom = LayoutState.bottomPad + 36.dp
        )
    ) {
        item {
            Row(
                modifier = Modifier.tap { onBack() }.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LineIcon(LineIcons.chevronLeft, c.muted, Modifier.size(19.dp), 2f)
                Text(
                    "Voltar", color = c.muted, fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                )
            }
            Text(
                "Fontes de letras", color = c.text, fontSize = 38.sp, lineHeight = 46.sp,
                letterSpacing = (-1.1).sp, fontWeight = FontWeight.ExtraLight,
                fontFamily = EmeryFont, modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                "Arraste pelo ícone ao lado do nome para reordenar. " +
                    "O emery. tenta de cima para baixo e para na primeira fonte que entregar.",
                color = c.muted, fontSize = 14.5.sp, lineHeight = 21.sp,
                fontFamily = EmeryFont, modifier = Modifier.padding(top = 10.dp, bottom = 22.dp)
            )
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(c.surface).border(1.dp, c.line, RoundedCornerShape(20.dp))
            ) {
                config.lyricSources.forEachIndexed { index, state ->
                    androidx.compose.runtime.key(state.source.id) {
                        val dragging = dragId == state.source.id
                        Row(
                            modifier = Modifier.fillMaxWidth().height(rowHeight)
                                .graphicsLayer {
                                    translationY = if (dragging) dragOffset else 0f
                                    shadowElevation = if (dragging) 18f else 0f
                                    shape = RoundedCornerShape(16.dp)
                                    clip = dragging
                                }
                                .background(if (dragging) c.surface2 else Color.Transparent)
                                .padding(start = 6.dp, end = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(40.dp)
                                    .pointerInput(state.source.id) {
                                        detectVerticalDragGestures(
                                            onDragStart = {
                                                dragId = state.source.id
                                                dragOffset = 0f
                                            },
                                            onDragEnd = { dragId = null; dragOffset = 0f },
                                            onDragCancel = { dragId = null; dragOffset = 0f }
                                        ) { change, dragAmount ->
                                            change.consume()
                                            dragOffset += dragAmount
                                            val rowPx = rowHeight.toPx()
                                            // Passou da metade da linha
                                            // vizinha, troca de lugar e o
                                            // dedo continua de onde esta.
                                            while (dragOffset > rowPx / 2) {
                                                val current = config.lyricSources
                                                    .indexOfFirst { it.source.id == state.source.id }
                                                if (current >= config.lyricSources.lastIndex) break
                                                swap(current, current + 1)
                                                dragOffset -= rowPx
                                            }
                                            while (dragOffset < -rowPx / 2) {
                                                val current = config.lyricSources
                                                    .indexOfFirst { it.source.id == state.source.id }
                                                if (current <= 0) break
                                                swap(current, current - 1)
                                                dragOffset += rowPx
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                LineIcon(
                                    LineIcons.grip,
                                    if (state.enabled) c.faint else c.faint.copy(alpha = 0.45f),
                                    Modifier.size(20.dp), 1.8f
                                )
                            }
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(
                                    state.source.name,
                                    color = if (state.enabled) c.text else c.muted,
                                    fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold,
                                    letterSpacing = (-0.16).sp, fontFamily = EmeryFont
                                )
                                Text(
                                    state.source.description,
                                    color = c.muted.copy(alpha = if (state.enabled) 1f else 0.6f),
                                    fontSize = 13.sp, lineHeight = 17.sp,
                                    fontFamily = EmeryFont,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            EmerySwitch(state.enabled) { enabled ->
                                config.lyricSources = config.lyricSources.map {
                                    if (it.source.id == state.source.id) {
                                        it.copy(enabled = enabled)
                                    } else it
                                }
                                onChanged()
                            }
                        }
                        if (index < config.lyricSources.lastIndex) SettingsDivider()
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 18.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .tap {
                        val enabledById = config.lyricSources
                            .associate { it.source.id to it.enabled }
                        config.lyricSources = Lyrics.defaultConfig().map {
                            it.copy(enabled = enabledById[it.source.id] ?: true)
                        }
                        onChanged()
                    }
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    "Restaurar ordem sugerida", color = TintState.accent,
                    fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                )
            }
            Text(
                "A letra fica guardada no aparelho depois da primeira busca, " +
                    "com a fonte que entregou.",
                color = c.faint, fontSize = 13.sp, lineHeight = 18.sp,
                fontFamily = EmeryFont, modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    // .config-grupo do aprovado: rotulo 12.5sp extra bold espacado, apagado.
    val c = ThemeState.colors
    Text(
        title.uppercase(), color = c.faint, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold,
        letterSpacing = 1.75.sp, fontFamily = EmeryFont,
        modifier = Modifier.padding(start = 4.dp, top = 30.dp, bottom = 10.dp)
    )
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(c.surface).border(1.dp, c.line, RoundedCornerShape(20.dp))
    ) { content() }
}
@Composable
private fun SettingsIcon(color: Color, paths: List<String>) {
    // .config-icone do aprovado: 38dp, raio 11, desenho de linha branco 19dp.
    Box(
        modifier = Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(color),
        contentAlignment = Alignment.Center
    ) {
        LineIcon(paths, Color.White, Modifier.size(19.dp), 1.9f)
    }
    Spacer(Modifier.size(14.dp))
}
@Composable
private fun SettingsDivider() {
    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(ThemeState.colors.line))
}
@Composable
private fun SettingsSwitch(color: Color, paths: List<String>, name: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    // .config-linha + .interruptor do aprovado: min 64dp, interruptor
    // 52x31 azul emery quando ligado, bolinha branca de 25dp. Sem o
    // interruptor verde do Material.
    val c = ThemeState.colors
    Row(
        modifier = Modifier.fillMaxWidth().tap { onChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp).height(40.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIcon(color, paths)
        Text(name, color = c.text, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.16).sp, fontFamily = EmeryFont, modifier = Modifier.weight(1f))
        // Interruptor com mola: bolinha desliza e a trilha muda de cor
        // junto, sem o corte seco de antes.
        val trackColor by animateColorAsState(
            if (checked) TintState.accent else c.surface2,
            spring(dampingRatio = 0.9f, stiffness = 380f), label = "interruptor-trilha"
        )
        val thumbX by animateDpAsState(
            if (checked) 21.dp else 0.dp,
            spring(dampingRatio = 0.68f, stiffness = 460f), label = "interruptor-bolinha"
        )
        Box(
            modifier = Modifier.size(width = 52.dp, height = 31.dp).clip(RoundedCornerShape(999.dp))
                .background(trackColor)
                .border(1.dp, if (checked) TintState.accent else c.line, RoundedCornerShape(999.dp))
                .padding(2.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier.offset(x = thumbX).size(25.dp)
                    .shadow(4.dp, CircleShape).clip(CircleShape).background(Color.White)
            )
        }
    }
}
@Composable
private fun SettingsRow(color: Color, paths: List<String>, name: String, value: String, onClick: () -> Unit) {
    val c = ThemeState.colors
    Row(
        modifier = Modifier.fillMaxWidth().tap { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp).height(40.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIcon(color, paths)
        Text(name, color = c.text, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.16).sp, fontFamily = EmeryFont, modifier = Modifier.weight(1f))
        Text(value, color = c.muted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont)
        Spacer(Modifier.size(6.dp))
        LineIcon(LineIcons.chevronRight, c.faint, Modifier.size(17.dp), 2f)
    }
}
@Composable
private fun EqualizerPanel(config: AppConfig, onChanged: () -> Unit) {
    val c = ThemeState.colors
    val presets = listOf(
        "Plano" to listOf(0, 0, 0, 0, 0),
        "Graves" to listOf(7, 5, 1, 0, 1),
        "Voz" to listOf(-2, 1, 5, 4, 1),
        "Brilho" to listOf(1, 0, 1, 4, 7),
        "Personalizado" to null
    )
    val labels = listOf("60 Hz", "230 Hz", "910 Hz", "3.6 kHz", "14 kHz")
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            presets.forEach { (name, bands) ->
                val active = config.eqPreset == name
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(999.dp))
                        .background(if (active) c.text else c.surface2)
                        .tap {
                            config.eqPreset = name
                            if (bands != null) {
                                config.eqBands = bands
                                Eq.apply(bands)
                            }
                            onChanged()
                        }
                        .padding(horizontal = 13.dp, vertical = 8.dp)
                ) {
                    Text(name, color = if (active) c.bg else c.text, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        labels.forEachIndexed { index, label ->
            val value = config.eqBands.getOrElse(index) { 0 }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, color = c.muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont, modifier = Modifier.size(width = 62.dp, height = 20.dp))
                Slider(
                    value = value.toFloat(),
                    onValueChange = { v ->
                        val bands = config.eqBands.toMutableList()
                        bands[index] = v.roundToInt()
                        config.eqBands = bands
                        config.eqPreset = "Personalizado"
                        Eq.apply(bands)
                    },
                    onValueChangeFinished = { onChanged() },
                    valueRange = -12f..12f,
                    steps = 23,
                    colors = SliderDefaults.colors(
                        thumbColor = TintState.accent,
                        activeTrackColor = TintState.accent,
                        inactiveTrackColor = c.surface2
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    (if (value > 0) "+$value" else "$value") + " dB",
                    color = c.muted, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont,
                    modifier = Modifier.size(width = 52.dp, height = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun BackTitle(title: String, onBack: () -> Unit) {
    Column {
        Row(
            modifier = Modifier.clip(RoundedCornerShape(999.dp)).tap { onBack() }
                .padding(start = 6.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LineIcon(LineIcons.chevronLeft, ThemeState.colors.muted, Modifier.size(19.dp), 2f)
            Spacer(Modifier.size(4.dp))
            Text("Voltar", color = ThemeState.colors.muted, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont)
        }
        Text(
            title, color = ThemeState.colors.text, fontSize = 38.sp, lineHeight = 46.sp,
            letterSpacing = (-1.14).sp, fontWeight = FontWeight.ExtraLight, fontFamily = EmeryFont,
            modifier = Modifier.padding(start = 8.dp, top = 6.dp)
        )
    }
}
@Composable
private fun PlayButtons(onPlay: () -> Unit, onShuffle: () -> Unit, tall: Boolean = false) {
    // .acoes-lista + .botao-acao do aprovado: pilulas de 46dp, principal
    // na cor do texto, secundaria em superficie com linha, icone 17dp.
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.weight(1f).height(if (tall) 52.dp else 46.dp).clip(RoundedCornerShape(999.dp))
                .background(ThemeState.colors.text).tap { onPlay() },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LineIcon(LineIcons.playFill, ThemeState.colors.bg, Modifier.size(17.dp))
            Spacer(Modifier.size(8.dp))
            Text("Tocar", color = ThemeState.colors.bg, fontWeight = FontWeight.Bold, fontSize = if (tall) 15.5.sp else 14.5.sp, fontFamily = EmeryFont)
        }
        Row(
            modifier = Modifier.weight(1f).height(if (tall) 52.dp else 46.dp).clip(RoundedCornerShape(999.dp))
                .background(ThemeState.colors.surface)
                .border(1.dp, ThemeState.colors.line, RoundedCornerShape(999.dp))
                .tap { onShuffle() },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LineIcon(LineIcons.shuffle, ThemeState.colors.text, Modifier.size(17.dp), 1.9f)
            Spacer(Modifier.size(8.dp))
            Text("Aleatório", color = ThemeState.colors.text, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, fontFamily = EmeryFont)
        }
    }
}
@Composable
private fun SongRow(
    song: Song,
    current: Boolean,
    favorite: Boolean,
    onFavorite: () -> Unit,
    onPlay: () -> Unit,
    onMore: (() -> Unit)? = null,
    onRemove: (() -> Unit)? = null,
    showFavorite: Boolean = true
) {
    // Grade fixa da linha: capa alinhada a 20 da esquerda, duracao
    // numa coluna de 40 alinhada a direita, respiro de 4, coracao e
    // tres pontos em caixas iguais de 36, icone dos pontos terminando
    // a 20 da direita. Antes cada elemento tinha um respiro proprio
    // e o conjunto ficava proximo e afastado sem sentido.
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp).clip(RoundedCornerShape(16.dp)).tap { onPlay() }.padding(vertical = 7.dp).height(52.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SizedImage(song.albumArtUri, 156, Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(ThemeState.colors.surface2))
        Column(modifier = Modifier.weight(1f).padding(start = 13.dp, end = 10.dp)) {
            val titleColor by animateColorAsState(
                if (current) TintState.accent else ThemeState.colors.text,
                spring(dampingRatio = 0.9f, stiffness = 340f), label = "musica-atual"
            )
            Text(
                song.title,
                color = titleColor,
                fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.15).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${song.artist} · ${song.album}",
                color = ThemeState.colors.muted,
                fontSize = 13.sp, fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            formatDuration(song.durationMs), color = ThemeState.colors.faint,
            fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont,
            textAlign = TextAlign.End,
            modifier = Modifier.width(40.dp)
        )
        Spacer(Modifier.width(4.dp))
        // Coracao honesto: antes eram tres pontos que alternavam favorito
        // sem dizer nada, toque que parecia nao fazer o que prometia.
        if (showFavorite) Box(
            modifier = Modifier.size(width = 36.dp, height = 44.dp).clip(CircleShape)
                .tap { onFavorite() },
            contentAlignment = Alignment.Center
        ) {
            LineIcon(
                if (favorite) LineIcons.heartFill else LineIcons.heart,
                if (favorite) TintState.accent else ThemeState.colors.faint,
                Modifier.size(19.dp), 1.8f
            )
        }
        if (onMore != null) Box(
            modifier = Modifier.size(width = 36.dp, height = 44.dp).clip(CircleShape)
                .tap { onMore() },
            contentAlignment = Alignment.Center
        ) {
            LineIcon(LineIcons.points, ThemeState.colors.muted, Modifier.size(19.dp))
        }
        if (onRemove != null) Box(
            modifier = Modifier.size(width = 36.dp, height = 44.dp).clip(CircleShape)
                .tap { onRemove() },
            contentAlignment = Alignment.Center
        ) {
            LineIcon(LineIcons.close, ThemeState.colors.muted, Modifier.size(16.dp), 2f)
        }
    }
}

@Composable
private fun SongList(
    title: String,
    subtitle: String? = null,
    songs: List<Song>,
    currentId: Long,
    favorites: Set<Long>,
    onFavorite: (Song) -> Unit,
    onPlay: (Song) -> Unit,
    onPlayAll: (() -> Unit)? = null,
    onShuffle: (() -> Unit)? = null,
    onMore: ((Song) -> Unit)? = null
) {
    val topVeilState = rememberLazyListState()
    ReportTopVeil(topVeilState)
    LazyColumn(
        state = topVeilState,
        modifier = Modifier.fillMaxSize(),
        // Titulo e contagem fixos no cabecalho, respiro reservado;
        // Tocar e Aleatorio rolam e derretem no veu como o resto.
        contentPadding = PaddingValues(top = LayoutState.topPad + LayoutState.fixedBlock, bottom = LayoutState.bottomPad + 18.dp)
    ) {
        item {
            if (onPlayAll != null && onShuffle != null && songs.isNotEmpty()) {
                PlayButtons(onPlayAll, onShuffle)
            }
        }
        items(songs, key = { it.id }) { song ->
            SongRow(song, song.id == currentId, song.id in favorites, { onFavorite(song) }, { onPlay(song) },
                onMore = onMore?.let { more -> { more(song) } })
        }
    }
}


/** Busca por secoes da previa aprovada, sem o selo Primeiro e sem o
 *  texto Ver pagina que ele pediu para retirar: artista limpo na
 *  secao, foto oficial e toque direto para a pagina dele. */
private data class SearchArtist(val name: String, val genre: String, val songs: Int, val albums: Int)
private data class SearchAlbum(val first: Song, val tracks: Int)
private data class SearchData(
    val artists: List<SearchArtist>,
    val albums: List<SearchAlbum>,
    val songs: List<Song>
)

/** Ranking da previa: exato, comeca com, palavra comeca com, contem,
 *  todas as palavras, pedaco do nome por ultimo. Entradas ja vem
 *  normalizadas, sem acento e sem caixa, das chaves prontas. */
private fun searchScore(name: String, q: String): Float {
    if (q.isEmpty()) return Float.POSITIVE_INFINITY
    if (name == q) return 0f
    if (name.startsWith(q)) return 1f
    val words = name.split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }
    val qwords = q.split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (qwords.all { w -> words.any { it.startsWith(w) } }) return 2f
    if (name.contains(q)) return 3f
    if (qwords.all { name.contains(it) }) return 4f
    if (qwords.any { w -> words.any { it.startsWith(w) } }) return 5f
    return Float.POSITIVE_INFINITY
}

private fun buildSearch(songs: List<Song>, query: String): SearchData {
    val q = normalize(query)
    if (q.isEmpty()) return SearchData(emptyList(), emptyList(), emptyList())
    val artists = songs.groupBy { it.artist }.entries
        .map { (name, list) ->
            SearchArtist(
                name,
                list.firstOrNull { it.genre.isNotBlank() }?.genre ?: "",
                list.size,
                list.distinctBy { it.albumKey }.size
            ) to searchScore(list.first().artistKey, q)
        }
        .filter { it.second != Float.POSITIVE_INFINITY }
        .sortedWith(compareBy<Pair<SearchArtist, Float>> { it.second }.thenBy { normalize(it.first.name) })
        .take(6).map { it.first }
    val albums = songs.groupBy { it.albumKey }.values
        .map { list ->
            val first = list.first()
            // Titulo casa antes do nome do artista, como na previa.
            val score = minOf(
                searchScore(first.albumTitleKey, q),
                searchScore(first.artistKey, q).let {
                    if (it == Float.POSITIVE_INFINITY) it else it + 0.4f
                }
            )
            SearchAlbum(first, list.size) to score
        }
        .filter { it.second != Float.POSITIVE_INFINITY }
        .sortedWith(compareBy<Pair<SearchAlbum, Float>> { it.second }.thenBy { it.first.first.albumTitleKey })
        .take(8).map { it.first }
    val foundSongs = songs
        .map { song ->
            val score = minOf(
                searchScore(song.titleKey, q),
                searchScore(song.artistKey, q).let {
                    if (it == Float.POSITIVE_INFINITY) it else it + 0.4f
                }
            )
            song to score
        }
        .filter { it.second != Float.POSITIVE_INFINITY }
        .sortedWith(compareBy<Pair<Song, Float>> { it.second }.thenBy { it.first.titleKey })
        .take(12).map { it.first }
    return SearchData(artists, albums, foundSongs)
}

@Composable
private fun SearchSectionHead(title: String, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            title, color = ThemeState.colors.text, fontSize = 21.sp, lineHeight = 27.sp,
            fontWeight = FontWeight.Bold, letterSpacing = (-0.38).sp, fontFamily = EmeryFont,
            modifier = Modifier.weight(1f)
        )
        Text(
            if (count == 1) "1 resultado" else "$count resultados",
            color = ThemeState.colors.muted, fontSize = 13.sp,
            fontWeight = FontWeight.Bold, fontFamily = EmeryFont
        )
    }
}

@Composable
private fun SearchScreen(
    query: String,
    data: SearchData,
    songs: List<Song>,
    currentId: Long,
    favorites: Set<Long>,
    onFavorite: (Song) -> Unit,
    onArtist: (String) -> Unit,
    onAlbum: (String) -> Unit,
    onPlay: (Song) -> Unit,
    onMore: (Song) -> Unit
) {
    val listState = rememberLazyListState()
    ReportTopVeil(listState)
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = LayoutState.topPad, bottom = LayoutState.bottomPad + 18.dp)
    ) {
        if (data.artists.isEmpty() && data.albums.isEmpty() && data.songs.isEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(start = 32.dp, end = 32.dp, top = 64.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(76.dp).clip(CircleShape)
                            .border(1.5.dp, ThemeState.colors.line, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        LineIcon(LineIcons.search, ThemeState.colors.faint, Modifier.size(30.dp), 1.8f)
                    }
                    Text(
                        "Nada encontrado para \u201C${query.trim()}\u201D",
                        color = ThemeState.colors.text, fontSize = 19.sp, lineHeight = 25.sp,
                        fontWeight = FontWeight.Bold, fontFamily = EmeryFont,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 20.dp)
                    )
                    Text(
                        "Confira a grafia ou tente só o primeiro nome do artista.",
                        color = ThemeState.colors.muted, fontSize = 14.5.sp, lineHeight = 21.sp,
                        fontWeight = FontWeight.Medium, fontFamily = EmeryFont,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
        if (data.artists.isNotEmpty()) {
            item { SearchSectionHead("Artistas", data.artists.size) }
            items(data.artists, key = { "artista-" + it.name }) { artist ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(16.dp)).tap { onArtist(artist.name) }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ArtistPhoto(
                        artist.name, songs,
                        Modifier.size(56.dp).clip(CircleShape)
                    )
                    Column(modifier = Modifier.weight(1f).padding(start = 14.dp, end = 10.dp)) {
                        Text(
                            artist.name, color = ThemeState.colors.text, fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold, letterSpacing = (-0.15).sp,
                            fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            listOf(
                                "Artista", artist.genre,
                                if (artist.songs == 1) "1 música" else "${artist.songs} músicas",
                                if (artist.albums == 1) "1 álbum" else "${artist.albums} álbuns"
                            ).filter { it.isNotBlank() }.joinToString(" · "),
                            color = ThemeState.colors.muted, fontSize = 13.sp,
                            fontWeight = FontWeight.Medium, fontFamily = EmeryFont,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    LineIcon(LineIcons.chevronRight, ThemeState.colors.faint, Modifier.size(17.dp), 2f)
                }
            }
        }
        if (data.albums.isNotEmpty()) {
            item { SearchSectionHead("Álbuns", data.albums.size) }
            items(data.albums, key = { "album-" + it.first.albumKey }) { album ->
                val first = album.first
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(16.dp)).tap { onAlbum(first.albumKey) }
                        .padding(vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SizedImage(
                        first.albumArtUri, 156,
                        Modifier.size(52.dp).clip(RoundedCornerShape(12.dp))
                            .background(ThemeState.colors.surface2),
                        first.album
                    )
                    Column(modifier = Modifier.weight(1f).padding(start = 13.dp, end = 10.dp)) {
                        Text(
                            first.album, color = ThemeState.colors.text, fontSize = 15.5.sp,
                            fontWeight = FontWeight.SemiBold, letterSpacing = (-0.15).sp,
                            fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            listOf(
                                "Álbum", first.artist,
                                if (first.year > 0) first.year.toString() else "",
                                if (album.tracks == 1) "1 faixa" else "${album.tracks} faixas"
                            ).filter { it.isNotBlank() }.joinToString(" · "),
                            color = ThemeState.colors.muted, fontSize = 13.sp,
                            fontWeight = FontWeight.Medium, fontFamily = EmeryFont,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    LineIcon(LineIcons.chevronRight, ThemeState.colors.faint, Modifier.size(17.dp), 2f)
                }
            }
        }
        if (data.songs.isNotEmpty()) {
            item { SearchSectionHead("Músicas", data.songs.size) }
            items(data.songs, key = { "musica-" + it.id }) { song ->
                SongRow(
                    song, song.id == currentId, song.id in favorites,
                    { onFavorite(song) }, { onPlay(song) },
                    onMore = { onMore(song) }
                )
            }
        }
    }
}

@Composable
private fun SectionHead(title: String, actionLabel: String = "Ver todas", onSeeAll: (() -> Unit)? = null) {
    // .secao-cabeca do aprovado: titulo 21sp bold, Ver todas 13sp com seta.
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Text(
            title, color = ThemeState.colors.text, fontSize = 21.sp, lineHeight = 27.sp,
            fontWeight = FontWeight.Bold, letterSpacing = (-0.38).sp, fontFamily = EmeryFont,
            modifier = Modifier.weight(1f)
        )
        if (onSeeAll != null) {
            Row(
                modifier = Modifier.clip(RoundedCornerShape(999.dp)).tap { onSeeAll() }
                    .padding(horizontal = 2.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(actionLabel, color = ThemeState.colors.muted, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont)
                Spacer(Modifier.size(2.dp))
                LineIcon(LineIcons.chevronRight, ThemeState.colors.muted, Modifier.size(15.dp), 2f)
            }
        }
    }
}

@Composable
private fun HomeScreen(
    songs: List<Song>,
    favorites: Set<Long>,
    currentId: Long,
    onPlay: (List<Song>, Song, Boolean?) -> Unit,
    onAlbum: (String) -> Unit,
    onArtist: (String) -> Unit,
    onFavorite: (Song) -> Unit,
    onSeeAll: (Tab) -> Unit = {},
    onFavorites: () -> Unit = {},
    recents: List<Song> = emptyList(),
    playlists: List<UserPlaylist> = emptyList(),
    onPlaylist: (Long) -> Unit = {},
    onNewPlaylist: () -> Unit = {},
    onMore: ((Song) -> Unit)? = null
) {
    val songsById = remember(songs) { songs.associateBy { it.id } }
    // Inicio aprovado: saudacao fina, secoes de 30dp, Musicas em lista,
    // Albuns em grade de 2, Artistas em grade de 4 com foto redonda e
    // Playlists em grade de 2. Nada de fileira horizontal generica.
    val albums = remember(songs) { songs.distinctBy { it.albumKey }.take(4) }
    val artists = remember(songs) {
        songs.distinctBy { it.artist }.sortedBy { it.artistKey }.map { it.artist }.take(8)
    }
    val topVeilState = rememberLazyListState()
    ReportTopVeil(topVeilState)
    LazyColumn(
        state = topVeilState,
        modifier = Modifier.fillMaxSize(),
        // Saudacao fixa no cabecalho, respiro dela reservado aqui.
        contentPadding = PaddingValues(top = LayoutState.topPad + LayoutState.fixedBlock, bottom = LayoutState.bottomPad + 18.dp)
    ) {
        item {
            // Tocadas recentemente do aprovado: grade de 4 capas que
            // cabe na largura, sem rolagem lateral, so quando ha
            // recentes de verdade guardados.
            if (recents.isNotEmpty()) {
                Spacer(Modifier.height(28.dp))
                SectionHead("Tocadas recentemente")
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    recents.take(4).forEach { song ->
                        Column(modifier = Modifier.weight(1f).tap { onPlay(recents, song, null) }) {
                            SizedImage(
                                song.albumArtUri, 360,
                                Modifier.fillMaxWidth().aspectRatio(1f)
                                    
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(ThemeState.colors.surface2),
                                song.album
                            )
                            Text(song.title, color = if (song.id == currentId) TintState.accent else ThemeState.colors.text, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, letterSpacing = (-0.01).sp, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 9.dp))
                            Text(song.artist, color = ThemeState.colors.muted, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 1.dp))
                        }
                    }
                    repeat(4 - recents.take(4).size) { Spacer(Modifier.weight(1f)) }
                }
            }
            Spacer(Modifier.height(30.dp))
            SectionHead("Músicas") { onSeeAll(Tab.Musicas) }
            Spacer(Modifier.height(12.dp))
        }
        items(songs.take(12), key = { it.id }) { song ->
            SongRow(song, song.id == currentId, song.id in favorites, { onFavorite(song) }, { onPlay(songs, song, null) },
                onMore = onMore?.let { more -> { more(song) } })
        }
        item {
            Spacer(Modifier.height(14.dp))
            SectionHead("Álbuns") { onSeeAll(Tab.Albuns) }
            Spacer(Modifier.height(12.dp))
            // .grade-albuns: 2 colunas, vao 22 x 16, capa raio 18 com sombra.
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                albums.chunked(2).forEach { rowAlbums ->
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        rowAlbums.forEach { song ->
                            Column(modifier = Modifier.weight(1f).tap { onAlbum(song.albumKey) }) {
                                SizedImage(
                                    song.albumArtUri, 540,
                                    Modifier.fillMaxWidth().aspectRatio(1f)
                                        
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(ThemeState.colors.surface2),
                                    song.album
                                )
                                Text(song.album, color = ThemeState.colors.text, fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = (-0.15).sp, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 11.dp))
                                Text(song.artist, color = ThemeState.colors.muted, fontSize = 13.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 1.dp))
                            }
                        }
                        if (rowAlbums.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            Spacer(Modifier.height(30.dp))
            SectionHead("Artistas") { onSeeAll(Tab.Artistas) }
            Spacer(Modifier.height(12.dp))
            // .grade-artistas: 4 colunas, foto redonda, nome 12.5sp centrado.
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                artists.chunked(4).forEach { rowArtists ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowArtists.forEach { artist ->
                            Column(
                                modifier = Modifier.weight(1f).tap { onArtist(artist) },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ArtistPhoto(
                                    artist,
                                    songs,
                                    Modifier.fillMaxWidth().aspectRatio(1f)
                                        .clip(CircleShape)
                                )
                                Text(artist, color = ThemeState.colors.text, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp, lineHeight = 16.sp, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 9.dp))
                            }
                        }
                        repeat(4 - rowArtists.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
            Spacer(Modifier.height(30.dp))
            SectionHead("Playlists", actionLabel = "Nova playlist") { onNewPlaylist() }
            Spacer(Modifier.height(12.dp))
            // .grade-playlists do aprovado: Favoritas e as playlists
            // proprias em grade de 2, capa em mosaico das primeiras
            // musicas, vao de 16 entre cartoes e 22 entre linhas.
            val playlistCards: List<Pair<String, () -> Unit>> =
                listOf("favoritas" to onFavorites) +
                    playlists.map { "pl-${it.id}" to { onPlaylist(it.id) } }
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                playlistCards.chunked(2).forEach { rowCards ->
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        rowCards.forEach { (key, open) ->
                            val pl = playlists.firstOrNull { "pl-${it.id}" == key }
                            Column(modifier = Modifier.weight(1f).tap { open() }) {
                                if (pl == null) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().aspectRatio(1.55f)
                                            
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(Brush.linearGradient(listOf(EmeryDeep, Blue, EmeryLight))),
                                        contentAlignment = Alignment.Center
                                    ) { LineIcon(LineIcons.heartFill, Color.White, Modifier.size(44.dp)) }
                                    Text("Favoritas", color = ThemeState.colors.text, fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = (-0.15).sp, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 10.dp))
                                    Text(if (favorites.size == 1) "1 música" else "${favorites.size} músicas", color = ThemeState.colors.muted, fontSize = 13.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont, modifier = Modifier.padding(top = 1.dp))
                                } else {
                                    val covers = pl.songIds.mapNotNull { id -> songsById[id] }
                                        .distinctBy { it.albumKey }.take(4)
                                    Box(
                                        modifier = Modifier.fillMaxWidth().aspectRatio(1.55f)
                                            
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(ThemeState.colors.surface2),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        when {
                                            covers.isEmpty() ->
                                                LineIcon(LineIcons.listPlay, ThemeState.colors.faint, Modifier.size(40.dp), 1.7f)
                                            covers.size == 1 ->
                                                SizedImage(covers[0].albumArtUri, 540, Modifier.fillMaxSize(), pl.name)
                                            else -> Column(modifier = Modifier.fillMaxSize()) {
                                                covers.chunked(2).forEach { rowCovers ->
                                                    Row(modifier = Modifier.weight(1f)) {
                                                        rowCovers.forEach { cover ->
                                                            SizedImage(cover.albumArtUri, 360, Modifier.weight(1f).fillMaxSize(), pl.name)
                                                        }
                                                        if (rowCovers.size == 1) Box(modifier = Modifier.weight(1f).fillMaxSize().background(ThemeState.colors.surface2))
                                                    }
                                                }
                                                if (covers.size <= 2) Box(modifier = Modifier.weight(1f).fillMaxWidth().background(ThemeState.colors.surface2))
                                            }
                                        }
                                    }
                                    Text(pl.name, color = ThemeState.colors.text, fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = (-0.15).sp, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 10.dp))
                                    Text(if (pl.songIds.size == 1) "1 música" else "${pl.songIds.size} músicas", color = ThemeState.colors.muted, fontSize = 13.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont, modifier = Modifier.padding(top = 1.dp))
                                }
                            }
                        }
                        if (rowCards.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
@Composable
private fun ArtistPhoto(artist: String, songs: List<Song>, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val identity = remember(songs, artist) { artistIdentity(artist, songs) }
    val photo by produceState<File?>(null, artist, identity) {
        value = null
        value = withContext(Dispatchers.IO) { ArtistArt.thumb(context, artist, identity) }
    }
    Box(modifier = modifier.background(ThemeState.colors.card), contentAlignment = Alignment.Center) {
        val thumb = photo
        if (thumb != null) {
            SizedImage(thumb, 480, Modifier.fillMaxSize(), artist)
        } else {
            LineIcon(LineIcons.person, ThemeState.colors.muted, Modifier.size(48.dp))
        }
    }
}

@Composable
private fun AlbumsScreen(songs: List<Song>, onAlbum: (String) -> Unit) {
    val albums = remember(songs) {
        songs.groupBy { it.albumKey }.values
            .sortedBy { it.first().albumKey }
    }
    // Grade em tela cheia rolando por baixo do cabecalho e do titulo
    // fixo: a primeira fileira nasce inteira com respiro abaixo da
    // contagem e derrete no veu longo ao rolar, sem corte seco e
    // sem o nome da aba sumir.
    val gridState = rememberLazyGridState()
    ReportTopVeil(gridState)
    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = LayoutState.topPad + LayoutState.fixedBlock + 22.dp, bottom = LayoutState.bottomPad + 20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        items(albums, key = { it.first().albumKey }) { albumSongs ->
            val first = albumSongs.first()
            Column(modifier = Modifier.tap { onAlbum(first.albumKey) }) {
                SizedImage(first.albumArtUri, 540, Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(18.dp)).background(ThemeState.colors.surface2), first.album)
                Text(first.album, color = ThemeState.colors.text, fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = (-0.15).sp, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 11.dp))
                Text(
                    "${first.artist} · ${albumSongs.size} ${if (albumSongs.size == 1) "música" else "músicas"}",
                    color = ThemeState.colors.muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ArtistsScreen(songs: List<Song>, onArtist: (String) -> Unit) {
    val artists = remember(songs) {
        songs.groupBy { it.artist }.entries
            .map { (artist, list) -> Triple(artist, list.size, list.distinctBy { it.albumKey }.size) }
            .sortedBy { normalize(it.first) }
    }
    // Mesmo cuidado da aba Albuns: grade em tela cheia, titulo e
    // contagem fixos no cabecalho, primeira fileira inteira com
    // respiro e veu longo derretendo os cartoes ao rolar.
    val gridState = rememberLazyGridState()
    ReportTopVeil(gridState)
    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = LayoutState.topPad + LayoutState.fixedBlock + 22.dp, bottom = LayoutState.bottomPad + 20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        items(artists, key = { it.first }) { (artist, songCount, albumCount) ->
            Column(modifier = Modifier.tap { onArtist(artist) }) {
                ArtistPhoto(
                    artist,
                    songs,
                    Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(18.dp))
                )
                Text(artist, color = ThemeState.colors.text, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, letterSpacing = (-0.19).sp, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 11.dp))
                Text(
                    "$songCount ${if (songCount == 1) "música" else "músicas"} · $albumCount ${if (albumCount == 1) "álbum" else "álbuns"}",
                    color = ThemeState.colors.muted, fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun GenresScreen(songs: List<Song>, onGenre: (String) -> Unit) {
    val genres = remember(songs) {
        songs.groupBy { it.genre }.entries.sortedByDescending { it.value.size }
    }
    val topVeilState = rememberLazyListState()
    ReportTopVeil(topVeilState)
    LazyColumn(
        state = topVeilState,
        modifier = Modifier.fillMaxSize(),
        // Titulo e contagem fixos no cabecalho, respiro reservado.
        contentPadding = PaddingValues(top = LayoutState.topPad + LayoutState.fixedBlock, bottom = LayoutState.bottomPad + 18.dp)
    ) {
        items(genres, key = { it.key }) { (genre, genreSongs) ->
            Row(
                modifier = Modifier.fillMaxWidth().tap { onGenre(genre) }
                    .padding(start = 22.dp, end = 24.dp, top = 8.dp, bottom = 8.dp).height(40.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(genre, color = ThemeState.colors.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Text(
                    "${genreSongs.size} músicas",
                    color = ThemeState.colors.muted, fontSize = 13.5.sp, fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.size(10.dp))
                LineIcon(LineIcons.chevronRight, ThemeState.colors.faint, Modifier.size(16.dp), 2f)
            }
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(1.dp).background(ThemeState.colors.line))
        }
    }
}

/** Cor media da parte de baixo da foto: o fundo da pagina continua a imagem. */
private fun extractPhotoColor(file: File): Color? = try {
    val bitmap = BitmapFactory.decodeFile(
        file.absolutePath, BitmapFactory.Options().apply { inSampleSize = 8 }
    )
    bitmap?.let {
        var r = 0L; var g = 0L; var b = 0L; var n = 0L
        for (y in (it.height * 2 / 3) until it.height step 2) {
            for (x in 0 until it.width step 2) {
                val p = it.getPixel(x, y)
                r += android.graphics.Color.red(p)
                g += android.graphics.Color.green(p)
                b += android.graphics.Color.blue(p)
                n++
            }
        }
        it.recycle()
        if (n > 0) Color((r / n).toInt(), (g / n).toInt(), (b / n).toInt()) else null
    }
} catch (_: Exception) { null }

@Composable
private fun ArtistScreen(
    name: String,
    songs: List<Song>,
    currentId: Long,
    favorites: Set<Long>,
    onFavorite: (Song) -> Unit,
    onBack: () -> Unit,
    onPlay: (List<Song>, Song, Boolean?) -> Unit,
    onAlbum: (String) -> Unit,
    onMore: ((Song) -> Unit)? = null
) {
    val context = LocalContext.current
    // Album mais novo primeiro; sem ano fica no fim. Faixas na ordem do disco.
    val albums = remember(songs, name) {
        songs.filter { it.artist == name }.distinctBy { it.albumKey }
            .sortedWith(compareByDescending<Song> { it.year }.thenBy { normalize(it.album) })
    }
    val artistSongs = remember(songs, name, albums) {
        val order = albums.mapIndexed { index, song -> song.albumKey to index }.toMap()
        songs.filter { it.artist == name }.distinctBy { it.id }
            .sortedWith(compareBy<Song> { order[it.albumKey] ?: 0 }.thenBy { it.track })
    }
    val identity = remember(songs, name) { artistIdentity(name, songs) }
    // Foto e biografia nunca derrubam a pagina: erro vira ausencia.
    // A pagina usa so a foto principal (thumb): baixar a galeria
    // inteira do reprodutor aqui gastava rede e bateria sem uso.
    // O cache ja guardado entra como reserva imediata, lido uma vez
    // por artista, nao a cada recomposicao na thread principal.
    val cachedPhotos = remember(name) {
        try { ArtistArt.cachedPhotos(context, name) } catch (_: Exception) { emptyList() }
    }
    val mainPhoto by produceState<File?>(null, name, identity) {
        value = null
        value = try {
            withContext(Dispatchers.IO) { ArtistArt.thumb(context, name, identity) }
        } catch (_: Exception) { null }
    }
    val hero = mainPhoto ?: cachedPhotos.firstOrNull()
    // Enquadramento ajustado da previa aprovada: a foto entra inteira
    // na largura e a altura acompanha a proporcao dela, quadrada na
    // foto oficial da Deezer. Antes a caixa era mais alta que a foto,
    // ampliava e cortava cerca de 5% de cada lateral, justo quem
    // estava na ponta do grupo.
    val heroAspect = remember(hero?.absolutePath, hero?.length()) {
        hero?.let { photoAspect(it) }?.takeIf { it > 0f } ?: 1f
    }
    val heroAspectAnimated by animateFloatAsState(heroAspect, tween(520), label = "foto-artista-proporcao")
    val photoColor by produceState<Color?>(null, hero) {
        value = withContext(Dispatchers.IO) { hero?.let { extractPhotoColor(it) } }
    }
    val biography by produceState<String?>(null, name, identity) {
        value = null
        value = try {
            withContext(Dispatchers.IO) { Biography.fetch(context, name, identity) }
        } catch (_: Exception) { null }
    }
    var expanded by remember(name) { mutableStateOf(false) }
    var allSongs by remember(name) { mutableStateOf(false) }

    val c = ThemeState.colors
    val light = ThemeState.light
    val target = photoColor?.let {
        lerp(c.bg, adjustedTint(it, light, deep = true), if (light) 0.16f else 0.34f)
    } ?: c.bg
    val page by animateColorAsState(target, tween(520), label = "fundo-artista")
    val listState = rememberLazyListState()
    val scrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }
    val barAlpha by animateFloatAsState(if (scrolled) 1f else 0f, tween(220), label = "barra-artista")

    Box(modifier = Modifier.fillMaxSize().background(page)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = LayoutState.bottomPad + 18.dp)
        ) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Foto inteira na largura, sem corte lateral, que se
                    // desfaz na cor dela mais embaixo, com o nome por cima.
                    Box(modifier = Modifier.fillMaxWidth().aspectRatio(heroAspectAnimated)) {
                        val image = hero
                        if (image != null) {
                            SizedImage(image, 1200, Modifier.fillMaxSize(), name)
                        } else {
                            Box(modifier = Modifier.fillMaxSize().background(c.card))
                        }
                        Box(
                            modifier = Modifier.fillMaxSize().background(
                                Brush.verticalGradient(
                                    0.68f to Color.Transparent,
                                    0.89f to page.copy(alpha = 0.72f),
                                    1f to page
                                )
                            )
                        )
                        Text(
                            name, color = c.text, fontSize = 40.sp, lineHeight = 46.sp,
                            letterSpacing = (-1.2).sp, fontWeight = FontWeight.ExtraBold,
                            fontFamily = EmeryFont, maxLines = 2, overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        )
                    }
                    Text(
                        listOf(
                            artistSongs.firstOrNull()?.genre ?: "",
                            if (artistSongs.size == 1) "1 música" else "${artistSongs.size} músicas",
                            if (albums.size == 1) "1 álbum" else "${albums.size} álbuns"
                        ).filter { it.isNotBlank() }.joinToString(" · "),
                        color = c.muted, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold,
                        fontFamily = EmeryFont, modifier = Modifier.padding(top = 4.dp)
                    )
                    if (artistSongs.isNotEmpty()) {
                        Row(
                            modifier = Modifier.padding(top = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.height(48.dp).width(156.dp)
                                    .clip(RoundedCornerShape(999.dp)).background(c.text)
                                    .tap { onPlay(artistSongs, artistSongs.first(), false) },
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinePlayPause(false, Modifier.size(18.dp), c.bg)
                                Text(
                                    "Tocar", color = c.bg, fontSize = 15.5.sp, fontWeight = FontWeight.Bold,
                                    fontFamily = EmeryFont, modifier = Modifier.padding(start = 10.dp)
                                )
                            }
                            Box(
                                modifier = Modifier.size(48.dp).clip(CircleShape)
                                    .background(c.text.copy(alpha = 0.10f))
                                    .tap { onPlay(artistSongs, artistSongs.random(), true) },
                                contentAlignment = Alignment.Center
                            ) { LineIcon(LineIcons.shuffle, c.text, Modifier.size(20.dp), 1.8f) }
                        }
                    }
                    Spacer(Modifier.height(28.dp))
                }
            }
            item {
                SectionHead(
                    "Músicas",
                    actionLabel = if (allSongs) "Mostrar menos" else "Ver todas",
                    onSeeAll = if (artistSongs.size > 5) ({ allSongs = !allSongs }) else null
                )
                Spacer(Modifier.height(8.dp))
            }
            items(if (allSongs) artistSongs else artistSongs.take(5), key = { it.id }) { song ->
                SongRow(song, song.id == currentId, song.id in favorites, { onFavorite(song) },
                    { onPlay(artistSongs, song, null) },
                    onMore = onMore?.let { more -> { more(song) } })
            }
            item {
                Spacer(Modifier.height(28.dp))
                SectionHead("Álbuns")
                Spacer(Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(albums, key = { it.albumKey }) { song ->
                        Column(modifier = Modifier.width(158.dp).tap { onAlbum(song.albumKey) }) {
                            SizedImage(
                                song.albumArtUri, 480,
                                Modifier.size(158.dp).clip(RoundedCornerShape(14.dp)).background(c.surface2),
                                song.album
                            )
                            Text(song.album, color = c.text, fontWeight = FontWeight.Bold, fontSize = 14.sp, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 9.dp))
                            if (song.year > 0) Text(song.year.toString(), color = c.muted, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont)
                        }
                    }
                }
            }
            item {
                val bio = biography
                if (!bio.isNullOrBlank()) {
                    Column(
                        modifier = Modifier.padding(top = 28.dp).tap { expanded = !expanded }
                    ) {
                        SectionHead("Sobre")
                        Text(
                            bio.take(5000).split(Regex("\\n\\s*\\n"))
                                .map { it.trim().replace(Regex("\\s*\\n\\s*"), " ") }
                                .filter { it.isNotBlank() }
                                .joinToString("\n\n"),
                            color = c.muted, fontSize = 15.sp, lineHeight = 23.sp,
                            fontWeight = FontWeight.Medium, fontFamily = EmeryFont,
                            maxLines = if (expanded) Int.MAX_VALUE else 4,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp)
                        )
                        Text(
                            if (expanded) "Ler menos" else "Ler mais",
                            color = c.text, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                            fontFamily = EmeryFont,
                            modifier = Modifier.padding(start = 20.dp, top = 8.dp, bottom = 8.dp)
                        )
                    }
                }
                Spacer(Modifier.height(30.dp))
            }
        }
        // Barra que surge ao rolar, com o nome do artista.
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(page.copy(alpha = 0.97f * barAlpha))
                .statusBarsPadding().height(60.dp)
        ) {
            Text(
                name, color = c.text.copy(alpha = barAlpha), fontSize = 17.sp,
                fontWeight = FontWeight.Bold, fontFamily = EmeryFont, maxLines = 1,
                overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center).fillMaxWidth().padding(horizontal = 68.dp)
            )
            Box(
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 14.dp)
                    .size(44.dp).clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.34f * (1f - barAlpha)))
                    .tap { onBack() },
                contentAlignment = Alignment.Center
            ) {
                LineIcon(
                    LineIcons.chevronLeft, lerp(Color.White, c.text, barAlpha),
                    Modifier.size(23.dp), 2.1f
                )
            }
        }
    }
}

@Composable
private fun AlbumScreen(
    albumKey: String,
    songs: List<Song>,
    currentId: Long,
    onBack: () -> Unit,
    onPlay: (List<Song>, Song, Boolean?) -> Unit,
    onArtist: (String) -> Unit,
    onMore: ((Song) -> Unit)? = null
) {
    val albumSongs = remember(songs, albumKey) {
        songs.filter { it.albumKey == albumKey }.sortedBy { it.track }
    }
    val first = albumSongs.firstOrNull() ?: return
    // Pagina reformulada da previa aprovada: sem o cabecalho global,
    // fundo tingido pela cor da capa derretendo para o fundo da pagina,
    // como na pagina do artista, e so o voltar discreto por cima.
    val context = LocalContext.current
    val c = ThemeState.colors
    val light = ThemeState.light
    val coverColor by produceState<Color?>(null, albumKey) {
        value = null
        value = try {
            withContext(Dispatchers.IO) { extractAlbumColor(context, first) }
        } catch (_: Exception) { null }
    }
    val tintTarget = coverColor?.let {
        lerp(c.bg, adjustedTint(it, light, deep = true), if (light) 0.34f else 0.52f)
    } ?: c.bg
    val tintSoftTarget = coverColor?.let {
        lerp(c.bg, adjustedTint(it, light, deep = true), if (light) 0.16f else 0.26f)
    } ?: c.bg
    val tint by animateColorAsState(tintTarget, tween(650), label = "fundo-album")
    val tintSoft by animateColorAsState(tintSoftTarget, tween(650), label = "fundo-album-suave")
    // Voltar acima da capa, fora dela, como na previa confirmada:
    // respiro de 24dp abaixo da barra de status, botao de 44dp e
    // mais 24dp de espaco ate o topo da capa. Ele fica fixo fora
    // da lista; ao rolar, um veu na cor do fundo tingido surge
    // atras dele para capa e faixas passarem por baixo sem ficar
    // legiveis atras do botao nem escondidas atras dele.
    val statusTop = with(LocalDensity.current) { WindowInsets.statusBars.getTop(this).toDp() }
    val listState = rememberLazyListState()
    val scrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 8
        }
    }
    val veilAlpha by animateFloatAsState(if (scrolled) 1f else 0f, tween(220), label = "veu-album")
    Box(modifier = Modifier.fillMaxSize().background(c.bg)) {
        Box(
            modifier = Modifier.fillMaxWidth().height(560.dp).background(
                Brush.verticalGradient(
                    0f to tint,
                    0.55f to tintSoft,
                    1f to Color.Transparent
                )
            )
        )
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = statusTop + 92.dp, bottom = LayoutState.bottomPad + 18.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SizedImage(first.albumArtUri, 900, Modifier.size(300.dp).clip(RoundedCornerShape(22.dp)).background(ThemeState.colors.surface2), first.album)
                Text(first.album, color = ThemeState.colors.text, fontSize = 32.sp, lineHeight = 39.sp, letterSpacing = (-0.9).sp, fontWeight = FontWeight.Light, fontFamily = EmeryFont, modifier = Modifier.padding(top = 20.dp))
                Row(
                    modifier = Modifier.padding(top = 14.dp).clip(RoundedCornerShape(999.dp))
                        .background(ThemeState.colors.surface)
                        .border(1.dp, ThemeState.colors.line, RoundedCornerShape(999.dp))
                        .tap { onArtist(first.artist) }
                        .padding(start = 5.dp, end = 13.dp, top = 5.dp, bottom = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ArtistPhoto(first.artist, songs, Modifier.size(30.dp).clip(CircleShape))
                    Spacer(Modifier.size(9.dp))
                    Text(first.artist, color = ThemeState.colors.text, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.15).sp, fontFamily = EmeryFont)
                    Spacer(Modifier.size(6.dp))
                    LineIcon(LineIcons.chevronRight, ThemeState.colors.faint, Modifier.size(15.dp), 2f)
                }
                Text(
                    listOf(
                        first.genre,
                        if (first.year > 0) first.year.toString() else "",
                        "${albumSongs.size} músicas",
                        formatTotalDuration(albumSongs.sumOf { it.durationMs })
                    ).filter { it.isNotBlank() }.joinToString(" · "),
                    color = ThemeState.colors.muted, fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont,
                    modifier = Modifier.padding(top = 9.dp)
                )
            }
            PlayButtons(
                onPlay = { onPlay(albumSongs, albumSongs.first(), false) },
                onShuffle = { onPlay(albumSongs, albumSongs.random(), true) },
                tall = true
            )
            Spacer(Modifier.height(8.dp))
        }
        itemsIndexed(albumSongs, key = { _, song -> song.id }) { index, song ->
            Row(
                modifier = Modifier.fillMaxWidth().tap { onPlay(albumSongs, song, null) }
                    .padding(start = 20.dp, end = 12.dp, top = 7.dp, bottom = 7.dp).height(46.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${index + 1}", color = ThemeState.colors.faint, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont, modifier = Modifier.size(width = 28.dp, height = 20.dp))
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        song.title,
                        color = if (song.id == currentId) TintState.accent else ThemeState.colors.text,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(song.artist, color = ThemeState.colors.muted, fontSize = 13.sp)
                }
                Text(
                    formatDuration(song.durationMs), color = ThemeState.colors.faint,
                    fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(40.dp)
                )
                Spacer(Modifier.width(4.dp))
                if (onMore != null) Box(
                    modifier = Modifier.size(width = 36.dp, height = 44.dp).clip(CircleShape).tap { onMore(song) },
                    contentAlignment = Alignment.Center
                ) { LineIcon(LineIcons.points, ThemeState.colors.muted, Modifier.size(19.dp)) }
            }
        }
        item {
            Spacer(Modifier.height(30.dp))
            SectionHead("Informações")
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier.padding(horizontal = 20.dp).clip(RoundedCornerShape(20.dp))
                    .background(ThemeState.colors.surface)
                    .border(1.dp, ThemeState.colors.line, RoundedCornerShape(20.dp))
            ) {
                val infos = listOfNotNull(
                    if (first.year > 0) "Lançamento" to first.year.toString() else null,
                    if (first.genre.isNotBlank()) "Gênero" to first.genre else null,
                    "Faixas" to albumSongs.size.toString(),
                    "Duração" to formatTotalDuration(albumSongs.sumOf { it.durationMs })
                )
                infos.forEachIndexed { index, (label, value) ->
                    if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(ThemeState.colors.line))
                    Row(
                        modifier = Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, color = ThemeState.colors.muted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont, modifier = Modifier.weight(1f))
                        Text(value, color = ThemeState.colors.text, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
        // Veu fixo atras do voltar, so ao rolar: opaco ate o fim do
        // botao e desvanecendo nos 24dp abaixo dele, na mesma cor do
        // topo tingido. Em repouso ele some e a pagina fica igual a
        // previa, sem faixa de cor sobre a capa.
        if (veilAlpha > 0f) {
            val veilHeight = statusTop + 92.dp
            val opaqueUntil = (statusTop + 68.dp) / veilHeight
            Box(
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth()
                    .height(veilHeight)
                    .background(
                        Brush.verticalGradient(
                            0f to tint.copy(alpha = veilAlpha),
                            opaqueUntil to tint.copy(alpha = veilAlpha),
                            1f to Color.Transparent
                        )
                    )
            )
        }
        // Voltar discreto em botao de vidro sobre o fundo tingido,
        // acima da capa e fora dela, fixo enquanto a pagina rola.
        Box(
            modifier = Modifier.align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(start = 16.dp, top = 24.dp)
                .size(44.dp).clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.34f))
                .tap { onBack() },
            contentAlignment = Alignment.Center
        ) {
            LineIcon(LineIcons.chevronLeft, Color.White, Modifier.size(23.dp), 2.1f)
        }
    }
}

@Composable
private fun GenreScreen(
    name: String,
    songs: List<Song>,
    currentId: Long,
    favorites: Set<Long>,
    onFavorite: (Song) -> Unit,
    onBack: () -> Unit,
    onPlay: (List<Song>, Song, Boolean?) -> Unit,
    onMore: ((Song) -> Unit)? = null
) {
    val genreSongs = remember(songs, name) { songs.filter { it.genre == name } }
    val topVeilState = rememberLazyListState()
    ReportTopVeil(topVeilState)
    LazyColumn(
        state = topVeilState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = LayoutState.topPad, bottom = LayoutState.bottomPad + 18.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                BackTitle(name, onBack)
                Text(
                    "${genreSongs.size} músicas · ${formatTotalDuration(genreSongs.sumOf { it.durationMs })}",
                    color = ThemeState.colors.muted,
                    modifier = Modifier.padding(start = 8.dp, top = 6.dp)
                )
            }
            if (genreSongs.isNotEmpty()) {
                PlayButtons(
                    onPlay = { onPlay(genreSongs, genreSongs.first(), false) },
                    onShuffle = { onPlay(genreSongs, genreSongs.random(), true) }
                )
            }
        }
        items(genreSongs, key = { it.id }) { song ->
            SongRow(song, song.id == currentId, song.id in favorites, { onFavorite(song) }, { onPlay(genreSongs, song, null) },
                onMore = onMore?.let { more -> { more(song) } })
        }
    }
}


@Composable
private fun PlaylistScreen(
    playlist: UserPlaylist,
    songs: List<Song>,
    currentId: Long,
    onBack: () -> Unit,
    onPlay: (List<Song>, Song, Boolean?) -> Unit,
    onMore: (Song) -> Unit,
    onRemove: (Song) -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    val playlistSongs = remember(songs, playlist.songIds) {
        val songsById = songs.associateBy { it.id }
        playlist.songIds.mapNotNull { id -> songsById[id] }
    }
    val topVeilState = rememberLazyListState()
    ReportTopVeil(topVeilState)
    LazyColumn(
        state = topVeilState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = LayoutState.topPad, bottom = LayoutState.bottomPad + 18.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(start = 12.dp, end = 20.dp, top = 8.dp)) {
                BackTitle(playlist.name, onBack)
                Text(
                    listOf(
                        if (playlistSongs.size == 1) "1 música" else "${playlistSongs.size} músicas",
                        formatTotalDuration(playlistSongs.sumOf { it.durationMs })
                    ).joinToString(" · "),
                    color = ThemeState.colors.muted,
                    modifier = Modifier.padding(start = 8.dp, top = 6.dp)
                )
                Row(
                    modifier = Modifier.padding(start = 8.dp, top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.height(38.dp).clip(RoundedCornerShape(999.dp))
                            .background(ThemeState.colors.surface)
                            .border(1.dp, ThemeState.colors.line, RoundedCornerShape(999.dp))
                            .tap { onRename() }.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Renomear", color = ThemeState.colors.text, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont)
                    }
                    Row(
                        modifier = Modifier.height(38.dp).clip(RoundedCornerShape(999.dp))
                            .background(ThemeState.colors.surface)
                            .border(1.dp, ThemeState.colors.line, RoundedCornerShape(999.dp))
                            .tap { onDelete() }.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Apagar", color = ThemeState.colors.text, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont)
                    }
                }
            }
            if (playlistSongs.isNotEmpty()) {
                PlayButtons(
                    onPlay = { onPlay(playlistSongs, playlistSongs.first(), false) },
                    onShuffle = { onPlay(playlistSongs, playlistSongs.random(), true) }
                )
            } else {
                Text(
                    "Nenhuma música ainda. Toque nos três pontos de uma música para adicionar aqui.",
                    color = ThemeState.colors.muted, fontSize = 14.5.sp, lineHeight = 21.sp,
                    fontWeight = FontWeight.Medium, fontFamily = EmeryFont,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 22.dp)
                )
            }
        }
        items(playlistSongs, key = { it.id }) { song ->
            SongRow(
                song, song.id == currentId, false, {}, { onPlay(playlistSongs, song, null) },
                onMore = { onMore(song) }, onRemove = { onRemove(song) }, showFavorite = false
            )
        }
    }
}

/** Folha inferior do aprovado: sobe com mola sobre veu escuro, cartao
 *  arredondado so em cima, respiro interno equilibrado. */
@Composable
private fun BottomSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    // Arrastar para baixo pela pegada fecha, como nos players de
    // referencia; soltar antes do limite volta com mola. Tocar
    // fora tambem fecha. Nada mais fecha a folha sozinho.
    var dragY by remember { mutableFloatStateOf(0f) }
    val sheetScope = rememberCoroutineScope()
    val dismissPx = with(LocalDensity.current) { 90.dp.toPx() }
    val alpha by animateFloatAsState(if (shown) 1f else 0f, tween(280), label = "folha-veu")
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxSize().alpha(alpha)
                .background(Color.Black.copy(alpha = 0.52f)).tap { onDismiss() }
        )
        AnimatedVisibility(
            visible = shown,
            enter = slideInVertically(spring(dampingRatio = 0.86f, stiffness = 320f)) { it },
            exit = slideOutVertically(tween(220)) { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .graphicsLayer { translationY = dragY }
                    .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                    .background(lerp(ThemeState.colors.bg2, TintState.deep, if (TintState.active) 0.10f else 0f))
                    .navigationBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(28.dp)
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onDragEnd = {
                                    if (dragY > dismissPx) onDismiss()
                                    else sheetScope.launch {
                                        animate(dragY, 0f, 0f,
                                            spring(dampingRatio = 0.86f, stiffness = 520f)) { v, _ ->
                                            dragY = v
                                        }
                                    }
                                },
                                onDragCancel = {
                                    sheetScope.launch {
                                        animate(dragY, 0f, 0f,
                                            spring(dampingRatio = 0.86f, stiffness = 520f)) { v, _ ->
                                            dragY = v
                                        }
                                    }
                                }
                            ) { change, dragAmount ->
                                change.consume()
                                dragY = (dragY + dragAmount).coerceAtLeast(0f)
                            }
                        },
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier.size(width = 40.dp, height = 4.5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(ThemeState.colors.surface2)
                    )
                }
                Spacer(Modifier.height(4.dp))
                content()
            }
        }
    }
}

@Composable
private fun SheetTitle(text: String) {
    Text(text, color = ThemeState.colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp, fontFamily = EmeryFont)
}

@Composable
private fun SheetItem(icon: List<String>, label: String, detail: String? = null, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).tap { onClick() }
            .padding(horizontal = 6.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LineIcon(icon, ThemeState.colors.text, Modifier.size(21.dp), 1.8f)
        Text(label, color = ThemeState.colors.text, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold,
            fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 14.dp))
        if (detail != null) Text(detail, color = ThemeState.colors.muted, fontSize = 13.sp,
            fontWeight = FontWeight.Medium, fontFamily = EmeryFont)
    }
}

@Composable
private fun PlaylistPickerSheet(
    song: Song,
    playlists: List<UserPlaylist>,
    onDismiss: () -> Unit,
    onNew: () -> Unit,
    onPick: (UserPlaylist) -> Unit
) {
    BottomSheet(onDismiss) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SizedImage(song.albumArtUri, 150, Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(ThemeState.colors.surface2))
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(song.title, color = ThemeState.colors.text, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(song.artist, color = ThemeState.colors.muted, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                    fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.height(18.dp))
        SheetTitle("Adicionar à playlist")
        Spacer(Modifier.height(8.dp))
        SheetItem(LineIcons.plus, "Nova playlist") { onNew() }
        playlists.forEach { pl ->
            SheetItem(
                LineIcons.listPlay, pl.name,
                if (song.id in pl.songIds) "Já está aqui"
                else if (pl.songIds.size == 1) "1 música" else "${pl.songIds.size} músicas"
            ) { onPick(pl) }
        }
    }
}

/** Menu completo da musica, o mesmo da WebView aprovada: tocar
 *  agora, tocar a seguir, adicionar a fila, playlist, favorita,
 *  album, artista e compartilhar. Toda opcao funciona. */
@Composable
private fun SongOptionsSheet(
    song: Song,
    favorite: Boolean,
    onDismiss: () -> Unit,
    onPlayNow: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onPlaylist: () -> Unit,
    onFavorite: () -> Unit,
    onAlbum: () -> Unit,
    onArtist: () -> Unit,
    onShare: () -> Unit
) {
    BottomSheet(onDismiss) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SizedImage(song.albumArtUri, 150, Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(ThemeState.colors.surface2))
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(song.title, color = ThemeState.colors.text, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${song.artist} · ${song.album} · ${formatDuration(song.durationMs)}",
                    color = ThemeState.colors.muted, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                    fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        SheetItem(LineIcons.playNow, "Tocar agora") { onPlayNow() }
        SheetItem(LineIcons.listPlay, "Tocar a seguir") { onPlayNext() }
        SheetItem(LineIcons.queueAdd, "Adicionar à fila") { onAddToQueue() }
        SheetItem(LineIcons.plus, "Adicionar à playlist") { onPlaylist() }
        SheetItem(
            if (favorite) LineIcons.heartFill else LineIcons.heart,
            if (favorite) "Remover das Favoritas" else "Adicionar às Favoritas"
        ) { onFavorite() }
        SheetItem(LineIcons.album, "Ir para o álbum") { onAlbum() }
        SheetItem(LineIcons.person, "Ir para o artista") { onArtist() }
        SheetItem(LineIcons.share, "Compartilhar") { onShare() }
    }
}

/** Fila atual, igual ao YouTube Music e ao Apple Music: as que ja
 *  passaram visiveis acima, apagadas, a atual em destaque e as
 *  proximas abaixo. Tocar numa anterior ou numa seguinte toca a
 *  musica e a folha continua aberta, quem fecha e o usuario,
 *  arrastando para baixo ou tocando fora. Arrastar pela pegada
 *  reordena as proximas com a linha inteira acompanhando o dedo,
 *  as vizinhas abrindo espaco animadas, o xis remove e Limpar a
 *  seguir esvazia o resto. */
@Composable
private fun QueueSheet(
    queue: List<Song>,
    currentId: Long,
    repeatMode: Int,
    onDismiss: () -> Unit,
    onJump: (Song) -> Unit,
    onRemove: (Song) -> Unit,
    onClear: () -> Unit,
    onMove: (Int, Int) -> Unit
) {
    val currentIndex = queue.indexOfFirst { it.id == currentId }
    // A fila inteira na folha: anteriores acima da atual, como nos
    // players de referencia. A contagem do cabecalho continua
    // sendo so o que vem depois desta.
    val upcoming = if (currentIndex >= 0) queue.drop(currentIndex + 1) else emptyList()
    var dragId by remember { mutableStateOf<Long?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    var overscroll by remember { mutableFloatStateOf(0f) }
    val rowHeight = 62.dp
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (currentIndex - 1).coerceAtLeast(0)
    )
    var viewportHeightPx by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    var settleJob by remember { mutableStateOf<Job?>(null) }
    // A fila muda a cada troca durante o arrasto: ler a viva, nao a
    // capturada quando o gesto comecou, senao a segunda troca usa
    // posicao velha e move a musica errada.
    val liveQueue by rememberUpdatedState(queue)
    val liveCurrentIndex by rememberUpdatedState(currentIndex)
    val rowPx = with(LocalDensity.current) { rowHeight.toPx() }

    // Limita o deslocamento as bordas da lista: com uma musica so
    // a seguir ela nem sai do lugar, e nenhuma linha e cortada
    // pela borda da folha nem espremida fora da lista.
    fun clampOffset(id: Long, offset: Float): Float {
        val up = liveQueue.drop(liveCurrentIndex + 1)
        val i = up.indexOfFirst { it.id == id }
        if (i < 0) return 0f
        return offset.coerceIn(-i * rowPx, (up.lastIndex - i) * rowPx)
    }

    // Passou da metade da linha vizinha, troca de lugar e o dedo
    // continua, sem salto: o deslocamento desconta a linha trocada.
    fun settleSwaps(id: Long) {
        while (dragOffset > rowPx / 2) {
            val from = liveQueue.indexOfFirst { it.id == id }
            if (from < 0 || from >= liveQueue.lastIndex) break
            onMove(from, from + 1)
            dragOffset -= rowPx
        }
        while (dragOffset < -rowPx / 2) {
            val from = liveQueue.indexOfFirst { it.id == id }
            if (from <= liveCurrentIndex + 1) break
            onMove(from, from - 1)
            dragOffset += rowPx
        }
    }

    // Perto da borda da lista ela rola sozinha, como nos players
    // de referencia, e a linha continua debaixo do dedo.
    LaunchedEffect(overscroll) {
        val id = dragId ?: return@LaunchedEffect
        if (overscroll == 0f) return@LaunchedEffect
        while (dragId == id && overscroll != 0f) {
            val consumed = listState.scrollBy(overscroll)
            if (consumed == 0f) break
            dragOffset = clampOffset(id, dragOffset + consumed)
            settleSwaps(id)
            withFrameNanos { }
        }
    }

    // A musica virou com a folha aberta, ou ele tocou numa da
    // fila: a folha continua aberta e a lista acompanha, com a
    // anterior visivel acima da atual em destaque. Se era
    // justamente a arrastada, o arrasto encerra limpo.
    LaunchedEffect(currentId) {
        if (dragId == currentId) {
            settleJob?.cancel(); dragId = null; dragOffset = 0f; overscroll = 0f
        }
        if (dragId == null && currentIndex >= 0) {
            listState.animateScrollToItem((currentIndex - 1).coerceAtLeast(0))
        }
    }

    // Soltar assenta a linha no lugar com mola, sem corte seco.
    fun settle(id: Long) {
        overscroll = 0f
        settleJob?.cancel()
        settleJob = scope.launch {
            animate(dragOffset, 0f, 0f, spring(dampingRatio = 0.86f, stiffness = 520f)) { value, _ ->
                dragOffset = value
            }
            if (dragId == id) dragId = null
            dragOffset = 0f
        }
    }

    BottomSheet(onDismiss) {
        SheetTitle("A seguir")
        Text(
            when {
                upcoming.size == 1 -> "1 música depois desta"
                upcoming.isNotEmpty() -> "${upcoming.size} músicas depois desta"
                repeatMode == Player.REPEAT_MODE_ALL && queue.size > 1 ->
                    "A fila recomeça depois desta"
                else -> "Nada depois desta música"
            },
            color = ThemeState.colors.muted, fontSize = 13.5.sp,
            fontWeight = FontWeight.Medium, fontFamily = EmeryFont,
            modifier = Modifier.padding(top = 5.dp, bottom = 10.dp)
        )
        LazyColumn(
            state = listState,
            userScrollEnabled = dragId == null,
            modifier = Modifier.fillMaxWidth().heightIn(max = 434.dp)
                .onSizeChanged { viewportHeightPx = it.height }
        ) {
            itemsIndexed(queue, key = { _, song -> song.id }) { index, song ->
                val isCurrent = index == currentIndex
                val isPrevious = currentIndex >= 0 && index in 0 until currentIndex
                val dragging = dragId == song.id
                QueueRow(
                    song, current = isCurrent, previous = isPrevious,
                    dragging = dragging,
                    dragOffset = if (dragging) dragOffset else 0f,
                    onTap = { onJump(song) },
                    onRemove = if (isCurrent || isPrevious) null
                        else ({ onRemove(song) }),
                    // Vizinhas abrem espaco animadas; a arrastada
                    // nao anima o lugar, quem manda nela e o dedo.
                    itemModifier = Modifier
                        .zIndex(if (dragging) 1f else 0f)
                        .animateItem(
                            placementSpec = if (dragging) null
                            else spring(dampingRatio = 0.86f, stiffness = 520f)
                        ),
                    dragModifier = Modifier.pointerInput(song.id) {
                        detectVerticalDragGestures(
                            onDragStart = {
                                settleJob?.cancel()
                                if (dragId != song.id) dragOffset = 0f
                                dragId = song.id
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            onDragEnd = { settle(song.id) },
                            onDragCancel = { settle(song.id) }
                        ) { change, dragAmount ->
                            change.consume()
                            dragOffset = clampOffset(song.id, dragOffset + dragAmount)
                            settleSwaps(song.id)
                            // Borda da lista: rola sozinha na
                            // direcao do dedo, velocidade pela
                            // proximidade da borda.
                            val pos = liveQueue.indexOfFirst { it.id == song.id }
                            overscroll = if (pos < 0 || viewportHeightPx == 0) 0f else {
                                val top = (pos - listState.firstVisibleItemIndex) * rowPx -
                                    listState.firstVisibleItemScrollOffset + dragOffset
                                val bottom = top + rowPx
                                val viewport = viewportHeightPx.toFloat()
                                val edge = rowPx * 0.75f
                                when {
                                    bottom > viewport - edge && dragAmount > 0f ->
                                        ((bottom - (viewport - edge)) / edge).coerceIn(0f, 1f) * 14f
                                    top < edge && dragAmount < 0f ->
                                        -((edge - top) / edge).coerceIn(0f, 1f) * 14f
                                    else -> 0f
                                }
                            }
                        }
                    }
                )
            }
        }
        if (upcoming.isNotEmpty()) {
            Row(
                modifier = Modifier.align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(999.dp)).tap { onClear() }
                    .padding(horizontal = 18.dp, vertical = 11.dp)
            ) {
                Text(
                    "Limpar a seguir", color = ThemeState.colors.muted,
                    fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                )
            }
        }
    }
}

@Composable
private fun QueueRow(
    song: Song,
    current: Boolean,
    previous: Boolean = false,
    dragging: Boolean,
    dragOffset: Float,
    onTap: () -> Unit,
    onRemove: (() -> Unit)?,
    dragModifier: Modifier,
    itemModifier: Modifier = Modifier
) {
    Row(
        modifier = itemModifier.fillMaxWidth().height(62.dp)
            .graphicsLayer {
                // Ja passou: apagada, como nos players de
                // referencia, mas continua tocavel na fila.
                alpha = if (previous) 0.45f else 1f
                translationY = dragOffset
                // Levantada sobre as vizinhas, altura inteira,
                // sombra curta que nao vaza nem espreme a linha.
                shadowElevation = if (dragging) 10f else 0f
                shape = RoundedCornerShape(16.dp)
                clip = dragging
            }
            .clip(RoundedCornerShape(16.dp))
            // Fundo opaco ao arrastar: o translucido deixava a
            // vizinha aparecer por dentro e a linha parecia
            // cortada e espremida.
            .background(if (dragging) ThemeState.colors.card else Color.Transparent)
            .then(
                if (dragging) Modifier.border(
                    1.dp, ThemeState.colors.line, RoundedCornerShape(16.dp)
                ) else Modifier
            )
            .tap(enabled = !current) { onTap() }
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SizedImage(song.albumArtUri, 144, Modifier.size(48.dp).clip(RoundedCornerShape(11.dp)).background(ThemeState.colors.surface2))
        Column(modifier = Modifier.weight(1f).padding(start = 13.dp, end = 10.dp)) {
            Text(
                song.title,
                color = if (current) TintState.accent else ThemeState.colors.text,
                fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.15).sp,
                fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(
                if (current) "${song.artist} · Tocando agora" else song.artist,
                color = ThemeState.colors.muted, fontSize = 13.sp,
                fontWeight = FontWeight.Medium, fontFamily = EmeryFont,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            formatDuration(song.durationMs), color = ThemeState.colors.faint,
            fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont
        )
        if (!current && onRemove != null) {
            Box(
                modifier = Modifier.size(width = 36.dp, height = 44.dp)
                    .then(dragModifier),
                contentAlignment = Alignment.Center
            ) { LineIcon(LineIcons.grip, ThemeState.colors.faint, Modifier.size(19.dp), 1.8f) }
            Box(
                modifier = Modifier.size(width = 36.dp, height = 44.dp)
                    .clip(CircleShape).tap { onRemove() },
                contentAlignment = Alignment.Center
            ) { LineIcon(LineIcons.close, ThemeState.colors.muted, Modifier.size(16.dp), 2f) }
        }
    }
}

@Composable
private fun PlaylistNameSheet(
    title: String,
    initial: String,
    existing: List<String>,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial) }
    var error by remember { mutableStateOf<String?>(null) }
    BottomSheet(onDismiss) {
        SheetTitle(title)
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(16.dp))
                .background(ThemeState.colors.surface)
                .border(1.dp, if (error != null) TintState.accent else ThemeState.colors.line, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = name,
                onValueChange = { name = it; error = null },
                singleLine = true,
                textStyle = TextStyle(color = ThemeState.colors.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont),
                cursorBrush = SolidColor(TintState.accent),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    if (name.isEmpty()) Text("Nome da playlist", color = ThemeState.colors.faint, fontSize = 16.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont)
                    inner()
                }
            )
        }
        if (error != null) {
            Text(error!!, color = TintState.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                fontFamily = EmeryFont, modifier = Modifier.padding(top = 8.dp, start = 4.dp))
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(16.dp))
                .background(ThemeState.colors.text)
                .tap {
                    val clean = name.trim()
                    when {
                        clean.isEmpty() -> error = "Dê um nome à playlist"
                        existing.any { normalize(it) == normalize(clean) } ->
                            error = "Já existe uma playlist com esse nome"
                        else -> onConfirm(clean)
                    }
                },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(confirmLabel, color = ThemeState.colors.bg, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont)
        }
    }
}

@Composable
private fun PlaylistDeleteSheet(
    playlist: UserPlaylist,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    BottomSheet(onDismiss) {
        SheetTitle("Apagar ${playlist.name}?")
        Spacer(Modifier.height(8.dp))
        Text(
            "A playlist sai do aplicativo. As músicas continuam na sua biblioteca.",
            color = ThemeState.colors.muted, fontSize = 14.5.sp, lineHeight = 21.sp,
            fontWeight = FontWeight.Medium, fontFamily = EmeryFont
        )
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.weight(1f).height(50.dp).clip(RoundedCornerShape(16.dp))
                    .background(ThemeState.colors.surface)
                    .border(1.dp, ThemeState.colors.line, RoundedCornerShape(16.dp))
                    .tap { onDismiss() },
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
            ) { Text("Cancelar", color = ThemeState.colors.text, fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont) }
            Row(
                modifier = Modifier.weight(1f).height(50.dp).clip(RoundedCornerShape(16.dp))
                    .background(ThemeState.colors.text).tap { onConfirm() },
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
            ) { Text("Apagar", color = ThemeState.colors.bg, fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont) }
        }
    }
}

@Composable
private fun MiniPlayer(
    song: Song,
    pb: PlaybackState,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit = {},
    onOpen: () -> Unit,
    onDismiss: () -> Unit = {}
) {
    // Deslocamento em estado direto, lido so na camada grafica: o
    // dedo manda na hora e nenhuma recomposicao entra no caminho.
    // Antes a posicao da musica era lida no corpo do card e cada
    // atualizacao redesenhava o mini inteiro no meio do gesto, a
    // troca acontecia antes de a faixa nova chegar e o card antigo
    // voltava deslizando para so depois trocar de musica.
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var cardWidth by remember { mutableIntStateOf(0) }
    val enterY = remember { Animatable(90f) }
    LaunchedEffect(Unit) {
        enterY.animateTo(0f, spring(dampingRatio = 0.78f, stiffness = 340f))
    }
    val scope = rememberCoroutineScope()
    val currentSongId by rememberUpdatedState(song.id)
    val nextAction by rememberUpdatedState(onNext)
    val previousAction by rememberUpdatedState(onPrevious)
    val dismissAction by rememberUpdatedState(onDismiss)
    val openAction by rememberUpdatedState(onOpen)
    var settling by remember { mutableStateOf(false) }

    fun settle(velocityX: Float, velocityY: Float) {
        if (settling) return
        settling = true
        val width = cardWidth.toFloat().coerceAtLeast(320f)
        scope.launch {
            try {
                when {
                    offsetY > 84f || velocityY > 1200f -> {
                        animate(offsetY, 340f, velocityY.coerceAtLeast(0f),
                            spring(dampingRatio = 0.9f, stiffness = 320f)) { v, _ -> offsetY = v }
                        dismissAction()
                    }
                    offsetX < -84f || velocityX < -1100f -> {
                        val oldId = currentSongId
                        // Sai inteiro de cena seguindo o dedo, troca a
                        // faixa e so entra de volta quando a musica
                        // nova chegou, sem o card antigo reaparecer.
                        animate(offsetX, -width * 1.04f, velocityX,
                            spring(dampingRatio = 0.94f, stiffness = 330f)) { v, _ -> offsetX = v }
                        nextAction()
                        var waited = 0
                        while (currentSongId == oldId && waited < 400) {
                            delay(16); waited += 16
                        }
                        offsetX = width * 1.04f
                        animate(offsetX, 0f, -velocityX.coerceIn(0f, 900f),
                            spring(dampingRatio = 0.86f, stiffness = 300f)) { v, _ -> offsetX = v }
                    }
                    offsetX > 84f || velocityX > 1100f -> {
                        val oldId = currentSongId
                        animate(offsetX, width * 1.04f, velocityX,
                            spring(dampingRatio = 0.94f, stiffness = 330f)) { v, _ -> offsetX = v }
                        previousAction()
                        var waited = 0
                        while (currentSongId == oldId && waited < 400) {
                            delay(16); waited += 16
                        }
                        offsetX = -width * 1.04f
                        animate(offsetX, 0f, -velocityX.coerceIn(-900f, 0f),
                            spring(dampingRatio = 0.86f, stiffness = 300f)) { v, _ -> offsetX = v }
                    }
                    else -> {
                        launch {
                            animate(offsetY, 0f, velocityY,
                                spring(dampingRatio = 0.78f, stiffness = 330f)) { v, _ -> offsetY = v }
                        }
                        animate(offsetX, 0f, velocityX,
                            spring(dampingRatio = 0.78f, stiffness = 330f)) { v, _ -> offsetX = v }
                    }
                }
            } finally {
                settling = false
            }
        }
    }
    Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
            .onSizeChanged { cardWidth = it.width }
            // Gesto fora da camada traduzida: a posicao do dedo e
            // medida no no que recebe o toque, entao com o
            // pointerInput dentro da graphicsLayer o card media o
            // proprio deslocamento, o arrasto lento realimentava a
            // medida e o card tremia descendo devagar. Fora da
            // camada as coordenadas ficam estaveis e o card segue o
            // dedo liso, como no SwipeToDismiss do Compose. Os
            // botoes, filhos dentro da camada, continuam consumindo
            // a descida e nao arrastam o card.
            .pointerInput(Unit) {
                // Gesto proprio medindo o deslocamento total desde o
                // toque: o eixo trava pelo movimento dominante e o
                // card acompanha o dedo sem o salto do limiar, que
                // antes engolia o comeco do arrasto e soltava de uma
                // vez. Velocidade medida pelo rastreador do sistema.
                val slop = viewConfiguration.touchSlop
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (down.isConsumed || settling) return@awaitEachGesture
                    val tracker = VelocityTracker()
                    tracker.addPosition(down.uptimeMillis, down.position)
                    var axis = 0
                    var totalX = 0f
                    var totalY = 0f
                    var released = false
                    while (!released) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                            ?: break
                        tracker.addPosition(change.uptimeMillis, change.position)
                        // Soltou ou cancelou: pressed vira falso nos
                        // dois casos. changedToUpOrCanceled nao existe
                        // na API publica do Compose e quebrou o build.
                        if (!change.pressed) {
                            released = true
                            if (axis != 0) {
                                change.consume()
                                val velocity = tracker.calculateVelocity()
                                settle(velocity.x, velocity.y)
                            } else if (change.changedToUp()) {
                                // Toque curto sem arrasto abre o
                                // reprodutor, tratado aqui dentro do
                                // gesto. Antes um clickable depois do
                                // pointerInput consumia o toque na
                                // descida e a checagem de consumido
                                // abortava todo arrasto: o card nao
                                // avancava, nao voltava e nem descia
                                // para remover. So os botoes, filhos
                                // do card, consomem a descida agora.
                                change.consume()
                                openAction()
                            }
                            break
                        }
                        totalX = change.position.x - down.position.x
                        totalY = change.position.y - down.position.y
                        if (axis == 0 &&
                            (kotlin.math.abs(totalX) > slop || kotlin.math.abs(totalY) > slop)
                        ) {
                            axis = if (kotlin.math.abs(totalX) >= kotlin.math.abs(totalY)) 1 else 2
                        }
                        if (axis == 1) {
                            change.consume()
                            val limit = cardWidth.toFloat().coerceAtLeast(320f) * 0.96f
                            val moved = totalX - slop * if (totalX > 0f) 1f else -1f
                            offsetX = moved.coerceIn(-limit, limit)
                        } else if (axis == 2) {
                            change.consume()
                            offsetY = (totalY - slop).coerceAtLeast(0f)
                        }
                    }
                }
            }
            .graphicsLayer {
                translationY = offsetY + enterY.value
                translationX = offsetX
                val shrink = 1f - (offsetY / 900f).coerceIn(0f, 0.04f)
                scaleX = shrink; scaleY = shrink
                val width = cardWidth.toFloat().coerceAtLeast(320f)
                alpha = (1f - (offsetY / 420f).coerceIn(0f, 0.75f)) *
                    (1f - (kotlin.math.abs(offsetX) / (width * 0.92f)).coerceIn(0f, 0.88f))
                // Sombra na mesma camada do gesto: acompanha o arrasto
                // e desvanece junto, sem sumir cortada na barra.
                shadowElevation = 20.dp.toPx() * alpha
                shape = RoundedCornerShape(20.dp)
                clip = true
            }
            .clip(RoundedCornerShape(20.dp))
            .background(TintState.deep.copy(alpha = 0.42f))
            .background(ThemeState.colors.glass.copy(alpha = 0.72f))
            .border(1.dp, if (TintState.active) TintState.accent.copy(alpha = 0.28f) else ThemeState.colors.line, RoundedCornerShape(20.dp))
    ) {
        MiniPlayerProgress(pb)
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 9.dp, end = 10.dp, top = 9.dp, bottom = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SizedImage(song.albumArtUri, 150, Modifier.size(50.dp).clip(RoundedCornerShape(13.dp)).background(ThemeState.colors.surface2))
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(song.title, color = ThemeState.colors.text, fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(song.artist, color = ThemeState.colors.muted, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Box(modifier = Modifier.size(46.dp).clip(CircleShape).tap { onToggle() }, contentAlignment = Alignment.Center) {
                OutlinePlayPause(pb.playing, Modifier.size(22.dp), ThemeState.colors.text)
            }
            Box(modifier = Modifier.size(46.dp).clip(CircleShape).tap { onNext() }, contentAlignment = Alignment.Center) {
                OutlineSkip(next = true, modifier = Modifier.size(22.dp), ThemeState.colors.text)
            }
        }
    }
}

/** So este trecho le a posicao; o resto do mini player nao redesenha. */
@Composable
private fun androidx.compose.foundation.layout.BoxScope.MiniPlayerProgress(pb: PlaybackState) {
    val progress = if (pb.durationMs > 0) (pb.positionMs.toFloat() / pb.durationMs).coerceIn(0f, 1f) else 0f
    Box(
        modifier = Modifier.fillMaxWidth(progress).height(2.5.dp)
            .align(Alignment.TopStart).background(TintState.accent, RoundedCornerShape(999.dp))
    )
}

@Composable
private fun OutlinePlayPause(playing: Boolean, modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.09f
        if (playing) {
            drawLine(color, Offset(size.width * 0.34f, size.height * 0.18f), Offset(size.width * 0.34f, size.height * 0.82f), stroke, StrokeCap.Round)
            drawLine(color, Offset(size.width * 0.66f, size.height * 0.18f), Offset(size.width * 0.66f, size.height * 0.82f), stroke, StrokeCap.Round)
        } else {
            val path = Path().apply {
                moveTo(size.width * 0.30f, size.height * 0.16f)
                lineTo(size.width * 0.82f, size.height * 0.50f)
                lineTo(size.width * 0.30f, size.height * 0.84f)
                close()
            }
            drawPath(path, color, style = Stroke(width = stroke, join = StrokeJoin.Round))
        }
    }
}

@Composable
private fun OutlineSkip(next: Boolean, modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.085f
        val dir = if (next) 1f else -1f
        fun x(v: Float) = if (next) size.width * v else size.width * (1f - v)
        val path = Path().apply {
            moveTo(x(0.18f), size.height * 0.20f)
            lineTo(x(0.62f), size.height * 0.50f)
            lineTo(x(0.18f), size.height * 0.80f)
            close()
        }
        drawPath(path, color, style = Stroke(width = stroke, join = StrokeJoin.Round))
        drawLine(color, Offset(x(0.78f), size.height * 0.20f), Offset(x(0.78f), size.height * 0.80f), stroke, StrokeCap.Round)
    }
}

@Composable
private fun PlayerScreen(
    song: Song,
    identity: ArtistIdentity,
    pb: PlaybackState,
    showPhotos: Boolean,
    lyricsEnabled: Boolean,
    contrast: Boolean,
    favorite: Boolean,
    lyricsOpen: Boolean,
    grooveState: GrooveGalleryState,
    onClose: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onFavorite: () -> Unit,
    onLyrics: () -> Unit,
    onQueue: () -> Unit = {},
    onArtist: () -> Unit,
    onAlbum: () -> Unit,
    onDragChange: (Float) -> Unit = {}
) {
    val context = LocalContext.current
    // Imersivo: a barra de status some ao abrir o reprodutor e volta
    // ao sair, letra incluida. Deslizar do topo mostra por um instante,
    // sem quebrar o gesto de minimizar nem o retorno.
    DisposableEffect(context) {
        val window = (context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        controller?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.statusBars())
        onDispose { controller?.show(WindowInsetsCompat.Type.statusBars()) }
    }
    // A lista vem marcada com o artista dono dela. produceState nao
    // limpa o valor quando a chave muda: na troca de faixa, a primeira
    // composicao ainda enxergava a galeria do artista anterior, a
    // galeria nova nascia com a foto velha e ela so saia ao encostar
    // no limite do percurso, vazando para a musica seguinte. Com a
    // marca, lista de outro artista nunca entra: vale o cache do
    // artista novo, ou vazio com a capa desfocada, e a foto nova
    // entra junto com a musica nova.
    // Cache lido uma vez por artista: o valor inicial do produceState
    // e avaliado a cada recomposicao, e cachedPhotos mexe em arquivo
    // na thread principal.
    val cachedPhotos = remember(song.artist, showPhotos) {
        if (showPhotos) ArtistArt.cachedPhotos(context, song.artist) else emptyList()
    }
    val photoState by produceState<Pair<String, List<File>>>(
        song.artist to cachedPhotos,
        song.artist, showPhotos, identity
    ) {
        value = song.artist to cachedPhotos
        value = song.artist to if (showPhotos) withContext(Dispatchers.IO) { ArtistArt.photos(context, song.artist, identity) }
        else emptyList()
    }
    val photos = if (photoState.first == song.artist) photoState.second
        else cachedPhotos
    var interfaceVisible by remember(song.id) { mutableStateOf(true) }
    // Controles da letra: somem depois de 3s sem toque, voltam com
    // qualquer toque, e o primeiro toque com eles ocultos so mostra,
    // nao pula de linha nem aciona botao escondido. Igual ao aprovado.
    var controlsVisible by remember(song.id) { mutableStateOf(true) }
    var lastTouchMs by remember(song.id) { mutableLongStateOf(System.currentTimeMillis()) }
    fun userTouched() {
        val now = System.currentTimeMillis()
        if (!controlsVisible || now - lastTouchMs > 400) lastTouchMs = now
        controlsVisible = true
    }
    // Antes cada rolagem automatica da letra contava como toque e os
    // controles reapareciam do nada a cada linha. Agora so toque de
    // verdade traz os controles de volta, e eles somem apos 3s parados.
    LaunchedEffect(lyricsOpen, song.id) {
        controlsVisible = true
        lastTouchMs = System.currentTimeMillis()
        if (lyricsOpen) {
            while (true) {
                delay(200)
                if (controlsVisible && System.currentTimeMillis() - lastTouchMs > 3000) {
                    controlsVisible = false
                }
            }
        }
    }
    val controlsAlpha by animateFloatAsState(
        targetValue = if (controlsVisible) 1f else 0f,
        animationSpec = tween(420), label = "controles-letra"
    )
    // Ocultar e mostrar a interface do reprodutor com fade e leve
    // deslize, sem o corte seco de antes.
    val interfaceAlpha by animateFloatAsState(
        targetValue = if (interfaceVisible || lyricsOpen) 1f else 0f,
        animationSpec = tween(480), label = "interface-reprodutor"
    )
    // Oculto: artista e titulo descem juntos ate a base, na mesma
    // forma do exibido, so controles e album somem. Ao exibir sobem
    // juntos e o album volta com eles, mesma mola nos dois sentidos.
    val playerLandscape = LocalConfiguration.current.screenWidthDp >
        LocalConfiguration.current.screenHeightDp
    val infoBottom by animateDpAsState(
        // Oculto um pouco mais baixo, perto da margem sem colar nela,
        // no retrato e no paisagem.
        targetValue = if (interfaceVisible || lyricsOpen) 158.dp
            else if (playerLandscape) 12.dp else 16.dp,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 210f),
        label = "info-reprodutor"
    )
    val lyricsBgAlpha by animateFloatAsState(
        targetValue = if (lyricsOpen) 1f else 0f,
        animationSpec = tween(650), label = "fundo-letra"
    )
    // Minimizar arrastando para baixo, do topo ou da foto: o cartao
    // segue o dedo com a velocidade do gesto, encolhe, arredonda e
    // ganha sombra enquanto mini player e barra reaparecem atras com
    // alfa e deslize proporcionais. Soltar com forca ou passar de um
    // quarto da tela fecha deslizando ate sair; arrasto curto volta
    // por mola com a velocidade que o dedo tinha. Antes era limiar
    // fixo em pixel, encolhimento timido e o fundo vazando seco dos
    // lados, a animacao tosca do print.
    val screenHeightPx = with(LocalDensity.current) {
        LocalConfiguration.current.screenHeightDp.dp.toPx()
    }
    val dragY = remember { Animatable(0f) }
    val enterY = remember { Animatable(screenHeightPx) }
    LaunchedEffect(Unit) {
        enterY.animateTo(0f, spring(dampingRatio = 0.86f, stiffness = 240f))
    }
    val scope = rememberCoroutineScope()
    var dragVelocity by remember { mutableStateOf(0f) }
    var lastDragTime by remember { mutableLongStateOf(0L) }
    fun settleDrag() {
        val velocity = dragVelocity
        dragVelocity = 0f
        scope.launch {
            if (dragY.value > screenHeightPx * 0.24f || velocity > 1500f) {
                val job = launch {
                    dragY.animateTo(
                        screenHeightPx,
                        spring(dampingRatio = 0.94f, stiffness = 260f),
                        initialVelocity = velocity.coerceAtLeast(0f)
                    )
                }
                while (job.isActive) { onDragChange(dragY.value); delay(16) }
                onDragChange(0f)
                // Minimizar fecha o reprodutor inteiro, com letra
                // aberta ou nao. Fechar so a letra e outro gesto: o
                // arrasto alem do topo dentro da propria letra.
                onClose()
                dragY.snapTo(0f)
            } else {
                val job = launch {
                    dragY.animateTo(
                        0f,
                        spring(dampingRatio = 0.78f, stiffness = 340f),
                        initialVelocity = velocity
                    )
                }
                while (job.isActive) { onDragChange(dragY.value); delay(16) }
                onDragChange(0f)
            }
        }
    }
    fun Modifier.playerDrag(): Modifier = this.pointerInput(lyricsOpen, screenHeightPx) {
        detectVerticalDragGestures(
            onDragStart = {
                dragVelocity = 0f
                lastDragTime = 0L
            },
            onVerticalDrag = { change, amount ->
                change.consume()
                val now = change.uptimeMillis
                if (lastDragTime > 0L && now > lastDragTime) {
                    val instant = amount / (now - lastDragTime).toFloat() * 1000f
                    dragVelocity = dragVelocity * 0.65f + instant * 0.35f
                }
                lastDragTime = now
                scope.launch {
                    // Resistencia suave perto do topo: puxar para cima
                    // nao descola o cartao da tela.
                    val next = (dragY.value + amount).coerceAtLeast(0f)
                    dragY.snapTo(next)
                    onDragChange(next)
                }
            },
            onDragEnd = { settleDrag() },
            onDragCancel = { settleDrag() }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize()
            .graphicsLayer {
                val offset = dragY.value + enterY.value
                translationY = offset
                val progress = (offset / screenHeightPx).coerceIn(0f, 1f)
                val shrink = 1f - progress * 0.10f
                scaleX = shrink; scaleY = shrink
                transformOrigin = TransformOrigin(0.5f, 0f)
                shape = RoundedCornerShape((progress * 38f).dp)
                clip = progress > 0.001f
                shadowElevation = progress * 36f
            }
            .background(TintState.deep)
    ) {
        // Foto do artista sangrando a tela inteira, estilo Groove Music:
        // serie de imagens do artista rodando em tela cheia, cruzamento
        // longo em que a imagem que sai desfoca e some enquanto a que
        // entra vem do desfoque, com zoom lento e deriva continua.
        // Com a letra aberta a foto sai de cena: fundo e a capa do
        // album bem desfocada, sem a foto competindo com o texto.
        Box(modifier = Modifier.fillMaxSize().alpha(1f - lyricsBgAlpha)) {
            GrooveArtistPhoto(allPhotos = photos, song = song, state = grooveState, active = pb.playing && !lyricsOpen)
        }
        if (lyricsBgAlpha > 0.01f) {
            Box(modifier = Modifier.fillMaxSize().alpha(lyricsBgAlpha)) {
                LyricsCoverBackground(song = song, contrast = contrast)
            }
        } else {
            // Veu da previa aprovada, sem faixa escura seca: a foto
            // preenche a tela inteira por tras de artista, titulo e
            // controles e derrete aos poucos na base. O veu antigo
            // chegava a 0,88 de preto no fim e transformava a parte
            // de baixo numa faixa separada, com o encontro seco do
            // print entre a foto e o texto. Agora sao os valores da
            // previa: 0,38 no topo sumindo ate 22%, transparente no
            // meio, 0,18 a 66% e 0,62 na base.
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.38f),
                        0.22f to Color.Transparent,
                        0.55f to Color.Transparent,
                        0.66f to Color.Black.copy(alpha = 0.18f),
                        1f to Color.Black.copy(alpha = 0.62f)
                    )
                )
            )
        }

        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().alpha(controlsAlpha * interfaceAlpha)
                    .then(if (!controlsVisible) Modifier.tap { userTouched() } else Modifier)
                    .playerDrag()
                    .padding(start = 12.dp, end = 12.dp, top = 14.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!lyricsOpen) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape).tap { userTouched(); onClose() },
                        contentAlignment = Alignment.Center
                    ) { LineIcon(LineIcons.chevronDown, Color.White, Modifier.size(23.dp)) }
                } else {
                    Row(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                            .tap(enabled = controlsVisible) { userTouched(); onArtist() }.padding(start = 2.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SizedImage(song.albumArtUri, 150, Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(ThemeState.colors.surface2))
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text(song.title, color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.15).sp, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(song.artist, color = Color.White.copy(alpha = 0.66f), fontSize = 13.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                if (!lyricsOpen) Spacer(Modifier.weight(1f))
                if (lyricsEnabled) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape)
                            .background(if (lyricsOpen) Color.White.copy(alpha = 0.13f) else Color.Transparent)
                            .tap(enabled = controlsVisible) { userTouched(); onLyrics() },
                        contentAlignment = Alignment.Center
                    ) { LineIcon(LineIcons.book, Color.White, Modifier.size(23.dp), 1.7f) }
                }
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape).tap(enabled = controlsVisible) { userTouched(); onQueue() },
                    contentAlignment = Alignment.Center
                ) { LineIcon(LineIcons.listPlay, Color.White, Modifier.size(23.dp), 1.7f) }
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape).tap(enabled = controlsVisible) { userTouched(); onFavorite() },
                    contentAlignment = Alignment.Center
                ) {
                    LineIcon(
                        if (favorite) LineIcons.heartFill else LineIcons.heart,
                        Color.White, Modifier.size(23.dp), 1.7f
                    )
                }
            }

            // Letra em tela cheia por baixo dos controles, como no
            // Apple Music: antes a letra morava numa caixa acima dos
            // controles e a linha era cortada seca na borda dessa
            // caixa, com uma faixa vazia embaixo quando os controles
            // sumiam. Agora ela rola por tras, desvanecendo nas
            // bordas, e os controles flutuam sobre ela.
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (lyricsOpen || lyricsBgAlpha > 0.01f) {
                Box(
                    modifier = Modifier.fillMaxSize()
                        .alpha(lyricsBgAlpha)
                        .graphicsLayer {
                            translationY = (1f - lyricsBgAlpha) * 42f
                            // Mascara do topo na propria letra: o texto
                            // desvanece sem retangulo preto sobre o fundo.
                            // O veu antigo comecava de repente logo abaixo
                            // do cabecalho e desenhava a linha de corte do
                            // print, com controles visiveis e ocultos.
                            compositingStrategy = CompositingStrategy.Offscreen
                        }
                        .drawWithContent {
                            drawContent()
                            // Mascara curta, so para a linha nao
                            // cortar seca na borda da caixa: com
                            // 92dp ela comia a segunda linha
                            // anterior inteira, ja apagada pelo
                            // desfoque, como no print.
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black),
                                    startY = 0f,
                                    endY = 56.dp.toPx()
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        }
                ) {
                    LyricsView(
                        song = song, pb = pb, contrast = contrast,
                        controlsVisible = controlsVisible,
                        onSeek = { userTouched(); onSeek(it) },
                        onUserTouch = { userTouched() },
                        onCloseLyrics = { userTouched(); onLyrics() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            if (lyricsOpen) {
                // Embaixo o veu comeca transparente, sem emenda. Em
                // cima nao ha veu: quem desvanece e a propria letra,
                // pela mascara acima, para nao nascer linha nenhuma
                // entre o cabecalho e a lista.
                Box(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(196.dp)
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                0.55f to Color.Black.copy(alpha = 0.28f),
                                1f to Color.Black.copy(alpha = 0.58f)
                            )
                        )
                )
            }
            if (!lyricsOpen) {
                Box(
                    modifier = Modifier.fillMaxSize()
                        .playerDrag()
                        .tap { interfaceVisible = !interfaceVisible }
                        .padding(start = 22.dp, end = 22.dp, top = 6.dp, bottom = infoBottom),
                    contentAlignment = Alignment.BottomStart
                ) {
                    // Artista e titulo ancorados no canto inferior
                    // esquerdo: a base do titulo e sempre infoBottom,
                    // 158dp exibido e 16dp oculto no retrato, 12dp no
                    // paisagem, com a margem esquerda de 22dp. O
                    // album mora em camada propria embaixo do titulo
                    // e a reserva dele encolhe junto com o fade ao
                    // ocultar, entao subtitulo de duas linhas nao
                    // empurra artista e titulo para cima no modo
                    // oculto, nem titulo de varias linhas muda a
                    // base. Antes o album invisivel continuava
                    // ocupando altura na coluna e o bloco oculto
                    // ficava mais alto justamente nas musicas com
                    // subtitulo de duas linhas.
                    var albumHeight by remember { mutableStateOf(36.dp) }
                    val infoDensity = LocalDensity.current
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(bottom = albumHeight * interfaceAlpha)) {
                            Text(
                                song.artist.uppercase(),
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = 13.sp, fontWeight = FontWeight.Bold,
                                letterSpacing = 4.4.sp,
                                modifier = Modifier.tap { onArtist() }.padding(vertical = 3.dp)
                            )
                            Text(
                                song.title,
                                color = Color.White,
                                fontSize = 54.sp,
                                lineHeight = 62.sp,
                                letterSpacing = (-1.7).sp,
                                fontWeight = FontWeight.ExtraLight,
                                fontFamily = EmeryFont,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                // Alinha a primeira letra com artista e
                                // album: o respiro lateral da fonte grande
                                // empurrava o titulo para a direita.
                                modifier = Modifier.offset(x = (-3).dp)
                            )
                        }
                        Text(
                            listOf(song.album, if (song.year > 0) song.year.toString() else "")
                                .filter { it.isNotBlank() }.joinToString(" · "),
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 15.sp, fontWeight = FontWeight.Medium,
                            modifier = Modifier.align(Alignment.BottomStart)
                                .alpha(interfaceAlpha)
                                .onSizeChanged { albumHeight = with(infoDensity) { it.height.toDp() } }
                                .tap { if (interfaceVisible) onAlbum() }
                                .padding(top = 10.dp, bottom = 4.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().alpha(controlsAlpha * interfaceAlpha)
                    .then(if (!controlsVisible) Modifier.tap { userTouched() } else Modifier)
                    .navigationBarsPadding()
                    .padding(start = 22.dp, end = 22.dp, top = 28.dp, bottom = 18.dp)
            ) {
                var seeking by remember(song.id) { mutableStateOf<Float?>(null) }
                var showTotal by remember(song.id) { mutableStateOf(false) }
                val durationMs = if (pb.durationMs > 0) pb.durationMs else song.durationMs
                val progress = seeking ?: if (durationMs > 0) {
                    (pb.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                } else 0f
                // Barra do Groove: o preenchido pega a cor dominante da
                // capa, translucido sobre a foto, bolinha da mesma cor
                // com anel branco fino, crescendo ao arrastar. Um gesto
                // so para toque e arrasto.
                Box(
                    modifier = Modifier.fillMaxWidth().height(26.dp)
                        .pointerInput(durationMs, controlsVisible) {
                            if (!controlsVisible) {
                                detectTapGestures { userTouched() }
                            } else {
                                awaitPointerEventScope {
                                    while (true) {
                                        val down = awaitPointerEvent().changes
                                            .firstOrNull { it.pressed } ?: continue
                                        userTouched()
                                        seeking = (down.position.x / size.width).coerceIn(0f, 1f)
                                        var change = down
                                        while (change.pressed) {
                                            val event = awaitPointerEvent()
                                            change = event.changes.firstOrNull { it.id == down.id } ?: break
                                            seeking = (change.position.x / size.width).coerceIn(0f, 1f)
                                            change.consume()
                                        }
                                        if (durationMs > 0) {
                                            seeking?.let { onSeek((it * durationMs).toLong()) }
                                        }
                                        seeking = null
                                    }
                                }
                            }
                        },
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(999.dp)).background(Color.White.copy(alpha = 0.28f)))
                    Box(modifier = Modifier.fillMaxWidth(progress).height(3.dp).clip(RoundedCornerShape(999.dp)).background(TintState.accent.copy(alpha = 0.92f)))
                    Box(
                        modifier = Modifier.fillMaxWidth(progress).height(16.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        val thumb by animateDpAsState(
                            if (seeking != null) 16.dp else 12.dp,
                            spring(dampingRatio = 0.8f, stiffness = 420f), label = "bolinha-groove"
                        )
                        Box(
                            modifier = Modifier.size(thumb).clip(CircleShape)
                                .background(TintState.accent)
                                .border(2.dp, Color.White.copy(alpha = 0.92f), CircleShape)
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(formatDuration((progress * durationMs).toLong()), color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    // Toque alterna restante e total, como no YouTube,
                    // sem ocultar controles: o toque fica na minutagem.
                    Text(
                        if (showTotal) formatDuration(durationMs)
                        else "-" + formatDuration((durationMs - progress * durationMs).toLong().coerceAtLeast(0)),
                        color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.tap(enabled = controlsVisible && interfaceVisible) {
                            userTouched(); showTotal = !showTotal
                        }.padding(start = 12.dp, top = 4.dp, bottom = 4.dp)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(contentAlignment = Alignment.BottomCenter) {
                        Box(modifier = Modifier.size(54.dp).clip(CircleShape).tap(enabled = controlsVisible) { userTouched(); onShuffle() }, contentAlignment = Alignment.Center) {
                            LineIcon(LineIcons.shuffle, Color.White.copy(alpha = if (pb.shuffle) 1f else 0.72f), Modifier.size(20.dp), 1.5f)
                        }
                        if (pb.shuffle) Box(modifier = Modifier.size(4.dp).offset(y = (-6).dp).clip(CircleShape).background(TintState.accent))
                    }
                    Box(modifier = Modifier.size(54.dp).clip(CircleShape).tap(enabled = controlsVisible) { userTouched(); onPrevious() }, contentAlignment = Alignment.Center) {
                        OutlineSkip(next = false, modifier = Modifier.size(25.dp))
                    }
                    Box(modifier = Modifier.size(68.dp).clip(CircleShape).tap(enabled = controlsVisible) { userTouched(); onToggle() }, contentAlignment = Alignment.Center) {
                        OutlinePlayPause(pb.playing, Modifier.size(38.dp))
                    }
                    Box(modifier = Modifier.size(54.dp).clip(CircleShape).tap(enabled = controlsVisible) { userTouched(); onNext() }, contentAlignment = Alignment.Center) {
                        OutlineSkip(next = true, modifier = Modifier.size(25.dp))
                    }
                    Box(contentAlignment = Alignment.BottomCenter) {
                        Box(modifier = Modifier.size(54.dp).clip(CircleShape).tap(enabled = controlsVisible) { userTouched(); onRepeat() }, contentAlignment = Alignment.Center) {
                            LineIcon(LineIcons.repeat, Color.White.copy(alpha = if (pb.repeat != Player.REPEAT_MODE_OFF) 1f else 0.72f), Modifier.size(20.dp), 1.5f)
                        }
                        if (pb.repeat == Player.REPEAT_MODE_ONE) {
                            Text("1", color = TintState.accent, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.align(Alignment.TopEnd).offset(x = (-8).dp, y = 7.dp))
                        }
                        if (pb.repeat != Player.REPEAT_MODE_OFF) Box(modifier = Modifier.size(4.dp).offset(y = (-6).dp).clip(CircleShape).background(TintState.accent))
                    }
                }
            }
            }
        }
        // Interface oculta: so a foto, artista e titulo na base.
        // Toque em qualquer lugar traz controles e album de volta.
        if (!interfaceVisible && !lyricsOpen) {
            Box(modifier = Modifier.fillMaxSize().tap { interfaceVisible = true })
        }
    }
}

/**
 * Transicao do Groove Music reproduzindo a previa aprovada pelo
 * Emerson na velocidade Calma nas duas orientacoes, linha a linha:
 * foto preenchendo a tela inteira, tamanho fixo durante toda a
 * vida da camada (a previa nao tem zoom animado nem deslocamento
 * por rosto, so o zoom leve fixo da horizontal que garante corte
 * vertical de pelo menos 52% da altura), movimento calmo e
 * constante ate o limite do percurso e, ao encostar no limite, a
 * proxima entra em fade suave de 1,8s, independente dos segundos,
 * sem parada e sem retorno, sentido alternando a cada foto.
 *
 * Valores exatos da previa (escala 390x844, foto 1280x720):
 * velocidade Calma de 16 px/s, fator 3 no percurso lateral da
 * vertical e 0,62 no percurso vertical da horizontal, escalados
 * pelo lado maior da tela sobre 844. Percurso e a parte cortada
 * menos a distancia do fade nas duas pontas, entao a foto que
 * entra nasce encostada no limite dela (s negativo) e a que sai
 * passa de 1 na mesma velocidade durante o fade. Alfa da que
 * entra em smootherstep e blur de 7dp sumindo com o fade; a que
 * sai fica opaca e sem blur por baixo. Primeira foto nasce em
 * s = 0,1 sem fade. Girar mantem a foto e o ponto do percurso,
 * so muda o eixo, e um fade em andamento e cancelado como na
 * previa. Na vertical o percurso completo leva cerca de 19,5s e
 * na horizontal cerca de 16,8s para foto 16:9.
 *
 * Um relogio so, como o requestAnimationFrame da previa: cada
 * quadro soma dt (limitado a 0,05s, igual a previa) em todas as
 * camadas e no fade. A 0.3.20 tinha tres relogios separados
 * (Animatable do percurso, delay do limite e Animatable do fade)
 * mais zoom de 1,0 a 1,12 e centro deslocado pelos rostos, que a
 * previa nao tem: a velocidade aparente variava ao longo da foto
 * e quadros atrasados faziam a posicao saltar para compensar.
 */
private class GrooveLayer(
    val file: File,
    val index: Int,
    val bornAt: Long,
    val initial: Boolean,
    startS: Float
) {
    // s = fracao do percurso: 0 no inicio, 1 ao encostar no limite.
    // Lido so dentro da camada grafica, entao escrever a cada quadro
    // nao recompoe a tela.
    var s by mutableFloatStateOf(startS)
    // Sentido do percurso: foto unica vai e volta na mesma camada,
    // sem fade para si mesma. O fade da mesma imagem em sentidos
    // opostos separava as duas copias e borrava a transicao.
    var directionSign by mutableFloatStateOf(1f)
    // Tempo do fade de entrada; a primeira foto ja nasce visivel.
    var fadeT by mutableFloatStateOf(if (initial) 1.8f else 0f)
    // Impressao da imagem que esta na tela, guardada no nascimento
    // da camada: se a lista atualizar e reordenar os arquivos, a
    // proxima foto continua sendo outra imagem de verdade, nunca
    // a mesma repetida na transicao.
    val fingerprint: LongArray? = photoFingerprint(file)
}

/** Galeria guardada fora do reprodutor: minimizar e voltar pelo
 *  mini na mesma musica restaura foto atual, ciclo, fade e ponto
 *  do movimento. Troca de musica, mesmo minimizado, comeca limpa
 *  com o artista novo. */
private class GrooveGalleryState {
    var artist: String = ""
    var layers by mutableStateOf<List<GrooveLayer>>(emptyList())
    var cycle by mutableStateOf(0)
    var fading by mutableStateOf(false)
}

private data class GrooveGeometry(
    val displayW: Float,
    val displayH: Float,
    val axisX: Boolean,
    val baseScale: Float,
    val overflow: Float,
    val speed: Float,
    val fadeDist: Float,
    val travel: Float
)

private fun grooveGeometry(widthPx: Float, heightPx: Float, aspect: Float): GrooveGeometry {
    val axisX = heightPx >= widthPx
    val displayW = maxOf(widthPx, heightPx * aspect)
    val displayH = maxOf(heightPx, widthPx / aspect)
    val frameAxis = if (axisX) widthPx else heightPx
    val displayAxis = if (axisX) displayW else displayH
    val minOverflow = 0.52f * frameAxis
    val baseScale = maxOf(1f, (frameAxis + minOverflow) / displayAxis)
    val overflow = displayAxis * baseScale - frameAxis
    val speed = 16f * (if (axisX) 3f else 0.62f) * (maxOf(widthPx, heightPx) / 844f)
    val fadeDist = speed * 1.8f
    val travel = maxOf(10f, overflow - 2f * fadeDist)
    return GrooveGeometry(displayW, displayH, axisX, baseScale, overflow, speed, fadeDist, travel)
}

@Composable
private fun GrooveArtistPhoto(allPhotos: List<File>, song: Song, state: GrooveGalleryState, active: Boolean) {
    val context = LocalContext.current
    val photos = remember(allPhotos.map { "${it.absolutePath}|${it.length()}|${it.lastModified()}" }) {
        photosForRotation(allPhotos)
    }
    // Estado guardado fora do reprodutor: minimizar e voltar pelo
    // mini na mesma musica restaura foto atual, ciclo, fade e o
    // ponto exato do movimento, sem voltar a primeira imagem.
    // Troca de musica comeca limpa, com a primeira camada ja na
    // composicao e a foto do artista novo, sem vazar a anterior.
    remember(song.artist) {
        // Mesmo artista, mesma galeria continua, inclusive troca de
        // faixa dele e reabertura pelo mini. Artista novo comeca
        // limpo, sem vazar a foto anterior.
        val restored = state.artist == song.artist &&
            state.layers.isNotEmpty() && state.layers.all { it.file.exists() }
        if (!restored) {
            state.artist = song.artist
            state.cycle = 0
            state.fading = false
            state.layers = if (photos.isEmpty()) emptyList()
                else listOf(GrooveLayer(photos[0], 0, System.currentTimeMillis(), initial = true, startS = 0.1f))
        }
        true
    }
    // Proxima foto de verdade diferente da que esta na tela:
    // varre a lista a partir da atual, inclusive na virada do
    // ciclo, pulando arquivo igual e imagem igual de outra fonte.
    // Lista atualizada e reordenada no meio da musica nao faz a
    // transicao voltar para a mesma imagem.
    fun nextPhotoIndex(list: List<File>, current: GrooveLayer): Int? {
        if (list.isEmpty()) return null
        val currentIndex = list.indexOfFirst { it.absolutePath == current.file.absolutePath }
        for (offset in 1..list.size) {
            val index = (currentIndex + offset).mod(list.size)
            val candidate = list[index]
            if (candidate.absolutePath != current.file.absolutePath &&
                !samePhotoFingerprint(photoFingerprint(candidate), current.fingerprint)
            ) return index
        }
        return null
    }
    // A lista pode crescer quando a busca termina (cache parcial
    // virando galeria completa) sem reiniciar a foto atual: a lista
    // nova entra na proxima troca, lida pelo estado atualizado.
    val latestPhotos by rememberUpdatedState(photos)
    fun prefetch(file: File) {
        try {
            Coil.imageLoader(context).enqueue(
                ImageRequest.Builder(context)
                    .data(file)
                    .size(2560, 2560)
                    .memoryCacheKey("$file@2560")
                    .diskCacheKey("$file@2560")
                    .build()
            )
        } catch (_: Exception) {}
    }
    // Proxima diferente calculada so quando lista ou camada muda,
    // nunca a cada quadro do movimento.
    val currentLayer = state.layers.lastOrNull()
    val nextIndex = remember(
        photos.map { "${it.absolutePath}|${it.length()}|${it.lastModified()}" },
        currentLayer?.file?.absolutePath,
        currentLayer?.fingerprint
    ) { currentLayer?.let { nextPhotoIndex(photos, it) } }
    val latestNextIndex by rememberUpdatedState(nextIndex)
    LaunchedEffect(song.artist, photos.isEmpty()) {
        if (photos.isEmpty()) {
            state.layers = emptyList()
            state.fading = false
            return@LaunchedEffect
        }
        if (state.layers.isEmpty()) {
            // Primeira foto ja no inicio do percurso, sem fade,
            // como na previa (s = 0,1, sentido -1).
            state.cycle = 0
            state.fading = false
            state.layers = listOf(
                GrooveLayer(photos[0], 0, System.currentTimeMillis(), initial = true, startS = 0.1f)
            )
        }
        // Proxima foto diferente decodificada antes da troca,
        // inclusive quando a primeira camada ja nasceu na composicao
        // ou foi restaurada ao reabrir pelo mini.
        nextIndex?.let { prefetch(photos[it]) }
    }
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
        val heightPx = with(LocalDensity.current) { maxHeight.toPx() }
        val latestWidth by rememberUpdatedState(widthPx)
        val latestHeight by rememberUpdatedState(heightPx)
        // O tick da previa: um relogio so avanca todas as camadas e
        // o fade com o mesmo dt, limitado a 0,05s. Quadro atrasado
        // nao faz a foto saltar para compensar o tempo perdido.
        // Relogio so com a musica tocando e a foto em cena: pausado
        // ou com a letra aberta, nenhum quadro e pedido e a foto
        // congela no ponto exato, continuando de onde estava ao
        // voltar, sem salto de tempo (dt recomeca em zero).
        LaunchedEffect(song.artist, active) {
            if (!active) return@LaunchedEffect
            var lastNow = -1L
            var lastAxisX: Boolean? = null
            while (true) {
                withFrameNanos { now ->
                    val dt = if (lastNow < 0L) 0f
                        else minOf(0.05f, (now - lastNow) / 1_000_000_000f)
                    lastNow = now
                    val w = latestWidth
                    val h = latestHeight
                    if (w <= 0f || h <= 0f || state.layers.isEmpty()) return@withFrameNanos
                    val axisX = h >= w
                    if (lastAxisX != null && lastAxisX != axisX && state.fading) {
                        // Girar no meio do fade cancela a troca, como
                        // na previa: sai a que estava saindo e a que
                        // entrava segue do ponto em que esta.
                        val incoming = state.layers.last()
                        incoming.s = maxOf(0f, incoming.s)
                        incoming.fadeT = 1.8f
                        state.layers = listOf(incoming)
                        state.fading = false
                    }
                    lastAxisX = axisX
                    // Uma foto de verdade so, ou nenhuma outra
                    // diferente na lista atualizada: ida e volta
                    // suave na mesma camada, sem fade dela para ela.
                    val single = state.layers.size == 1 && latestNextIndex == null
                    for (layer in state.layers) {
                        val g = grooveGeometry(
                            w, h, photoAspect(layer.file).coerceAtLeast(0.2f)
                        )
                        if (single) {
                            // Uma foto so: vai e volta desacelerando
                            // so perto dos limites, sem parada seca,
                            // sem fade fantasma e sem retorno estranho.
                            // No meio do percurso a velocidade e a
                            // Calma aprovada, constante.
                            val edge = minOf(layer.s, 1f - layer.s)
                            val ease = (edge / 0.08f).coerceIn(0f, 1f)
                            val factor = ease * ease * (3f - 2f * ease)
                            layer.s += layer.directionSign * factor *
                                g.speed * dt / g.travel
                            if (layer.s >= 0.995f) {
                                layer.s = 0.995f
                                layer.directionSign = -1f
                            } else if (layer.s <= 0.005f && layer.directionSign < 0f) {
                                layer.s = 0.005f
                                layer.directionSign = 1f
                            }
                        } else {
                            layer.directionSign = 1f
                            layer.s += g.speed * dt / g.travel
                        }
                        if (layer.fadeT < 1.8f) layer.fadeT += dt
                    }
                    if (state.fading) {
                        if (state.layers.last().fadeT >= 1.8f) {
                            state.layers = listOf(state.layers.last())
                            state.fading = false
                        }
                    } else if (state.layers.last().s >= 1f) {
                        // Encostou no limite: a proxima diferente
                        // entra na hora, independente dos segundos
                        // que o percurso levou, inclusive virando o
                        // ciclo e com a lista atualizada no meio.
                        val current = state.layers.last()
                        val list = latestPhotos
                        val nextIndex = latestNextIndex
                        if (nextIndex != null && nextIndex in list.indices) {
                            state.cycle += 1
                            val nextFile = list[nextIndex]
                            val g = grooveGeometry(
                                w, h, photoAspect(nextFile).coerceAtLeast(0.2f)
                            )
                            val incoming = GrooveLayer(
                                nextFile, state.cycle, System.currentTimeMillis(),
                                initial = false, startS = -g.fadeDist / g.travel
                            )
                            state.layers = listOf(current, incoming)
                            state.fading = true
                            nextPhotoIndex(list, incoming)?.let { prefetch(list[it]) }
                        }
                    }
                }
            }
        }
        if (state.layers.isEmpty()) {
            // Ultimo recurso enquanto a foto oficial nao chega, ou
            // quando o artista nao tem nenhuma: capa desfocada e
            // apagada como fundo, nunca a capa nitida em tela cheia
            // como se fosse a foto.
            if (Build.VERSION.SDK_INT >= 31) {
                SizedImage(
                    song.albumArtUri, 720,
                    Modifier.fillMaxSize().graphicsLayer { scaleX = 1.24f; scaleY = 1.24f }
                        .blur(52.dp).alpha(0.85f),
                    song.album
                )
            } else {
                // Abaixo do Android 12 o Modifier.blur nao existe e a
                // capa apareceria nitida em tela cheia. A versao
                // desfocada gerada uma vez, a mesma do fundo da
                // letra, preenche a tela sem arte legivel.
                val cover by produceState<ImageBitmap?>(
                    synchronized(lyricsCoverCache) { lyricsCoverCache[song.albumKey] },
                    song.albumKey
                ) {
                    value = withContext(Dispatchers.IO) { blurredLyricsCover(context, song) }
                }
                val bmp = cover
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = song.album,
                        contentScale = ContentScale.Crop,
                        filterQuality = FilterQuality.High,
                        modifier = Modifier.fillMaxSize().alpha(0.85f)
                    )
                }
            }
            return@BoxWithConstraints
        }
        for (layer in state.layers) {
            // Identidade pela camada, nao pela posicao na lista: quando
            // a que sai some, a que entrou nao renasce do zero.
            key(song.artist, layer.index, layer.file.absolutePath) {
                GrooveLayerPhoto(
                    layer = layer,
                    widthPx = widthPx,
                    heightPx = heightPx,
                    description = song.artist
                )
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.GrooveLayerPhoto(
    layer: GrooveLayer,
    widthPx: Float,
    heightPx: Float,
    description: String
) {
    val aspect = remember(layer.file) { photoAspect(layer.file).coerceAtLeast(0.2f) }
    val geometry = grooveGeometry(widthPx, heightPx, aspect)
    val direction = if (layer.index % 2 == 0) -1f else 1f
    val density = LocalDensity.current
    val blurPxPerDp = with(density) { 1.dp.toPx() }
    val initial = layer.initial

    Box(
        modifier = Modifier.fillMaxSize().graphicsLayer {
            // Fade da previa: alfa em smootherstep e blur de 7dp
            // sumindo junto. A que sai fica opaca por baixo, sem
            // mergulho de opacidade no meio. A primeira imagem
            // nasce visivel, sem fade.
            val enterRaw = (layer.fadeT / 1.8f).coerceIn(0f, 1f)
            val f = enterRaw * enterRaw * enterRaw *
                (enterRaw * (enterRaw * 6f - 15f) + 10f)
            alpha = if (initial) 1f else f
            val blurDp = if (initial) 0f else (1f - f) * 7f
            renderEffect = if (blurDp > 0.15f && Build.VERSION.SDK_INT >= 31) {
                val radius = blurDp * blurPxPerDp
                BlurEffect(radius, radius, TileMode.Clamp)
            } else null
        }
    ) {
        SizedImage(
            layer.file, 2560,
            Modifier
                // Sangria de 4px nos dois eixos: a geometria ja
                // cobre a tela inteira, mas arredondamento de dp
                // nunca pode abrir uma linha da borda, nem em pe
                // nem deitada. O percurso e a velocidade Calma
                // aprovados nao mudam.
                .requiredSize(
                    with(density) { (geometry.displayW + 4f).toDp() },
                    with(density) { (geometry.displayH + 4f).toDp() }
                )
                .align(Alignment.Center)
                .graphicsLayer {
                    // Tamanho fixo, como a imagem da previa: so a
                    // translacao anda, em velocidade constante, do
                    // limite de um lado ao limite do outro. O eixo
                    // sem corte fica centrado.
                    val traveled = geometry.fadeDist + layer.s * geometry.travel
                    val offset = direction * (traveled - geometry.overflow / 2f)
                    scaleX = geometry.baseScale
                    scaleY = geometry.baseScale
                    translationX = if (geometry.axisX) offset else 0f
                    translationY = if (geometry.axisX) 0f else offset
                },
            description,
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center
        )
    }
}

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
private val lyricsCoverCache = mutableMapOf<String, ImageBitmap?>()

private fun blurredLyricsCover(context: Context, song: Song): ImageBitmap? {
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
private fun boxBlurPass(src: IntArray, w: Int, h: Int, horizontal: Boolean): IntArray {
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
private fun LyricsCoverBackground(song: Song, contrast: Boolean) {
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
 * desfocada. Dentro da linha, a luz anda letra por letra, sem
 * gradiente generico varrendo a frase, sem salto nem levantamento
 * de palavra. Escala igual entre atual e vizinhas, destaque so por
 * brilho e nitidez.
 */
@Composable
private fun LyricsView(
    song: Song,
    pb: PlaybackState,
    contrast: Boolean,
    controlsVisible: Boolean,
    onSeek: (Long) -> Unit,
    onUserTouch: () -> Unit,
    onCloseLyrics: () -> Unit,
    modifier: Modifier = Modifier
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
    // abaixo do cabecalho: a caixa comeca 64dp abaixo do topo, entao
    // dentro dela a ancora fica 44dp mais alta que 32% da caixa.
    fun anchorPx(): Float =
        (viewportHeightPx * 0.32f - 44f * density).coerceAtLeast(72f * density)

    // Posicao interpolada quadro a quadro: a posicao do reprodutor
    // so chega a cada 100ms e a luz letra por letra ficaria em
    // degraus. Quem le este estado e so a linha cantada; a lista
    // inteira nao redesenha por quadro.
    val framePosition = remember(song.id) { mutableLongStateOf(pb.positionMs) }
    LaunchedEffect(song.id) {
        var anchorPos = pb.positionMs.toFloat()
        var anchorFrame = 0L
        var lastSample = pb.positionMs
        while (true) {
            if (!pb.playing) {
                framePosition.value = pb.positionMs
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
                framePosition.value = extrapolated.toLong()
            }
        }
    }
    // So muda quando a linha muda: a posicao quadro a quadro nao
    // redesenha a lista.
    val currentIndex by remember(displayLines, framePosition) {
        derivedStateOf {
            val list = displayLines ?: return@derivedStateOf -1
            val pos = framePosition.value
            var index = -1
            for ((i, line) in list.withIndex()) {
                if (line.timeMs <= pos) index = i else break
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
    var manualToken by remember(song.id) { mutableIntStateOf(0) }
    var lastManualMs by remember(song.id) { mutableLongStateOf(0L) }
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
        while (frames++ < 240) {
            if (manual && !force) break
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
                val stiffness = 52f
                val damping = 2f * kotlin.math.sqrt(stiffness) * 0.92f
                scrollVelocity[0] +=
                    (stiffness * remaining - damping * scrollVelocity[0]) * dt
                step = scrollVelocity[0] * dt
            }
            if (step != 0f) {
                val consumed = listState.scrollBy(step)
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
    }
    fun launchScroll(index: Int, force: Boolean = false) {
        scrollJobRef[0]?.cancel()
        scrollJobRef[0] = scope.launch { scrollToLine(index, force) }
    }
    // O dedo manda quando arrasta, com inercia da propria lista, e
    // depois de 2,8s sem tocar a letra volta assentando pela mola.
    // Rolagem automatica nao conta como toque: era isso que fazia os
    // controles reaparecerem do nada a cada linha.
    LaunchedEffect(manual, manualToken) {
        if (manual) {
            delay(2800)
            while (listState.isScrollInProgress) delay(300)
            manual = false
            if (displayLines?.isNotEmpty() == true) {
                launchScroll(if (currentIndexNow >= 0) currentIndexNow else 0)
            }
        }
    }
    LaunchedEffect(currentIndex, manual, displayLines, viewportHeightPx) {
        if (!manual && !displayLines.isNullOrEmpty() && viewportHeightPx > 0) {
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
                    val now = System.currentTimeMillis()
                    if (now - lastManualMs > 350) {
                        lastManualMs = now
                        manualToken++
                        onUserTouch()
                    }
                }
                val atTop = listState.firstVisibleItemIndex == 0 &&
                    listState.firstVisibleItemScrollOffset == 0
                if (available.y > 0 && atTop && source == NestedScrollSource.Drag) {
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
            } else (screenHeightDp * 0.32f - 64f).dp
            val bottomDp = if (viewportHeightPx > 0) {
                ((viewportHeightPx - anchorPx()) / density).dp
            } else (screenHeightDp * 0.68f).dp
            LazyColumn(
                state = listState,
                modifier = modifier.fillMaxWidth()
                    .onSizeChanged { viewportHeightPx = it.height }
                    .nestedScroll(closeConnection)
                    .pointerInput(song.id) {
                        // Observa o toque sem consumir: traz os
                        // controles de volta sem roubar o gesto da
                        // rolagem nem do toque na linha.
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(
                                    androidx.compose.ui.input.pointer.PointerEventPass.Initial
                                )
                                if (event.changes.any { it.pressed && !it.previousPressed }) {
                                    onUserTouch()
                                }
                            }
                        }
                    },
                contentPadding = PaddingValues(
                    start = 22.dp, end = 22.dp, top = anchorDp, bottom = bottomDp
                ),
                verticalArrangement = Arrangement.spacedBy(26.dp)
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
                        signed == 0 -> 0f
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
                    val blurAnim = animateFloatAsState(
                        targetValue = targetBlur,
                        animationSpec = tween(
                            650,
                            delayMillis = kotlin.math.abs(signed) * 70,
                            easing = smooth
                        ),
                        label = "letra-desfoque"
                    )
                    val blurEffects = remember(index) { mutableMapOf<Int, BlurEffect>() }
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .tap {
                                // Tocar numa linha pula pra aquele
                                // ponto, como no Apple Music. Com
                                // controles ocultos, o primeiro toque
                                // so traz os controles de volta.
                                if (!controlsVisible) {
                                    onUserTouch()
                                } else {
                                    manual = true
                                    manualToken++
                                    onSeek(line.timeMs + 10)
                                    launchScroll(index, force = true)
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .graphicsLayer {
                                // Lido na camada grafica: brilho e
                                // desfoque animam sem recompor a
                                // linha, efeito de renderizacao na
                                // GPU sobre a camada ja desenhada.
                                alpha = opacityAnim.value
                                // Passos de meio dp: raio inteiro
                                // arredondava o desenho de volta para
                                // cima e apagava a diferenca entre
                                // seguinte, segunda e longe.
                                val radiusKey = (blurAnim.value * 2f).roundToInt().coerceIn(0, 8)
                                val radiusDp = radiusKey / 2f
                                renderEffect = if (radiusKey == 0 ||
                                    Build.VERSION.SDK_INT < 31) null
                                else blurEffects.getOrPut(radiusKey) {
                                    BlurEffect(
                                        radiusDp * density,
                                        radiusDp * density,
                                        TileMode.Decal
                                    )
                                }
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
                            contrast = contrast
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

/** Letra com tempo proprio dentro da palavra. */
private class LyricLetter(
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
private class LyricBlock(
    val main: List<LyricLetter>,
    val backing: List<LyricLetter>,
    val backingStartMs: Long?,
    val dots: Boolean,
    val smallMain: Boolean = false
)

private fun buildLyricBlocks(lines: List<LyricLine>): List<LyricBlock> {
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

private fun lyricLetters(
    words: List<LyricWord>,
    lineStartMs: Long,
    lineEndMs: Long,
    backing: Boolean
): List<LyricLetter> {
    if (words.isEmpty()) return emptyList()
    val timed = words.any { it.startMs >= 0 }
    // Sem tempo de palavra, reparte o tempo da linha pelas palavras
    // pelo tamanho, como na previa. O fundo sem tempo entra
    // cantando ainda durante a principal e termina com ela.
    val synthStart = if (backing) {
        lineStartMs + ((lineEndMs - lineStartMs) * 0.55f).toLong()
    } else lineStartMs
    val synthEnd = (lineEndMs - if (backing) 150 else 250)
        .coerceAtLeast(synthStart + 200)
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
                spaceBefore = wordIndex > 0 && letterIndex == 0 &&
                    !word.text.startsWith(" ")
            )
        }
    }
    return letters
}

private fun lyricSmooth(x: Float): Float {
    val t = x.coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

@Composable
private fun LyricLineText(
    block: LyricBlock,
    state: Int,
    positionState: State<Long>?,
    startMs: Long,
    endMs: Long,
    contrast: Boolean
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
            modifier = Modifier.height(38.dp),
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
            fontSize = if (block.smallMain) 20 else 30,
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
                    renderEffect = if (radiusDp <= 0f ||
                        Build.VERSION.SDK_INT < 31) null else BlurEffect(
                        radiusDp * density,
                        radiusDp * density,
                        TileMode.Decal
                    )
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

@Composable
private fun LyricLettersText(
    letters: List<LyricLetter>,
    state: Int,
    positionMs: Long,
    contrast: Boolean,
    fontSize: Int,
    backing: Boolean
) {
    val isCurrent = state == 1
    // Letra que vem em cinza legivel, cantada em branco puro. Sem
    // gradiente varrendo a frase ou a palavra: cada letra clareia
    // no seu proprio tempo, com borda macia entre vizinhas, um
    // instante antes e um instante depois, sem corte seco e sem
    // preenchimento karaoke continuo.
    val base = if (contrast) 0.58f else 0.42f
    Text(
        buildAnnotatedString {
            // Letras vizinhas com o mesmo brilho entram num trecho
            // so: a parte cantada e a que vem viram dois trechos e
            // so as letras da frente da luz sao individuais, para a
            // linha atual redesenhar leve a cada quadro.
            var runText = StringBuilder()
            var runAlpha = -1
            var runGlow = false
            fun flush() {
                if (runText.isEmpty()) return
                withStyle(
                    SpanStyle(
                        color = Color.White.copy(alpha = runAlpha / 200f),
                        shadow = if (runGlow) Shadow(
                            color = Color.White.copy(alpha = 0.35f),
                            blurRadius = 36f
                        ) else null
                    )
                ) { append(runText.toString()) }
                runText = StringBuilder()
            }
            for (letter in letters) {
                var glow = false
                val alpha = when {
                    !isCurrent -> 0.85f
                    else -> {
                        val feather = minOf(
                            90f,
                            (letter.endMs - letter.startMs).toFloat() * 0.85f
                        )
                        when {
                            positionMs <= letter.startMs - feather -> base
                            positionMs >= letter.endMs + feather -> 1f
                            else -> {
                                val p = lyricSmooth(
                                    (positionMs - (letter.startMs - feather)) /
                                        ((letter.endMs - letter.startMs).toFloat() +
                                            feather * 2f)
                                )
                                // Palavra longa segurada ganha so um
                                // brilho suave na letra que acende,
                                // sem crescer nem se mexer.
                                glow = !backing &&
                                    letter.wordEndMs - letter.wordStartMs >= 1100 &&
                                    p > 0.02f && p < 0.98f
                                base + (1f - base) * p
                            }
                        }
                    }
                }
                val quantized = (alpha * 200f).roundToInt()
                if (quantized != runAlpha || glow != runGlow) {
                    flush()
                    runAlpha = quantized
                    runGlow = glow
                }
                if (letter.spaceBefore) runText.append(' ')
                runText.append(letter.text)
            }
            flush()
        },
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
