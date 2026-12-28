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


@Composable
internal fun BottomSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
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
internal fun SheetTitle(text: String) {
    Text(text, color = ThemeState.colors.text, fontSize = 19.sp, fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp, fontFamily = EmeryFont)
}

@Composable
internal fun SheetItem(icon: List<String>, label: String, detail: String? = null, onClick: () -> Unit) {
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
internal fun PlaylistPickerSheet(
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
internal fun SongOptionsSheet(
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
internal fun QueueSheet(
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
internal fun QueueRow(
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
internal fun PlaylistNameSheet(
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
internal fun PlaylistDeleteSheet(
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

