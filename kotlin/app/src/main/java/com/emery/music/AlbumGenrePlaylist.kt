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
internal fun AlbumScreen(
    albumKey: String,
    songs: List<Song>,
    currentId: Long,
    onBack: () -> Unit,
    onPlay: (List<Song>, Song, Boolean?) -> Unit,
    onArtist: (String) -> Unit,
    onMore: ((Song) -> Unit)? = null,
    favorites: Set<Long> = emptySet(),
    onFavorite: (Song) -> Unit = {},
    onArtistOptions: (String) -> Unit = {},
    // Rolagem guardada na pilha do App, para voltar do artista
    // aberto daqui onde estava no album.
    listState: LazyListState = rememberLazyListState()
) {
    val albumSongs = remember(songs, albumKey) {
        songs.filter { it.albumKey == albumKey }.sortedBy { it.track }
    }
    if (albumSongs.isEmpty()) {
        // Album que saiu da biblioteca era tela em branco sem
        // saida: aviso e voltar no mesmo desenho da pagina.
        Box(
            modifier = Modifier.fillMaxSize().background(ThemeState.colors.bg)
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier.size(76.dp).clip(CircleShape)
                        .border(1.5.dp, ThemeState.colors.line, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    LineIcon(LineIcons.album, ThemeState.colors.faint, Modifier.size(30.dp), 1.8f)
                }
                Text(
                    "Este álbum não está mais na biblioteca",
                    color = ThemeState.colors.text, fontSize = 19.sp, lineHeight = 25.sp,
                    fontWeight = FontWeight.Bold, fontFamily = EmeryFont,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 20.dp)
                )
                Row(
                    modifier = Modifier.padding(top = 22.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(ThemeState.colors.text)
                        .tap { onBack() }
                        .padding(horizontal = 22.dp, vertical = 12.dp)
                ) {
                    Text(
                        "Voltar", color = ThemeState.colors.bg, fontSize = 15.sp,
                        fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                    )
                }
            }
        }
        return
    }
    // Artista, genero e ano do album sao os mais frequentes das
    // faixas: uma faixa com tag divergente nao renomeia o album.
    val first = remember(albumSongs) { albumRepresentative(albumSongs) }
    val albumGenre = remember(albumSongs) {
        mostFrequent(albumSongs.map { it.genre }.filter { it.isNotBlank() }) ?: ""
    }
    val albumYear = remember(albumSongs) {
        mostFrequent(albumSongs.map { it.year }.filter { it > 0 }) ?: 0
    }
    val albumDuration = remember(albumSongs) {
        formatTotalDuration(albumSongs.sumOf { it.durationMs })
    }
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
        item(contentType = "topo") {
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
                        .press(onClick = { onArtist(first.artist) }, onLongPress = { onArtistOptions(first.artist) })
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
                        albumGenre,
                        if (albumYear > 0) albumYear.toString() else "",
                        songsLabel(albumSongs.size),
                        albumDuration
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
        itemsIndexed(albumSongs, key = { _, song -> song.id }, contentType = { _, _ -> "faixa" }) { index, song ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .press(onClick = { onPlay(albumSongs, song, null) }, onLongPress = { onMore?.invoke(song) })
                    .padding(start = 8.dp, end = 0.dp, top = 7.dp, bottom = 7.dp).height(46.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (song.disc > 1) "${song.disc}.${song.trackNumber}" else if (song.trackNumber > 0) "${song.trackNumber}" else "${index + 1}", color = ThemeState.colors.faint, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont, modifier = Modifier.size(width = 28.dp, height = 20.dp))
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
                Box(
                    modifier = Modifier.size(width = 36.dp, height = 44.dp).clip(CircleShape).press(
                        haptic = false,
                        onClick = {
                            // Mesmo desfazer do coracao das
                            // outras linhas, com a data original.
                            val wasFavorite = song.id in favorites
                            onFavorite(song)
                            if (wasFavorite) {
                                UndoState.show("Removida das Favoritas") {
                                    onFavorite(song)
                                }
                            }
                        },
                        onLongPress = {}
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    LineIcon(
                        if (song.id in favorites) LineIcons.heartFill else LineIcons.heart,
                        if (song.id in favorites) Color(0xFFFF3B5C) else ThemeState.colors.muted,
                        Modifier.size(19.dp)
                    )
                }
                if (onMore != null) Box(
                    modifier = Modifier.size(width = 36.dp, height = 44.dp).clip(CircleShape).press(haptic = false, onClick = { onMore(song) }, onLongPress = {}),
                    contentAlignment = Alignment.Center
                ) { LineIcon(LineIcons.points, ThemeState.colors.muted, Modifier.size(19.dp)) }
            }
        }
        item(contentType = "informacoes") {
            Spacer(Modifier.height(30.dp))
            SectionHead("Informações")
            Spacer(Modifier.height(12.dp))
            Column(
                modifier = Modifier.padding(horizontal = 20.dp).clip(RoundedCornerShape(20.dp))
                    .background(ThemeState.colors.surface)
                    .border(1.dp, ThemeState.colors.line, RoundedCornerShape(20.dp))
            ) {
                val infos = listOfNotNull(
                    if (albumYear > 0) "Lançamento" to albumYear.toString() else null,
                    if (albumGenre.isNotBlank()) "Gênero" to albumGenre else null,
                    "Faixas" to albumSongs.size.toString(),
                    "Duração" to albumDuration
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
internal fun GenreScreen(
    name: String,
    songs: List<Song>,
    currentId: Long,
    favorites: Set<Long>,
    onFavorite: (Song) -> Unit,
    onBack: () -> Unit,
    onPlay: (List<Song>, Song, Boolean?) -> Unit,
    onMore: ((Song) -> Unit)? = null,
    // Ordenacao da tela de genero, guardada no App: a fila
    // nasce na ordem exibida, tocar, aleatorio e segurar.
    sort: String = "biblioteca",
    onSort: () -> Unit = {},
    listState: LazyListState = rememberLazyListState()
) {
    // Pela chave normalizada, igual ao agrupamento da aba.
    val genreSongs = remember(songs, name, sort) {
        val key = normalize(name)
        sortSongs(songs.filter { normalize(it.genre) == key }, sort)
    }
    val topVeilState = listState
    ReportTopVeil(topVeilState)
    ScrollTopOnSortChange("genero", sort) { listState.scrollToItem(0) }
    LazyColumn(
        state = topVeilState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = LayoutState.topPad, bottom = LayoutState.bottomPad + 18.dp)
    ) {
        item(contentType = "topo") {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                BackTitle(name, onBack)
                Text(
                    "${songsLabel(genreSongs.size)} · ${formatTotalDuration(genreSongs.sumOf { it.durationMs })}",
                    color = ThemeState.colors.muted,
                    modifier = Modifier.padding(start = 8.dp, top = 6.dp)
                )
            }
            if (genreSongs.isNotEmpty()) {
                PlayButtons(
                    onPlay = { onPlay(genreSongs, genreSongs.first(), false) },
                    onShuffle = { onPlay(genreSongs, genreSongs.random(), true) }
                )
                Row(modifier = Modifier.padding(start = 20.dp, bottom = 14.dp)) {
                    SortPill(
                        genreSortOptions.firstOrNull { it.id == sort }?.short
                            ?: "Biblioteca",
                        onSort
                    )
                }
            } else {
                Text(
                    "Este gênero não está mais na biblioteca.",
                    color = ThemeState.colors.muted, fontSize = 14.5.sp, lineHeight = 21.sp,
                    fontWeight = FontWeight.Medium, fontFamily = EmeryFont,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 22.dp)
                )
            }
        }
        items(genreSongs, key = { it.id }, contentType = { "musica" }) { song ->
            SongRow(song, song.id == currentId, song.id in favorites, { onFavorite(song) }, { onPlay(genreSongs, song, null) },
                onMore = onMore?.let { more -> { more(song) } })
        }
    }
}


@Composable
internal fun PlaylistScreen(
    playlist: UserPlaylist,
    songs: List<Song>,
    currentId: Long,
    onBack: () -> Unit,
    onPlay: (List<Song>, Song, Boolean?) -> Unit,
    onMore: (Song) -> Unit,
    onRemove: (Song) -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onExport: () -> Unit = {},
    // Nova ordem das musicas exibidas, ao soltar o arrasto:
    // o App grava ids e chaves reserva na mesma ordem.
    onReorder: (List<Long>) -> Unit = {},
    listState: LazyListState = rememberLazyListState()
) {
    val allPlaylistSongs = remember(songs, playlist.songIds) {
        val songsById = songs.associateBy { it.id }
        playlist.songIds.mapNotNull { id -> songsById[id] }
    }
    // Remover espera a janela do desfazer antes de gravar: a
    // musica some da tela na hora, desfazer traz de volta, e so
    // depois do aviso a remocao vale de verdade. Sair da tela
    // grava na hora, nada fica pendurado.
    var pendingRemoval by remember(playlist.id) { mutableStateOf<Song?>(null) }
    val latestOnRemove by rememberUpdatedState(onRemove)
    LaunchedEffect(pendingRemoval) {
        val pending = pendingRemoval ?: return@LaunchedEffect
        delay(4200)
        if (pendingRemoval == pending) {
            pendingRemoval = null
            latestOnRemove(pending)
        }
    }
    DisposableEffect(playlist.id) {
        onDispose {
            pendingRemoval?.let { latestOnRemove(it) }
            pendingRemoval = null
        }
    }
    val playlistSongs = if (pendingRemoval == null) {
        allPlaylistSongs
    } else {
        allPlaylistSongs.filter { it.id != pendingRemoval?.id }
    }
    fun removeWithUndo(song: Song) {
        // Outra remocao na janela grava a anterior primeiro.
        pendingRemoval?.takeIf { it.id != song.id }?.let { latestOnRemove(it) }
        pendingRemoval = song
        UndoState.show("Removida de ${playlist.name}") {
            if (pendingRemoval?.id == song.id) pendingRemoval = null
        }
    }
    // Reordenar arrastando pela pegada, no mesmo desenho e na
    // mesma fisica da fila: a folha reordena sozinha durante o
    // arrasto, as vizinhas abrem espaco animadas e soltar grava
    // uma vez so, a ordem inteira exibida. A linha da musica
    // tem 66dp de altura com o respiro, e esse e o passo da
    // troca. Musica fora da biblioteca e remocao pendente nao
    // aparecem aqui e nao se movem: o App encaixa a ordem nova
    // nos lugares das exibidas, o resto fica onde estava.
    var localOrder by remember(playlist.id) { mutableStateOf<List<Song>?>(null) }
    var dragId by remember(playlist.id) { mutableStateOf<Long?>(null) }
    var dragOffset by remember(playlist.id) { mutableFloatStateOf(0f) }
    var overscroll by remember(playlist.id) { mutableFloatStateOf(0f) }
    val shownSongs = localOrder ?: playlistSongs
    val liveShown by rememberUpdatedState(shownSongs)
    val livePlaylistSongs by rememberUpdatedState(playlistSongs)
    val latestOnReorder by rememberUpdatedState(onReorder)
    val rowPx = with(LocalDensity.current) { 66.dp.toPx() }
    val dragScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    var settleJob by remember(playlist.id) { mutableStateOf<Job?>(null) }
    fun clampOffset(id: Long, offset: Float): Float {
        val pos = liveShown.indexOfFirst { it.id == id }
        if (pos < 0) return 0f
        return offset.coerceIn(-pos * rowPx, (liveShown.size - 1 - pos) * rowPx)
    }
    fun settleSwaps(id: Long) {
        while (dragOffset > rowPx / 2) {
            val current = liveShown
            val from = current.indexOfFirst { it.id == id }
            if (from < 0 || from >= current.lastIndex) break
            localOrder = current.toMutableList().apply {
                val song = removeAt(from)
                add(from + 1, song)
            }
            dragOffset -= rowPx
        }
        while (dragOffset < -rowPx / 2) {
            val current = liveShown
            val from = current.indexOfFirst { it.id == id }
            if (from <= 0) break
            localOrder = current.toMutableList().apply {
                val song = removeAt(from)
                add(from - 1, song)
            }
            dragOffset += rowPx
        }
    }
    fun commitDrag() {
        val local = localOrder
        localOrder = null
        if (local == null) return
        // So grava se a ordem mudou e as musicas continuam as
        // exibidas: remocao pendente no meio do arrasto nao
        // ressuscita nem some pela reordenacao.
        val shownIds = livePlaylistSongs.map { it.id }
        val localIds = local.map { it.id }.filter { it in shownIds }
        if (localIds.size == shownIds.size && localIds != shownIds) {
            latestOnReorder(localIds)
        }
    }
    fun settle(id: Long) {
        overscroll = 0f
        settleJob?.cancel()
        settleJob = dragScope.launch {
            animate(dragOffset, 0f, 0f, spring(dampingRatio = 0.86f, stiffness = 520f)) { value, _ ->
                dragOffset = value
            }
            if (dragId == id) dragId = null
            dragOffset = 0f
        }
    }
    // Perto da borda a lista rola sozinha e a linha continua
    // debaixo do dedo, igual a fila.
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
    val topVeilState = listState
    ReportTopVeil(topVeilState)
    LazyColumn(
        state = topVeilState,
        userScrollEnabled = dragId == null,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = LayoutState.topPad, bottom = LayoutState.bottomPad + 18.dp)
    ) {
        item(contentType = "topo") {
            Column(modifier = Modifier.padding(start = 12.dp, end = 20.dp, top = 8.dp)) {
                BackTitle(playlist.name, onBack)
                Text(
                    listOf(
                        songsLabel(playlistSongs.size),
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
                    if (playlistSongs.isNotEmpty()) Row(
                        modifier = Modifier.height(38.dp).clip(RoundedCornerShape(999.dp))
                            .background(ThemeState.colors.surface)
                            .border(1.dp, ThemeState.colors.line, RoundedCornerShape(999.dp))
                            .tap { onExport() }.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Exportar", color = ThemeState.colors.text, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont)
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
                    onPlay = { onPlay(shownSongs, shownSongs.first(), false) },
                    onShuffle = { onPlay(shownSongs, shownSongs.random(), true) }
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
        items(shownSongs, key = { it.id }, contentType = { "musica" }) { song ->
            val dragging = dragId == song.id
            SongRow(
                song, song.id == currentId, false, {}, { onPlay(shownSongs, song, null) },
                onMore = { onMore(song) }, onRemove = { removeWithUndo(song) },
                showFavorite = false,
                dragModifier = if (shownSongs.size > 1) Modifier.pointerInput(song.id) {
                    detectVerticalDragGestures(
                        onDragStart = {
                            settleJob?.cancel()
                            if (dragId != song.id) dragOffset = 0f
                            dragId = song.id
                            localOrder = livePlaylistSongs
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        onDragEnd = { commitDrag(); settle(song.id) },
                        onDragCancel = { commitDrag(); settle(song.id) }
                    ) { change, dragAmount ->
                        change.consume()
                        dragOffset = clampOffset(song.id, dragOffset + dragAmount)
                        settleSwaps(song.id)
                        // Borda da tela: rola sozinha na direcao
                        // do dedo, pela posicao real da linha na
                        // janela da lista, cabecalho incluido.
                        val info = listState.layoutInfo
                        val item = info.visibleItemsInfo
                            .firstOrNull { it.key == song.id }
                        overscroll = if (item == null) 0f else {
                            val top = item.offset + dragOffset
                            val bottom = top + item.size
                            val viewport = info.viewportEndOffset.toFloat()
                            val edge = rowPx * 0.75f
                            when {
                                bottom > viewport - edge && dragAmount > 0f ->
                                    ((bottom - (viewport - edge)) / edge)
                                        .coerceIn(0f, 1f) * 14f
                                top < edge && dragAmount < 0f ->
                                    -((edge - top) / edge).coerceIn(0f, 1f) * 14f
                                else -> 0f
                            }
                        }
                    }
                } else null,
                dragging = dragging,
                dragOffset = if (dragging) dragOffset else 0f,
                itemModifier = Modifier
                    .zIndex(if (dragging) 1f else 0f)
                    .animateItem(
                        placementSpec = if (dragging) null
                        else spring(dampingRatio = 0.86f, stiffness = 520f)
                    )
            )
        }
    }
}

/** Folha inferior do aprovado: sobe com mola sobre veu escuro, cartao
 *  arredondado so em cima, respiro interno equilibrado. */
