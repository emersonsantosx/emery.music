package com.emery.music

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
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
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.draw.clipToBounds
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


@Composable
internal fun MiniPlayer(
    song: Song,
    pb: PlaybackState,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit = {},
    onOpen: () -> Unit,
    onDismiss: () -> Unit = {},
    previousSong: Song? = null,
    nextSong: Song? = null,
    onSwipePrevious: () -> Unit = onPrevious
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
    // Largura da area de capa e titulo, que e o que desliza. A troca
    // lateral mexe so nela; o card e os botoes ficam parados.
    var trackWidth by remember { mutableIntStateOf(0) }
    // Anterior, atual e proxima congeladas enquanto a troca anima,
    // para a fila nova nao embaralhar as paginas no meio do caminho.
    var frozen by remember { mutableStateOf<Triple<Song?, Song, Song?>?>(null) }
    val liveTracks by rememberUpdatedState(Triple(previousSong, song, nextSong))
    val enterY = remember { Animatable(90f) }
    LaunchedEffect(Unit) {
        enterY.animateTo(0f, spring(dampingRatio = 0.78f, stiffness = 340f))
    }
    val scope = rememberCoroutineScope()
    val currentSongId by rememberUpdatedState(song.id)
    val nextAction by rememberUpdatedState(onNext)
    val previousAction by rememberUpdatedState(onSwipePrevious)
    val dismissAction by rememberUpdatedState(onDismiss)
    val openAction by rememberUpdatedState(onOpen)
    var settling by remember { mutableStateOf(false) }

    fun settle(velocityX: Float, velocityY: Float, forceReturn: Boolean = false) {
        if (settling) return
        settling = true
        val width = trackWidth.toFloat().coerceAtLeast(160f)
        val tracks = liveTracks
        // Passou de um quarto da area, ou um piparote no mesmo
        // sentido do arrasto. Sem vizinha daquele lado, so volta.
        val goNext = tracks.third != null && offsetX < 0f &&
            (offsetX < -width * 0.28f || velocityX < -900f)
        val goPrevious = tracks.first != null && offsetX > 0f &&
            (offsetX > width * 0.28f || velocityX > 900f)

        suspend fun backToPlace(velocity: Float) {
            animate(offsetX, 0f, velocity,
                spring(dampingRatio = 0.86f, stiffness = 360f)) { v, _ -> offsetX = v }
        }

        scope.launch {
            try {
                when {
                    forceReturn -> {
                        launch {
                            animate(offsetY, 0f, 0f,
                                spring(dampingRatio = 0.82f, stiffness = 330f)) { v, _ -> offsetY = v }
                        }
                        backToPlace(0f)
                    }
                    offsetY > 84f || (offsetY > 0f && velocityY > 1200f) -> {
                        animate(offsetY, 340f, velocityY.coerceAtLeast(0f),
                            spring(dampingRatio = 0.9f, stiffness = 320f)) { v, _ -> offsetY = v }
                        dismissAction()
                    }
                    goNext || goPrevious -> {
                        val oldId = currentSongId
                        frozen = tracks
                        // A vizinha termina de chegar ao centro, a
                        // faixa troca e so entao as paginas voltam
                        // ao zero, ja mostrando a mesma musica.
                        animate(offsetX, if (goNext) -width else width, velocityX,
                            spring(dampingRatio = 1f, stiffness = 420f)) { v, _ -> offsetX = v }
                        if (goNext) nextAction() else previousAction()
                        var waited = 0
                        while (currentSongId == oldId && waited < 1200) {
                            delay(16); waited += 16
                        }
                        if (currentSongId != oldId) {
                            offsetX = 0f
                            frozen = null
                        } else {
                            backToPlace(0f)
                        }
                    }
                    else -> {
                        launch {
                            animate(offsetY, 0f, velocityY,
                                spring(dampingRatio = 0.78f, stiffness = 330f)) { v, _ -> offsetY = v }
                        }
                        backToPlace(velocityX)
                    }
                }
            } finally {
                frozen = null
                settling = false
            }
        }
    }
    val lineColor = ThemeState.colors.line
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
                        // Segundo dedo no meio do arrasto cancela sem
                        // trocar nem remover, em vez de o gesto seguir
                        // medindo so o primeiro e decidir sozinho.
                        if (axis != 0 && event.changes.any {
                                it.pressed && it.id != down.id
                            }
                        ) {
                            change.consume()
                            settle(0f, 0f, forceReturn = true)
                            break
                        }
                        tracker.addPosition(change.uptimeMillis, change.position)
                        // Soltou ou cancelou: pressed vira falso nos
                        // dois casos. changedToUpOrCanceled nao existe
                        // na API publica do Compose e quebrou o build.
                        if (!change.pressed) {
                            released = true
                            if (axis != 0 && event.type == PointerEventType.Release) {
                                change.consume()
                                val velocity = tracker.calculateVelocity()
                                settle(velocity.x, velocity.y)
                            } else if (axis != 0) {
                                // Cancelamento do sistema nao troca nem
                                // remove: o card so volta ao lugar.
                                change.consume()
                                settle(0f, 0f, forceReturn = true)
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
                        if (axis == 0) {
                            // Diagonal nao trava no primeiro cruzamento
                            // do limiar, que escolhia o eixo errado e
                            // prendia o card nele: espera um eixo
                            // dominar o outro, ou o arrasto ficar
                            // longo o bastante para o maior mandar.
                            // Travado, nao troca mais no mesmo gesto.
                            val absX = kotlin.math.abs(totalX)
                            val absY = kotlin.math.abs(totalY)
                            val dominant = maxOf(absX, absY)
                            val other = minOf(absX, absY)
                            if (dominant > slop &&
                                (dominant >= other * 1.35f || dominant > slop * 2.4f)
                            ) {
                                // Para cima nao ha acao: diagonal
                                // subindo nao trava no eixo vertical
                                // morto, fica com o horizontal.
                                axis = if (absX >= absY || totalY < 0f) 1 else 2
                            }
                        }
                        if (axis == 1) {
                            change.consume()
                            val limit = trackWidth.toFloat().coerceAtLeast(160f)
                            var moved = totalX - slop * if (totalX > 0f) 1f else -1f
                            // Sem vizinha daquele lado o arrasto pesa,
                            // avisando que a fila acabou ali.
                            val tracks = liveTracks
                            if ((moved < 0f && tracks.third == null) ||
                                (moved > 0f && tracks.first == null)
                            ) moved *= 0.22f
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
                val shrink = 1f - (offsetY / 900f).coerceIn(0f, 0.04f)
                scaleX = shrink; scaleY = shrink
                alpha = 1f - (offsetY / 420f).coerceIn(0f, 0.75f)
                // Sombra na mesma camada do gesto: acompanha o arrasto
                // e desvanece junto, sem sumir cortada na barra.
                shadowElevation = 20.dp.toPx() * alpha
                shape = RoundedCornerShape(20.dp)
                clip = true
            }
            .clip(RoundedCornerShape(20.dp))
            .liveBackground { TintState.deep.copy(alpha = 0.42f) }
            .background(ThemeState.colors.glass.copy(alpha = 0.72f))
            .drawWithContent {
                drawContent()
                val stroke = 1.dp.toPx()
                drawRoundRect(
                    color = if (TintState.active) TintState.accent.copy(alpha = 0.28f) else lineColor,
                    topLeft = Offset(stroke / 2, stroke / 2),
                    size = Size(size.width - stroke, size.height - stroke),
                    cornerRadius = CornerRadius(20.dp.toPx() - stroke / 2),
                    style = Stroke(stroke)
                )
            }
    ) {
        MiniPlayerProgress(song, pb)
        val (before, current, after) = frozen ?: Triple(previousSong, song, nextSong)
        Row(
            modifier = Modifier.fillMaxWidth().padding(end = 8.dp, top = 9.dp, bottom = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f).clipToBounds()
                    .onSizeChanged { trackWidth = it.width }
            ) {
                listOf(-1 to before, 0 to current, 1 to after).forEach { (page, track) ->
                    if (track != null) {
                        // Chave por pagina e musica: a capa de uma
                        // nunca aparece emprestada na outra.
                        key(page, track.id) {
                            MiniTrack(
                                track,
                                Modifier.graphicsLayer {
                                    translationX = offsetX + page * size.width
                                }
                            )
                        }
                    }
                }
            }
            Box(modifier = Modifier.size(42.dp).clip(CircleShape).tap { onPrevious() }, contentAlignment = Alignment.Center) {
                OutlineSkip(next = false, modifier = Modifier.size(21.dp), ThemeState.colors.text)
            }
            Box(modifier = Modifier.size(42.dp).clip(CircleShape).tap { onToggle() }, contentAlignment = Alignment.Center) {
                OutlinePlayPause(pb.playing, Modifier.size(22.dp), ThemeState.colors.text)
            }
            Box(modifier = Modifier.size(42.dp).clip(CircleShape).tap(feedback = pb.hasNext) { if (pb.hasNext) onNext() }, contentAlignment = Alignment.Center) {
                OutlineSkip(next = true, modifier = Modifier.size(21.dp).graphicsLayer { alpha = if (pb.hasNext) 1f else 0.3f }, ThemeState.colors.text)
            }
        }
    }
}

/** Capa, titulo e artista de uma pagina do mini reprodutor. */
@Composable
private fun MiniTrack(song: Song, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(start = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SizedImage(song.albumArtUri, 150, Modifier.size(50.dp).clip(RoundedCornerShape(13.dp)).background(ThemeState.colors.surface2))
        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(song.title, color = ThemeState.colors.text, fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(song.artist, color = ThemeState.colors.muted, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** So este trecho le a posicao; o resto do mini player nao redesenha. */
@Composable
internal fun androidx.compose.foundation.layout.BoxScope.MiniPlayerProgress(song: Song, pb: PlaybackState) {
    // Duracao da propria musica e posicao so quando ela e a atual:
    // na troca, a posicao e a duracao anteriores nao vazam para o
    // card novo por um instante.
    val durationMs = if (song.durationMs > 0) song.durationMs else pb.durationMs
    val positionMs = if (pb.currentId == song.id) pb.positionMs else 0L
    val progress = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    Box(
        modifier = Modifier.fillMaxWidth(progress).height(2.5.dp)
            .align(Alignment.TopStart).background(TintState.accent, RoundedCornerShape(999.dp))
    )
}

@Composable
internal fun OutlinePlayPause(playing: Boolean, modifier: Modifier = Modifier, color: Color = Color.White) {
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
internal fun OutlineSkip(next: Boolean, modifier: Modifier = Modifier, color: Color = Color.White) {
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

