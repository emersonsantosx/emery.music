package com.emery.music

import androidx.compose.ui.draw.drawBehind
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
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.animation.core.AnimationVector1D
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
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
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt


internal val Blue = Color(0xFF0066FF)

/** Paleta aprovada, escura e clara, trocavel nas configuracoes. */
@androidx.compose.runtime.Immutable
internal data class EmeryColors(
    val bg: Color, val bg2: Color, val card: Color,
    val surface: Color, val surface2: Color,
    val text: Color, val muted: Color, val faint: Color,
    val line: Color, val glass: Color
)
internal val DarkColors = EmeryColors(
    bg = Color(0xFF08090B), bg2 = Color(0xFF101216), card = Color(0xFF14161B),
    surface = Color.White.copy(alpha = 0.055f), surface2 = Color.White.copy(alpha = 0.10f),
    text = Color(0xFFF5F6F8), muted = Color(0xFFF5F6F8).copy(alpha = 0.62f),
    faint = Color.White.copy(alpha = 0.42f), line = Color.White.copy(alpha = 0.09f),
    glass = Color(0xFF0E1014).copy(alpha = 0.82f)
)
internal val LightColors = EmeryColors(
    bg = Color(0xFFF4F5F7), bg2 = Color(0xFFFFFFFF), card = Color(0xFFFFFFFF),
    surface = Color(0xFF0A0E16).copy(alpha = 0.05f), surface2 = Color(0xFF0A0E16).copy(alpha = 0.09f),
    text = Color(0xFF101318), muted = Color(0xFF101318).copy(alpha = 0.62f),
    faint = Color(0xFF101318).copy(alpha = 0.42f), line = Color(0xFF0A0E16).copy(alpha = 0.09f),
    glass = Color(0xFFF8F9FB).copy(alpha = 0.86f)
)
internal fun lerpColors(a: EmeryColors, b: EmeryColors, t: Float) = EmeryColors(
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
internal object LayoutState {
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
    // Quem mandou no veu por ultimo. Ao voltar para uma lista ja
    // rolada, a tela que sai e a que entra trocam na mesma
    // recomposicao: sem dono, o adeus da antiga podia zerar o veu
    // depois de a nova ja ter avisado que esta rolada, e os
    // cartoes passavam legiveis atras do titulo fixo.
    var topVeilOwner: Any? = null
}

/** A tela que rola avisa o veu do topo: materializa nos primeiros
 *  44dp de rolagem, a mesma curva da previa aprovada. */
@Composable
internal fun ReportTopVeil(state: LazyListState) {
    val density = LocalDensity.current
    val fade by remember(state, density) {
        derivedStateOf {
            if (state.firstVisibleItemIndex > 0) 1f
            else with(density) {
                (state.firstVisibleItemScrollOffset.toDp().value / 44f).coerceIn(0f, 1f)
            }
        }
    }
    LaunchedEffect(fade) {
        LayoutState.topVeilOwner = state
        LayoutState.topVeil = fade
    }
    DisposableEffect(state) {
        onDispose {
            if (LayoutState.topVeilOwner === state) {
                LayoutState.topVeilOwner = null
                LayoutState.topVeil = 0f
            }
        }
    }
}

@Composable
internal fun ReportTopVeil(state: LazyGridState) {
    val density = LocalDensity.current
    val fade by remember(state, density) {
        derivedStateOf {
            if (state.firstVisibleItemIndex > 0) 1f
            else with(density) {
                (state.firstVisibleItemScrollOffset.toDp().value / 44f).coerceIn(0f, 1f)
            }
        }
    }
    LaunchedEffect(fade) {
        LayoutState.topVeilOwner = state
        LayoutState.topVeil = fade
    }
    DisposableEffect(state) {
        onDispose {
            if (LayoutState.topVeilOwner === state) {
                LayoutState.topVeilOwner = null
                LayoutState.topVeil = 0f
            }
        }
    }
}

/** Titulo da aba e contagem fixos no cabecalho, acima do veu: ao
 *  rolar eles ficam legiveis e os cartoes derretem por baixo deles,
 *  sem sumir como na 0.3.26, em que moravam dentro da rolagem.
 *  A altura do bloco e o respiro reservado no topo de cada lista,
 *  para a primeira fileira nascer inteira, como na previa aprovada. */
internal val FixedTitleBlock = 92.dp
internal val FixedGreetingBlock = 49.dp
internal data class FixedTabTitle(
    val title: String, val subtitle: String?, val greeting: Boolean = false,
    val sortLabel: String? = null, val onSort: (() -> Unit)? = null
)

internal object ThemeState {
    var colors by mutableStateOf(DarkColors)
    var light by mutableStateOf(false)
}

/** Aviso com desfazer, um por vez: desfavoritar e remover da
 *  playlist mostram a pilula sobre a barra de baixo por alguns
 *  segundos. Quem executa a volta e quem chamou, pelo mesmo
 *  caminho da acao original. */
internal object UndoState {
    var message by mutableStateOf<String?>(null)
        private set
    var serial by mutableLongStateOf(0L)
        private set
    private var action: (() -> Unit)? = null

    fun show(text: String, undo: () -> Unit) {
        message = text
        action = undo
        serial += 1
    }

    fun undo() {
        val pending = action
        dismiss()
        pending?.invoke()
    }

    fun dismiss() {
        message = null
        action = null
    }
}

/** Tema inicial lido das preferencias antes da primeira tela:
 *  sem isto o tema claro nascia escuro por um instante, porque o
 *  estado comecava no escuro e so corrigia depois da composicao.
 *  "sistema" le o uiMode atual do aparelho. */
internal fun initialLightTheme(context: Context): Boolean {
    val theme = try {
        context.getSharedPreferences("emery", Context.MODE_PRIVATE)
            .getString("tema", "escuro") ?: "escuro"
    } catch (_: Exception) { "escuro" }
    return when (theme) {
        "claro" -> true
        "sistema" -> {
            val night = context.resources.configuration.uiMode and
                android.content.res.Configuration.UI_MODE_NIGHT_MASK
            night != android.content.res.Configuration.UI_MODE_NIGHT_YES
        }
        else -> false
    }
}

internal fun applyInitialTheme(context: Context): Boolean {
    val light = initialLightTheme(context)
    ThemeState.light = light
    ThemeState.colors = if (light) LightColors else DarkColors
    return light
}

/** Barras do sistema na cor do tema, com icones claros ou
 *  escuros conforme o fundo: barra preta sobre tema claro era o
 *  resto do tema de abertura fixo. */
internal fun applySystemBars(activity: Activity, light: Boolean) {
    val window = activity.window
    val bg = if (light) LightColors.bg else DarkColors.bg
    val argb = android.graphics.Color.argb(
        (bg.alpha * 255).toInt(), (bg.red * 255).toInt(),
        (bg.green * 255).toInt(), (bg.blue * 255).toInt()
    )
    window.statusBarColor = argb
    window.navigationBarColor = argb
    window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(argb))
    val controller = WindowCompat.getInsetsController(window, window.decorView)
    controller.isAppearanceLightStatusBars = light
    controller.isAppearanceLightNavigationBars = light
}
// Padrao da identidade emery.: azul, nao o laranja de antes.
internal val EmeryDeep = Color(0xFF0047B3)
internal val EmeryLight = Color(0xFF4D94FF)

/**
 * Cor predominante do album tocando, estilo Samsung Music: o app inteiro
 * e tingido por ela, fundo, destaques, barra de baixo, mini player e
 * opcoes de destaque, com transicao suave ao trocar de musica. Sem
 * musica, com capa cinza ou preta, ou ao fechar o mini player, o
 * padrao e o azul emery nos dois temas.
 * A marca ry continua azul: identidade nao muda com o album.
 */
internal object TintState {
    var accent by mutableStateOf(EmeryLight)
    var deep by mutableStateOf(EmeryDeep)
    var active by mutableStateOf(false)
}

internal val albumTintCache = mutableMapOf<String, Color?>()

/** Extrai a cor predominante da capa amostrando pixels saturados. */
internal fun extractAlbumColor(context: Context, song: Song): Color? {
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
    // Falha nao entra no cache: capa indisponivel num instante
    // nao pode condenar o album ao azul para sempre na sessao.
    if (result != null) {
        synchronized(albumTintCache) { albumTintCache[song.albumKey] = result }
    }
    return result
}

internal fun adjustedTint(raw: Color?, light: Boolean, deep: Boolean): Color {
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
// Inter Tight na interface inteira, a tipografia da identidade
// visual emery., baixada uma vez pelo Google Fonts. Ela e mais
// estreita que a Manrope anterior, entao nada aperta nem corta:
// os tamanhos, espacamentos e alturas de linha aprovados ficam.
internal val FontsProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)
internal val InterTight = GoogleFont("Inter Tight")
internal val EmeryFont = FontFamily(
    Font(googleFont = InterTight, fontProvider = FontsProvider, weight = FontWeight.ExtraLight),
    Font(googleFont = InterTight, fontProvider = FontsProvider, weight = FontWeight.Light),
    Font(googleFont = InterTight, fontProvider = FontsProvider, weight = FontWeight.Normal),
    Font(googleFont = InterTight, fontProvider = FontsProvider, weight = FontWeight.Medium),
    Font(googleFont = InterTight, fontProvider = FontsProvider, weight = FontWeight.SemiBold),
    Font(googleFont = InterTight, fontProvider = FontsProvider, weight = FontWeight.Bold),
    Font(googleFont = InterTight, fontProvider = FontsProvider, weight = FontWeight.ExtraBold)
)
// A marca continua a mesma: cabecalho e. music e emery.| do
// Sobre nos pesos leves da identidade.
internal val BrandFont = FontFamily(
    Font(googleFont = InterTight, fontProvider = FontsProvider, weight = FontWeight.Light),
    Font(googleFont = InterTight, fontProvider = FontsProvider, weight = FontWeight.Normal),
    Font(googleFont = InterTight, fontProvider = FontsProvider, weight = FontWeight.Medium)
)

/**
 * Estado de reproducao isolado: quem le a posicao e so a barra de progresso,
 * o mini player e a linha cantada. Antes a posicao morava na raiz e cada
 * atualizacao redesenhava a tela inteira, lista incluida, 2 a 10 vezes por segundo.
 */
internal class PlaybackState {
    var currentId by mutableLongStateOf(Long.MIN_VALUE)
    var playing by mutableStateOf(false)
    var positionMs by mutableLongStateOf(0L)
    var durationMs by mutableLongStateOf(0L)
    var shuffle by mutableStateOf(false)
    var repeat by mutableIntStateOf(Player.REPEAT_MODE_OFF)
    /** Falso na ultima da fila sem repetir: o botao de proxima apaga. */
    var hasNext by mutableStateOf(true)
}

/** Imagem sempre com tamanho alvo: capa de 3000px nao e decodificada
 *  inteira para uma linha de 52dp. O alvo cai num balde comum
 *  (160, 256, 384...): a mesma capa na linha, na folha e na fila
 *  compartilha uma decodificacao so, em vez de uma por tamanho
 *  pedido, 144, 150, 156 e afins. */
@Composable
internal fun SizedImage(
    model: Any?, sizePx: Int, modifier: Modifier = Modifier, description: String? = null,
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center
) {
    val context = LocalContext.current
    val bucket = remember(sizePx) {
        listOf(160, 256, 384, 512, 768, 960, 1280)
            .minByOrNull { kotlin.math.abs(it - sizePx) } ?: sizePx
    }
    val request = remember(model, bucket) {
        ImageRequest.Builder(context)
            .data(model)
            .size(bucket, bucket)
            .crossfade(false)
            .memoryCacheKey("$model@$bucket")
            .diskCacheKey("$model@$bucket")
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


internal val photoAspectCache = mutableMapOf<String, Float>()

internal fun photoAspect(file: File): Float {
    val cacheKey = file.absolutePath + "@" + file.length()
    synchronized(photoAspectCache) { photoAspectCache[cacheKey]?.let { return it } }
    val aspect = try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outHeight > 0) bounds.outWidth.toFloat() / bounds.outHeight else 0f
    } catch (_: Exception) { 0f }
    // Falha nao entra no cache: arquivo ainda chegando nao fixa a
    // proporcao errada para a sessao inteira.
    if (aspect > 0f) {
        synchronized(photoAspectCache) { photoAspectCache[cacheKey] = aspect }
        return aspect
    }
    return 1f
}

/** Galeria do reprodutor: fotos horizontais e quadradas nas duas
 *  orientacoes, sem separar por retrato e paisagem. Foto em pe so
 *  entra se nao houver nenhuma horizontal ou quadrada, para o
 *  reprodutor nao ficar sem foto do artista. */
internal fun photosForRotation(photos: List<File>): List<File> {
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



/** Cinza translucido do destaque de toque: aparece igual no vidro
 *  escuro dos reprodutores e nas folhas claras. */
private val TouchTint = Color(0xFF8A8F98)

/**
 * Nivel do destaque de toque, de 0 a 1. Sobe rapido e, mesmo num
 * toque curtissimo, chega a aparecer antes de sumir devagar.
 */
internal suspend fun Animatable<Float, AnimationVector1D>.flashOut() {
    if (value < 1f) animateTo(1f, tween(60))
    animateTo(0f, tween(260))
}

/**
 * Toque com resposta no padrao do app, sem o ripple do Material.
 * O formato sai do tamanho do proprio elemento: botao pequeno
 * encolhe com um halo redondo, linha e pilula acendem e cedem de
 * leve, peca grande como a capa so encolhe e esmaece. Use
 * [feedback] = false em veu, fundo e escudo, que nao sao botoes.
 * [hold] segura a acao um instante para o destaque ser visto em
 * menu que fecha no proprio toque.
 */
@Composable
internal fun Modifier.tap(
    enabled: Boolean = true,
    feedback: Boolean = true,
    hold: Boolean = false,
    onClick: () -> Unit
): Modifier {
    val source = remember { MutableInteractionSource() }
    if (!feedback) {
        return this.clickable(
            interactionSource = source, indication = null,
            enabled = enabled, onClick = onClick
        )
    }
    val level = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val action by rememberUpdatedState(onClick)
    var waiting by remember { mutableStateOf(false) }
    LaunchedEffect(source) {
        var job: Job? = null
        source.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    job?.cancel()
                    job = launch { level.animateTo(1f, tween(70)) }
                }
                is PressInteraction.Release -> {
                    job?.cancel()
                    job = launch { level.flashOut() }
                }
                is PressInteraction.Cancel -> {
                    job?.cancel()
                    job = launch { level.animateTo(0f, tween(180)) }
                }
            }
        }
    }
    return this
        .clickable(
            interactionSource = source, indication = null,
            enabled = enabled,
            onClick = {
                if (!hold) action()
                else if (!waiting) {
                    waiting = true
                    scope.launch {
                        delay(110)
                        waiting = false
                        action()
                    }
                }
            }
        )
        .graphicsLayer {
            val p = level.value
            if (p > 0f) {
                val button = size.width <= 100.dp.toPx() && size.height <= 100.dp.toPx()
                val large = size.height > 100.dp.toPx()
                val shrink = when {
                    button -> 0.14f
                    large -> 0.035f
                    else -> 0.02f
                }
                scaleX = 1f - shrink * p
                scaleY = 1f - shrink * p
                if (large) alpha = 1f - 0.18f * p
            }
        }
        .drawWithContent {
            drawContent()
            val p = level.value
            if (p <= 0f || size.height > 100.dp.toPx()) return@drawWithContent
            if (size.width <= 100.dp.toPx()) {
                drawCircle(
                    TouchTint.copy(alpha = 0.30f * p),
                    radius = size.minDimension / 2f * (0.75f + 0.25f * p)
                )
            } else {
                drawRoundRect(
                    TouchTint.copy(alpha = 0.22f * p),
                    cornerRadius = CornerRadius(14.dp.toPx())
                )
            }
        }
}

/**
 * Estado do gesto que abre a previa flutuante estilo Apple: o item
 * pressionado guarda onde esta na janela e para onde o dedo vai
 * depois que o cartao aparece. E esse dedo, ainda encostado, que
 * arrasta ate uma opcao e solta sobre ela para executar. Soltar
 * sem apontar para opcao nenhuma mantem o menu aberto para tocar.
 * Os tres pontinhos nao passam por aqui: eles continuam abrindo a
 * folha aprovada, sem previa flutuante.
 */
internal object FloatingPressState {
    var requested by mutableStateOf(false)

    // Saida do cartao ja comecou: o fundo le isto para desfazer o
    // desfoque junto com o cartao, nos mesmos 200ms da saida dele.
    // Sem isto o blur so comecava a voltar depois que o cartao ja
    // tinha sumido, e ainda levava os 450ms da entrada, entao a
    // tela ficava desfocada um tempinho depois de fechar.
    var closing by mutableStateOf(false)
        private set
    var anchor by mutableStateOf<Rect?>(null)
    var pointer by mutableStateOf<Offset?>(null)
    var gestureActive by mutableStateOf(false)
    var pointerId by mutableStateOf<PointerId?>(null)
    private var lastPointerId: PointerId? = null
    var releaseSerial by mutableLongStateOf(0L)
    var releaseBaseSerial by mutableLongStateOf(0L)
    var consumedReleaseSerial by mutableLongStateOf(0L)

    // Nenhuma opcao nasce destacada: o menu pode aparecer bem
    // debaixo do dedo parado que segurou o item, e isso nao e
    // apontar para opcao nenhuma. O destaque so arma depois que
    // o dedo arrasta de verdade, alem do limiar de arrasto, a
    // partir de onde estava quando o cartao abriu. Uma vez
    // armado, quem manda e a posicao: entrar numa opcao destaca,
    // voltar para fora apaga. Soltar sem arrastar nao executa
    // nada e mantem o menu aberto para tocar.
    var dragArmed by mutableStateOf(false)
        private set
    private var dragOrigin: Offset? = null
    private var dragThresholdPx: Float = Float.MAX_VALUE

    // Posicao do dedo nas coordenadas da raiz, observada na
    // passagem inicial antes de qualquer escala ou desfoque do
    // fundo: o destaque cai exatamente debaixo do dedo.
    fun observePointer(id: PointerId, position: Offset) {
        if (gestureActive) {
            if (id == pointerId) {
                pointer = position
                if (!dragArmed) {
                    val origin = dragOrigin
                    if (origin == null) {
                        dragOrigin = position
                    } else if ((position - origin).getDistance() >
                        dragThresholdPx
                    ) {
                        dragArmed = true
                    }
                }
            }
        } else {
            lastPointerId = id
            pointer = position
        }
    }

    fun begin(anchor: Rect?, id: PointerId, dragThresholdPx: Float) {
        this.anchor = anchor
        pointerId = id
        if (lastPointerId != id) pointer = null
        dragOrigin = pointer
        this.dragThresholdPx = dragThresholdPx
        dragArmed = false
        gestureActive = true
        closing = false
        requested = true
        releaseBaseSerial = releaseSerial
        consumedReleaseSerial = releaseSerial
    }

    fun beginAccessibility(anchor: Rect?) {
        this.anchor = anchor
        pointer = null
        pointerId = null
        dragOrigin = null
        dragArmed = false
        gestureActive = false
        closing = false
        requested = true
        releaseBaseSerial = releaseSerial
        consumedReleaseSerial = releaseSerial
    }

    fun release() {
        gestureActive = false
        releaseSerial += 1
    }

    fun cancel() {
        gestureActive = false
    }

    fun markReleaseConsumed(serial: Long) {
        consumedReleaseSerial = serial
    }

    fun beginClosing() {
        closing = true
    }

    fun clearRequest() {
        requested = false
        closing = false
        anchor = null
        pointer = null
        pointerId = null
        dragOrigin = null
        dragArmed = false
        gestureActive = false
    }
}

private enum class PressOutcome { Up, Cancelled }

/**
 * Toque e pressionar e segurar de item de biblioteca, no padrao do
 * Apple Music e do YouTube Music: com o dedo no item ele encolhe de
 * leve e escurece um pouco, sem ripple generico; ao atingir o tempo
 * de segurar vibra curto, igual a pegar a pegada da fila, e abre a
 * previa flutuante. O gesto nao morre ai: o dedo continua sendo
 * acompanhado, arrastar ate uma opcao destaca ela e soltar sobre
 * ela executa, como o Emerson pediu depois de aprovar a previa.
 * Soltar sem apontar para opcao nenhuma mantem o menu aberto.
 * Comecar a rolar cancela o gesto, sem menu no meio da rolagem, e
 * soltar depois de segurar nao toca nem abre a pagina. Coracao,
 * tres pontinhos e xis usam haptic = false e segurar vazio:
 * continuam so no toque, consomem o segurar antes do item de baixo
 * e nao disparam o menu da linha.
 */
@Composable
internal fun Modifier.press(
    enabled: Boolean = true,
    haptic: Boolean = true,
    onClick: () -> Unit,
    onLongPress: () -> Unit
): Modifier {
    var pressed by remember { mutableStateOf(false) }
    var coordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val feedback = LocalHapticFeedback.current
    val currentOnClick by rememberUpdatedState(onClick)
    val currentOnLongPress by rememberUpdatedState(onLongPress)
    val scale by animateFloatAsState(
        if (pressed) 0.97f else 1f,
        spring(dampingRatio = 0.86f, stiffness = 520f),
        label = "segurar-escala"
    )
    // Destaque so enquanto o toque dura: linha acende de leve,
    // botao pequeno ganha o halo e cartao grande esmaece. Nada fica
    // aceso depois, para nao parecer selecionado.
    val level = remember { Animatable(0f) }
    var touched by remember { mutableStateOf(false) }
    LaunchedEffect(pressed) {
        if (pressed) {
            touched = true
            level.animateTo(1f, tween(90))
        } else if (touched) {
            level.flashOut()
            touched = false
        }
    }
    return this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            if (size.height > 100.dp.toPx()) alpha = 1f - 0.18f * level.value
        }
        .drawWithContent {
            drawContent()
            val p = level.value
            if (p <= 0f || size.height > 100.dp.toPx()) return@drawWithContent
            if (size.width <= 100.dp.toPx()) {
                drawCircle(
                    TouchTint.copy(alpha = 0.30f * p),
                    radius = size.minDimension / 2f * (0.75f + 0.25f * p)
                )
            } else {
                drawRoundRect(
                    TouchTint.copy(alpha = 0.18f * p),
                    cornerRadius = CornerRadius(14.dp.toPx())
                )
            }
        }
        .onGloballyPositioned { coordinates = it }
        // Mantem as acoes que o combinedClickable dava ao TalkBack,
        // sem mudar o gesto de toque.
        .semantics {
            onClick {
                if (!enabled) {
                    false
                } else {
                    FloatingPressState.clearRequest()
                    currentOnClick()
                    true
                }
            }
            if (haptic) {
                onLongClick(label = "Abrir opções") {
                    if (!enabled) {
                        false
                    } else {
                        feedback.performHapticFeedback(
                            HapticFeedbackType.LongPress
                        )
                        FloatingPressState.beginAccessibility(
                            coordinates?.boundsInWindow()
                        )
                        currentOnLongPress()
                        true
                    }
                }
            }
        }
        .pointerInput(enabled, haptic) {
            if (!enabled) return@pointerInput
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = true)
                // Botao pequeno de dentro da linha, coracao, tres
                // pontinhos e xis, consome o toque ja na descida:
                // a linha de baixo espera toque nao consumido, entao
                // ela nao encolhe nem escurece junto. Sem isso os
                // dois acendiam ao mesmo tempo e a faixa toda
                // parecia selecionada ao tocar nos tres pontinhos,
                // como o Emerson relatou. So o botao acende.
                if (!haptic) down.consume()
                pressed = true
                var outcome: PressOutcome? = null
                // Botao pequeno consome o segurar mais cedo, para o
                // item de baixo nunca abrir o menu por cima dele.
                val finished = withTimeoutOrNull(if (haptic) 430L else 250L) {
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        when {
                            change == null -> {
                                outcome = PressOutcome.Cancelled
                                break
                            }
                            change.changedToUp() -> {
                                outcome = if (change.isConsumed) {
                                    PressOutcome.Cancelled
                                } else {
                                    change.consume()
                                    PressOutcome.Up
                                }
                                break
                            }
                            !change.pressed || change.isConsumed -> {
                                outcome = PressOutcome.Cancelled
                                break
                            }
                            (change.position - down.position).getDistance() >
                                viewConfiguration.touchSlop -> {
                                // Rolagem: nao consome, a lista
                                // assume o gesto sem menu no meio.
                                outcome = PressOutcome.Cancelled
                                break
                            }
                        }
                    }
                    true
                }
                if (finished != null) {
                    pressed = false
                    if (outcome == PressOutcome.Up) {
                        // Toque comum e tres pontinhos abrem a folha
                        // aprovada, nunca a previa flutuante.
                        FloatingPressState.clearRequest()
                        currentOnClick()
                    }
                    return@awaitEachGesture
                }
                if (down.isConsumed) {
                    // Um botao de dentro ja pegou o segurar.
                    pressed = false
                    return@awaitEachGesture
                }
                if (!haptic) {
                    down.consume()
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                            ?: break
                        change.consume()
                        // Soltou ou cancelou: pressed vira falso
                        // nos dois casos, igual ao MiniPlayer.
                        if (!change.pressed) break
                    }
                    pressed = false
                    return@awaitEachGesture
                }
                feedback.performHapticFeedback(HapticFeedbackType.LongPress)
                FloatingPressState.begin(
                    anchor = coordinates?.boundsInWindow(),
                    id = down.id,
                    dragThresholdPx = viewConfiguration.touchSlop
                )
                currentOnLongPress()
                var released = false
                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id }
                        ?: break
                    change.consume()
                    if (change.changedToUp()) {
                        released = true
                        FloatingPressState.release()
                        break
                    }
                    if (!change.pressed) break
                }
                if (!released) FloatingPressState.cancel()
                pressed = false
            }
        }
}

/**
 * Navegar na musica pressionando por dois segundos e arrastando,
 * pedido do Emerson: tocar na tela, segurar dois segundos e
 * arrastar para os lados escolhe a parte da musica, para frente
 * arrastando para a direita e para tras para a esquerda. A musica
 * nao para enquanto arrasta, continua tocando de onde estava, e
 * so ao soltar vai para a parte escolhida. O indicador de vidro
 * mostra o tempo alvo, a diferenca e a barra acompanhando o dedo.
 *
 * O gesto so observa na passagem inicial e nao consome nada antes
 * de armar: toque curto continua ocultando e mostrando, arrasto
 * que comeca antes dos dois segundos continua sendo o gesto de
 * sempre, minimizar no reprodutor, volume e troca de musica no
 * carro e rolagem da letra. Depois de armar ele consome o resto
 * do toque, entao soltar nao oculta, nao pula de linha da letra
 * nem troca de musica. Quem chama decide onde pode armar, fora
 * dos botoes e da barra de progresso, que ja tem o arrasto dela.
 * Segundo dedo cancela sem buscar, igual a soltar fora do gesto.
 */
internal class LongPressScrubState {
    var active by mutableStateOf(false)
    var targetMs by mutableLongStateOf(0L)
    var startMs by mutableLongStateOf(0L)
}

@Composable
internal fun Modifier.longPressScrub(
    state: LongPressScrubState,
    // Tempo segurando ate armar: dois segundos no reprodutor,
    // um segundo no modo carro, a pedido do Emerson, para
    // navegar sem tirar a atencao da estrada por tanto tempo.
    holdMs: Long = 2000L,
    canArm: (Offset, Int, Int) -> Boolean,
    durationMs: () -> Long,
    positionMs: () -> Long,
    onActivate: () -> Unit,
    onSeek: (Long) -> Unit
): Modifier {
    val feedback = LocalHapticFeedback.current
    val currentCanArm by rememberUpdatedState(canArm)
    val currentDuration by rememberUpdatedState(durationMs)
    val currentPosition by rememberUpdatedState(positionMs)
    val currentOnActivate by rememberUpdatedState(onActivate)
    val currentOnSeek by rememberUpdatedState(onSeek)
    return this.pointerInput(state) {
        awaitPointerEventScope {
            var downId: PointerId? = null
            var downPos = Offset.Zero
            var downWallMs = 0L
            var candidate = false
            var blocked = false
            fun activate() {
                val duration = currentDuration()
                if (duration <= 0L) {
                    candidate = false
                    return
                }
                // A musica seguiu tocando durante os dois segundos:
                // a navegacao parte de onde ela esta agora, nao de
                // onde estava quando o dedo encostou.
                state.startMs = currentPosition().coerceIn(0L, duration)
                state.targetMs = state.startMs
                state.active = true
                feedback.performHapticFeedback(HapticFeedbackType.LongPress)
                currentOnActivate()
            }
            while (true) {
                // Dedo parado nao gera evento: sem o prazo, os dois
                // segundos so seriam percebidos no primeiro
                // movimento depois deles.
                val event = if (candidate && !state.active) {
                    val remaining = holdMs -
                        (System.currentTimeMillis() - downWallMs)
                    withTimeoutOrNull(remaining.coerceAtLeast(1L)) {
                        awaitPointerEvent(PointerEventPass.Initial)
                    }
                } else {
                    awaitPointerEvent(PointerEventPass.Initial)
                }
                if (event == null) {
                    if (candidate && !state.active) activate()
                    continue
                }
                if (blocked) {
                    event.changes.forEach { it.consume() }
                    if (event.changes.none { it.pressed }) blocked = false
                    continue
                }
                // Segundo dedo: cancela a navegacao sem buscar e
                // espera todos soltarem para nao armar de novo no
                // mesmo toque.
                if (downId != null &&
                    event.changes.any { it.pressed && it.id != downId }
                ) {
                    if (state.active) {
                        state.active = false
                        event.changes.forEach { it.consume() }
                    }
                    candidate = false
                    downId = null
                    blocked = true
                    continue
                }
                val change = event.changes.firstOrNull { it.id == downId }
                    ?: event.changes.firstOrNull()
                    ?: continue
                when {
                    change.pressed && !change.previousPressed -> {
                        if (downId == null) {
                            downId = change.id
                            downPos = change.position
                            downWallMs = System.currentTimeMillis()
                            candidate = currentDuration() > 0L &&
                                currentCanArm(
                                    change.position, size.width, size.height
                                )
                        }
                    }
                    change.pressed && change.id == downId -> {
                        if (state.active) {
                            change.consume()
                            val duration = currentDuration()
                            if (duration > 0L) {
                                // 360dp de arrasto atravessam a
                                // musica inteira, no retrato e no
                                // paisagem do carro: preciso o
                                // bastante para escolher a parte e
                                // curto o bastante para chegar ao
                                // comeco ou ao fim sem soltar.
                                val dxDp = (change.position.x - downPos.x) /
                                    density
                                state.targetMs = (
                                    state.startMs +
                                        (dxDp / 360f * duration).toLong()
                                    ).coerceIn(0L, duration)
                            }
                        } else if (candidate) {
                            if ((change.position - downPos).getDistance() >
                                viewConfiguration.touchSlop
                            ) {
                                // Mexeu antes dos dois segundos: e
                                // o gesto de sempre, sem consumir.
                                candidate = false
                            } else if (
                                System.currentTimeMillis() - downWallMs >= holdMs
                            ) {
                                activate()
                                if (state.active) change.consume()
                            }
                        }
                    }
                    !change.pressed && change.previousPressed &&
                        change.id == downId -> {
                        if (state.active) {
                            change.consume()
                            val target = state.targetMs
                            state.active = false
                            // Cancelamento do sistema nao busca:
                            // so soltar de verdade vai para a parte.
                            if (event.type == PointerEventType.Release) {
                                currentOnSeek(target)
                            }
                        }
                        candidate = false
                        downId = null
                    }
                    !change.pressed && change.id == downId -> {
                        state.active = false
                        candidate = false
                        downId = null
                    }
                }
            }
        }
    }
}

/** Indicador da navegacao: vidro no centro, igual ao volume do
 *  carro, tempo alvo grande, diferenca para onde a musica esta e
 *  barra acompanhando o dedo. Some suave ao soltar. */
@Composable
internal fun BoxScope.LongPressScrubHud(
    state: LongPressScrubState,
    durationMs: Long
) {
    val hudAlpha by animateFloatAsState(
        targetValue = if (state.active) 1f else 0f,
        animationSpec = tween(220), label = "navegar-musica"
    )
    if (hudAlpha > 0.01f) {
        val fraction = if (durationMs > 0L) {
            (state.targetMs.toFloat() / durationMs.toFloat())
                .coerceIn(0f, 1f)
        } else 0f
        val delta = state.targetMs - state.startMs
        Column(
            modifier = Modifier.align(Alignment.Center)
                .alpha(hudAlpha)
                .graphicsLayer {
                    val scale = 0.94f + 0.06f * hudAlpha
                    scaleX = scale
                    scaleY = scale
                }
                .width(248.dp)
                // Sem sombra, igual ao volume do carro: com o
                // fundo translucido ela vazava para dentro do
                // cartao como um retangulo atras da barrinha.
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xFF0A0D14).copy(alpha = 0.72f))
                .border(
                    1.dp, Color.White.copy(alpha = 0.24f),
                    RoundedCornerShape(26.dp)
                )
                .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                when {
                    delta > 0L -> "+" + formatDuration(delta)
                    delta < 0L -> "-" + formatDuration(-delta)
                    else -> "Arraste para navegar"
                },
                color = TintState.accent,
                fontSize = 14.sp, lineHeight = 14.sp,
                fontWeight = FontWeight.Bold, fontFamily = EmeryFont
            )
            Text(
                formatDuration(state.targetMs),
                color = Color.White,
                fontSize = 42.sp, lineHeight = 42.sp,
                fontWeight = FontWeight.ExtraBold, fontFamily = EmeryFont
            )
            Box(
                modifier = Modifier.fillMaxWidth().height(16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                // Trilha e preenchimento num desenho so, sem
                // camadas recortadas, igual ao volume do carro.
                Canvas(modifier = Modifier.fillMaxWidth().height(6.dp)) {
                    val radius = CornerRadius(size.height / 2f, size.height / 2f)
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.28f),
                        size = size,
                        cornerRadius = radius
                    )
                    if (fraction > 0f) {
                        drawRoundRect(
                            color = TintState.accent,
                            size = Size(
                                maxOf(size.width * fraction, size.height),
                                size.height
                            ),
                            cornerRadius = radius
                        )
                    }
                }
                Box(
                    modifier = Modifier.fillMaxWidth(fraction).height(16.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Box(
                        modifier = Modifier.size(14.dp).clip(CircleShape)
                            .background(Color.White)
                            .border(2.dp, TintState.accent, CircleShape)
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    formatDuration(state.startMs),
                    color = Color.White.copy(alpha = 0.62f),
                    fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    fontFamily = EmeryFont
                )
                Spacer(Modifier.weight(1f))
                Text(
                    formatDuration(durationMs),
                    color = Color.White.copy(alpha = 0.62f),
                    fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    fontFamily = EmeryFont
                )
            }
        }
    }
}

/**
 * Icones de linha portados dos SVG aprovados do WebView, mesmo viewBox 24,
 * mesmo traco. Nada de icone Material preenchido nem glifo de texto:
 * era isso que deixava a barra de baixo e as configuracoes genericas.
 * Prefixos: C = circulo cx cy r, R = retangulo x y w h raio, F = caminho preenchido.
 */
internal object LineIcons {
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
    // Letras: aspas grandes preenchidas, alternativa 4 da previa
    // escolhida pelo Emerson, sem anel nenhum em volta. Desenho
    // exato da previa, ja transformado para o viewBox 24.
    val quotes = listOf(
        "F M4.32 15.02c0 -4.18 1.9 -7.41 5.32 -9.12l1.33 2.28c-1.71 .95 -2.66 2.09 -3.04 3.61 1.52 .19 2.66 1.33 2.66 3.04 0 1.71 -1.33 3.04 -3.04 3.04 -1.71 0 -3.23 -1.33 -3.23 -2.85Z",
        "F M13.06 15.02c0 -4.18 1.9 -7.41 5.32 -9.12l1.33 2.28c-1.71 .95 -2.66 2.09 -3.04 3.61 1.52 .19 2.66 1.33 2.66 3.04 0 1.71 -1.33 3.04 -3.04 3.04 -1.71 0 -3.23 -1.33 -3.23 -2.85Z"
    )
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
    // Crossfade: duas curvas se cruzando, uma descendo e a outra
    // subindo, no mesmo traco dos outros icones.
    val crossfade = listOf("M3 6.5c4.5 0 6 11 10.5 11H21", "M3 17.5c4.5 0 6-11 10.5-11H21")
    val folder = listOf("M3 7a2 2 0 0 1 2-2h4l2 2h8a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2Z")
    val points = listOf("F M12 3.4a1.6 1.6 0 1 0 0 3.2 1.6 1.6 0 1 0 0-3.2ZM12 10.4a1.6 1.6 0 1 0 0 3.2 1.6 1.6 0 1 0 0-3.2ZM12 17.4a1.6 1.6 0 1 0 0 3.2 1.6 1.6 0 1 0 0-3.2Z")
    // Mais opcoes do reprodutor classico: tres pontinhos deitados,
    // como no Apple Music, dentro do circulo de vidro.
    val pointsH = listOf("F M5 10.4a1.6 1.6 0 1 0 0 3.2 1.6 1.6 0 1 0 0-3.2ZM12 10.4a1.6 1.6 0 1 0 0 3.2 1.6 1.6 0 1 0 0-3.2ZM19 10.4a1.6 1.6 0 1 0 0 3.2 1.6 1.6 0 1 0 0-3.2Z")
    val check = listOf("m4.5 12.5 5 5 10-11")
    // Ordenar: linhas encurtando, mesmo traco dos outros icones.
    val sort = listOf("M4 6h13M4 12h9M4 18h5")
    val plus = listOf("M12 5v14M5 12h14")
    val listPlay = listOf("M4 6h13M4 12h9M4 18h9", "m16.5 14.5 4.5 2.8-4.5 2.7Z")
    // Fila e opcoes da musica, mesmos caminhos da folha aprovada
    // na WebView: adicionar a fila, compartilhar e tocar agora.
    val queueAdd = listOf("M4 6h13M4 12h9M4 18h7", "M18 15v6M15 18h6")
    val share = listOf("C 6 12 2.6", "C 17.5 5.5 2.6", "C 17.5 18.5 2.6", "m8.4 10.8 6.7-3.9M8.4 13.2l6.7 3.9")
    val playNow = listOf("M8 5.4v13.2L18.6 12Z")
    val close = listOf("M6 6l12 12M18 6L6 18")
    // Modo carro, Bluetooth e sair, mesmo traco dos outros icones.
    val car = listOf(
        "M5.2 16.5 6.7 9.8A2 2 0 0 1 8.65 8.2h6.7a2 2 0 0 1 1.95 1.6l1.5 6.7",
        "M4 16.5h16v3h-2.2M4 19.5v-3M6.2 19.5H4M17.8 19.5h-11.6",
        "C 7.2 16.8 1.15", "C 16.8 16.8 1.15", "M9.2 12.4h5.6"
    )
    val bluetooth = listOf("m7 7.5 10 9-5 4.5v-18l5 4.5-10 9")
    val exit = listOf(
        "M15 4h3a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2h-3",
        "m10 8-4 4 4 4", "M6 12h11"
    )
    // Volume do indicador do modo carro: alto-falante preenchido e
    // ondas conforme o nivel, como na previa aprovada.
    val volumeMute = listOf(
        "F M11 5 6.5 9H3v6h3.5L11 19Z",
        "m15.5 9.5 5 5M20.5 9.5l-5 5"
    )
    val volumeLow = listOf(
        "F M11 5 6.5 9H3v6h3.5L11 19Z",
        "M15 9.5a4 4 0 0 1 0 5"
    )
    val volumeHigh = listOf(
        "F M11 5 6.5 9H3v6h3.5L11 19Z",
        "M15 9.5a4 4 0 0 1 0 5",
        "M17.8 6.8a8 8 0 0 1 0 10.4"
    )
    // Pegada de arrastar: seis pontinhos em duas colunas.
    val grip = listOf(
        "F M8.6 5.2a1.5 1.5 0 1 0 0 3 1.5 1.5 0 1 0 0-3ZM15.4 5.2a1.5 1.5 0 1 0 0 3 1.5 1.5 0 1 0 0-3Z" +
            "M8.6 10.5a1.5 1.5 0 1 0 0 3 1.5 1.5 0 1 0 0-3ZM15.4 10.5a1.5 1.5 0 1 0 0 3 1.5 1.5 0 1 0 0-3Z" +
            "M8.6 15.8a1.5 1.5 0 1 0 0 3 1.5 1.5 0 1 0 0-3ZM15.4 15.8a1.5 1.5 0 1 0 0 3 1.5 1.5 0 1 0 0-3Z"
    )
}

private class ParsedIconSpec(
    val kind: Char,
    val values: FloatArray,
    val path: Path?
)

private val lineIconCache = mutableMapOf<List<String>, List<ParsedIconSpec>>()

private fun parsedLineIcon(paths: List<String>): List<ParsedIconSpec> =
    synchronized(lineIconCache) {
        lineIconCache.getOrPut(paths) {
            paths.map { spec ->
                when {
                    spec.startsWith("C ") -> ParsedIconSpec(
                        'C', spec.drop(2).split(" ").map { it.toFloat() }.toFloatArray(), null
                    )
                    spec.startsWith("R ") -> ParsedIconSpec(
                        'R', spec.drop(2).split(" ").map { it.toFloat() }.toFloatArray(), null
                    )
                    spec.startsWith("F ") -> ParsedIconSpec(
                        'F', FloatArray(0),
                        PathParser().parsePathString(spec.drop(2)).toPath()
                    )
                    else -> ParsedIconSpec(
                        'P', FloatArray(0),
                        PathParser().parsePathString(spec).toPath()
                    )
                }
            }
        }
    }

@Composable
internal fun LineIcon(
    paths: List<String>,
    color: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Float = 1.8f
) {
    // Especificacao analisada uma vez por icone: antes cada
    // desenho fazia split e conversao de texto dos circulos e
    // retangulos, em toda linha da lista, a cada quadro.
    val parsed = remember(paths) { parsedLineIcon(paths) }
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
        for (spec in parsed) {
            val v = spec.values
            when (spec.kind) {
                'C' -> drawCircle(
                    color, radius = v[2] * scale,
                    center = Offset(dx + v[0] * scale, dy + v[1] * scale),
                    style = shapeStroke
                )
                'R' -> drawRoundRect(
                    color,
                    topLeft = Offset(dx + v[0] * scale, dy + v[1] * scale),
                    size = androidx.compose.ui.geometry.Size(v[2] * scale, v[3] * scale),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(v[4] * scale, v[4] * scale),
                    style = shapeStroke
                )
                'F' -> {
                    val path = spec.path ?: continue
                    withTransform({ translate(dx, dy); scale(scale, scale, pivot = Offset.Zero) }) {
                        drawPath(path, color)
                    }
                }
                else -> {
                    val path = spec.path ?: continue
                    withTransform({ translate(dx, dy); scale(scale, scale, pivot = Offset.Zero) }) {
                        drawPath(path, color, style = pathStroke)
                    }
                }
            }
        }
    }
}

/** Area que se redesenha sozinha: o estado lido dentro dela, como a
 *  cor do album durante a transicao, nao recompoe a tela em volta. */
@Composable
internal fun Scoped(content: @Composable () -> Unit) {
    content()
}

/** Cor lida so na hora de desenhar: animar nao recompoe nada. */
internal fun Modifier.liveBackground(color: () -> Color): Modifier =
    drawBehind { drawRect(color()) }
