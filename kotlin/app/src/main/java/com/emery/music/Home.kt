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
internal fun SectionHead(
    title: String,
    actionLabel: String = "Ver todas",
    extraLabel: String? = null,
    onExtra: () -> Unit = {},
    onSeeAll: (() -> Unit)? = null
) {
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
        if (extraLabel != null) {
            Text(
                extraLabel, color = ThemeState.colors.muted, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont,
                modifier = Modifier.padding(end = 14.dp).clip(RoundedCornerShape(999.dp))
                    .tap { onExtra() }.padding(horizontal = 2.dp, vertical = 6.dp)
            )
        }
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
internal fun HomeScreen(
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
    mostPlayed: List<Pair<Song, Int>> = emptyList(),
    onSeeMostPlayed: () -> Unit = {},
    playlists: List<UserPlaylist> = emptyList(),
    onPlaylist: (Long) -> Unit = {},
    onNewPlaylist: () -> Unit = {},
    onImportPlaylists: () -> Unit = {},
    onMore: ((Song) -> Unit)? = null,
    onAlbumOptions: (String) -> Unit = {},
    onArtistOptions: (String) -> Unit = {},
    // Segurar playlist do Inicio: id da playlist, nulo e Favoritas.
    onPlaylistOptions: (Long?) -> Unit = {},
    // Estado da rolagem mora no App: abrir artista, album ou
    // playlist tira esta tela da composicao, e com o estado aqui
    // dentro voltar caia no topo da pagina.
    listState: LazyListState = rememberLazyListState()
) {
    val songsById = remember(songs) { songs.associateBy { it.id } }
    // Inicio aprovado: saudacao fina, secoes de 30dp, Musicas em lista,
    // Albuns em grade de 2, Artistas em grade de 4 com foto redonda e
    // Playlists em grade de 2. Nada de fileira horizontal generica.
    // Musicas mostram o que entrou por ultimo na biblioteca, pela
    // propria data. Empate de data, lote baixado junto, cai para
    // artista, album e faixa, para o lote nascer em ordem.
    // Albuns e Artistas mostram quem tem mais faixas, na mesma
    // ordem "Mais faixas" das secoes completas: empate de
    // contagem cai para o nome, estavel de uma abertura para
    // outra. O Inicio continua fora do filtro de ordenacao.
    val recentSongs = remember(songs) {
        songs.sortedWith(
            compareByDescending<Song> { it.addedAt }
                .thenBy { it.artistKey }.thenBy { it.albumTitleKey }
                .thenBy { it.track }.thenBy { it.titleKey }
        )
    }
    val albums = remember(songs) {
        sortAlbums(songs, "faixas").map { it.first() }.take(4)
    }
    val artists = remember(songs) {
        sortArtists(songs, "faixas").map { it.first }.take(8)
    }
    val albumRows = remember(albums) { albums.chunked(2) }
    val artistRows = remember(artists) { artists.chunked(4) }
    val playlistCards: List<Pair<String, () -> Unit>> =
        listOf("favoritas" to onFavorites) +
            playlists.map { "pl-${it.id}" to { onPlaylist(it.id) } }
    val playlistRows = remember(playlistCards) { playlistCards.chunked(2) }
    // Contagem so de musica que existe na biblioteca: favorito ou
    // playlist com id de arquivo apagado nao infla o numero.
    val favoritesCount = remember(songs, favorites) {
        favorites.count { it in songsById }
    }
    val playlistCounts = remember(songs, playlists) {
        playlists.associate { pl -> pl.id to pl.songIds.count { it in songsById } }
    }
    val playlistCovers = remember(songs, playlists) {
        playlists.associate { pl ->
            pl.id to pl.songIds.mapNotNull { id -> songsById[id] }
                .distinctBy { it.albumKey }.take(4)
        }
    }
    val topVeilState = listState
    ReportTopVeil(topVeilState)
    // Cada fileira e um item proprio da lista: antes Albuns,
    // Artistas e Playlists moravam num item gigante so, e ao rolar
    // ate ele o Compose compunha e media tudo de uma vez, capas,
    // oito fotos de artista e mosaicos, bem na hora em que a secao
    // de albuns ia aparecer. Era a travada relatada. Agora cada
    // fileira entra sozinha, como as linhas de musica ja entravam.
    LazyColumn(
        state = topVeilState,
        modifier = Modifier.fillMaxSize(),
        // Saudacao fixa no cabecalho, respiro dela reservado aqui.
        contentPadding = PaddingValues(top = LayoutState.topPad + LayoutState.fixedBlock, bottom = LayoutState.bottomPad + 18.dp)
    ) {
        item(contentType = "recentes") {
            // Tocadas recentemente: os mesmos 4 cartoes cabendo na
            // largura, mas a fileira arrasta para a esquerda para
            // ver as outras alem das 4, como o dedo espera. So
            // quando ha recentes de verdade guardados.
            if (recents.isNotEmpty()) {
                Spacer(Modifier.height(28.dp))
                SectionHead("Tocadas recentemente")
                Spacer(Modifier.height(12.dp))
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    // Quatro cartoes encaixados sem a quinta
                    // espiando e sem vao desigual: margens e vaos
                    // todos de 20, largura uniforme. A quinta
                    // nasce fora da tela e so entra arrastando.
                    // O recorte arredondado vale so no topo, o
                    // da capa: embaixo ele comia o comecinho da
                    // primeira letra do artista, no canto curvo.
                    val cardWidth = (maxWidth - 40.dp - 60.dp) / 4
                    LazyRow(
                        // Posicao horizontal guardada fora da tela:
                        // abrir um album e voltar nao joga as
                        // recentes de volta para o comeco.
                        state = HomeRecentsRowState.state,
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        items(recents, key = { it.id }, contentType = { "recente" }) { song ->
                        Column(modifier = Modifier.width(cardWidth).clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)).press(onClick = { onPlay(recents, song, null) }, onLongPress = { onMore?.invoke(song) })) {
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
                    }
                }
            }
            if (mostPlayed.isNotEmpty()) {
                Spacer(Modifier.height(30.dp))
                SectionHead("Mais tocadas") { onSeeMostPlayed() }
                Spacer(Modifier.height(12.dp))
                val ranked = mostPlayed.map { it.first }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(mostPlayed, key = { it.first.id }, contentType = { "tocada" }) { (song, plays) ->
                        Column(modifier = Modifier.width(132.dp).clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)).press(onClick = { onPlay(ranked, song, null) }, onLongPress = { onMore?.invoke(song) })) {
                            SizedImage(
                                song.albumArtUri, 360,
                                Modifier.fillMaxWidth().aspectRatio(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(ThemeState.colors.surface2),
                                song.album
                            )
                            Text(song.title, color = if (song.id == currentId) TintState.accent else ThemeState.colors.text, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 9.dp))
                            Text(playsLabel(plays), color = ThemeState.colors.muted, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont, maxLines = 1, modifier = Modifier.padding(top = 1.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(30.dp))
            SectionHead("Músicas") { onSeeAll(Tab.Musicas) }
            Spacer(Modifier.height(12.dp))
        }
        items(recentSongs.take(12), key = { it.id }, contentType = { "musica" }) { song ->
            SongRow(song, song.id == currentId, song.id in favorites, { onFavorite(song) }, { onPlay(recentSongs, song, null) },
                onMore = onMore?.let { more -> { more(song) } })
        }
        item(contentType = "cabeca") {
            Spacer(Modifier.height(14.dp))
            SectionHead("Álbuns") { onSeeAll(Tab.Albuns) }
            Spacer(Modifier.height(12.dp))
        }
        // .grade-albuns: 2 colunas, vao 22 x 16, capa raio 18 com sombra.
        itemsIndexed(albumRows, key = { _, row -> row.first().albumKey }, contentType = { _, _ -> "fileira-albuns" }) { index, rowAlbums ->
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    rowAlbums.forEach { song ->
                        Column(modifier = Modifier.weight(1f).clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)).press(onClick = { onAlbum(song.albumKey) }, onLongPress = { onAlbumOptions(song.albumKey) })) {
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
                if (index < albumRows.lastIndex) Spacer(Modifier.height(22.dp))
            }
        }
        item(contentType = "cabeca") {
            Spacer(Modifier.height(30.dp))
            SectionHead("Artistas") { onSeeAll(Tab.Artistas) }
            Spacer(Modifier.height(12.dp))
        }
        // .grade-artistas: 4 colunas, foto redonda, nome 12.5sp centrado.
        itemsIndexed(artistRows, key = { _, row -> normalize(row.first()) }, contentType = { _, _ -> "fileira-artistas" }) { index, rowArtists ->
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowArtists.forEach { artist ->
                        Column(
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)).press(onClick = { onArtist(artist) }, onLongPress = { onArtistOptions(artist) }),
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
                if (index < artistRows.lastIndex) Spacer(Modifier.height(22.dp))
            }
        }
        item(contentType = "cabeca") {
            Spacer(Modifier.height(30.dp))
            SectionHead(
                "Playlists", actionLabel = "Nova playlist",
                extraLabel = "Importar", onExtra = onImportPlaylists
            ) { onNewPlaylist() }
            Spacer(Modifier.height(12.dp))
        }
        // .grade-playlists do aprovado: Favoritas e as playlists
        // proprias em grade de 2, capa em mosaico das primeiras
        // musicas, vao de 16 entre cartoes e 22 entre linhas.
        itemsIndexed(playlistRows, key = { _, row -> row.first().first }, contentType = { _, _ -> "fileira-playlists" }) { index, rowCards ->
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    rowCards.forEach { (key, open) ->
                        val pl = playlists.firstOrNull { "pl-${it.id}" == key }
                        Column(modifier = Modifier.weight(1f).clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)).press(onClick = open, onLongPress = { onPlaylistOptions(pl?.id) })) {
                            if (pl == null) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().aspectRatio(1.55f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Brush.linearGradient(listOf(EmeryDeep, Blue, EmeryLight))),
                                    contentAlignment = Alignment.Center
                                ) { LineIcon(LineIcons.heartFill, Color.White, Modifier.size(44.dp)) }
                                Text("Favoritas", color = ThemeState.colors.text, fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = (-0.15).sp, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 10.dp))
                                Text(songsLabel(favoritesCount), color = ThemeState.colors.muted, fontSize = 13.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont, modifier = Modifier.padding(top = 1.dp))
                            } else {
                                val covers = playlistCovers[pl.id] ?: emptyList()
                                PlaylistMosaic(
                                    covers, pl.name,
                                    Modifier.fillMaxWidth().aspectRatio(1.55f)
                                        .clip(RoundedCornerShape(18.dp))
                                )
                                Text(pl.name, color = ThemeState.colors.text, fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = (-0.15).sp, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 10.dp))
                                Text(songsLabel(playlistCounts[pl.id] ?: 0), color = ThemeState.colors.muted, fontSize = 13.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont, modifier = Modifier.padding(top = 1.dp))
                            }
                        }
                    }
                    if (rowCards.size == 1) Spacer(Modifier.weight(1f))
                }
                if (index < playlistRows.lastIndex) Spacer(Modifier.height(22.dp))
            }
        }
        item(contentType = "fim") { Spacer(Modifier.height(10.dp)) }
    }
}
internal object HomeRecentsRowState {
    val state = LazyListState()
}

/** Identidade do artista guardada por biblioteca: cada foto da
 *  grade varria as 2 mil musicas para montar a identidade, e a
 *  mesma varredura se repetia na busca e no chip do album. */
internal object ArtistIdentityCache {
    private var library: List<Song>? = null
    private val byArtist = mutableMapOf<String, ArtistIdentity>()

    fun identity(artist: String, songs: List<Song>): ArtistIdentity =
        synchronized(this) {
            if (library !== songs) {
                library = songs
                byArtist.clear()
            }
            byArtist.getOrPut(normalize(artist)) { artistIdentity(artist, songs) }
        }
}

/** Miniatura ja baixada, lida na hora: sem isto cada foto da
 *  grade nascia no icone generico e so trocava depois da leitura
 *  fora da thread principal, piscando na rolagem. */
internal object ArtistThumbCache {
    private val byArtist = mutableMapOf<String, Pair<File, Long>>()

    fun get(artist: String): File? = synchronized(this) {
        // Validade curta na sessao: a renovacao semanal da foto
        // continua valendo, o cache so evita o piscar da grade.
        byArtist[normalize(artist)]
            ?.takeIf { (file, at) ->
                file.exists() && file.length() > 0 &&
                    System.currentTimeMillis() - at < 3_600_000L
            }?.first
    }

    fun put(artist: String, file: File?) {
        if (file == null) return
        synchronized(this) {
            byArtist[normalize(artist)] = file to System.currentTimeMillis()
        }
    }
}

@Composable
internal fun ArtistPhoto(artist: String, songs: List<Song>, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val identity = remember(songs, artist) {
        ArtistIdentityCache.identity(artist, songs)
    }
    val photo by produceState<File?>(ArtistThumbCache.get(artist), artist, identity) {
        if (value == null) {
            value = withContext(Dispatchers.IO) { ArtistArt.thumb(context, artist, identity) }
            ArtistThumbCache.put(artist, value)
        }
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
