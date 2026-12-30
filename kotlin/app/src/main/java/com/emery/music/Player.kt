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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.PointerEventType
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
import android.os.SystemClock
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin



/** Tela acesa e aplicativo na frente: relogios de foto, fundo e
 *  letra param com a tela apagada ou o aplicativo atras, em vez de
 *  seguir gastando quadro e bateria invisiveis. */
@Composable
internal fun rememberScreenActive(): State<Boolean> {
    val context = LocalContext.current
    val active = remember { mutableStateOf(true) }
    DisposableEffect(context) {
        val lifecycle = (context as? ComponentActivity)?.lifecycle
        if (lifecycle == null) {
            active.value = true
            onDispose { }
        } else {
            active.value = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
            val observer = LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_RESUME -> active.value = true
                    Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP ->
                        active.value = false
                    else -> Unit
                }
            }
            lifecycle.addObserver(observer)
            onDispose { lifecycle.removeObserver(observer) }
        }
    }
    return active
}

/** Total ou restante atravessa temas, troca de faixa e modo carro:
 *  a escolha e do Emerson, nao de cada barra. */
internal object SeekDisplayHolder {
    var showTotal by mutableStateOf(true)
    var lyricsCarry by mutableStateOf(false)
    // Saida do modo carro aguardando o reprodutor: o carro grava
    // aqui o estado da letra ao sair, e o reprodutor reaplica na
    // primeira composicao dele, mesmo que o aplicativo volte antes
    // para as configuracoes ou para a tela inicial. Sem esta marca,
    // abrir o reprodutor com o estado velho apagava o retorno.
    var lyricsReturnPending by mutableStateOf(false)
}

/** Posicao otimista da barra: ao soltar a busca, ou trocar de
 *  faixa, a barra mostra ja o destino e nao volta para a posicao
 *  antiga enquanto o reprodutor confirma. */
internal class SeekDisplayState {
    var optimistic by mutableStateOf<Long?>(null)
    var showTotal: Boolean
        get() = SeekDisplayHolder.showTotal
        set(value) { SeekDisplayHolder.showTotal = value }
}

@Composable
internal fun rememberSeekDisplay(song: Song): SeekDisplayState {
    val state = remember { SeekDisplayState() }
    var lastSongId by remember { mutableLongStateOf(song.id) }
    LaunchedEffect(song.id) {
        if (lastSongId != song.id) {
            lastSongId = song.id
            // Musica nova nasce no comeco ate a primeira amostra
            // dela chegar, sem herdar a posicao da anterior.
            state.optimistic = 0L
            delay(400)
            if (state.optimistic == 0L) state.optimistic = null
        }
    }
    LaunchedEffect(state.optimistic) {
        val target = state.optimistic ?: return@LaunchedEffect
        if (target != 0L) {
            delay(2500)
            if (state.optimistic == target) state.optimistic = null
        }
    }
    return state
}

/** Gesto unico das barras de progresso dos tres reprodutores:
 *  so soltar de verdade busca, cancelamento nao busca, e segundo
 *  dedo cancela sem buscar e espera todos soltarem. */
@Composable
internal fun Modifier.seekGesture(
    canSeek: () -> Boolean,
    onTouch: () -> Unit,
    onScrubbing: (Boolean) -> Unit,
    onSeeking: (Float?) -> Unit,
    onCommit: (Float) -> Unit
): Modifier {
    val canSeekNow by rememberUpdatedState(canSeek)
    val onTouchNow by rememberUpdatedState(onTouch)
    val onScrubbingNow by rememberUpdatedState(onScrubbing)
    val onSeekingNow by rememberUpdatedState(onSeeking)
    val onCommitNow by rememberUpdatedState(onCommit)
    return this.pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) {
            val down = awaitPointerEvent().changes
                .firstOrNull { it.pressed && !it.previousPressed } ?: continue
            val allowed = canSeekNow()
            onTouchNow()
            if (!allowed) {
                // Controles ocultos: o toque so mostra, sem buscar,
                // e espera soltar para nao armar no mesmo toque.
                var waiting = true
                while (waiting) {
                    val event = awaitPointerEvent()
                    if (event.changes.none { it.pressed }) waiting = false
                }
                continue
            }
            onScrubbingNow(true)
            var fraction = (down.position.x / size.width).coerceIn(0f, 1f)
            onSeekingNow(fraction)
            var change = down
            var cancelled = false
            var released = false
            try {
                while (change.pressed) {
                    val event = awaitPointerEvent()
                    if (event.changes.any { it.pressed && it.id != down.id }) {
                        cancelled = true
                        event.changes.forEach { it.consume() }
                        break
                    }
                    change = event.changes.firstOrNull { it.id == down.id } ?: break
                    fraction = (change.position.x / size.width).coerceIn(0f, 1f)
                    onSeekingNow(fraction)
                    onTouchNow()
                    change.consume()
                    if (!change.pressed) {
                        released = event.type == PointerEventType.Release
                    }
                }
                if (cancelled) {
                    // Espera todos os dedos soltarem antes de aceitar
                    // outro gesto, sem buscar no caminho.
                    var waiting = true
                    while (waiting) {
                        val event = awaitPointerEvent()
                        event.changes.forEach { it.consume() }
                        if (event.changes.none { it.pressed }) waiting = false
                    }
                } else if (released) {
                    onCommitNow(fraction)
                }
                onSeekingNow(null)
            } finally {
                onScrubbingNow(false)
            }
        }
    }
}
}

@Composable
internal fun PlayerScreen(
    song: Song,
    identity: ArtistIdentity,
    pb: PlaybackState,
    showPhotos: Boolean,
    classicTheme: Boolean = false,
    lyricsEnabled: Boolean,
    contrast: Boolean,
    favorite: Boolean,
    lyricsOpen: Boolean,
    queueOpen: Boolean = false,
    grooveState: GrooveGalleryState,
    onClose: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onFavorite: () -> Unit,
    onMore: () -> Unit = {},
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
    val photosEnabled = showPhotos && !classicTheme
    // Cache e busca fora da thread principal, lista marcada pela
    // chave do artista: homonimo ou lista velha nao entra.
    val photoState by produceState<Pair<String, List<File>>>(
        song.artistKey to emptyList(),
        song.artistKey, photosEnabled, identity
    ) {
        if (!photosEnabled) {
            value = song.artistKey to emptyList()
        } else {
            value = song.artistKey to withContext(Dispatchers.IO) {
                ArtistArt.cachedPhotos(context, song.artist)
            }
            value = song.artistKey to withContext(Dispatchers.IO) {
                ArtistArt.photos(context, song.artist, identity)
            }
        }
    }
    val photos = if (photoState.first == song.artistKey) photoState.second
        else emptyList()
    val screenActive by rememberScreenActive()
    val seekDisplay = rememberSeekDisplay(song)
    var seekScrubbing by remember { mutableStateOf(false) }
    fun seekTo(target: Long) {
        seekDisplay.optimistic = target
        onSeek(target)
    }
    // Letra aberta atravessa para o modo carro e volta dele. Na
    // primeira composicao, se a saida do carro deixou retorno
    // pendente, o estado que vale e o do carro: alterna uma vez
    // pelo proprio botao da letra quando o aplicativo ainda guarda
    // o estado velho, sem gravar esse estado velho por cima do
    // retorno. Sem retorno pendente, espelha o estado atual para
    // a entrada no carro, e cada troca depois disso atualiza.
    val onLyricsNow by rememberUpdatedState(onLyrics)
    var lyricsEntryHandled by remember { mutableStateOf(false) }
    LaunchedEffect(lyricsOpen) {
        if (!lyricsEntryHandled) {
            lyricsEntryHandled = true
            if (SeekDisplayHolder.lyricsReturnPending) {
                SeekDisplayHolder.lyricsReturnPending = false
                // Letra desligada nas configuracoes nao reabre
                // pelo retorno, mas fechar pelo retorno vale.
                if (SeekDisplayHolder.lyricsCarry != lyricsOpen &&
                    (lyricsEnabled || !SeekDisplayHolder.lyricsCarry)
                ) onLyricsNow()
            } else {
                SeekDisplayHolder.lyricsCarry = lyricsOpen
            }
        } else {
            SeekDisplayHolder.lyricsCarry = lyricsOpen
        }
    }
    var interfaceVisible by remember { mutableStateOf(true) }
    // Controles da letra: somem depois de 5s sem toque, nos dois temas. Com eles
    // ocultos, tocar na faixa de cima, onde moram capa, informacoes
    // e botoes de letra, fila e coracao, ou na faixa de baixo, onde
    // moram os controles do reprodutor, so mostra tudo de volta,
    // sem pular para a linha atras nem acionar botao escondido.
    // Tocar no meio, nas linhas, continua pulando para aquela
    // parte, e rolar a letra continua igual. As alturas das duas
    // faixas sao medidas do cabecalho e da coluna de controles,
    // entao retrato e paisagem usam a area real de cada um.
    var controlsVisible by remember { mutableStateOf(true) }
    var headerHeightPx by remember { mutableIntStateOf(0) }
    var controlsHeightPx by remember { mutableIntStateOf(0) }
    var lastTouchMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    fun userTouched() {
        val now = System.currentTimeMillis()
        if (!controlsVisible || now - lastTouchMs > 400) lastTouchMs = now
        controlsVisible = true
    }
    // Antes cada rolagem automatica da letra contava como toque e os
    // controles reapareciam do nada a cada linha. Agora so toque de
    // verdade traz os controles de volta, e eles somem apos 5s parados.
    // Trocar de faixa nao reaparece interface oculta: visibilidade
    // mora fora da chave da musica, e o relogio de ocultar pausa
    // com tela apagada, fila aberta ou dedo arrastando a barra ou
    // a navegacao longa, mesmo segurando parado por mais de 5s.
    val scrubStateRef = remember { arrayOfNulls<LongPressScrubState>(1) }
    LaunchedEffect(lyricsOpen) {
        if (lyricsOpen) {
            controlsVisible = true
            lastTouchMs = System.currentTimeMillis()
        }
    }
    LaunchedEffect(lyricsOpen, screenActive, queueOpen) {
        if (!lyricsOpen || !screenActive || queueOpen) return@LaunchedEffect
        lastTouchMs = System.currentTimeMillis()
        while (true) {
            delay(200)
            val holding = seekScrubbing || scrubStateRef[0]?.active == true
            if (holding) {
                lastTouchMs = System.currentTimeMillis()
            } else if (controlsVisible &&
                System.currentTimeMillis() - lastTouchMs > 5000
            ) {
                controlsVisible = false
            }
        }
    }
    val controlsAlphaState = animateFloatAsState(
        targetValue = if (controlsVisible) 1f else 0f,
        animationSpec = tween(420), label = "controles-letra"
    )
    // Ocultar e mostrar a interface do reprodutor com fade e leve
    // deslize, sem o corte seco de antes.
    val interfaceAlphaState = animateFloatAsState(
        targetValue = if (interfaceVisible || lyricsOpen) 1f else 0f,
        animationSpec = tween(480), label = "interface-reprodutor"
    )
    // Oculto: artista e titulo descem juntos ate a base, na mesma
    // forma do exibido, so controles e album somem. Ao exibir sobem
    // juntos e o album volta com eles, mesma mola nos dois sentidos.
    val playerLandscape = LocalConfiguration.current.screenWidthDp >
        LocalConfiguration.current.screenHeightDp
    // Classico no paisagem: capa ou letra a esquerda e controles
    // na coluna da direita, com a letra aberta ou fechada, como no
    // retrato eles nao mudam de lugar ao abrir a letra. Antes, com
    // a letra aberta, a coluna descia para a base em largura total.
    val classicLandscape = classicTheme && playerLandscape
    // Com a letra aberta o cabecalho classico cresce, a miniatura
    // de 54dp no lugar do botao de 44dp, e a caixa abaixo dele
    // encolhe: o centro dela desceria metade dessa diferenca e
    // arrastaria a coluna centrada junto. Compensar metade do
    // crescimento mantem os controles parados no ponto aprovado
    // sem letra. Medido do cabecalho de verdade, nao de um valor
    // fixo, para valer tambem com fonte maior, e lido na camada
    // grafica de cada peca para a compensacao entrar no mesmo
    // quadro em que o cabecalho muda de altura, sem salto.
    val infoBottomState = animateDpAsState(
        // Oculto um pouco mais baixo, perto da margem sem colar nela,
        // no retrato e no paisagem. Lido so na camada grafica: a
        // animacao nao refaz layout a cada quadro.
        targetValue = if (interfaceVisible || lyricsOpen) 158.dp
            else if (playerLandscape) 12.dp else 16.dp,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 210f),
        label = "info-reprodutor"
    )
    val lyricsBgAlpha by animateFloatAsState(
        targetValue = if (lyricsOpen) 1f else 0f,
        animationSpec = tween(650), label = "fundo-letra"
    )
    // Navegar na musica segurando dois segundos e arrastando, nos
    // dois temas e com a letra aberta: arma na area principal,
    // foto, capa e linhas da letra, fora do cabecalho e da coluna
    // de controles, onde botoes e barra ja tem o toque deles. A
    // musica continua tocando durante o arrasto e so busca ao
    // soltar. Trocar de musica no meio descarta o gesto junto.
    val scrubState = remember(song.id) { LongPressScrubState() }
    scrubStateRef[0] = scrubState
    val scrubDensity = LocalDensity.current.density
    // Compensacao do cabecalho classico no paisagem, lida na
    // camada grafica: metade do crescimento dele com a letra.
    val classicHeaderShiftPx = {
        if (classicLandscape && headerHeightPx > 0) {
            (headerHeightPx - 64f * scrubDensity) / 2f
        } else 0f
    }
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
    fun settleDrag(cancelled: Boolean = false) {
        // Segurar parado antes de soltar zera a velocidade velha:
        // sem isto, arrastar, segurar e soltar fechava pela
        // velocidade de antes da pausa. Cancelamento nunca fecha,
        // so volta por mola, diferente de soltar de verdade.
        val heldMs = SystemClock.uptimeMillis() - lastDragTime
        val velocity = if (cancelled || heldMs > 140L) 0f else dragVelocity
        dragVelocity = 0f
        scope.launch {
            if (!cancelled &&
                (dragY.value > screenHeightPx * 0.24f || velocity > 1500f)
            ) {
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
    fun playerDragStart() {
        dragVelocity = 0f
        lastDragTime = 0L
    }
    fun playerDragBy(amount: Float, uptimeMs: Long) {
        if (lastDragTime > 0L && uptimeMs > lastDragTime) {
            val instant = amount / (uptimeMs - lastDragTime).toFloat() * 1000f
            dragVelocity = dragVelocity * 0.65f + instant * 0.35f
        }
        lastDragTime = uptimeMs
        scope.launch {
            // Resistencia suave perto do topo: puxar para cima
            // nao descola o cartao da tela.
            val next = (dragY.value + amount).coerceAtLeast(0f)
            dragY.snapTo(next)
            onDragChange(next)
        }
    }
    fun Modifier.playerDrag(): Modifier = this.pointerInput(lyricsOpen, screenHeightPx) {
        detectVerticalDragGestures(
            onDragStart = { playerDragStart() },
            onVerticalDrag = { change, amount ->
                change.consume()
                playerDragBy(amount, change.uptimeMillis)
            },
            onDragEnd = { settleDrag() },
            onDragCancel = { settleDrag(cancelled = true) }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize()
            .longPressScrub(
                state = scrubState,
                canArm = { pos, width, height ->
                    val topLimit = headerHeightPx + 44f * scrubDensity
                    if (classicLandscape) {
                        // Controles moram na coluna da direita com
                        // e sem letra: a navegacao arma na capa, no
                        // fundo e nas linhas a esquerda deles, em
                        // qualquer altura abaixo do cabecalho.
                        pos.y > topLimit && pos.x <= width * 0.46f
                    } else {
                        val bottomLimit = if (controlsHeightPx > 0) {
                            height - controlsHeightPx
                        } else (height * 0.78f).toInt()
                        pos.y > topLimit && pos.y < bottomLimit
                    }
                },
                durationMs = {
                    if (pb.durationMs > 0) pb.durationMs else song.durationMs
                },
                positionMs = { pb.positionMs },
                onActivate = {
                    userTouched()
                    if (!lyricsOpen && !classicTheme) interfaceVisible = true
                },
                onSeek = { userTouched(); seekTo(it) }
            )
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
        if (classicTheme) {
            // Classico: fundo tingido e desfocado nas cores do album
            // fluindo devagar, no reprodutor e na letra, como na
            // previa aprovada. Na letra o veu fecha mais, e o
            // contraste da letra continua valendo por cima.
            ClassicAlbumBackground(
                song = song,
                lyricsOpen = lyricsOpen,
                queueOpen = queueOpen,
                playing = pb.playing && screenActive && !queueOpen,
                contrast = contrast
            )
        } else {
        // Letra totalmente aberta: a foto sai da composicao em vez
        // de ficar composta invisivel atras do fundo da letra. Ao
        // fechar, volta do mesmo ponto guardado na galeria.
        if (lyricsBgAlpha < 0.99f) {
            Box(modifier = Modifier.fillMaxSize().alpha(1f - lyricsBgAlpha)) {
                GrooveArtistPhoto(
                    allPhotos = photos, song = song, state = grooveState,
                    identityKey = song.artistKey + "|" +
                        normalize(song.albumArtist.ifBlank { song.artist }),
                    active = pb.playing && !lyricsOpen && !queueOpen && screenActive
                )
            }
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
        }

        Column(
            modifier = Modifier.fillMaxSize().statusBarsPadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().graphicsLayer {
                        alpha = controlsAlphaState.value *
                            if (classicTheme) 1f else interfaceAlphaState.value
                    }
                    .onSizeChanged { headerHeightPx = it.height }
                    .then(if (!controlsVisible) Modifier.tap { userTouched() } else Modifier)
                    .playerDrag()
                    .padding(start = if (classicTheme) 32.dp else 12.dp, end = if (classicTheme) 32.dp else 12.dp, top = 14.dp, bottom = 6.dp),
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
                            .tap(enabled = controlsVisible) { userTouched(); onArtist() }.padding(start = if (classicTheme) 0.dp else 2.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SizedImage(song.albumArtUri, 220, Modifier.size(if (classicTheme) 54.dp else 40.dp).clip(RoundedCornerShape(if (classicTheme) 8.dp else 10.dp)).background(ThemeState.colors.surface2))
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text(song.title, color = Color.White, fontSize = if (classicTheme) 17.sp else 14.5.sp, fontWeight = if (classicTheme) FontWeight.SemiBold else FontWeight.Bold, letterSpacing = (-0.15).sp, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(song.artist, color = Color.White.copy(alpha = if (classicTheme) 0.58f else 0.66f), fontSize = if (classicTheme) 15.sp else 13.sp, fontWeight = if (classicTheme) FontWeight.Normal else FontWeight.Medium, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                if (!lyricsOpen) Spacer(Modifier.weight(1f))
                if (classicTheme && lyricsOpen) {
                    // Classico na letra: coracao e tres pontinhos em
                    // circulos de vidro no topo, como na previa. A
                    // letra fecha nas aspas da fileira de baixo.
                    ClassicGlassButton(
                        paths = if (favorite) LineIcons.heartFill else LineIcons.heart,
                        color = if (favorite) Color(0xFFFF375F) else Color.White,
                        enabled = controlsVisible
                    ) { userTouched(); onFavorite() }
                    Spacer(Modifier.width(8.dp))
                    ClassicGlassButton(
                        paths = LineIcons.pointsH,
                        color = Color.White,
                        enabled = controlsVisible,
                        iconSize = 18.dp
                    ) { userTouched(); onMore() }
                } else if (!classicTheme) {
                if (lyricsEnabled) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape)
                            .background(if (lyricsOpen) Color.White.copy(alpha = 0.13f) else Color.Transparent)
                            .tap(enabled = controlsVisible) { userTouched(); onLyrics() },
                        contentAlignment = Alignment.Center
                    ) { LineIcon(LineIcons.quotes, Color.White, Modifier.size(23.dp), 1.7f) }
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
                        if (favorite) Color(0xFFFF375F) else Color.White,
                        Modifier.size(23.dp), 1.7f
                    )
                }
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
                // Classico no paisagem a letra mora a esquerda, no
                // lugar da capa, e os controles ficam parados na
                // coluna da direita: a linha nao passa por tras
                // deles nem o escudo deles cobre a letra. Nos
                // outros casos ela segue em tela cheia por baixo
                // dos controles da base, como aprovado.
                Box(
                    modifier = (if (classicLandscape) {
                        Modifier.align(Alignment.CenterStart)
                            .fillMaxHeight().fillMaxWidth(0.46f)
                    } else Modifier.fillMaxSize())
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
                        // Altura real acima da caixa da letra,
                        // cabecalho medido mais a barra de status:
                        // e dela que a ancora sai, igual no
                        // classico e no moderno.
                        topOffsetPx = headerHeightPx +
                            WindowInsets.statusBars.getTop(LocalDensity.current),
                        onSeek = { userTouched(); seekTo(it) },
                        onUserTouch = { userTouched() },
                        onCloseLyrics = { userTouched(); onLyrics() },
                        modifier = Modifier.fillMaxSize(),
                        interactive = lyricsOpen,
                        active = lyricsOpen && !queueOpen && screenActive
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
            if (!lyricsOpen && classicTheme) {
                // Capa grande do classico, valores da previa: ate
                // 86% da largura e 352dp no retrato, encolhendo para
                // 0,845 e arredondando mais ao pausar, sombra forte
                // sobre o fundo tingido. No paisagem ela mora a
                // esquerda e os controles a direita. Tocar na capa
                // abre o album, arrastar para baixo minimiza igual
                // ao moderno.
                // No retrato a capa mora no espaco ACIMA dos
                // controles, como o flex da previa: a altura deles
                // sai da caixa da capa, senao ela centra na tela
                // inteira e o titulo, o coracao e os tres pontinhos
                // nascem sobrepostos a base dela, como nos prints.
                // Antes da primeira medicao vale a altura tipica
                // dos controles, para nao piscar sobreposto.
                val controlsReserve = if (playerLandscape) 6.dp else {
                    if (controlsHeightPx > 0) {
                        with(LocalDensity.current) { controlsHeightPx.toDp() }
                    } else 300.dp
                }
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize().playerDrag()
                        .padding(
                            start = if (playerLandscape) 40.dp else 0.dp,
                            end = if (playerLandscape) 40.dp else 0.dp,
                            // Retrato: respiro generoso no topo, a
                            // capa desce para o conjunto ficar
                            // equilibrado, sem encostar no topo e
                            // sem vao morto entre capa e titulo.
                            top = if (playerLandscape) 6.dp else 56.dp,
                            bottom = controlsReserve
                        ),
                    // Retrato: capa abaixo do respiro do topo, o
                    // espaco que sobra se divide entre o topo e o
                    // titulo, conjunto equilibrado na tela.
                    contentAlignment = if (playerLandscape) Alignment.CenterStart else Alignment.TopCenter
                ) {
                    // O respiro lateral ja saiu da largura: no retrato
                    // a capa ocupa a largura util, os 86% da tela da
                    // previa, ate 352dp, e nunca passa da altura que
                    // sobra acima dos controles. No paisagem ela
                    // tambem respeita a fracao da largura, para nao
                    // encostar nos controles da direita em tela
                    // mais estreita.
                    val coverSize = if (playerLandscape) {
                        minOf(maxHeight * 0.92f, maxWidth * 0.42f, 308.dp)
                    } else {
                        // 330dp no S21 FE, respiro lateral de 40,5dp,
                        // maior que o dos controles, cedendo so em
                        // tela mais estreita ou mais curta.
                        minOf(330.dp, maxWidth * 0.803f, maxHeight)
                    }
                    val coverScale by animateFloatAsState(
                        targetValue = if (pb.playing) 1f else 0.88f,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 210f),
                        label = "capa-classica"
                    )
                    val coverRadius = 12.dp
                    Box(
                        modifier = Modifier.size(coverSize)
                            .graphicsLayer { scaleX = coverScale; scaleY = coverScale }
                            .shadow(
                                elevation = if (pb.playing) 34.dp else 24.dp,
                                shape = RoundedCornerShape(coverRadius),
                                clip = false
                            )
                            .clip(RoundedCornerShape(coverRadius))
                            .background(TintState.deep)
                            .tap { userTouched(); onAlbum() },
                        contentAlignment = Alignment.Center
                    ) {
                        LineIcon(LineIcons.music, Color.White.copy(alpha = 0.45f), Modifier.size(64.dp), 1.4f)
                        SizedImage(
                            song.albumArtUri, 1000,
                            Modifier.fillMaxSize(), song.album
                        )
                    }
                }
            }
            if (!lyricsOpen && !classicTheme) {
                Box(
                    modifier = Modifier.fillMaxSize()
                        .playerDrag()
                        .tap { interfaceVisible = !interfaceVisible }
                        .graphicsLayer {
                            translationY = -(infoBottomState.value - 16.dp).toPx()
                        }
                        .padding(start = 22.dp, end = 22.dp, top = 6.dp, bottom = 16.dp),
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
                        Column(
                            modifier = Modifier
                                .graphicsLayer {
                                    translationY = with(infoDensity) {
                                        (albumHeight * (1f - interfaceAlphaState.value)).toPx()
                                    }
                                }
                                .padding(bottom = albumHeight)
                        ) {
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
                                // Paisagem: titulo longo em 54 com tres
                                // linhas invadia o topo; menor e com
                                // duas linhas cabe sem mudar o retrato.
                                fontSize = if (playerLandscape) 34.sp else 54.sp,
                                lineHeight = if (playerLandscape) 40.sp else 62.sp,
                                letterSpacing = (-1.7).sp,
                                fontWeight = FontWeight.ExtraLight,
                                fontFamily = EmeryFont,
                                maxLines = if (playerLandscape) 2 else 3,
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
                                .graphicsLayer { alpha = interfaceAlphaState.value }
                                .onSizeChanged { albumHeight = with(infoDensity) { it.height.toDp() } }
                                .tap { if (interfaceVisible) onAlbum() }
                                .padding(top = 10.dp, bottom = 4.dp)
                        )
                    }
                }
            }

            if (lyricsOpen) {
                // Escudo invisivel na area dos controles, por cima da
                // letra e por baixo dos botoes: com os controles na
                // tela, tocar nos vaos entre eles caia na linha
                // atras e pulava para aquela parte da musica, o
                // mesmo problema das faixas com controles ocultos,
                // agora no classico com eles exibidos. O escudo
                // consome na passagem principal, depois dos botoes
                // e antes da linha: botao continua funcionando,
                // toque no vao so mantem os controles acordados e
                // arrasto comecando aqui nao rola a letra.
                val shieldDensity = LocalDensity.current
                val shieldHeight = if (controlsHeightPx > 0) {
                    with(shieldDensity) { controlsHeightPx.toDp() }
                } else 196.dp
                Box(
                    // O escudo acompanha a coluna: na base em
                    // largura total, ou centrado a direita no
                    // classico em paisagem, com a mesma compensacao
                    // do cabecalho, sem cobrir a letra a esquerda.
                    modifier = Modifier.align(
                        if (classicLandscape) Alignment.CenterEnd
                        else Alignment.BottomCenter
                    ).fillMaxWidth(if (classicLandscape) 0.54f else 1f)
                        .height(shieldHeight)
                        .graphicsLayer {
                            translationY = -classicHeaderShiftPx()
                        }
                        .pointerInput(song.id) {
                            awaitPointerEventScope {
                                var downPos: Offset? = null
                                var downTime = 0L
                                var lastY = 0f
                                var dragging = false
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull() ?: continue
                                    when {
                                        change.pressed && !change.previousPressed -> {
                                            downPos = change.position
                                            downTime = change.uptimeMillis
                                            lastY = change.position.y
                                            dragging = false
                                        }
                                        change.pressed -> {
                                            val start = downPos
                                            if (start != null && !dragging &&
                                                change.position.y - start.y >
                                                    viewConfiguration.touchSlop
                                            ) {
                                                // Arrastar para baixo no vao
                                                // dos controles minimiza,
                                                // como no topo e na foto.
                                                dragging = true
                                                playerDragStart()
                                                playerDragBy(
                                                    change.position.y - start.y -
                                                        viewConfiguration.touchSlop,
                                                    change.uptimeMillis
                                                )
                                            } else if (dragging) {
                                                playerDragBy(
                                                    change.position.y - lastY,
                                                    change.uptimeMillis
                                                )
                                            }
                                            lastY = change.position.y
                                        }
                                        !change.pressed && change.previousPressed -> {
                                            val start = downPos
                                            downPos = null
                                            when {
                                                dragging -> {
                                                    dragging = false
                                                    settleDrag(
                                                        cancelled = event.type !=
                                                            PointerEventType.Release
                                                    )
                                                }
                                                start != null &&
                                                    (change.position - start).getDistance() <=
                                                        viewConfiguration.touchSlop &&
                                                    change.uptimeMillis - downTime < 500 ->
                                                    userTouched()
                                            }
                                        }
                                        !change.pressed -> {
                                            downPos = null
                                            if (dragging) {
                                                dragging = false
                                                settleDrag(cancelled = true)
                                            }
                                        }
                                    }
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        }
                )
            }
            Column(
                modifier = Modifier
                    // Classico no paisagem a coluna fica centrada a
                    // direita com e sem letra, mesmos respiros e
                    // mesma altura: abrir a letra nao move nenhum
                    // controle, igual ao retrato.
                    .align(
                        if (classicLandscape) Alignment.CenterEnd
                        else Alignment.BottomCenter
                    )
                    .fillMaxWidth(if (classicLandscape) 0.54f else 1f)
                    .graphicsLayer {
                        alpha = controlsAlphaState.value *
                            if (classicTheme) 1f else interfaceAlphaState.value
                        translationY = -classicHeaderShiftPx()
                    }
                    .onSizeChanged { controlsHeightPx = it.height }
                    .then(if (!controlsVisible) Modifier.tap { userTouched() } else Modifier)
                    .navigationBarsPadding()
                    .padding(
                        start = if (classicLandscape) 10.dp
                            else if (classicTheme) 32.dp else 22.dp,
                        end = if (classicLandscape) 40.dp
                            else if (classicTheme) 32.dp else 22.dp,
                        top = if (classicLandscape ||
                            (classicTheme && !lyricsOpen)
                        ) 0.dp else 28.dp,
                        bottom = if (classicTheme && !playerLandscape) 28.dp
                            else if (classicTheme) 24.dp else 18.dp
                    )
            ) {
                if (classicTheme) {
                    ClassicControls(
                        song = song, pb = pb,
                        lyricsOpen = lyricsOpen,
                        queueOpen = queueOpen,
                        lyricsEnabled = lyricsEnabled,
                        favorite = favorite,
                        controlsVisible = controlsVisible,
                        landscape = playerLandscape,
                        onTouch = { userTouched() },
                        onToggle = onToggle, onNext = onNext,
                        onPrevious = onPrevious, onSeek = { seekTo(it) },
                        seekDisplay = seekDisplay,
                        onScrubbing = { seekScrubbing = it },
                        onFavorite = onFavorite, onMore = onMore,
                        onLyrics = onLyrics, onQueue = onQueue,
                        onArtist = onArtist, onAlbum = onAlbum
                    )
                } else {
                ModernSeekBar(
                    song = song, pb = pb,
                    display = seekDisplay,
                    controlsVisible = controlsVisible,
                    interfaceVisible = interfaceVisible,
                    onTouch = { userTouched() },
                    onScrubbing = { seekScrubbing = it },
                    onSeek = { seekTo(it) }
                )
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
        }
        // Interface oculta: so a foto, artista e titulo na base.
        // Toque em qualquer lugar traz controles e album de volta.
        if (!interfaceVisible && !lyricsOpen && !classicTheme) {
            // Escudo da interface oculta: toque mostra, arrastar
            // para baixo minimiza como no resto da foto.
            Box(
                modifier = Modifier.fillMaxSize()
                    .playerDrag()
                    .tap { interfaceVisible = true }
            )
        }
        // Faixas de toque com a letra aberta e os controles
        // ocultos, por cima de tudo: em cima a altura do cabecalho,
        // embaixo a altura da coluna de controles, nunca menos que
        // o veu de 196dp onde eles moram. Antes nao havia faixa
        // nenhuma: o observador da lista trazia os controles ja no
        // toque para baixo e a linha atras da parte de baixo, bem
        // visivel no paisagem, recebia o toque como se os controles
        // ja estivessem na tela e pulava para aquela parte da
        // musica. Agora o toque nessas faixas so mostra tudo, sem
        // chegar na linha, e o meio continua pulando e rolando.
        if (lyricsOpen && !controlsVisible) {
            val zoneDensity = LocalDensity.current
            // Mais o respiro da barra de status, para a borda de
            // baixo da faixa cair exatamente na borda do cabecalho.
            val headerZone = (if (headerHeightPx > 0) {
                with(zoneDensity) { headerHeightPx.toDp() }
            } else 64.dp) + with(zoneDensity) {
                WindowInsets.statusBars.getTop(zoneDensity).toDp()
            }
            val controlsZone = maxOf(
                if (controlsHeightPx > 0) {
                    with(zoneDensity) { controlsHeightPx.toDp() }
                } else 0.dp,
                196.dp
            )
            Box(
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth()
                    .height(headerZone)
                    .playerDrag()
                    .tap { userTouched() }
            )
            Box(
                // A faixa de baixo acompanha os controles: na base
                // em largura total, ou sobre a coluna da direita
                // no classico em paisagem, centrada nela e com a
                // compensacao do cabecalho. A letra a esquerda
                // continua tocavel e rolavel com eles ocultos.
                modifier = Modifier.align(
                    if (classicLandscape) Alignment.CenterEnd
                    else Alignment.BottomCenter
                ).fillMaxWidth(if (classicLandscape) 0.54f else 1f)
                    .height(controlsZone)
                    .graphicsLayer {
                        if (classicLandscape) {
                            translationY = with(zoneDensity) {
                                headerZone.toPx()
                            } / 2f - classicHeaderShiftPx()
                        }
                    }
                    .pointerInput(song.id) {
                        // Consome na passagem inicial, antes da
                        // linha atras: nem o toque nem a rolagem
                        // comecando nesta faixa chegam na letra.
                        // Toque curto e parado so mostra os
                        // controles, arrasto aqui nao faz nada.
                        awaitPointerEventScope {
                            var downPos: Offset? = null
                            var downTime = 0L
                            var lastY = 0f
                            var dragging = false
                            while (true) {
                                val event = awaitPointerEvent(
                                    androidx.compose.ui.input.pointer.PointerEventPass.Initial
                                )
                                event.changes.forEach { it.consume() }
                                val change = event.changes.firstOrNull() ?: continue
                                when {
                                    change.pressed && !change.previousPressed -> {
                                        downPos = change.position
                                        downTime = change.uptimeMillis
                                        lastY = change.position.y
                                        dragging = false
                                    }
                                    change.pressed -> {
                                        val start = downPos
                                        if (start != null && !dragging &&
                                            change.position.y - start.y >
                                                viewConfiguration.touchSlop
                                        ) {
                                            // Interface oculta: arrastar
                                            // para baixo aqui minimiza,
                                            // sem mostrar os controles.
                                            dragging = true
                                            playerDragStart()
                                            playerDragBy(
                                                change.position.y - start.y -
                                                    viewConfiguration.touchSlop,
                                                change.uptimeMillis
                                            )
                                        } else if (dragging) {
                                            playerDragBy(
                                                change.position.y - lastY,
                                                change.uptimeMillis
                                            )
                                        }
                                        lastY = change.position.y
                                    }
                                    !change.pressed && change.previousPressed -> {
                                        val start = downPos
                                        downPos = null
                                        when {
                                            dragging -> {
                                                dragging = false
                                                settleDrag(
                                                    cancelled = event.type !=
                                                        PointerEventType.Release
                                                )
                                            }
                                            start != null &&
                                                (change.position - start).getDistance() <=
                                                    viewConfiguration.touchSlop &&
                                                change.uptimeMillis - downTime < 500 ->
                                                userTouched()
                                        }
                                    }
                                    !change.pressed -> {
                                        downPos = null
                                        if (dragging) {
                                            dragging = false
                                            settleDrag(cancelled = true)
                                        }
                                    }
                                }
                            }
                        }
                    }
            )
        }
        LongPressScrubHud(
            state = scrubState,
            durationMs = if (pb.durationMs > 0) pb.durationMs
                else song.durationMs
        )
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
 * entra em smootherstep e a que sai fica opaca por baixo, sem
 * mergulho de opacidade no meio. Blur forte nas duas durante a
 * troca, variacao 4 da previa de blur escolhida pelo Emerson:
 * 28dp vezes o seno de pi vezes o progresso ja suavizado, zero
 * no inicio e no fim e 28dp no meio, a troca vira uma nevoa e
 * a nova termina nitida. Primeira foto nasce em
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
internal class GrooveLayer(
    val file: File,
    val index: Int,
    val bornAt: Long,
    val initial: Boolean,
    startS: Float,
    // Impressao e proporcao calculadas fora da thread principal e
    // guardadas na camada: o relogio nao faz stat nem decode por
    // quadro para saber a geometria da foto.
    var fingerprint: LongArray? = null,
    aspect: Float = 0f
) {
    var aspect: Float = aspect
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
}

/** Galeria guardada fora do reprodutor: minimizar e voltar pelo
 *  mini na mesma musica restaura foto atual, ciclo, fade e ponto
 *  do movimento. Troca de musica, mesmo minimizado, comeca limpa
 *  com o artista novo. */
internal class GrooveGalleryState {
    // Chave de identidade, nao so o nome: artista normalizado mais
    // artista do album, e a restauracao ainda confere se a foto
    // guardada esta na lista validada atual.
    var artist: String = ""
    var layers by mutableStateOf<List<GrooveLayer>>(emptyList())
    var cycle by mutableStateOf(0)
    var fading by mutableStateOf(false)
}

internal data class GrooveGeometry(
    val displayW: Float,
    val displayH: Float,
    val axisX: Boolean,
    val baseScale: Float,
    val overflow: Float,
    val speed: Float,
    val fadeDist: Float,
    val travel: Float
)

internal fun grooveGeometry(widthPx: Float, heightPx: Float, aspect: Float): GrooveGeometry {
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

internal class GroovePhotoData(
    val photos: List<File>,
    val fingerprints: Map<String, LongArray?>,
    val aspects: Map<String, Float>
)

/** Tamanho de decode da foto por faixa de tela: tela menor nao
 *  decodifica 2560 a toa, e a faixa nao muda ao girar. */
internal fun photoDecodeSize(widthPx: Float, heightPx: Float): Int {
    val longest = maxOf(widthPx, heightPx)
    return when {
        longest <= 1280f -> 1280
        longest <= 1600f -> 1600
        longest <= 2048f -> 2048
        else -> 2560
    }
}

@Composable
internal fun GrooveArtistPhoto(
    allPhotos: List<File>,
    song: Song,
    state: GrooveGalleryState,
    active: Boolean,
    identityKey: String = song.artistKey
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val decodeSize = photoDecodeSize(
        with(density) { configuration.screenWidthDp.dp.toPx() },
        with(density) { configuration.screenHeightDp.dp.toPx() }
    )
    // Rotacao, impressoes e proporcoes fora da thread principal:
    // antes a composicao fazia stat, decode de impressao e leitura
    // de proporcao na thread principal a cada lista nova.
    val photoData by produceState<GroovePhotoData?>(
        null, allPhotos, identityKey
    ) {
        value = if (allPhotos.isEmpty()) {
            GroovePhotoData(emptyList(), emptyMap(), emptyMap())
        } else withContext(Dispatchers.IO) {
            val rotation = photosForRotation(allPhotos)
            GroovePhotoData(
                photos = rotation,
                fingerprints = rotation.associate {
                    it.absolutePath to photoFingerprint(it)
                },
                aspects = rotation.associate {
                    it.absolutePath to photoAspect(it).coerceAtLeast(0.2f)
                }
            )
        }
    }
    val photos = photoData?.photos ?: emptyList()
    // Estado guardado fora do reprodutor: minimizar e voltar pelo
    // mini na mesma musica restaura foto atual, ciclo, fade e o
    // ponto exato do movimento. Identidade nova comeca limpa, sem
    // vazar a foto anterior nem por um quadro.
    remember(identityKey) {
        if (state.artist != identityKey) {
            state.artist = identityKey
            state.cycle = 0
            state.fading = false
            state.layers = emptyList()
        }
        true
    }
    fun layerFor(file: File, index: Int, initial: Boolean, startS: Float): GrooveLayer =
        GrooveLayer(
            file, index, System.currentTimeMillis(), initial, startS,
            fingerprint = photoData?.fingerprints?.get(file.absolutePath),
            aspect = photoData?.aspects?.get(file.absolutePath) ?: 0f
        )
    val latestPhotos by rememberUpdatedState(photos)
    val latestPhotoData by rememberUpdatedState(photoData)
    // Proxima foto de verdade diferente da que esta na tela, pelas
    // impressoes ja calculadas em IO.
    fun nextPhotoIndex(list: List<File>, current: GrooveLayer): Int? {
        if (list.isEmpty()) return null
        val fingerprints = latestPhotoData?.fingerprints ?: emptyMap()
        val currentIndex = list.indexOfFirst { it.absolutePath == current.file.absolutePath }
        for (offset in 1..list.size) {
            val index = (currentIndex + offset).mod(list.size)
            val candidate = list[index]
            if (candidate.absolutePath != current.file.absolutePath &&
                !samePhotoFingerprint(
                    fingerprints[candidate.absolutePath], current.fingerprint
                )
            ) return index
        }
        return null
    }
    fun prefetch(file: File) {
        try {
            Coil.imageLoader(context).enqueue(
                ImageRequest.Builder(context)
                    .data(file)
                    .size(decodeSize, decodeSize)
                    .memoryCacheKey("$file@$decodeSize")
                    .diskCacheKey("$file@$decodeSize")
                    .build()
            )
        } catch (_: Exception) {}
    }
    val currentLayer = state.layers.lastOrNull()
    val nextIndex = remember(photoData, currentLayer?.file?.absolutePath) {
        currentLayer?.let { nextPhotoIndex(photos, it) }
    }
    val latestNextIndex by rememberUpdatedState(nextIndex)
    LaunchedEffect(identityKey, photoData) {
        val data = photoData ?: return@LaunchedEffect
        if (state.artist != identityKey) return@LaunchedEffect
        if (data.photos.isEmpty()) {
            if (allPhotos.isEmpty()) {
                state.layers = emptyList()
                state.fading = false
            }
            return@LaunchedEffect
        }
        // Foto restaurada so fica se estiver na lista validada
        // atual: chave so pelo nome restaurava foto de homonimo ou
        // de lista velha que a busca nova ja descartou.
        val validPaths = data.photos.map { it.absolutePath }.toSet()
        val restoredValid = state.layers.isNotEmpty() &&
            state.layers.all { it.file.absolutePath in validPaths }
        if (!restoredValid) {
            state.cycle = 0
            state.fading = false
            state.layers = listOf(layerFor(data.photos[0], 0, true, 0.1f))
        } else {
            state.layers.forEach { layer ->
                if (layer.aspect <= 0f) {
                    layer.aspect = data.aspects[layer.file.absolutePath] ?: 0f
                }
                if (layer.fingerprint == null) {
                    layer.fingerprint = data.fingerprints[layer.file.absolutePath]
                }
            }
        }
        nextIndex?.let { if (it in data.photos.indices) prefetch(data.photos[it]) }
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
        LaunchedEffect(identityKey, active) {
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
                            w, h,
                            if (layer.aspect > 0f) layer.aspect else 1.78f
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
                            val nextAspect = latestPhotoData?.aspects
                                ?.get(nextFile.absolutePath) ?: 1.78f
                            val g = grooveGeometry(w, h, nextAspect)
                            val incoming = GrooveLayer(
                                nextFile, state.cycle, System.currentTimeMillis(),
                                initial = false, startS = -g.fadeDist / g.travel,
                                fingerprint = latestPhotoData?.fingerprints
                                    ?.get(nextFile.absolutePath),
                                aspect = nextAspect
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
        for ((index, layer) in state.layers.withIndex()) {
            // Identidade pela camada, nao pela posicao na lista: quando
            // a que sai some, a que entrou nao renasce do zero.
            key(identityKey, layer.index, layer.file.absolutePath) {
                GrooveLayerPhoto(
                    layer = layer,
                    // Durante a troca, a que sai le o fade da que
                    // entra para desfocar junto, no mesmo progresso.
                    fadePartner = if (state.fading && index == 0)
                        state.layers.last() else null,
                    widthPx = widthPx,
                    heightPx = heightPx,
                    decodeSize = decodeSize,
                    description = song.artist
                )
            }
        }
    }
}

private val grooveBlurCache = mutableMapOf<Int, BlurEffect>()

@Composable
internal fun androidx.compose.foundation.layout.BoxScope.GrooveLayerPhoto(
    layer: GrooveLayer,
    fadePartner: GrooveLayer?,
    widthPx: Float,
    heightPx: Float,
    decodeSize: Int,
    description: String
) {
    val aspect = if (layer.aspect > 0f) layer.aspect else 1.78f
    val geometry = grooveGeometry(widthPx, heightPx, aspect)
    val direction = if (layer.index % 2 == 0) -1f else 1f
    val density = LocalDensity.current
    val blurPxPerDp = with(density) { 1.dp.toPx() }
    val initial = layer.initial

    Box(
        modifier = Modifier.fillMaxSize().graphicsLayer {
            // Fade da previa: alfa da que entra em smootherstep e
            // a que sai opaca por baixo, sem mergulho de opacidade
            // no meio. A primeira imagem nasce visivel, sem fade.
            // Blur forte nas duas, variacao 4 da previa de blur:
            // 28dp vezes o seno de pi vezes o progresso suavizado,
            // nas duas fotos, zero nas pontas e 28dp no meio da
            // troca. Lido so aqui dentro, do mesmo relogio do
            // movimento: pausado ou com a letra aberta congela no
            // ponto exato e continua de onde estava.
            fun smoother(t: Float): Float {
                val x = t.coerceIn(0f, 1f)
                return x * x * x * (x * (x * 6f - 15f) + 10f)
            }
            val partner = fadePartner
            val f = smoother(layer.fadeT / 1.8f)
            alpha = if (initial || partner != null) 1f else f
            val transitionF = when {
                partner != null -> smoother(partner.fadeT / 1.8f)
                !initial && layer.fadeT < 1.8f -> f
                else -> null
            }
            val blurDp = if (transitionF == null) 0f
                else 28f * sin(3.1415927f * transitionF)
            // BlurEffect e o caminho de GPU do Compose, sem
            // bitmap pre-desfocado. Abaixo do Android 12 ele nao
            // existe e a troca segue so no fade, como ja era.
            // TileMode.Clamp segura a borda da foto em vez de
            // vazar transparencia, sem faixa na borda da tela.
            // Raio quantizado em passos de meio dp e efeito
            // reaproveitado: criar BlurEffect novo a cada quadro
            // das duas fotos era o custo da transicao.
            val radiusKey = (blurDp * 2f).roundToInt()
            renderEffect = if (radiusKey > 0 && Build.VERSION.SDK_INT >= 31) {
                grooveBlurCache.getOrPut(
                    radiusKey * 1000 + (blurPxPerDp * 100f).roundToInt()
                ) {
                    val radius = radiusKey / 2f * blurPxPerDp
                    BlurEffect(radius, radius, TileMode.Clamp)
                }
            } else null
        }
    ) {
        SizedImage(
            layer.file, decodeSize,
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
 * Fundo do tema classico no jeito Apple Music aprovado na previa:
 * quatro copias da propria capa, de 125, 80, 50 e 25 por cento da
 * largura da tela, saturadas antes do desfoque forte e empilhadas.
 * O bitmap pequeno ja nasce saturado e pre-desfocado uma vez so,
 * fora da thread principal; na tela as copias so se movem por
 * transformacao, girando nos periodos medidos, as duas menores em
 * orbita continua e os centros vagando devagar, entao a cor
 * escorre e se mistura sem girar como imagem rigida. O relogio da
 * cena anda a 1,7 vez no reprodutor, perceptivel em poucos
 * segundos, a 2,4 vezes com a letra aberta, bem mais vivo, e a
 * 2,0 vezes com a fila aberta, deslizando entre os estados sem
 * corte seco. Pausado o movimento para junto. Troca de faixa faz
 * crossfade do ambiente de cor em 750ms. Player mais escuro e
 * menos saturado, a capa manda; letra mais saturada, mais
 * brilhante e com o veu aberto. Sem capa, vale a cor profunda.
 */
private val classicCoverCache = mutableMapOf<String, ImageBitmap?>()

private fun classicCoverBitmap(context: Context, song: Song): ImageBitmap? {
    synchronized(classicCoverCache) {
        if (classicCoverCache.containsKey(song.albumKey)) {
            return classicCoverCache[song.albumKey]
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
            while (bounds.outWidth / (sample * 2) >= 192 &&
                bounds.outHeight / (sample * 2) >= 192
            ) sample *= 2
            val decoded = BitmapFactory.decodeByteArray(
                bytes, 0, bytes.size,
                BitmapFactory.Options().apply { inSampleSize = sample }
            )
            if (decoded != null) {
                // Quadrado central reduzido a 48px: ampliar depois
                // com filtro nao traz detalhe de volta. Pequeno de
                // proposito, para a copia virar so mancha de cor.
                val side = minOf(decoded.width, decoded.height)
                val square = Bitmap.createBitmap(
                    decoded,
                    (decoded.width - side) / 2, (decoded.height - side) / 2,
                    side, side
                )
                val small = Bitmap.createScaledBitmap(square, 48, 48, true)
                if (small !== square) square.recycle()
                if (square !== decoded) decoded.recycle()
                var pixels = IntArray(48 * 48)
                small.getPixels(pixels, 0, 48, 0, 0, 48, 48)
                small.recycle()
                // Cor dominante da capa, pesada pelo croma: branco,
                // preto e cinza quase nao contam.
                var domR = 0f; var domG = 0f; var domB = 0f; var peso = 0f
                for (px in pixels) {
                    val r = android.graphics.Color.red(px).toFloat()
                    val g = android.graphics.Color.green(px).toFloat()
                    val b = android.graphics.Color.blue(px).toFloat()
                    val luma = 0.299f * r + 0.587f * g + 0.114f * b
                    val w = abs(r - luma) + abs(g - luma) + abs(b - luma)
                    domR += (r - luma) * w
                    domG += (g - luma) * w
                    domB += (b - luma) * w
                    peso += w
                }
                if (peso > 0f) { domR /= peso; domG /= peso; domB /= peso }
                // Desfoque muito forte, uma vez so: seis passadas
                // sobre 48px dao sigma perto de 13 por cento da
                // copia, a mancha eterea da previa. Com tres
                // passadas sobre 96px o quadrado girado aparecia
                // como losango no aparelho.
                repeat(6) {
                    pixels = boxBlurPass(pixels, 48, 48, horizontal = true)
                    pixels = boxBlurPass(pixels, 48, 48, horizontal = false)
                }
                // Sem mascara assada nem em disco: quem dissolve
                // a borda quadrada da copia e o desfoque forte
                // sobre a cena inteira, como na Apple. Mascara
                // radial por copia desenhava circulos visiveis
                // no fundo, o bug que o Emerson apontou.
                // Tom como no Apple Music, ajustado DEPOIS da
                // mistura: a luz e achatada em volta da media (capa
                // clara fica clara e lisa, capa escura segue escura)
                // e a cor dominante aquece as areas cinzentas.
                var media = 0f
                for (px in pixels) {
                    media += 0.299f * android.graphics.Color.red(px) +
                        0.587f * android.graphics.Color.green(px) +
                        0.114f * android.graphics.Color.blue(px)
                }
                media /= pixels.size
                val clara = ((media - 80f) / 60f).coerceIn(0f, 1f)
                val alvo = media + (158f - media) * clara
                for (i in pixels.indices) {
                    val px = pixels[i]
                    val r = android.graphics.Color.red(px).toFloat()
                    val g = android.graphics.Color.green(px).toFloat()
                    val b = android.graphics.Color.blue(px).toFloat()
                    val luma = 0.299f * r + 0.587f * g + 0.114f * b
                    val luz = alvo + (luma - media) * 0.4f
                    fun tom(v: Float, dom: Float) =
                        (luz + (v - luma) * 0.825f + dom * 0.5f)
                            .roundToInt().coerceIn(0, 255)
                    pixels[i] = android.graphics.Color.rgb(
                        tom(r, domR), tom(g, domG), tom(b, domB)
                    )
                }
                val blurred = Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888)
                blurred.setPixels(pixels, 0, 48, 0, 0, 48, 48)
                result = blurred.asImageBitmap()
            }
        }
    } catch (_: Exception) {
        result = null
    }
    synchronized(classicCoverCache) {
        if (classicCoverCache.size > 24) classicCoverCache.clear()
        classicCoverCache[song.albumKey] = result
    }
    return result
}

/** Matriz de cor da cena: saturacao extra sobre a arte ja
 *  saturada, brilho e contraste dos numeros medidos na previa. */
private fun classicSceneMatrix(sat: Float, brightness: Float, contrast: Float): ColorMatrix {
    val lr = 0.213f; val lg = 0.715f; val lb = 0.072f
    val scale = brightness * contrast
    val offset = (0.5f - 0.5f * contrast) * 255f
    return ColorMatrix(
        floatArrayOf(
            (lr + (1f - lr) * sat) * scale, lg * (1f - sat) * scale,
            lb * (1f - sat) * scale, 0f, offset,
            lr * (1f - sat) * scale, (lg + (1f - lg) * sat) * scale,
            lb * (1f - sat) * scale, 0f, offset,
            lr * (1f - sat) * scale, lg * (1f - sat) * scale,
            (lb + (1f - lb) * sat) * scale, 0f, offset,
            0f, 0f, 0f, 1f, 0f
        )
    )
}

// Copia do fundo: tamanho, centro, periodo de giro, fase, orbita,
// periodos da orbita, respiro da escala, vagar do centro, alfa.
private data class ClassicBgCopy(
    val size: Float, val cx: Float, val cy: Float,
    val spinPeriod: Float, val phase: Float,
    val orbitX: Float, val orbitY: Float,
    val orbitPeriodX: Float, val orbitPeriodY: Float,
    val breathePeriod: Float, val wanderPeriod: Float,
    val alpha: Float
)

@Composable
internal fun ClassicAlbumBackground(
    song: Song,
    lyricsOpen: Boolean,
    queueOpen: Boolean,
    playing: Boolean,
    contrast: Boolean
) {
    val context = LocalContext.current
    // A cena anterior fica ate a nova estar pronta, e o crossfade
    // de 750ms atravessa o ambiente de cor sem corte seco.
    var scene by remember {
        mutableStateOf<Pair<String, ImageBitmap?>?>(null)
    }
    LaunchedEffect(song.albumKey) {
        val bmp = withContext(Dispatchers.IO) { classicCoverBitmap(context, song) }
        scene = song.albumKey to bmp
    }
    // Relogio lento da cena, 15 quadros por segundo como na web da
    // Apple. O tempo e lido so dentro das camadas graficas das
    // copias, entao nao recompõe a tela a cada quadro.
    val sceneTime = remember { mutableFloatStateOf(0f) }
    val sceneSpeed = remember { mutableFloatStateOf(5f) }
    LaunchedEffect(playing, lyricsOpen, queueOpen) {
        if (!playing) return@LaunchedEffect
        val target = when {
            lyricsOpen -> 10f
            queueOpen -> 5.5f
            else -> 5f
        }
        var last = System.nanoTime()
        while (true) {
            delay(66)
            val now = System.nanoTime()
            val dt = ((now - last) / 1_000_000_000f).coerceAtMost(0.1f)
            last = now
            sceneSpeed.floatValue += (target - sceneSpeed.floatValue) *
                (1f - exp(-dt * 2f))
            sceneTime.floatValue += dt * sceneSpeed.floatValue
        }
    }
    // Intensidade por estado, equilibrada no aparelho: a letra
    // continua mais viva que o player, mas sem brigar com o texto;
    // a fila fica no meio do caminho e tudo desliza em 1,1 segundo.
    val satExtraState = animateFloatAsState(
        targetValue = when {
            lyricsOpen -> 1.5f
            queueOpen -> 1.08f
            else -> 1f
        },
        animationSpec = tween(1100), label = "fundo-saturacao"
    )
    val brightnessState = animateFloatAsState(
        targetValue = when {
            lyricsOpen -> 0.97f
            queueOpen -> 0.98f
            else -> 1f
        },
        animationSpec = tween(1100), label = "fundo-brilho"
    )
    val contrastValueState = animateFloatAsState(
        targetValue = when {
            lyricsOpen -> 1.04f
            queueOpen -> 1f
            else -> 1f
        },
        animationSpec = tween(1100), label = "fundo-contraste"
    )
    val veilOpacityState = animateFloatAsState(
        // Quase sem veu, como na Apple. So o modo de alto
        // contraste da letra escurece de verdade.
        targetValue = when {
            lyricsOpen && contrast -> 0.75f
            lyricsOpen -> 0.2f
            else -> 0.12f
        },
        animationSpec = tween(1100), label = "fundo-veu"
    )
    // Desfoque forte sobre o conjunto, o passo que faltava:
    // na previa aprovada a cena inteira leva blur de 84px no
    // player e 72px na letra, com a cena ampliada para a franja
    // ficar fora da tela. Aqui o bitmap ja nasce pre-desfocado,
    // entao o raio da cena e um pouco menor e o resultado e o
    // mesmo: nenhuma forma geometrica reconhecivel, so nevoa.
    val sceneBlurState = animateFloatAsState(
        targetValue = when {
            lyricsOpen -> 64f
            queueOpen -> 84f
            else -> 90f
        },
        animationSpec = tween(1100), label = "fundo-desfoque"
    )
    // Matriz e raio quantizados: a transicao de 1,1s nao recompõe
    // a cena a cada quadro so para ajustar cor e blur em passos
    // invisiveis. O veu anda na camada grafica.
    val satExtra by remember {
        derivedStateOf { (satExtraState.value * 50f).roundToInt() / 50f }
    }
    val brightness by remember {
        derivedStateOf { (brightnessState.value * 50f).roundToInt() / 50f }
    }
    val contrastValue by remember {
        derivedStateOf { (contrastValueState.value * 50f).roundToInt() / 50f }
    }
    val sceneBlur by remember {
        derivedStateOf { (sceneBlurState.value / 2f).roundToInt() * 2f }
    }
    val copies = remember {
        listOf(
            ClassicBgCopy(1.25f, 0.52f, 0.507f, 349f, 0f, 0f, 0f, 242f, 349f, 61f, 71f, 0.85f),
            ClassicBgCopy(0.80f, 0.40f, 0.590f, -175f, 2.1f, 0f, 0f, 157f, 190f, 53f, 59f, 0.75f),
            ClassicBgCopy(0.50f, 0.62f, 0.397f, 123f, 4.0f, 0.15f, 0.125f, 134f, 157f, 43f, 47f, 0.80f),
            ClassicBgCopy(0.25f, 0.50f, 0.498f, -95f, 5.6f, 0.17f, 0.138f, 110f, 134f, 37f, 41f, 0.85f)
        )
    }
    Box(modifier = Modifier.fillMaxSize().background(TintState.deep)) {
        Crossfade(
            targetState = scene,
            animationSpec = tween(750),
            label = "fundo-ambiente"
        ) { current ->
            val bmp = current?.second
            if (bmp != null) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                  // Cena 44 por cento maior que a tela, como o
                  // inset de menos 22 por cento da previa: o
                  // desfoque do conjunto dissolve as copias
                  // quadradas e a franja transparente fica fora.
                  // Cena montada em um quarto do tamanho e ampliada
                  // por escala depois do blur: o desfoque forte
                  // renderiza numa superficie bem menor e o visual
                  // final e o mesmo, nevoa de cor sem forma.
                  Box(
                      modifier = Modifier
                          .requiredSize(maxWidth * 0.36f, maxHeight * 0.36f)
                          .offset(x = -maxWidth * 0.22f, y = -maxHeight * 0.22f)
                          .graphicsLayer {
                              scaleX = 4f; scaleY = 4f
                              transformOrigin = TransformOrigin(0f, 0f)
                          }
                          .blur((sceneBlur / 4f).dp)
                  ) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val density = LocalDensity.current
                    val widthPx = with(density) { maxWidth.toPx() }
                    val heightPx = with(density) { maxHeight.toPx() }
                    val filter = ColorFilter.colorMatrix(
                        classicSceneMatrix(satExtra, brightness, contrastValue)
                    )
                    // Base: a capa inteira espalhada pela tela,
                    // desfocada, respirando devagar. Sem ela os
                    // cantos vazavam a cor solida de tras e o
                    // quadrado girado virava losango sobre ela.
                    Image(
                        bitmap = bmp,
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        filterQuality = FilterQuality.High,
                        colorFilter = filter,
                        modifier = Modifier.fillMaxSize()
                            .graphicsLayer {
                                val t = sceneTime.floatValue
                                val breathe = 1.14f + 0.03f *
                                    sin(6.28318f * t / 61f)
                                scaleX = breathe; scaleY = breathe
                                translationX = widthPx * 0.02f *
                                    sin(6.28318f * t / 71f)
                                translationY = heightPx * 0.015f *
                                    cos(6.28318f * t / 93f)
                            }
                    )
                    copies.forEach { copy ->
                        val copySize = maxWidth * copy.size
                        Image(
                            bitmap = bmp,
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            filterQuality = FilterQuality.High,
                            colorFilter = filter,
                            modifier = Modifier.requiredSize(copySize)
                                .offset(
                                    x = maxWidth * copy.cx - copySize / 2,
                                    y = maxHeight * copy.cy - copySize / 2
                                )
                                .graphicsLayer {
                                    val t = sceneTime.floatValue
                                    val twoPi = 6.28318f
                                    // Orbita continua das menores e
                                    // centro vagando devagar: a cor
                                    // escorre sem inverter o sentido.
                                    translationX = widthPx * (
                                        copy.orbitX * sin(twoPi * t / copy.orbitPeriodX + copy.phase) +
                                            0.03f * sin(twoPi * t / copy.wanderPeriod + copy.phase)
                                        )
                                    translationY = heightPx * (
                                        copy.orbitY * sin(twoPi * t / copy.orbitPeriodY + copy.phase * 1.7f) +
                                            0.02f * cos(twoPi * t / (copy.wanderPeriod * 1.31f) + copy.phase * 1.4f)
                                        )
                                    rotationZ = 360f * t / copy.spinPeriod +
                                        copy.phase * 57.2958f
                                    val breathe = 1f + 0.045f *
                                        sin(twoPi * t / copy.breathePeriod + copy.phase * 2.3f)
                                    scaleX = breathe; scaleY = breathe
                                    alpha = copy.alpha
                                    compositingStrategy =
                                        CompositingStrategy.Offscreen
                                }
                                // Sem mascara em disco: ela desenhava
                                // circulos reconheciveis sobre a base.
                                // Quem dissolve a copia quadrada e o
                                // desfoque da cena inteira. A mascara
                                // so fica de reserva abaixo do
                                // Android 12, onde o blur da cena nao
                                // existe e o quadrado apareceria.
                                .then(
                                    if (Build.VERSION.SDK_INT >= 31) Modifier
                                    else Modifier.drawWithContent {
                                    drawContent()
                                    drawRect(
                                        brush = Brush.radialGradient(
                                            0f to Color.Black,
                                            0.35f to Color.Black.copy(alpha = 0.82f),
                                            0.65f to Color.Black.copy(alpha = 0.38f),
                                            0.85f to Color.Black.copy(alpha = 0.12f),
                                            1f to Color.Transparent,
                                            center = center,
                                            radius = size.minDimension / 2f
                                        ),
                                        blendMode = BlendMode.DstIn
                                    )
                                    }
                                )
                        )
                    }
                    }
                  }
                }
            }
        }
        // Veu para leitura: fechado no player, aberto na letra,
        // sem apagar a cor.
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

/** Circulo de vidro do classico: coracao e mais opcoes ao lado do
 *  titulo, 32dp como na previa, fundo branco translucido com borda
 *  fina e area de toque maior que o desenho. O coracao fica,
 *  nunca estrela. */
@Composable
internal fun ClassicGlassButton(
    paths: List<String>,
    color: Color,
    enabled: Boolean,
    iconSize: Dp = 17.dp,
    onClick: () -> Unit
) {
    Box(modifier = Modifier.size(32.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier.size(32.dp).clip(CircleShape)
                .background(Color.White.copy(alpha = 0.16f))
                .border(1.dp, Color.White.copy(alpha = 0.10f), CircleShape)
        )
        Box(
            modifier = Modifier.requiredSize(46.dp).clip(CircleShape)
                .tap(enabled = enabled) { onClick() }
        )
        LineIcon(paths, color, Modifier.size(iconSize), 1.9f)
    }
}

/** Play e pausa preenchidos do classico, desenho de 36 por 44
 *  como no Apple Music da previa, sem contorno. */
@Composable
internal fun ClassicPlayPause(playing: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        if (playing) {
            val w = size.width * 0.333f
            val h = size.height * 0.909f
            val top = (size.height - h) / 2f
            drawRoundRect(
                Color.White,
                topLeft = Offset(size.width * 0.056f, top),
                size = androidx.compose.ui.geometry.Size(w, h),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.29f, w * 0.29f)
            )
            drawRoundRect(
                Color.White,
                topLeft = Offset(size.width * 0.611f, top),
                size = androidx.compose.ui.geometry.Size(w, h),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.29f, w * 0.29f)
            )
        } else {
            val path = Path().apply {
                moveTo(size.width * 0.139f, size.height * 0.073f)
                lineTo(size.width * 0.878f, size.height * 0.50f)
                lineTo(size.width * 0.139f, size.height * 0.927f)
                close()
            }
            drawPath(path, Color.White)
        }
    }
}

/** Anterior e proxima preenchidos do classico, desenho largo e
 *  baixo de 44 por 27: barra fina e triangulo, como na previa. */
@Composable
internal fun ClassicSkip(next: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        fun x(v: Float) = if (next) size.width * v else size.width * (1f - v)
        val barW = size.width * 0.10f
        drawRoundRect(
            Color.White,
            topLeft = Offset(
                if (next) size.width * 0.89f else size.width * 0.01f,
                size.height * 0.04f
            ),
            size = androidx.compose.ui.geometry.Size(barW, size.height * 0.92f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(barW * 0.45f, barW * 0.45f)
        )
        val path = Path().apply {
            moveTo(x(0.07f), size.height * 0.09f)
            lineTo(x(0.65f), size.height * 0.50f)
            lineTo(x(0.07f), size.height * 0.91f)
            close()
        }
        drawPath(path, Color.White)
    }
}

/** Barra do moderno isolada: so ela le a posicao a cada amostra,
 *  o resto dos controles nao recompoe junto. */
@Composable
internal fun ModernSeekBar(
    song: Song,
    pb: PlaybackState,
    display: SeekDisplayState,
    controlsVisible: Boolean,
    interfaceVisible: Boolean,
    onTouch: () -> Unit,
    onScrubbing: (Boolean) -> Unit,
    onSeek: (Long) -> Unit
) {
    var seeking by remember { mutableStateOf<Float?>(null) }
    val durationMs = if (song.durationMs > 0) song.durationMs else pb.durationMs
    val positionMs = pb.positionMs
    LaunchedEffect(positionMs) {
        val target = display.optimistic
        if (target != null && target != 0L && abs(positionMs - target) <= 1200L) {
            display.optimistic = null
        }
    }
    val shownMs = display.optimistic ?: positionMs
    val progress = seeking ?: if (durationMs > 0) {
        (shownMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f
    // Barra do Groove: o preenchido pega a cor dominante da capa,
    // translucido sobre a foto, bolinha da mesma cor com anel
    // branco fino, crescendo ao arrastar por escala na camada.
    Box(
        modifier = Modifier.fillMaxWidth().height(26.dp)
            .seekGesture(
                canSeek = { controlsVisible },
                onTouch = onTouch,
                onScrubbing = onScrubbing,
                onSeeking = { seeking = it },
                onCommit = { fraction ->
                    if (durationMs > 0) onSeek((fraction * durationMs).toLong())
                }
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(999.dp)).background(Color.White.copy(alpha = 0.28f)))
        Box(modifier = Modifier.fillMaxWidth(progress).height(3.dp).clip(RoundedCornerShape(999.dp)).background(TintState.accent.copy(alpha = 0.92f)))
        Box(
            modifier = Modifier.fillMaxWidth(progress).height(16.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            val thumbScale by animateFloatAsState(
                if (seeking != null) 1f else 0.75f,
                spring(dampingRatio = 0.8f, stiffness = 420f), label = "bolinha-groove"
            )
            Box(
                modifier = Modifier.size(16.dp)
                    .graphicsLayer { scaleX = thumbScale; scaleY = thumbScale }
                    .clip(CircleShape)
                    .background(TintState.accent)
                    .border(2.dp, Color.White.copy(alpha = 0.92f), CircleShape)
            )
        }
    }
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(formatDuration((progress * durationMs).toLong()), color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.weight(1f))
        // Padrao e a minutagem total. Toque alterna total e restante,
        // sem ocultar controles: o toque fica na minutagem.
        Text(
            if (display.showTotal) formatDuration(durationMs)
            else "-" + formatDuration((durationMs - progress * durationMs).toLong().coerceAtLeast(0)),
            color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.tap(enabled = controlsVisible && interfaceVisible) {
                onTouch(); display.showTotal = !display.showTotal
            }.padding(start = 12.dp, top = 4.dp, bottom = 4.dp)
        )
    }
}

/**
 * Progresso do classico: trilha fina de 5dp que engrossa para
 * 10dp ao arrastar, bolinha de 20dp so ao arrastar, tempos de
 * 12dp apagados crescendo junto, como no Apple Music da previa.
 * Padrao e a minutagem total, toque alterna para o restante,
 * igual ao moderno.
 */
@Composable
internal fun ClassicSeekBar(
    song: Song,
    pb: PlaybackState,
    controlsVisible: Boolean,
    onTouch: () -> Unit,
    onSeek: (Long) -> Unit,
    display: SeekDisplayState,
    onScrubbing: (Boolean) -> Unit = {}
) {
    var seeking by remember { mutableStateOf<Float?>(null) }
    val durationMs = if (song.durationMs > 0) song.durationMs else pb.durationMs
    val positionMs = pb.positionMs
    LaunchedEffect(positionMs) {
        val target = display.optimistic
        if (target != null && target != 0L && abs(positionMs - target) <= 1200L) {
            display.optimistic = null
        }
    }
    val shownMs = display.optimistic ?: positionMs
    val progress = seeking ?: if (durationMs > 0) {
        (shownMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val scrubbing = seeking != null
    // Trilha engrossa por escala na camada, sem relayout por quadro.
    val trackScale by animateFloatAsState(
        if (scrubbing) 1f else 0.5f,
        spring(dampingRatio = 0.85f, stiffness = 420f), label = "trilha-classica"
    )
    val thumbAlpha by animateFloatAsState(
        if (scrubbing) 1f else 0f,
        tween(180), label = "bolinha-classica"
    )
    val thumbScale by animateFloatAsState(
        if (scrubbing) 1f else 0.6f,
        tween(180), label = "bolinha-escala"
    )
    Box(
        modifier = Modifier.fillMaxWidth().height(28.dp)
            .seekGesture(
                canSeek = { controlsVisible },
                onTouch = onTouch,
                onScrubbing = onScrubbing,
                onSeeking = { seeking = it },
                onCommit = { fraction ->
                    if (durationMs > 0) onSeek((fraction * durationMs).toLong())
                }
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().height(10.dp)
                .graphicsLayer { scaleY = trackScale }
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.28f))
        )
        Box(
            modifier = Modifier.fillMaxWidth(progress).height(10.dp)
                .graphicsLayer { scaleY = trackScale }
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.96f))
        )
        Box(
            modifier = Modifier.fillMaxWidth(progress).height(24.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            // Bolinha so ao arrastar, circulo branco limpo, sem
            // sombra: a sombra desenhava uma luz estranha dentro
            // dela, como nos prints do Emerson.
            Box(
                modifier = Modifier.size(20.dp)
                    .graphicsLayer {
                        alpha = thumbAlpha
                        scaleX = thumbScale; scaleY = thumbScale
                    }
                    .clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth().height(27.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val timeColor = if (scrubbing) Color.White.copy(alpha = 0.92f)
            else Color.White.copy(alpha = 0.55f)
        Text(
            formatDuration((progress * durationMs).toLong()),
            color = timeColor, fontSize = 12.sp, fontWeight = FontWeight.Medium,
            fontFamily = EmeryFont
        )
        Spacer(Modifier.weight(1f))
        Text(
            if (display.showTotal) formatDuration(durationMs)
            else "-" + formatDuration((durationMs - progress * durationMs).toLong().coerceAtLeast(0)),
            color = timeColor, fontSize = 12.sp, fontWeight = FontWeight.Medium,
            fontFamily = EmeryFont,
            modifier = Modifier.tap(enabled = controlsVisible) {
                onTouch(); display.showTotal = !display.showTotal
            }.padding(start = 12.dp)
        )
    }
}

/**
 * Controles do tema classico no padrao Apple Music da previa
 * aprovada: titulo 20 semibold e artista 20 regular a esquerda,
 * coracao e mais opcoes em circulos de vidro de 32dp, progresso
 * fino, transporte largo e baixo com centros a 112dp e fileira
 * de baixo com aspas e fila de 25dp, centros a 84dp das bordas e
 * circulo claro atras do botao ativo. Sem barra de volume, sem
 * Lossless e sem AirPlay. Com a letra aberta o bloco do titulo
 * sai, mas o espaco dele fica reservado: progresso, transporte e
 * fileira de baixo nao mudam de lugar. Aleatorio e repetir moram
 * na folha da fila, como no Apple Music.
 */
@Composable
internal fun ClassicControls(
    song: Song,
    pb: PlaybackState,
    lyricsOpen: Boolean,
    queueOpen: Boolean = false,
    lyricsEnabled: Boolean,
    favorite: Boolean,
    controlsVisible: Boolean,
    landscape: Boolean,
    onTouch: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onFavorite: () -> Unit,
    onMore: () -> Unit,
    onLyrics: () -> Unit,
    onQueue: () -> Unit,
    onArtist: () -> Unit,
    onAlbum: () -> Unit,
    seekDisplay: SeekDisplayState,
    onScrubbing: (Boolean) -> Unit = {}
) {
    val titleBlock = if (landscape) 44.dp else 50.dp
    val gapAfterTitle = if (landscape) 14.dp else 48.dp
    if (!lyricsOpen) {
        Row(
            modifier = Modifier.fillMaxWidth().height(titleBlock),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    song.title, color = Color.White,
                    fontSize = 20.sp, lineHeight = if (landscape) 24.sp else 25.sp,
                    fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp,
                    fontFamily = EmeryFont, maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.tap(enabled = controlsVisible) {
                        onTouch(); onAlbum()
                    }
                )
                Text(
                    song.artist, color = Color.White.copy(alpha = 0.58f),
                    fontSize = if (landscape) 16.sp else 20.sp,
                    lineHeight = if (landscape) 20.sp else 25.sp,
                    fontWeight = FontWeight.Normal, fontFamily = EmeryFont,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.tap(enabled = controlsVisible) {
                        onTouch(); onArtist()
                    }
                )
            }
            Spacer(Modifier.width(12.dp))
            ClassicGlassButton(
                paths = if (favorite) LineIcons.heartFill else LineIcons.heart,
                color = if (favorite) Color(0xFFFF375F) else Color.White,
                enabled = controlsVisible
            ) { onTouch(); onFavorite() }
            Spacer(Modifier.width(8.dp))
            ClassicGlassButton(
                paths = LineIcons.pointsH,
                color = Color.White,
                enabled = controlsVisible,
                iconSize = 18.dp
            ) { onTouch(); onMore() }
        }
        Spacer(Modifier.height(gapAfterTitle))
    } else {
        // Reserva do titulo nas duas orientacoes: progresso,
        // transporte e fileira de baixo ficam parados nas mesmas
        // posicoes com a letra aberta ou fechada, e a coluna do
        // paisagem mantem a altura, sem recentrar ao abrir.
        Spacer(Modifier.height(titleBlock + gapAfterTitle))
    }
    ClassicSeekBar(
        song = song, pb = pb, controlsVisible = controlsVisible,
        onTouch = onTouch, onSeek = onSeek,
        display = seekDisplay, onScrubbing = onScrubbing
    )
    Spacer(Modifier.height(if (landscape) 8.dp else 32.dp))
    Box(
        modifier = Modifier.fillMaxWidth().height(if (landscape) 56.dp else 64.dp)
    ) {
        Box(
            modifier = Modifier.align(Alignment.Center).offset(x = (-112).dp)
                .size(width = 72.dp, height = if (landscape) 56.dp else 64.dp)
                .clip(CircleShape)
                .tap(enabled = controlsVisible) { onTouch(); onPrevious() },
            contentAlignment = Alignment.Center
        ) {
            ClassicSkip(
                next = false,
                modifier = Modifier.size(width = 44.dp, height = 27.dp)
            )
        }
        Box(
            modifier = Modifier.align(Alignment.Center)
                .size(width = 72.dp, height = if (landscape) 56.dp else 64.dp)
                .clip(CircleShape)
                .tap(enabled = controlsVisible) { onTouch(); onToggle() },
            contentAlignment = Alignment.Center
        ) {
            ClassicPlayPause(
                pb.playing,
                Modifier.size(width = 36.dp, height = 44.dp)
            )
        }
        Box(
            modifier = Modifier.align(Alignment.Center).offset(x = 112.dp)
                .size(width = 72.dp, height = if (landscape) 56.dp else 64.dp)
                .clip(CircleShape)
                .tap(enabled = controlsVisible) { onTouch(); onNext() },
            contentAlignment = Alignment.Center
        ) {
            ClassicSkip(
                next = true,
                modifier = Modifier.size(width = 44.dp, height = 27.dp)
            )
        }
    }
    Spacer(Modifier.height(if (landscape) 8.dp else 34.dp))
    Box(
        modifier = Modifier.fillMaxWidth().height(48.dp)
    ) {
        if (lyricsEnabled) {
            val activeAlpha by animateFloatAsState(
                targetValue = if (lyricsOpen) 1f else 0f,
                animationSpec = tween(300), label = "aspas-ativas"
            )
            Box(
                modifier = Modifier.align(Alignment.CenterStart)
                    .offset(x = if (landscape) 0.dp else 28.dp)
                    .size(48.dp).clip(CircleShape)
                    .tap(enabled = controlsVisible) { onTouch(); onLyrics() },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier.size(42.dp).clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.94f * activeAlpha))
                )
                LineIcon(
                    LineIcons.quotes,
                    if (lyricsOpen) Color(0xFF241233)
                    else Color.White.copy(alpha = 0.92f),
                    Modifier.size(25.dp), 1.7f
                )
            }
        }
        val queueAlpha by animateFloatAsState(
            targetValue = if (queueOpen) 1f else 0f,
            animationSpec = tween(300), label = "fila-ativa"
        )
        Box(
            modifier = Modifier.align(Alignment.CenterEnd)
                .offset(x = if (landscape) 0.dp else (-28).dp)
                .size(48.dp).clip(CircleShape)
                .tap(enabled = controlsVisible) { onTouch(); onQueue() },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier.size(42.dp).clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.94f * queueAlpha))
            )
            LineIcon(
                LineIcons.listPlay,
                if (queueOpen) Color(0xFF241233)
                else Color.White.copy(alpha = 0.92f),
                Modifier.size(25.dp), 1.9f
            )
        }
    }
}
