package com.emery.music

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.Player
import java.io.File
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Modo carro da previa aprovada: paisagem otimizado fiel ao Groove
 * Music de PC, artista passando ao fundo com o movimento aprovado,
 * capa do album ao lado das informacoes e controles e botoes iguais
 * aos do modo moderno. Oculta em 5 segundos e volta ao tocar.
 * Deslizar para cima e para baixo mexe no volume do aparelho, com
 * indicador de vidro e barra vertical. Arrastar para a esquerda vai
 * para a proxima e para a direita volta direto para a anterior,
 * com capa e informacoes acompanhando o dedo.
 */
/**
 * Largura da fileira capa + informacoes no modo carro, por
 * estado. Ocioso, sem controles e sem letra, usa a largura
 * livre inteira e o titulo grande aparece sem corte. Com os
 * controles visiveis, ou a fila aberta, encolhe para nao
 * invadir a barra e os botoes da direita. Com a letra aberta
 * e os controles ocultos, fica na coluna da esquerda, antes
 * do painel da letra, que ocupa 49% da direita.
 */
internal fun carInfoRowWidthDp(
    screenWidthDp: Float,
    controlsVisible: Boolean,
    lyricsOpen: Boolean,
    queueOpen: Boolean
): Float {
    val content = screenWidthDp - 60f
    val controls = minOf(screenWidthDp * 0.48f, 460f)
    return when {
        controlsVisible || queueOpen -> content - 36f - controls
        lyricsOpen -> minOf(content, screenWidthDp * 0.51f - 30f)
        else -> content
    }
}

@Composable
internal fun CarModeScreen(
    song: Song,
    identity: ArtistIdentity,
    pb: PlaybackState,
    queue: List<Song>,
    showPhotos: Boolean,
    lyricsEnabled: Boolean,
    contrast: Boolean,
    favorite: Boolean,
    keepAwake: Boolean,
    grooveState: GrooveGalleryState,
    onExit: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onPreviousDirect: () -> Unit,
    onSeek: (Long) -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onFavorite: () -> Unit,
    onJump: (Song) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    // Letra aberta no reprodutor atravessa para o carro, se a
    // letra estiver ligada nas configuracoes.
    var lyricsOpen by remember {
        mutableStateOf(lyricsEnabled && SeekDisplayHolder.lyricsCarry)
    }
    var queueOpen by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    var lastTouchMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var hintVisible by remember { mutableStateOf(false) }
    val screenActive by rememberScreenActive()
    val seekDisplay = rememberSeekDisplay(song)
    var seekScrubbing by remember { mutableStateOf(false) }
    fun seekTo(target: Long) {
        seekDisplay.optimistic = target
        onSeek(target)
    }
    LaunchedEffect(lyricsOpen) { SeekDisplayHolder.lyricsCarry = lyricsOpen }

    fun showControls() {
        controlsVisible = true
        lastTouchMs = System.currentTimeMillis()
    }
    fun poke() {
        if (controlsVisible) lastTouchMs = System.currentTimeMillis() else showControls()
    }
    fun touchVisible() {
        if (controlsVisible) lastTouchMs = System.currentTimeMillis()
    }

    // Paisagem travado, tela acesa se a opcao estiver ligada e
    // barras do sistema fora de cena. Sair devolve tudo como estava.
    DisposableEffect(context, keepAwake) {
        val activity = context as? Activity
        val window = activity?.window
        val previousOrientation = activity?.requestedOrientation
            ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        if (keepAwake) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        val insets = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        insets?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insets?.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            activity?.requestedOrientation = previousOrientation
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            insets?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    var hintShown by remember { mutableStateOf(false) }
    LaunchedEffect(screenActive) {
        if (!screenActive || hintShown) return@LaunchedEffect
        hintShown = true
        delay(700)
        hintVisible = true
        delay(3000)
        hintVisible = false
    }
    // Cinco segundos sem toque ocultam, como na previa. Com a fila
    // aberta os controles nao somem por baixo dela.
    val scrubActiveRef = remember { arrayOfNulls<LongPressScrubState>(1) }
    LaunchedEffect(controlsVisible, queueOpen, lastTouchMs, screenActive) {
        if (!controlsVisible || queueOpen || !screenActive) {
            return@LaunchedEffect
        }
        while (true) {
            delay(200)
            // Segurando a barra ou a navegacao longa, mesmo parado
            // por mais de 5s, os controles nao somem no meio.
            if (seekScrubbing || scrubActiveRef[0]?.active == true) {
                lastTouchMs = System.currentTimeMillis()
            } else if (System.currentTimeMillis() - lastTouchMs > 5000) {
                controlsVisible = false
                break
            }
        }
    }
    BackHandler(enabled = queueOpen || lyricsOpen) {
        when {
            queueOpen -> queueOpen = false
            lyricsOpen -> lyricsOpen = false
        }
        showControls()
    }

    // Foto do artista igual ao moderno: cache primeiro, busca fora
    // da thread principal e lista marcada com o dono para a foto do
    // artista anterior nunca vazar na troca de faixa.
    val photoState by produceState<Pair<String, List<File>>>(
        song.artistKey to emptyList(),
        song.artistKey, showPhotos, identity
    ) {
        if (!showPhotos) {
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

    val controlsAlphaState = animateFloatAsState(
        targetValue = if (controlsVisible) 1f else 0f,
        animationSpec = tween(450), label = "carro-controles"
    )
    val lyricsAlphaState = animateFloatAsState(
        targetValue = if (lyricsOpen) 1f else 0f,
        animationSpec = tween(450), label = "carro-letra"
    )
    val lyricsAlpha by remember {
        androidx.compose.runtime.derivedStateOf {
            (lyricsAlphaState.value * 50f).roundToInt() / 50f
        }
    }
    // Capa e informacoes maiores a pedido do Emerson, mantendo a
    // mesma proporcao de diminuicao ao ocultar os controles:
    // 106 com controles e 94 sem (0,887, igual aos 0,889 de
    // antes), e os textos encolhem na mesma proporcao.
    val coverSize by animateDpAsState(
        targetValue = if (controlsVisible) 106.dp else 94.dp,
        animationSpec = tween(450), label = "carro-capa"
    )
    val carTitleSize by animateFloatAsState(
        targetValue = if (controlsVisible) 33f else 29.5f,
        animationSpec = tween(450), label = "carro-titulo"
    )

    // Volume do aparelho, sem o indicador do sistema por cima do
    // nosso: quem mostra e a pilula de vidro da previa.
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }
    fun deviceVolumePercent(): Float {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        if (max <= 0) return 0f
        return audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) * 100f / max
    }
    var volumePercent by remember { mutableFloatStateOf(deviceVolumePercent()) }
    var volumeHudVisible by remember { mutableStateOf(false) }
    var volumeHudToken by remember { mutableLongStateOf(0L) }
    fun applyVolume(percent: Float) {
        val clamped = percent.coerceIn(0f, 100f)
        volumePercent = clamped
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        if (max > 0) {
            try {
                audioManager.setStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    (clamped / 100f * max).roundToInt().coerceIn(0, max),
                    0
                )
            } catch (_: Exception) {
                // Aparelho em modo nao perturbe pode recusar: o
                // indicador segue o dedo e nada quebra.
            }
        }
        volumeHudVisible = true
        volumeHudToken = System.currentTimeMillis()
    }
    LaunchedEffect(volumeHudToken, screenActive) {
        if (volumeHudToken == 0L) return@LaunchedEffect
        if (!screenActive) {
            volumeHudVisible = false
            return@LaunchedEffect
        }
        delay(900)
        volumeHudVisible = false
    }

    // Capa e informacoes acompanhando o dedo no arrasto lateral.
    val metaOffset = remember { Animatable(0f) }
    var metaAlpha by remember { mutableFloatStateOf(1f) }
    var swipeAnimating by remember { mutableStateOf(false) }
    fun settleMeta() {
        scope.launch {
            metaOffset.animateTo(
                0f,
                spring(dampingRatio = 0.82f, stiffness = 340f)
            )
            metaAlpha = 1f
        }
        scope.launch {
            animateMetaAlpha(metaAlpha, 1f) { metaAlpha = it }
        }
    }
    val currentSongId by rememberUpdatedState(song.id)
    fun commitSwipe(direction: Int) {
        // direction -1: arrastou para a esquerda, proxima.
        // direction 1: arrastou para a direita, anterior direta.
        if (swipeAnimating) return
        swipeAnimating = true
        scope.launch {
            launch {
                metaOffset.animateTo(direction * 96f, tween(200))
            }
            animateMetaAlpha(metaAlpha, 0f, 200) { metaAlpha = it }
            val oldId = currentSongId
            if (direction < 0) onNext() else onPreviousDirect()
            showControls()
            var waited = 0
            while (currentSongId == oldId && waited < 800) {
                delay(16); waited += 16
            }
            if (currentSongId != oldId) {
                metaOffset.snapTo(-direction * 56f)
                metaAlpha = 0f
                launch {
                    metaOffset.animateTo(
                        0f,
                        spring(dampingRatio = 0.86f, stiffness = 320f)
                    )
                }
                animateMetaAlpha(0f, 1f, 240) { metaAlpha = it }
            } else {
                // Sem troca de verdade, fim da fila: capa e
                // informacoes voltam pelo mesmo lado, sem fingir
                // musica nova entrando do lado oposto.
                launch {
                    metaOffset.animateTo(
                        0f,
                        spring(dampingRatio = 0.86f, stiffness = 320f)
                    )
                }
                animateMetaAlpha(metaAlpha, 1f, 240) { metaAlpha = it }
            }
            swipeAnimating = false
        }
    }

    val latestQueueOpen by rememberUpdatedState(queueOpen)
    val latestLyricsOpen by rememberUpdatedState(lyricsOpen)
    val latestControlsVisible by rememberUpdatedState(controlsVisible)

    // Sair do carro devolve a letra ao reprodutor: grava o estado
    // final aqui, mesmo se a ultima troca ainda nao tinha passado
    // pelo efeito, e marca o retorno pendente para o reprodutor
    // reaplicar ao abrir, aberta ou fechada como ficou no carro.
    DisposableEffect(Unit) {
        onDispose {
            SeekDisplayHolder.lyricsCarry = latestLyricsOpen
            SeekDisplayHolder.lyricsReturnPending = true
        }
    }
    val latestSwipeAnimating by rememberUpdatedState(swipeAnimating)

    // Navegar na musica segurando um segundo e arrastando,
    // menos que os dois do reprodutor, a pedido do Emerson.
    // Arma fora dos botoes do topo e do painel de controles, as mesmas zonas excluidas do gesto do
    // carro, e com a fila fechada. A musica continua tocando
    // durante o arrasto e so busca ao soltar, sem virar volume
    // nem troca de musica no caminho.
    val scrubState = remember(song.id) { LongPressScrubState() }
    scrubActiveRef[0] = scrubState
    val latestScrubActive by rememberUpdatedState(scrubState.active)

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(Color(0xFF0A0E16))
            .longPressScrub(
                state = scrubState,
                holdMs = 1000L,
                canArm = { pos, width, height ->
                    val xDp = pos.x / density.density
                    val yDp = pos.y / density.density
                    val widthDp = width / density.density
                    val heightDp = height / density.density
                    !queueOpen && !swipeAnimating &&
                        !(controlsVisible &&
                            ((yDp < 82f && xDp > widthDp - 280f) ||
                                (xDp > widthDp * 0.50f &&
                                    yDp > heightDp - 158f)))
                },
                durationMs = {
                    if (pb.durationMs > 0) pb.durationMs else song.durationMs
                },
                positionMs = { pb.positionMs },
                onActivate = { showControls() },
                onSeek = { showControls(); seekTo(it) }
            )
            .pointerInput(Unit) {
                val touchSlopPx = viewConfiguration.touchSlop
                awaitPointerEventScope {
                    var downId: Long? = null
                    var downPos = Offset.Zero
                    var downTime = 0L
                    var axis: Char? = null
                    var startVolume = 0f
                    var excluded = false
                    var consumeFromDown = false
                    var blocked = false
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull() ?: continue
                        if (blocked) {
                            event.changes.forEach { it.consume() }
                            if (event.changes.none { it.pressed }) blocked = false
                            continue
                        }
                        // Segundo dedo cancela o gesto sem trocar,
                        // sem volume e sem ocultar.
                        if (downId != null && event.changes.any {
                                it.pressed && it.id.value != downId
                            }
                        ) {
                            event.changes.forEach { it.consume() }
                            downId = null
                            axis = null
                            excluded = false
                            consumeFromDown = false
                            blocked = true
                            if (metaOffset.value != 0f && !latestSwipeAnimating) {
                                settleMeta()
                            }
                            continue
                        }
                        val widthDp = size.width / density.density
                        val heightDp = size.height / density.density
                        val xDp = change.position.x / density.density
                        val yDp = change.position.y / density.density
                        // Navegacao armada: o arrasto e dela, nao
                        // vira volume nem troca de musica. Soltar
                        // ela ja consome e busca antes daqui, e o
                        // toque longo nao cai no ocultar.
                        if (latestScrubActive) {
                            if (!change.pressed) {
                                downId = null
                                axis = null
                                excluded = false
                                consumeFromDown = false
                            }
                            continue
                        }
                        when {
                            change.pressed && !change.previousPressed -> {
                                downId = change.id.value
                                downPos = change.position
                                downTime = change.uptimeMillis
                                axis = null
                                excluded = latestQueueOpen || latestSwipeAnimating ||
                                    // Botoes do topo e painel de controles
                                    // da base ficam fora do gesto, como
                                    // na previa: botao e progresso nao
                                    // viram volume nem troca de musica.
                                    latestControlsVisible &&
                                    ((yDp < 82f && xDp > widthDp - 280f) ||
                                        (xDp > widthDp * 0.50f && yDp > heightDp - 158f))
                                // Com a letra aberta e os controles
                                // ocultos, as faixas de cima e de
                                // baixo so mostram: o toque nao chega
                                // na linha atras. Sobre a letra, o
                                // arrasto tambem nao rola nem busca
                                // a linha, quem manda e o gesto.
                                consumeFromDown = !excluded && latestLyricsOpen &&
                                    !latestControlsVisible &&
                                    (yDp < 74f || yDp > heightDp - 148f)
                                startVolume = deviceVolumePercent()
                                volumePercent = startVolume
                                if (consumeFromDown) change.consume()
                            }
                            change.pressed && downId == change.id.value && !excluded -> {
                                val dxDp = (change.position.x - downPos.x) / density.density
                                val dyDp = (change.position.y - downPos.y) / density.density
                                if (axis == null &&
                                    maxOf(abs(dxDp), abs(dyDp)) >= 16f
                                ) {
                                    axis = if (abs(dxDp) >= abs(dyDp)) 'x' else 'y'
                                }
                                if (axis != null || consumeFromDown) change.consume()
                                when (axis) {
                                    'y' -> {
                                        applyVolume(startVolume - dyDp * 0.32f)
                                        touchVisible()
                                    }
                                    'x' -> {
                                        val follow = (dxDp * 0.6f).coerceIn(-140f, 140f)
                                        scope.launch { metaOffset.snapTo(follow) }
                                        metaAlpha = 1f - minOf(0.45f, abs(dxDp) / 320f)
                                        touchVisible()
                                    }
                                }
                            }
                            !change.pressed && change.previousPressed &&
                                downId == change.id.value -> {
                                val dxDp = (change.position.x - downPos.x) / density.density
                                val dyDp = (change.position.y - downPos.y) / density.density
                                val wasAxis = axis
                                val wasExcluded = excluded
                                val wasConsume = consumeFromDown
                                downId = null
                                axis = null
                                excluded = false
                                consumeFromDown = false
                                if (wasAxis != null || wasConsume) change.consume()
                                when {
                                    // Cancelamento nao confirma gesto.
                                    event.type != PointerEventType.Release -> {
                                        if (metaOffset.value != 0f &&
                                            !latestSwipeAnimating
                                        ) settleMeta()
                                    }
                                    wasExcluded -> Unit
                                    wasAxis == 'y' -> {
                                        volumeHudToken = System.currentTimeMillis()
                                        touchVisible()
                                    }
                                    wasAxis == 'x' -> {
                                        if (abs(dxDp) >= 72f) {
                                            commitSwipe(if (dxDp < 0) -1 else 1)
                                        } else {
                                            settleMeta()
                                            touchVisible()
                                        }
                                    }
                                    change.uptimeMillis - downTime < 500 &&
                                        maxOf(abs(dxDp), abs(dyDp)) * density.density <= touchSlopPx -> {
                                        val onLyrics = latestLyricsOpen &&
                                            xDp > widthDp * 0.51f &&
                                            yDp >= 74f && yDp <= heightDp - 148f
                                        when {
                                            // Meio da letra: a linha recebe
                                            // o toque e pula, controles
                                            // vem junto pelo observador.
                                            onLyrics -> poke()
                                            !latestControlsVisible -> showControls()
                                            // Letra aberta: tocar fora so
                                            // renova o tempo, nao oculta
                                            // no meio da leitura.
                                            latestLyricsOpen -> touchVisible()
                                            else -> controlsVisible = false
                                        }
                                    }
                                }
                            }
                            !change.pressed -> {
                                if (downId == change.id.value) {
                                    downId = null
                                    axis = null
                                    excluded = false
                                    consumeFromDown = false
                                    if (metaOffset.value != 0f && !latestSwipeAnimating) {
                                        settleMeta()
                                    }
                                }
                            }
                        }
                    }
                }
            }
    ) {
        // Largura capturada na raiz: dentro das linhas e da folha
        // o maxWidth do BoxWithConstraints nao esta acessivel.
        val screenWidth = maxWidth
        // A foto continua passando com a letra aberta, a pedido
        // do Emerson: so pausa junto com a musica.
        GrooveArtistPhoto(
            allPhotos = photos,
            song = song,
            state = grooveState,
            identityKey = song.artistKey + "|" +
                normalize(song.albumArtist.ifBlank { song.artist }),
            active = pb.playing && !queueOpen && screenActive
        )
        // Veu da previa: topo e base fecham, esquerda fecha um
        // pouco, e com a letra aberta a direita fecha mais para o
        // texto ler sobre a foto.
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color(0xFF04060A).copy(alpha = 0.52f),
                    0.26f to Color.Transparent,
                    0.46f to Color.Transparent,
                    0.72f to Color(0xFF04060A).copy(alpha = if (lyricsOpen) 0.35f else 0.18f),
                    1f to Color(0xFF04060A).copy(alpha = if (lyricsOpen) 0.84f else 0.78f)
                )
            )
        )
        // Lado esquerdo da tela como era antes da 0.3.58: veu
        // leve fixo, sem escurecer junto da letra. O escuro
        // novo mora na parte esquerda das letras, onde o texto
        // comeca, com o mesmo nivel que ja existia no lado
        // direito: a rampa sobe logo antes do painel da letra
        // e ja esta cheia quando a primeira palavra aparece,
        // seguindo escura ate a borda direita. Entra e sai
        // junto do desvanecer da letra, sem corte seco.
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.horizontalGradient(
                    0f to Color(0xFF04060A).copy(alpha = 0.34f),
                    0.28f to Color(0xFF04060A).copy(alpha = 0.11f),
                    0.44f to Color.Transparent,
                    0.54f to Color(0xFF04060A).copy(alpha = 0.62f * lyricsAlpha),
                    0.72f to Color(0xFF04060A).copy(alpha = 0.62f * lyricsAlpha),
                    1f to Color(0xFF04060A).copy(alpha = 0.78f * lyricsAlpha)
                )
            )
        )
        if (contrast && lyricsOpen) {
            Box(
                modifier = Modifier.fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.16f))
            )
        }

        // Letra otimizada em paisagem: painel a direita ocupando
        // a altura inteira, linhas grandes passando por tras dos
        // controles, que ocultam por cima dela. Sem respiro de
        // cima e de baixo: com eles a letra nascia cortada
        // justamente onde ficam os controles, como o Emerson
        // relatou.
        if (lyricsOpen || lyricsAlpha > 0.01f) {
            Box(
                modifier = Modifier.align(Alignment.CenterEnd)
                    .fillMaxHeight().fillMaxWidth(0.49f)
                    .graphicsLayer {
                        alpha = lyricsAlphaState.value
                        translationX = (1f - lyricsAlphaState.value) * 36f
                    }
                    .padding(start = 30.dp, end = 34.dp)
            ) {
                LyricsView(
                    song = song,
                    pb = pb,
                    contrast = contrast,
                    carMode = true,
                    onSeek = { showControls(); seekTo(it) },
                    onUserTouch = { poke() },
                    onCloseLyrics = { lyricsOpen = false; showControls() },
                    modifier = Modifier.fillMaxSize(),
                    interactive = lyricsOpen,
                    active = lyricsOpen && !queueOpen && screenActive
                )
            }
        }

        // Escudo nos vaos dos controles com a letra aberta: tocar
        // entre botoes, tempos e transporte nao cai na linha atras
        // e nao pula a musica. Fica por cima da letra e por baixo
        // das fileiras de controles, que sao compostas depois.
        if (lyricsOpen) {
            Box(
                modifier = Modifier.align(Alignment.TopEnd)
                    .fillMaxWidth(0.52f).height(82.dp)
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                event.changes.forEach { it.consume() }
                                val change = event.changes.firstOrNull()
                                    ?: continue
                                if (!change.pressed && change.previousPressed &&
                                    event.type == PointerEventType.Release
                                ) poke()
                            }
                        }
                    }
            )
            Box(
                modifier = Modifier.align(Alignment.BottomEnd)
                    .fillMaxWidth(0.52f).height(158.dp)
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                event.changes.forEach { it.consume() }
                                val change = event.changes.firstOrNull()
                                    ?: continue
                                if (!change.pressed && change.previousPressed &&
                                    event.type == PointerEventType.Release
                                ) poke()
                            }
                        }
                    }
            )
        }

        // Topo igual ao moderno: marca a esquerda, aspas, fila e
        // coracao em circulos de vidro, Sair em pilula da mesma
        // altura.
        Row(
            modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth()
                .graphicsLayer {
                    alpha = controlsAlphaState.value
                    translationY = (1f - controlsAlphaState.value) * -14f
                }
                .statusBarsPadding()
                .padding(start = 26.dp, end = 24.dp, top = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(modifier = Modifier.padding(top = 10.dp)) {
                Text(
                    "e", color = Color.White, fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold, fontFamily = EmeryFont
                )
                Text(
                    ".", color = Color(0xFF4DA3FF), fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold, fontFamily = EmeryFont
                )
                Text(
                    " music", color = Color.White, fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold, fontFamily = EmeryFont
                )
            }
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (lyricsEnabled) {
                    CarGlassButton(
                        paths = LineIcons.quotes,
                        active = lyricsOpen,
                        enabled = controlsVisible
                    ) {
                        lyricsOpen = !lyricsOpen
                        showControls()
                    }
                }
                CarGlassButton(
                    paths = LineIcons.listPlay,
                    active = false,
                    enabled = controlsVisible
                ) {
                    queueOpen = true
                    showControls()
                }
                Box(
                    modifier = Modifier.size(46.dp).clip(CircleShape)
                        .background(Color(0xFF0A0814).copy(alpha = 0.34f))
                        .border(1.dp, Color.White.copy(alpha = 0.34f), CircleShape)
                        .tap(enabled = controlsVisible) {
                            onFavorite()
                            poke()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    LineIcon(
                        if (favorite) LineIcons.heartFill else LineIcons.heart,
                        if (favorite) Color(0xFFFF375F) else Color.White.copy(alpha = 0.92f),
                        Modifier.size(24.dp), 1.7f
                    )
                }
                Row(
                    modifier = Modifier.height(46.dp).clip(RoundedCornerShape(999.dp))
                        .background(Color(0xFF0A0814).copy(alpha = 0.34f))
                        .border(1.dp, Color.White.copy(alpha = 0.34f), RoundedCornerShape(999.dp))
                        .tap(enabled = controlsVisible) { onExit() }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    LineIcon(LineIcons.exit, Color.White.copy(alpha = 0.92f), Modifier.size(18.dp), 2.2f)
                    Text(
                        "Sair", color = Color.White.copy(alpha = 0.92f),
                        fontSize = 14.sp, fontWeight = FontWeight.Bold,
                        fontFamily = EmeryFont
                    )
                }
            }
        }

        // Base: capa e informacoes a esquerda, sempre visiveis, e
        // o painel do moderno a direita, tempos acima da barra
        // fina e transporte so com contorno. A largura das
        // informacoes anima por estado: ocioso usa a tela livre
        // e o titulo aparece inteiro, controles ou letra
        // encolhem para a coluna da esquerda. Os controles ficam
        // sobrepostos a direita, sem apertar ao desvanecer.
        val infoRowWidth by animateDpAsState(
            targetValue = carInfoRowWidthDp(
                screenWidth.value, controlsVisible, lyricsOpen, queueOpen
            ).dp,
            animationSpec = tween(450), label = "carro-informacoes"
        )
        Box(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 30.dp, end = 30.dp, bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.align(Alignment.BottomStart)
                    .width(infoRowWidth)
                    .graphicsLayer {
                        translationX = metaOffset.value * density.density
                        translationY = (1f - controlsAlphaState.value) * 10f * density.density
                        alpha = metaAlpha
                    }
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                Box(
                    modifier = Modifier.size(106.dp)
                        .graphicsLayer {
                            val scale = coverSize / 106.dp
                            scaleX = scale; scaleY = scale
                        }
                        .shadow(18.dp, RoundedCornerShape(20.dp), clip = false)
                        .clip(RoundedCornerShape(20.dp))
                        .background(TintState.deep)
                        .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    LineIcon(
                        LineIcons.music, Color.White.copy(alpha = 0.45f),
                        Modifier.size(42.dp), 1.4f
                    )
                    SizedImage(song.albumArtUri, 440, Modifier.fillMaxSize(), song.album)
                }
                Column(
                    modifier = Modifier.weight(1f).graphicsLayer {
                        // Textos encolhem por escala na camada, na
                        // mesma proporcao da capa, sem relayout de
                        // texto a cada quadro da transicao.
                        val scale = carTitleSize / 33f
                        scaleX = scale; scaleY = scale
                        transformOrigin = TransformOrigin(0f, 0.5f)
                    }
                ) {
                    Text(
                        song.title, color = Color.White, fontSize = 33.sp,
                        lineHeight = (33f * 1.08f).sp, fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.35).sp, fontFamily = EmeryFont,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        song.artist, color = Color.White.copy(alpha = 0.78f),
                        fontSize = 25.sp,
                        lineHeight = (25f * 1.15f).sp,
                        fontWeight = FontWeight.Medium, fontFamily = EmeryFont,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 3.dp)
                    )
                    Text(
                        listOf(song.album, if (song.year > 0) song.year.toString() else "")
                            .filter { it.isNotBlank() }.joinToString(" · "),
                        color = Color.White.copy(alpha = 0.52f),
                        fontSize = 20.sp,
                        lineHeight = (20f * 1.18f).sp,
                        fontWeight = FontWeight.Medium, fontFamily = EmeryFont,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.align(Alignment.BottomEnd)
                    .width(minOf(screenWidth * 0.48f, 460.dp))
                    .graphicsLayer {
                        alpha = controlsAlphaState.value
                        translationY = (1f - controlsAlphaState.value) * 16f
                    }
            ) {
                CarSeekBar(
                    song = song, pb = pb,
                    display = seekDisplay,
                    controlsVisible = controlsVisible,
                    onTouch = { poke() },
                    onScrubbing = { seekScrubbing = it },
                    onSeek = { seekTo(it) }
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier.size(54.dp).clip(CircleShape)
                            .tap(enabled = controlsVisible) {
                                onPreviousDirect()
                                showControls()
                            },
                        contentAlignment = Alignment.Center
                    ) { OutlineSkip(next = false, modifier = Modifier.size(32.dp)) }
                    Spacer(Modifier.width(36.dp))
                    Box(
                        modifier = Modifier.size(62.dp).clip(CircleShape)
                            .background(Color(0xFF0A0814).copy(alpha = 0.22f))
                            .border(1.6.dp, Color.White.copy(alpha = 0.9f), CircleShape)
                            .tap(enabled = controlsVisible) {
                                onToggle()
                                poke()
                            },
                        contentAlignment = Alignment.Center
                    ) { OutlinePlayPause(pb.playing, Modifier.size(30.dp)) }
                    Spacer(Modifier.width(36.dp))
                    Box(
                        modifier = Modifier.size(54.dp).clip(CircleShape)
                            .tap(enabled = controlsVisible) {
                                onNext()
                                showControls()
                            },
                        contentAlignment = Alignment.Center
                    ) { OutlineSkip(next = true, modifier = Modifier.size(32.dp)) }
                }
            }
        }

        // Aviso curto dos gestos ao abrir, como na previa.
        AnimatedVisibility(
            visible = hintVisible,
            enter = fadeIn(tween(300)),
            exit = fadeOut(tween(300)),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 70.dp)
        ) {
            Box(
                modifier = Modifier.clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFF0A0D14).copy(alpha = 0.92f))
                    .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(26.dp))
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    "Deslize para cima e para baixo: volume. " +
                        "Para os lados: trocar de música. " +
                        "Segure um segundo e arraste: navegar na música.",
                    color = Color.White, fontSize = 15.sp,
                    fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                )
            }
        }

        // Indicador de volume: vidro no centro, porcentagem em
        // cima, barra vertical enchendo de baixo para cima e
        // icone embaixo, igual ao gesto.
        val hudAlpha by animateFloatAsState(
            targetValue = if (volumeHudVisible) 1f else 0f,
            animationSpec = tween(220), label = "carro-volume"
        )
        if (hudAlpha > 0.01f) {
            Column(
                modifier = Modifier.align(Alignment.Center)
                    .alpha(hudAlpha)
                    .graphicsLayer {
                        val scale = 0.94f + 0.06f * hudAlpha
                        scaleX = scale
                        scaleY = scale
                    }
                    .width(96.dp)
                    // Sem sombra: com o fundo translucido ela
                    // vazava para dentro do cartao como um
                    // retangulo estreito atras da barrinha.
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFF0A0D14).copy(alpha = 0.72f))
                    .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(26.dp))
                    .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "${volumePercent.roundToInt()}%",
                    color = Color.White, fontSize = 26.sp, lineHeight = 26.sp,
                    fontWeight = FontWeight.ExtraBold, fontFamily = EmeryFont
                )
                // Trilha e preenchimento desenhados de uma vez,
                // sem camadas recortadas uma dentro da outra:
                // era essa pilha que deixava o retangulo estreito
                // vazando atras da barrinha no aparelho dele.
                Canvas(modifier = Modifier.width(10.dp).height(148.dp)) {
                    val radius = CornerRadius(size.width / 2f, size.width / 2f)
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.28f),
                        size = size,
                        cornerRadius = radius
                    )
                    val fraction = (volumePercent / 100f).coerceIn(0f, 1f)
                    if (fraction > 0f) {
                        val fillHeight = maxOf(size.height * fraction, size.width)
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(0f, size.height - fillHeight),
                            size = Size(size.width, fillHeight),
                            cornerRadius = radius
                        )
                    }
                }
                LineIcon(
                    when {
                        volumePercent <= 0f -> LineIcons.volumeMute
                        volumePercent < 45f -> LineIcons.volumeLow
                        else -> LineIcons.volumeHigh
                    },
                    Color.White, Modifier.size(34.dp), 1.8f
                )
            }
        }

        LongPressScrubHud(
            state = scrubState,
            durationMs = if (pb.durationMs > 0) pb.durationMs
                else song.durationMs
        )

        // Fila simplificada lateral, igual a folha normal: as que
        // ja tocaram acima da atual, apagadas, atual em destaque,
        // proximas abaixo e a seguir marcada. Linhas grandes,
        // Aleatorio e Repetir no topo e Fechar grande embaixo.
        // Sem reordenar nem remover aqui: no carro, alvo grande e
        // gesto simples mandam, editar a fila fica na folha normal.
        AnimatedVisibility(
            visible = queueOpen,
            enter = fadeIn(tween(260)),
            exit = fadeOut(tween(220)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier.fillMaxSize()
                    .background(Color(0xFF030509).copy(alpha = 0.55f))
                    .tap { queueOpen = false; showControls() }
            ) {
                AnimatedVisibility(
                    visible = queueOpen,
                    enter = slideInHorizontally(tween(380)) { it / 3 } + fadeIn(tween(300)),
                    exit = slideOutHorizontally(tween(260)) { it / 3 } + fadeOut(tween(220)),
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Column(
                        modifier = Modifier.width(minOf(screenWidth * 0.56f, 460.dp))
                            .fillMaxHeight()
                            .background(Color(0xFF101521).copy(alpha = 0.92f))
                            .border(
                                1.dp, Color.White.copy(alpha = 0.16f),
                                RoundedCornerShape(topStart = 0.dp, bottomStart = 0.dp)
                            )
                            .tap { }
                            .padding(start = 22.dp, end = 22.dp, top = 22.dp, bottom = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "Fila", color = Color.White, fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold, fontFamily = EmeryFont
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CarQueueTool(
                                paths = LineIcons.shuffle,
                                label = "Aleatório",
                                active = pb.shuffle,
                                badge = null,
                                modifier = Modifier.weight(1f)
                            ) { onShuffle() }
                            CarQueueTool(
                                paths = LineIcons.repeat,
                                label = "Repetir",
                                active = pb.repeat != Player.REPEAT_MODE_OFF,
                                badge = if (pb.repeat == Player.REPEAT_MODE_ONE) "1" else null,
                                modifier = Modifier.weight(1f)
                            ) { onRepeat() }
                        }
                        val currentIndex = queue.indexOfFirst { it.id == song.id }
                        // Abre com a anterior visivel acima da atual,
                        // como na folha normal, e acompanha a virada
                        // de faixa com a fila aberta.
                        val queueListState = rememberLazyListState(
                            initialFirstVisibleItemIndex =
                                (currentIndex - 1).coerceAtLeast(0)
                        )
                        LaunchedEffect(queueOpen, song.id) {
                            if (queueOpen && currentIndex >= 0) {
                                queueListState.animateScrollToItem(
                                    (currentIndex - 1).coerceAtLeast(0)
                                )
                            }
                        }
                        LazyColumn(
                            state = queueListState,
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 2.dp)
                        ) {
                            itemsIndexed(
                                queue,
                                key = { _, item -> item.id }
                            ) { index, item ->
                                val current = index == currentIndex
                                val previous = currentIndex >= 0 && index < currentIndex
                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                        .height(66.dp)
                                        // Ja passou: apagada a 45%,
                                        // igual a folha normal, mas
                                        // continua tocavel.
                                        .alpha(if (previous) 0.45f else 1f)
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(
                                            if (current) Color(0xFF4DA3FF).copy(alpha = 0.22f)
                                            else Color.White.copy(alpha = 0.08f)
                                        )
                                        .border(
                                            1.dp,
                                            if (current) Color(0xFF8CC3FF).copy(alpha = 0.8f)
                                            else Color.White.copy(alpha = 0.12f),
                                            RoundedCornerShape(20.dp)
                                        )
                                        .tap {
                                            queueOpen = false
                                            if (!current) onJump(item)
                                            showControls()
                                        }
                                        .padding(start = 12.dp, end = 18.dp, top = 10.dp, bottom = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.size(51.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(TintState.deep),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        LineIcon(
                                            LineIcons.music,
                                            Color.White.copy(alpha = 0.45f),
                                            Modifier.size(22.dp), 1.4f
                                        )
                                        SizedImage(
                                            item.albumArtUri, 220,
                                            Modifier.fillMaxSize(), item.album
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            item.title, color = Color.White,
                                            fontSize = 16.sp, lineHeight = 18.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = EmeryFont, maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            item.artist,
                                            color = Color.White.copy(alpha = 0.66f),
                                            fontSize = 14.sp, lineHeight = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = EmeryFont, maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    val stateLabel = when {
                                        current && pb.playing -> "Tocando"
                                        current -> "Pausada"
                                        index == currentIndex + 1 -> "A seguir"
                                        else -> ""
                                    }
                                    if (stateLabel.isNotEmpty()) {
                                        Text(
                                            stateLabel,
                                            color = Color(0xFF9CCAFF),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = EmeryFont
                                        )
                                    }
                                }
                            }
                        }
                        Box(
                            modifier = Modifier.fillMaxWidth().height(64.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color.White)
                                .tap { queueOpen = false; showControls() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Fechar", color = Color(0xFF0A0E16),
                                fontSize = 18.sp, fontWeight = FontWeight.ExtraBold,
                                fontFamily = EmeryFont
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Barra do carro isolada: so ela le a posicao a cada amostra. */
@Composable
private fun CarSeekBar(
    song: Song,
    pb: PlaybackState,
    display: SeekDisplayState,
    controlsVisible: Boolean,
    onTouch: () -> Unit,
    onScrubbing: (Boolean) -> Unit,
    onSeek: (Long) -> Unit
) {
    var seeking by remember { mutableStateOf<Float?>(null) }
    val durationMs = if (song.durationMs > 0) song.durationMs else pb.durationMs
    val positionMs = pb.positionMs
    LaunchedEffect(positionMs) {
        val target = display.optimistic
        if (target != null && target != 0L &&
            kotlin.math.abs(positionMs - target) <= 1200L
        ) {
            display.optimistic = null
        }
    }
    val shownMs = display.optimistic ?: positionMs
    val progress = seeking ?: if (durationMs > 0) {
        (shownMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            formatDuration((progress * durationMs).toLong()),
            color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont
        )
        Spacer(Modifier.weight(1f))
        Text(
            if (display.showTotal) formatDuration(durationMs)
            else "-" + formatDuration(
                (durationMs - progress * durationMs).toLong().coerceAtLeast(0)
            ),
            color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont,
            modifier = Modifier.tap(enabled = controlsVisible) {
                display.showTotal = !display.showTotal
                onTouch()
            }.padding(start = 12.dp, top = 2.dp, bottom = 2.dp)
        )
    }
    Box(
        modifier = Modifier.fillMaxWidth().height(28.dp)
            .seekGesture(
                canSeek = { controlsVisible },
                onTouch = onTouch,
                onScrubbing = onScrubbing,
                onSeeking = { seeking = it },
                onCommit = { fraction ->
                    if (durationMs > 0) onSeek((fraction * durationMs).toLong())
                    onTouch()
                }
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().height(3.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.3f))
        )
        Box(
            modifier = Modifier.fillMaxWidth(progress).height(3.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.96f))
        )
        Box(
            modifier = Modifier.fillMaxWidth(progress).height(16.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            // Circulo branco limpo, sem sombra, igual ao classico.
            Box(
                modifier = Modifier.size(11.dp).clip(CircleShape)
                    .background(Color.White)
            )
        }
    }
}

private suspend fun animateMetaAlpha(
    from: Float,
    target: Float,
    durationMs: Int = 240,
    onUpdate: (Float) -> Unit
) {
    // Alfa da capa e das informacoes no mesmo tempo do deslize,
    // sem depender de estado de composicao dentro do gesto.
    val start = System.currentTimeMillis()
    while (true) {
        val elapsed = System.currentTimeMillis() - start
        val fraction = (elapsed.toFloat() / durationMs).coerceIn(0f, 1f)
        val eased = fraction * fraction * (3f - 2f * fraction)
        onUpdate(from + (target - from) * eased)
        if (fraction >= 1f) break
        delay(16)
    }
}

@Composable
private fun CarGlassButton(
    paths: List<String>,
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier.size(46.dp).clip(CircleShape)
            .background(
                if (active) Color.White.copy(alpha = 0.92f)
                else Color(0xFF0A0814).copy(alpha = 0.34f)
            )
            .border(
                1.dp,
                if (active) Color.Transparent else Color.White.copy(alpha = 0.34f),
                CircleShape
            )
            .tap(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        LineIcon(
            paths,
            if (active) Color(0xFF14101F) else Color.White.copy(alpha = 0.92f),
            Modifier.size(24.dp), 1.7f
        )
    }
}

@Composable
private fun CarQueueTool(
    paths: List<String>,
    label: String,
    active: Boolean,
    badge: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier.height(46.dp).clip(RoundedCornerShape(999.dp))
            .background(
                if (active) Color.White.copy(alpha = 0.92f)
                else Color.White.copy(alpha = 0.08f)
            )
            .border(
                1.dp,
                if (active) Color.Transparent else Color.White.copy(alpha = 0.16f),
                RoundedCornerShape(999.dp)
            )
            .tap { onClick() }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        val contentColor = if (active) Color(0xFF14101F)
            else Color.White.copy(alpha = 0.92f)
        LineIcon(paths, contentColor, Modifier.size(19.dp), 2f)
        Text(
            label, color = contentColor, fontSize = 14.sp,
            fontWeight = FontWeight.Bold, fontFamily = EmeryFont,
            modifier = Modifier.padding(start = 8.dp)
        )
        if (badge != null) {
            Box(
                modifier = Modifier.padding(start = 8.dp)
                    .size(18.dp).clip(CircleShape)
                    .background(Color(0xFF4DA3FF)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    badge, color = Color.White, fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold, fontFamily = EmeryFont
                )
            }
        }
    }
}
