package com.emery.music

import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Velocity
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.draggable
import androidx.compose.ui.layout.positionInWindow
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
internal fun BottomSheet(
    onDismiss: () -> Unit,
    scrollable: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val sheetBase = ThemeState.colors.bg2
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    // Arrastar para baixo de qualquer ponto da folha fecha: pela
    // pegada, pelo meio ou por cima de um item. Em lista que rola,
    // a lista manda ate chegar no topo e so a sobra desce a folha.
    // Soltar antes do limite volta com mola; tocar fora fecha.
    var dragY by remember { mutableFloatStateOf(0f) }
    var sheetHeight by remember { mutableIntStateOf(0) }
    var closing by remember { mutableStateOf(false) }
    var returnJob by remember { mutableStateOf<Job?>(null) }
    val sheetScope = rememberCoroutineScope()
    val dismiss by rememberUpdatedState(onDismiss)
    val dismissPx = with(LocalDensity.current) { 90.dp.toPx() }
    val flingDistancePx = with(LocalDensity.current) { 24.dp.toPx() }
    val alpha by animateFloatAsState(if (shown) 1f else 0f, tween(280), label = "folha-veu")

    fun drag(delta: Float): Float {
        if (closing) return 0f
        returnJob?.cancel()
        val before = dragY
        dragY = (dragY + delta).coerceAtLeast(0f)
        return dragY - before
    }

    fun release(velocity: Float) {
        if (closing || dragY <= 0f) return
        returnJob?.cancel()
        val flung = velocity > 1200f && dragY > flingDistancePx
        if (flung || (dragY > dismissPx && velocity > -600f)) {
            closing = true
            sheetScope.launch {
                val target = sheetHeight.toFloat().coerceAtLeast(dragY)
                animate(dragY, target, 0f, tween(180)) { v, _ -> dragY = v }
                dismiss()
                // Se a folha continuar em cena com outro conteudo,
                // ela volta ao lugar em vez de ficar escondida.
                withFrameNanos { }
                withFrameNanos { }
                dragY = 0f
                closing = false
            }
        } else {
            returnJob = sheetScope.launch {
                animate(dragY, 0f, 0f,
                    spring(dampingRatio = 0.86f, stiffness = 520f)) { v, _ -> dragY = v }
            }
        }
    }

    val scrollHandoff = remember {
        object : NestedScrollConnection {
            // Folha ja descida e dedo voltando: ela sobe antes de a
            // lista comecar a rolar.
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
                if (source == NestedScrollSource.Drag && available.y < 0f && dragY > 0f) {
                    Offset(0f, drag(available.y))
                } else Offset.Zero

            // Sobra do arrasto com a lista no topo. So o dedo conta:
            // o embalo de uma rolagem nao fecha a folha sozinho.
            override fun onPostScroll(
                consumed: Offset, available: Offset, source: NestedScrollSource
            ): Offset =
                if (source == NestedScrollSource.Drag && available.y > 0f) {
                    Offset(0f, drag(available.y))
                } else Offset.Zero

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (dragY <= 0f) return Velocity.Zero
                release(available.y)
                return available
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxSize().alpha(alpha)
                .graphicsLayer {
                    this.alpha = 1f - (dragY / sheetHeight.coerceAtLeast(1)).coerceIn(0f, 1f)
                }
                .background(Color.Black.copy(alpha = 0.52f))
                .tap(feedback = false) { onDismiss() }
        )
        AnimatedVisibility(
            visible = shown,
            enter = slideInVertically(spring(dampingRatio = 0.86f, stiffness = 320f)) { it },
            exit = slideOutVertically(tween(220)) { it },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
                    // Gestos antes da camada que desloca a folha, para
                    // o dedo ser medido num no que nao se mexe.
                    .onSizeChanged { sheetHeight = it.height }
                    .nestedScroll(scrollHandoff)
                    .draggable(
                        state = rememberDraggableState { delta -> drag(delta) },
                        orientation = Orientation.Vertical,
                        onDragStopped = { velocity -> release(velocity) }
                    )
                    .graphicsLayer { translationY = dragY }
                    .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                    .liveBackground { lerp(sheetBase, TintState.deep, if (TintState.active) 0.10f else 0f) }
                    .navigationBarsPadding()
                    // Teclado aberto: a folha sobe junto, com o
                    // fundo dela continuando por tras dele.
                    .imePadding()
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(28.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier.size(width = 40.dp, height = 4.5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(ThemeState.colors.surface2)
                    )
                }
                Spacer(Modifier.height(4.dp))
                if (scrollable) {
                    // Paisagem e lista longa de playlists: sem
                    // rolagem a folha passava da tela e as opcoes
                    // de cima ficavam inalcancaveis.
                    val keyboard = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
                    val maxSheetHeight =
                        ((LocalConfiguration.current.screenHeightDp * 0.82f).dp - keyboard)
                            .coerceAtLeast(160.dp)
                    Column(
                        modifier = Modifier.heightIn(max = maxSheetHeight)
                            .verticalScroll(rememberScrollState())
                    ) { content() }
                } else {
                    content()
                }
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
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
            .tap(hold = true) { onClick() }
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
    existingIds: Set<Long> = emptySet(),
    onDismiss: () -> Unit,
    onNew: () -> Unit,
    onPick: (UserPlaylist) -> Unit
) {
    BottomSheet(onDismiss, scrollable = true) {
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
                else songsLabel(pl.songIds.count { it in existingIds })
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
    onShare: () -> Unit,
    onLyricSync: (() -> Unit)? = null,
    onCarMode: (() -> Unit)? = null,
    onTestLyrics: (() -> Unit)? = null
) {
    BottomSheet(onDismiss, scrollable = true) {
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
        ) {
            val wasFavorite = favorite
            onFavorite()
            if (wasFavorite) {
                UndoState.show("Removida das Favoritas") { onFavorite() }
            }
        }
        SheetItem(LineIcons.album, "Ir para o álbum") { onAlbum() }
        SheetItem(LineIcons.person, "Ir para o artista") { onArtist() }
        SheetItem(LineIcons.share, "Compartilhar") { onShare() }
        if (onLyricSync != null) {
            SheetItem(LineIcons.quotes, "Sincronia da letra") { onLyricSync() }
        }
        if (onTestLyrics != null) {
            SheetItem(LineIcons.quotes, "Testar fontes da letra") { onTestLyrics() }
        }
        if (onCarMode != null) {
            SheetItem(LineIcons.car, "Modo carro") { onCarMode() }
        }
    }
}

/** Adianta ou atrasa a letra desta musica, de meio em meio
 *  segundo, com o efeito aparecendo na hora por tras. */
@Composable
internal fun LyricSyncSheet(song: Song, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val key = remember(song.id) { songReserveKey(song) }
    val legacyKey = remember(song.id) { legacySongReserveKey(song) }
    val offset = LyricOffsets.get(context, key, legacyKey)
    val seconds = String.format(
        java.util.Locale("pt", "BR"), "%.1f", kotlin.math.abs(offset) / 1000f
    )
    BottomSheet(onDismiss, scrollable = true) {
        Text(
            "Sincronia da letra", color = ThemeState.colors.text, fontSize = 17.sp,
            fontWeight = FontWeight.Bold, fontFamily = EmeryFont
        )
        Text(
            when {
                offset > 0 -> "Letra adiantada em $seconds s"
                offset < 0 -> "Letra atrasada em $seconds s"
                else -> "Sem ajuste"
            },
            color = ThemeState.colors.muted, fontSize = 13.5.sp,
            fontWeight = FontWeight.Medium, fontFamily = EmeryFont,
            modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
        )
        SheetItem(LineIcons.chevronRight, "Adiantar 0,5 s", "A letra está atrasada") {
            LyricOffsets.set(context, key, offset + 500, legacyKey)
        }
        SheetItem(LineIcons.chevronLeft, "Atrasar 0,5 s", "A letra está adiantada") {
            LyricOffsets.set(context, key, offset - 500, legacyKey)
        }
        if (offset != 0L) {
            SheetItem(LineIcons.quotes, "Voltar ao original") {
                LyricOffsets.set(context, key, 0, legacyKey)
            }
        }
    }
}

/**
 * Opcoes de bloco ao pressionar e segurar album, artista, genero ou
 * playlist, na mesma folha aprovada das opcoes da musica: capa ou
 * foto e nome no topo, tocar e aleatorio do bloco inteiro, tocar a
 * seguir e adicionar a fila sem duplicar, playlist quando o bloco
 * pede e ir para o artista no album. Genero e playlist ficam nas
 * quatro primeiras, como escolhido.
 */
@Composable
internal fun BlockOptionsSheet(
    title: String,
    subtitle: String,
    headerImage: @Composable () -> Unit,
    onDismiss: () -> Unit,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onPlaylist: (() -> Unit)? = null,
    onArtist: (() -> Unit)? = null
) {
    BottomSheet(onDismiss, scrollable = true) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            headerImage()
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(title, color = ThemeState.colors.text, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, color = ThemeState.colors.muted, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                    fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.height(14.dp))
        SheetItem(LineIcons.playNow, "Tocar") { onPlay() }
        SheetItem(LineIcons.shuffle, "Aleatório") { onShuffle() }
        SheetItem(LineIcons.listPlay, "Tocar a seguir") { onPlayNext() }
        SheetItem(LineIcons.queueAdd, "Adicionar à fila") { onAddToQueue() }
        if (onPlaylist != null) {
            SheetItem(LineIcons.plus, "Adicionar à playlist") { onPlaylist() }
        }
        if (onArtist != null) {
            SheetItem(LineIcons.person, "Ir para o artista") { onArtist() }
        }
    }
}

/** Uma opcao da previa flutuante: rotulo a esquerda e icone a
 *  direita, como na previa aprovada do item 8. */
internal data class FloatingMenuAction(
    val icon: List<String>,
    val label: String,
    val onClick: () -> Unit
)

/** Cartao que levanta ao segurar: capa ou foto grande, titulo,
 *  subtitulo e uma linha de informacao separada por fio. */
internal data class FloatingPreview(
    val title: String,
    val subtitle: String,
    val meta: String,
    val circular: Boolean = false,
    val image: @Composable (Modifier) -> Unit
)

/** Imagem de cabecalho do bloco: foto do artista, capa do album,
 *  da playlist ou do genero, e o coracao das Favoritas. Serve a
 *  folha aprovada no tamanho pequeno e o cartao flutuante no
 *  tamanho grande, sempre a mesma imagem. */
@Composable
internal fun BlockHeaderImage(
    block: BlockTarget,
    songs: List<Song>,
    modifier: Modifier = Modifier.size(44.dp)
        .clip(if (block.artistPhoto != null) CircleShape else RoundedCornerShape(12.dp)),
    iconSize: Dp = 22.dp
) {
    val playlistCovers = if (
        block.previewSubtitle == "Playlist" && block.title != "Favoritas"
    ) {
        block.songs.distinctBy { it.albumKey }.take(4)
    } else emptyList()
    when {
        block.artistPhoto != null -> ArtistPhoto(block.artistPhoto, songs, modifier)
        playlistCovers.size > 1 -> PlaylistMosaic(
            playlistCovers, block.title, modifier
        )
        block.coverSong != null -> SizedImage(
            block.coverSong.albumArtUri, 480,
            modifier.background(ThemeState.colors.surface2), block.title
        )
        block.title == "Favoritas" -> Box(
            modifier = modifier.background(
                Brush.linearGradient(listOf(EmeryDeep, Blue, EmeryLight))
            ),
            contentAlignment = Alignment.Center
        ) { LineIcon(LineIcons.heartFill, Color.White, Modifier.size(iconSize)) }
        else -> Box(
            modifier = modifier.background(ThemeState.colors.surface2),
            contentAlignment = Alignment.Center
        ) { LineIcon(LineIcons.listPlay, ThemeState.colors.muted, Modifier.size(iconSize)) }
    }
}

private fun floatLerp(from: Float, to: Float, fraction: Float): Float =
    from + (to - from) * fraction

/**
 * Previa flutuante estilo Apple, item 8 aprovado com o ajuste do
 * Emerson: segurar levanta o cartao, o fundo desfoca atras e o menu
 * aparece ao lado, invertendo de lado quando o item esta a direita.
 * Arrastar o dedo ainda encostado ate uma opcao destaca ela e
 * soltar sobre ela executa. Soltar sem apontar para opcao nenhuma
 * mantem o menu aberto para tocar, e tocar fora fecha. Parametros
 * da previa aprovada: cartao de ate 156dp, menu de ate 202dp,
 * respiro de 12dp, item de 47dp, grupo centrado na horizontal e
 * centrado no item na vertical, preso a 18dp das bordas. No
 * paisagem o grupo inteiro encolhe na mesma proporcao para caber
 * sem cortar opcao nenhuma.
 */
@Composable
internal fun FloatingOptionsOverlay(
    preview: FloatingPreview,
    actions: List<FloatingMenuAction>,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var closing by remember { mutableStateOf(false) }
    var shown by remember { mutableStateOf(false) }
    val cardProgress = remember { Animatable(0f) }
    val menuProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        shown = true
        launch {
            delay(55)
            menuProgress.animateTo(
                1f,
                tween(460, easing = CubicBezierEasing(0.2f, 1.25f, 0.32f, 1f))
            )
        }
        cardProgress.animateTo(
            1f,
            tween(520, easing = CubicBezierEasing(0.2f, 1.35f, 0.32f, 1f))
        )
    }
    val closingProgress by animateFloatAsState(
        if (closing) 1f else 0f, tween(200), label = "flutuante-saida"
    )
    val backdropAlpha by animateFloatAsState(
        if (shown && !closing) 1f else 0f,
        tween(if (closing) 200 else 380),
        label = "flutuante-veu"
    )
    fun closeThen(action: () -> Unit) {
        if (closing) return
        closing = true
        // Avisa o fundo no mesmo instante: o blur e a escala voltam
        // junto com a saida do cartao, sem esperar ele sumir.
        FloatingPressState.beginClosing()
        scope.launch {
            delay(200)
            FloatingPressState.clearRequest()
            action()
        }
    }

    var overlayOrigin by remember { mutableStateOf(Offset.Zero) }
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
            .onGloballyPositioned { overlayOrigin = it.positionInWindow() }
    ) {
        val density = LocalDensity.current
        val screenW = maxWidth
        val screenH = maxHeight
        val baseCardW = minOf(156.dp, screenW * 0.405f)
        val baseMenuW = minOf(202.dp, screenW * 0.525f)
        val baseGap = 12.dp
        val baseItemH = 47.dp
        val baseMenuH = baseItemH * actions.size
        // Capa quadrada mais titulo, subtitulo e informacao em ate
        // duas linhas cada, como na previa.
        val baseCardH = baseCardW + 154.dp
        val baseGroupW = baseCardW + baseGap + baseMenuW
        val baseGroupH = maxOf(baseCardH, baseMenuH)
        val fit = minOf(
            1f,
            (screenH - 36.dp) / baseGroupH,
            (screenW - 20.dp) / baseGroupW
        ).coerceAtLeast(0.5f)
        val cardW = baseCardW * fit
        val menuW = baseMenuW * fit
        val gap = baseGap * fit
        val itemH = baseItemH * fit
        val groupW = baseGroupW * fit
        val groupH = baseGroupH * fit
        val anchor = FloatingPressState.anchor
        // Ancora vem em coordenadas da janela; o grupo vive nas
        // coordenadas desta camada, abaixo da barra de status.
        val anchorCenterX = anchor?.let {
            with(density) { (it.center.x - overlayOrigin.x).toDp() }
        } ?: (screenW / 2)
        val anchorCenterY = anchor?.let {
            with(density) { (it.center.y - overlayOrigin.y).toDp() }
        } ?: (screenH / 2)
        val flip = anchorCenterX > screenW / 2 + 24.dp
        val groupLeft = maxOf(10.dp, (screenW - groupW) / 2)
        val groupTop = (anchorCenterY - groupH / 2)
            .coerceIn(18.dp, maxOf(18.dp, screenH - groupH - 18.dp))
        val menuLeft = if (flip) groupLeft else groupLeft + cardW + gap
        // Dedo ja vem nas coordenadas da raiz, as mesmas desta
        // camada, observado antes da escala do fundo.
        val pointer = FloatingPressState.pointer
        val pointerX = pointer?.let { with(density) { it.x.toDp() } }
        val pointerY = pointer?.let { with(density) { it.y.toDp() } }
        // Destaque pelos limites visuais do menu, ja com a entrada
        // animada: arrastar durante a subida destaca a opcao que
        // esta debaixo do dedo, nao a posicao final dela.
        val menuPNow = menuProgress.value
        val menuScaleNow = (0.92f + 0.08f * menuPNow) *
            (1f - 0.06f * closingProgress)
        val menuTranslateXNow = (if (flip) 14f else -14f) *
            (1f - menuPNow) * fit
        val visualMenuLeft = menuLeft + menuTranslateXNow.dp +
            menuW * (1f - menuScaleNow) / 2
        val visualMenuTop = groupTop + (10f * closingProgress).dp +
            (itemH * actions.size) * (1f - menuScaleNow) / 2
        val visualMenuW = menuW * menuScaleNow
        val visualItemH = itemH * menuScaleNow
        // Opcao debaixo do dedo, mesmo depois de soltar: e ela que
        // decide a execucao na soltura. So conta depois que o dedo
        // arrastou de verdade (dragArmed): o menu nascendo debaixo
        // do dedo parado nao destaca opcao nenhuma, e soltar sem
        // arrastar mantem o menu aberto sem executar nada. O
        // destaque visual so fica enquanto o dedo esta encostado
        // ou o menu esta saindo.
        val pointed = if (FloatingPressState.dragArmed &&
            pointerX != null && pointerY != null
        ) {
            actions.indices.firstOrNull { index ->
                pointerX >= visualMenuLeft &&
                    pointerX <= visualMenuLeft + visualMenuW &&
                    pointerY >= visualMenuTop + visualItemH * index &&
                    pointerY <= visualMenuTop + visualItemH * (index + 1)
            } ?: -1
        } else -1
        val highlighted = if (FloatingPressState.gestureActive || closing) {
            pointed
        } else -1

        // Soltou o dedo depois de segurar: sobre uma opcao executa,
        // fora de todas mantem o menu aberto para tocar.
        LaunchedEffect(FloatingPressState.releaseSerial, pointed) {
            val serial = FloatingPressState.releaseSerial
            if (serial > FloatingPressState.releaseBaseSerial &&
                serial > FloatingPressState.consumedReleaseSerial
            ) {
                FloatingPressState.markReleaseConsumed(serial)
                if (pointed >= 0) {
                    closeThen(actions[pointed].onClick)
                }
            }
        }

        Box(
            modifier = Modifier.fillMaxSize()
                .background(Color(0xFF08090E).copy(alpha = 0.34f * backdropAlpha))
                .tap(feedback = false) { closeThen(onDismiss) }
        )

        val menuBg = if (ThemeState.light) {
            Color(0xFFFAFAFC).copy(alpha = 0.92f)
        } else {
            Color(0xFF26262C).copy(alpha = 0.92f)
        }
        val cardP = cardProgress.value
        val cardAlpha = (if (cardP < 0.58f) cardP / 0.58f else 1f)
            .coerceIn(0f, 1f) * (1f - closingProgress)
        val cardTranslateY = (
            if (cardP < 0.58f) floatLerp(16f, -5f, cardP / 0.58f)
            else floatLerp(-5f, 0f, (cardP - 0.58f) / 0.42f)
            ) * fit + 10f * closingProgress
        val cardScale = (
            if (cardP < 0.58f) floatLerp(0.86f, 1.025f, cardP / 0.58f)
            else floatLerp(1.025f, 1f, (cardP - 0.58f) / 0.42f)
            ) * (1f - 0.06f * closingProgress)
        val menuP = menuProgress.value
        val menuAlpha = menuP.coerceIn(0f, 1f) * (1f - closingProgress)
        val menuTranslateX = (if (flip) 14f else -14f) * (1f - menuP) * fit
        val menuTranslateY = 10f * closingProgress
        val menuScale = (0.92f + 0.08f * menuP) * (1f - 0.06f * closingProgress)

        val cardContent: @Composable () -> Unit = {
            Column(
                modifier = Modifier.width(cardW)
                    .graphicsLayer {
                        alpha = cardAlpha
                        translationY = cardTranslateY * density.density
                        scaleX = cardScale
                        scaleY = cardScale
                    }
                    .shadow(28.dp * fit, RoundedCornerShape(24.dp * fit), clip = false)
                    .clip(RoundedCornerShape(24.dp * fit))
                    .background(menuBg)
                    .border(
                        1.dp, Color.White.copy(alpha = 0.16f),
                        RoundedCornerShape(24.dp * fit)
                    )
                    .tap(feedback = false) { }
                    .padding(12.dp * fit)
            ) {
                preview.image(
                    Modifier.fillMaxWidth().aspectRatio(1f).clip(
                        if (preview.circular) CircleShape
                        else RoundedCornerShape(16.dp * fit)
                    )
                )
                Text(
                    preview.title, color = ThemeState.colors.text,
                    fontSize = (16.5f * fit).sp, lineHeight = (20f * fit).sp,
                    fontWeight = FontWeight.Bold, letterSpacing = (-0.25).sp,
                    fontFamily = EmeryFont, maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 12.dp * fit)
                )
                Text(
                    preview.subtitle, color = ThemeState.colors.muted,
                    fontSize = (13.5f * fit).sp, lineHeight = (17.5f * fit).sp,
                    fontWeight = FontWeight.Medium, fontFamily = EmeryFont,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 3.dp * fit)
                )
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .padding(top = 9.dp * fit)
                        .height(1.dp)
                        .background(ThemeState.colors.line)
                )
                Text(
                    preview.meta, color = ThemeState.colors.muted,
                    fontSize = (12.5f * fit).sp, lineHeight = (16f * fit).sp,
                    fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 9.dp * fit)
                )
            }
        }

        val menuContent: @Composable () -> Unit = {
            Column(
                modifier = Modifier.width(menuW)
                    .graphicsLayer {
                        alpha = menuAlpha
                        translationX = menuTranslateX * density.density
                        translationY = menuTranslateY * density.density
                        scaleX = menuScale
                        scaleY = menuScale
                    }
                    .shadow(28.dp * fit, RoundedCornerShape(20.dp * fit), clip = false)
                    .clip(RoundedCornerShape(20.dp * fit))
                    .background(menuBg)
                    .border(
                        1.dp, Color.White.copy(alpha = 0.16f),
                        RoundedCornerShape(20.dp * fit)
                    )
                    .tap(feedback = false) { }
            ) {
                actions.forEachIndexed { index, action ->
                    val itemBg by animateColorAsState(
                        if (index == highlighted) {
                            TintState.accent.copy(alpha = 0.13f)
                        } else Color.Transparent,
                        tween(120),
                        label = "flutuante-destaque"
                    )
                    Box(
                        modifier = Modifier.fillMaxWidth().height(itemH)
                            .background(itemBg)
                            .tap { closeThen(action.onClick) }
                            .padding(
                                horizontal = (if (action.label.length > 18) 14.dp else 16.dp) * fit
                            )
                    ) {
                        if (index > 0) {
                            Box(
                                modifier = Modifier.align(Alignment.TopCenter)
                                    .fillMaxWidth().height(1.dp)
                                    .background(ThemeState.colors.line)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                action.label, color = ThemeState.colors.text,
                                fontSize = ((if (action.label.length > 18) 13.8f else 15f) * fit).sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = (-0.15).sp,
                                fontFamily = EmeryFont, maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                                    .padding(end = 10.dp * fit)
                            )
                            LineIcon(
                                action.icon, ThemeState.colors.text,
                                Modifier.size(20.dp * fit), 1.8f
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.offset(x = groupLeft, y = groupTop)
                .width(groupW).height(groupH),
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalAlignment = Alignment.Top
        ) {
            if (flip) {
                menuContent()
                cardContent()
            } else {
                cardContent()
                menuContent()
            }
        }
    }
}

/** Escolher playlist para um bloco inteiro: cada linha diz quantas
 *  faixas ja estao la, e ao escolher entram so as que faltam. */
@Composable
internal fun BlockPlaylistPickerSheet(
    title: String,
    subtitle: String,
    headerImage: @Composable () -> Unit,
    songIds: List<Long>,
    playlists: List<UserPlaylist>,
    existingIds: Set<Long> = emptySet(),
    onDismiss: () -> Unit,
    onNew: () -> Unit,
    onPick: (UserPlaylist) -> Unit
) {
    BottomSheet(onDismiss, scrollable = true) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            headerImage()
            Column(modifier = Modifier.padding(start = 12.dp)) {
                Text(title, color = ThemeState.colors.text, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, color = ThemeState.colors.muted, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                    fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.height(18.dp))
        SheetTitle("Adicionar à playlist")
        Spacer(Modifier.height(8.dp))
        SheetItem(LineIcons.plus, "Nova playlist") { onNew() }
        playlists.forEach { pl ->
            val already = songIds.count { it in pl.songIds }
            SheetItem(
                LineIcons.listPlay, pl.name,
                when {
                    already == 0 ->
                        songsLabel(pl.songIds.count { it in existingIds })
                    already == songIds.size -> "Já estão aqui"
                    else -> "$already de ${songIds.size} já estão"
                }
            ) { onPick(pl) }
        }
    }
}

/** Fila atual, igual ao YouTube Music e ao Apple Music: as que ja
 *  passaram visiveis acima, apagadas, a atual em destaque e as
 *  proximas abaixo. Tocar numa anterior ou numa seguinte toca a
 *  musica e a folha continua aberta, quem fecha e o usuario,
 *  arrastando para baixo ou tocando fora. Arrastar pela pegada
 *  reordena as proximas com a linha inteira acompanhando o dedo,
 *  as vizinhas abrindo espaco animadas, o xis remove e limpar a
 *  fila tira anteriores e proximas mantendo a atual, para o
 *  passado nao voltar no repetir fila. Remover e limpar tem
 *  desfazer na propria folha: a pilula da barra fica atras dela. */
@Composable
internal fun QueueSheet(
    queue: List<Song>,
    currentId: Long,
    repeatMode: Int,
    shuffle: Boolean = false,
    onShuffle: () -> Unit = {},
    onRepeat: () -> Unit = {},
    onDismiss: () -> Unit,
    onJump: (Song) -> Unit,
    onRemove: (Song) -> Unit,
    onClear: () -> Unit,
    onMove: (Int, Int) -> Unit
) {
    // Ordem local durante o arrasto: cada troca chamava o App,
    // que movia no reprodutor e gravava a fila inteira de novo.
    // Agora a folha reordena sozinha e grava uma vez, ao soltar,
    // com um movimento do comeco ate o fim do arrasto.
    var localQueue by remember { mutableStateOf<List<Song>?>(null) }
    var dragStartIndex by remember { mutableIntStateOf(-1) }
    val shownQueue = localQueue ?: queue
    val currentIndex = shownQueue.indexOfFirst { it.id == currentId }
    // A fila inteira na folha: anteriores acima da atual, como nos
    // players de referencia. A contagem do cabecalho continua
    // sendo so o que vem depois desta.
    val upcoming = remember(shownQueue, currentIndex) {
        if (currentIndex >= 0) shownQueue.drop(currentIndex + 1) else emptyList()
    }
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
    val liveQueue by rememberUpdatedState(shownQueue)
    val liveCurrentIndex by rememberUpdatedState(currentIndex)
    val latestOnMove by rememberUpdatedState(onMove)
    val rowPx = with(LocalDensity.current) { rowHeight.toPx() }
    // Degrade nas bordas da lista: a linha cortada embaixo, e a de
    // cima quando ja rolou, desvanecem para o fundo da folha em
    // vez de terminar em corte seco, como no print. So desvanece
    // do lado para onde ainda da para rolar: no fim da fila a
    // ultima linha fica inteira, e no comeco a primeira tambem.
    val canBack by remember { derivedStateOf { listState.canScrollBackward } }
    val canForward by remember { derivedStateOf { listState.canScrollForward } }
    val topFade by animateFloatAsState(
        targetValue = if (canBack) 1f else 0f,
        animationSpec = tween(220), label = "fila-degrade-topo"
    )
    val bottomFade by animateFloatAsState(
        targetValue = if (canForward) 1f else 0f,
        animationSpec = tween(220), label = "fila-degrade-base"
    )

    // Limita o deslocamento as bordas da lista: com uma musica so
    // a seguir ela nem sai do lugar, e nenhuma linha e cortada
    // pela borda da folha nem espremida fora da lista.
    fun clampOffset(id: Long, offset: Float): Float {
        val pos = liveQueue.indexOfFirst { it.id == id }
        val i = pos - (liveCurrentIndex + 1)
        if (i < 0) return 0f
        val upcomingCount = liveQueue.size - (liveCurrentIndex + 1)
        return offset.coerceIn(-i * rowPx, (upcomingCount - 1 - i) * rowPx)
    }

    // Passou da metade da linha vizinha, troca de lugar e o dedo
    // continua, sem salto: o deslocamento desconta a linha trocada.
    fun settleSwaps(id: Long) {
        while (dragOffset > rowPx / 2) {
            val current = liveQueue
            val from = current.indexOfFirst { it.id == id }
            if (from < 0 || from >= current.lastIndex) break
            localQueue = current.toMutableList().apply {
                val song = removeAt(from)
                add(from + 1, song)
            }
            dragOffset -= rowPx
        }
        while (dragOffset < -rowPx / 2) {
            val current = liveQueue
            val from = current.indexOfFirst { it.id == id }
            if (from <= liveCurrentIndex + 1) break
            localQueue = current.toMutableList().apply {
                val song = removeAt(from)
                add(from - 1, song)
            }
            dragOffset += rowPx
        }
    }

    // Soltar grava o arrasto inteiro num movimento so.
    fun commitDrag(id: Long) {
        val local = localQueue
        val from = dragStartIndex
        localQueue = null
        dragStartIndex = -1
        if (local == null || from < 0) return
        val to = local.indexOfFirst { it.id == id }
        if (to >= 0 && to != from) latestOnMove(from, to)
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
            // A arrastada virou a atual: arrasto descartado, a
            // ordem gravada continua a de antes dele.
            settleJob?.cancel(); dragId = null; dragOffset = 0f; overscroll = 0f
            localQueue = null; dragStartIndex = -1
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
        // Aleatorio e Repetir no topo da fila, como no A seguir do
        // Apple Music da previa: no tema classico eles nao moram no
        // reprodutor, entao a fila e o caminho deles nos dois temas.
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf(
                Triple(LineIcons.shuffle, "Aleatório", shuffle),
                Triple(
                    LineIcons.repeat,
                    if (repeatMode == Player.REPEAT_MODE_ONE) "Repetir 1" else "Repetir",
                    repeatMode != Player.REPEAT_MODE_OFF
                )
            ).forEach { (icon, label, active) ->
                Row(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                        .background(
                            if (active) TintState.accent
                            else ThemeState.colors.surface2
                        )
                        .tap { if (label.startsWith("Aleat")) onShuffle() else onRepeat() }
                        .padding(vertical = 11.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LineIcon(
                        icon,
                        if (active) Color.White else ThemeState.colors.muted,
                        Modifier.size(17.dp), 1.7f
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        label,
                        color = if (active) Color.White else ThemeState.colors.muted,
                        fontSize = 14.sp, fontWeight = FontWeight.Bold,
                        fontFamily = EmeryFont
                    )
                }
            }
        }
        LazyColumn(
            state = listState,
            userScrollEnabled = dragId == null,
            modifier = Modifier.fillMaxWidth().heightIn(max = 434.dp)
                .onSizeChanged { viewportHeightPx = it.height }
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    // Mascara na propria lista, sem retangulo da cor
                    // da folha por cima: a linha some aos poucos no
                    // fundo, capa e texto juntos.
                    if (topFade > 0.01f) {
                        val band = 28.dp.toPx()
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 1f - topFade),
                                    Color.Black
                                ),
                                startY = 0f, endY = band
                            ),
                            size = androidx.compose.ui.geometry.Size(size.width, band),
                            blendMode = BlendMode.DstIn
                        )
                    }
                    if (bottomFade > 0.01f) {
                        val band = 40.dp.toPx()
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black,
                                    Color.Black.copy(alpha = 1f - bottomFade)
                                ),
                                startY = size.height - band, endY = size.height
                            ),
                            topLeft = Offset(0f, size.height - band),
                            size = androidx.compose.ui.geometry.Size(size.width, band),
                            blendMode = BlendMode.DstIn
                        )
                    }
                }
        ) {
            itemsIndexed(
                shownQueue, key = { _, song -> song.id },
                contentType = { _, _ -> "fila" }
            ) { index, song ->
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
                                localQueue = queue
                                dragStartIndex = queue.indexOfFirst { it.id == song.id }
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            onDragEnd = { commitDrag(song.id); settle(song.id) },
                            onDragCancel = { commitDrag(song.id); settle(song.id) }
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
        // Desfazer dentro da folha, mesma pilula da barra: remover
        // e limpar acontecem aqui, e a pilula de fora ficava atras
        // do veu ate a janela de desfazer passar.
        val undoMessage = UndoState.message
        var lastUndoMessage by remember { mutableStateOf("") }
        LaunchedEffect(undoMessage) {
            if (undoMessage != null) lastUndoMessage = undoMessage
        }
        AnimatedVisibility(
            visible = undoMessage != null,
            enter = fadeIn(tween(260)) + expandVertically(
                spring(dampingRatio = 0.86f, stiffness = 340f)
            ),
            exit = fadeOut(tween(220)) + shrinkVertically(tween(220)),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Row(
                modifier = Modifier.padding(top = 12.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xEB16191F))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(999.dp))
                    .padding(start = 18.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    lastUndoMessage, color = Color.White, fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont
                )
                Spacer(Modifier.size(10.dp))
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .tap { UndoState.undo() }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        "Desfazer", color = Color.White, fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                    )
                }
            }
        }
        // Limpar vale com anteriores, com proximas ou com as
        // duas: so some quando a atual esta sozinha na fila. O
        // rotulo diz o que fica, a atual, sem prometer so o
        // que vem depois.
        if (shownQueue.size > 1 && currentIndex >= 0) {
            Row(
                modifier = Modifier.align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(999.dp)).tap { onClear() }
                    .padding(horizontal = 18.dp, vertical = 11.dp)
            ) {
                Text(
                    "Limpar fila, manter a atual", color = ThemeState.colors.muted,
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
    what: String = "playlist",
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
                .border(1.dp, if (error != null) Color(0xFFFF453A) else ThemeState.colors.line, RoundedCornerShape(16.dp))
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
                    if (name.isEmpty()) Text("Nome da $what", color = ThemeState.colors.faint, fontSize = 16.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont)
                    inner()
                }
            )
        }
        if (error != null) {
            Text(error!!, color = Color(0xFFFF453A), fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                fontFamily = EmeryFont, modifier = Modifier.padding(top = 8.dp, start = 4.dp))
        }
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(16.dp))
                .background(ThemeState.colors.text)
                .tap {
                    val clean = name.trim()
                    when {
                        clean.isEmpty() -> error = "Dê um nome à $what"
                        existing.any { normalize(it) == normalize(clean) } ->
                            error = "Já existe uma $what com esse nome"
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

