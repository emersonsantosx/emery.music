package com.emery.music

import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.ime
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


/** Busca por secoes da previa aprovada, sem o selo Primeiro e sem o
 *  texto Ver pagina que ele pediu para retirar: artista limpo na
 *  secao, foto oficial e toque direto para a pagina dele. */
internal data class SearchArtist(val name: String, val genre: String, val songs: Int, val albums: Int)
internal data class SearchAlbum(val first: Song, val tracks: Int)
internal data class SearchData(
    val artists: List<SearchArtist>,
    val albums: List<SearchAlbum>,
    val songs: List<Song>,
    // Totais reais de cada secao: a contagem do cabecalho nao
    // pode dizer 12 quando a busca achou 80 e so mostrou 12.
    val artistsTotal: Int = artists.size,
    val albumsTotal: Int = albums.size,
    val songsTotal: Int = songs.size
)

/** Indice da busca, montado uma vez por biblioteca: artistas e
 *  albuns ja agrupados e contados. Antes cada letra reagrupava as
 *  2.059 musicas duas vezes na thread principal, dentro da
 *  composicao, e era parte da travada ao pesquisar. */
internal class SearchIndex(
    val artists: List<SearchArtist>,
    val artistKeys: List<String>,
    val albums: List<SearchAlbum>,
    val songs: List<Song>
)

internal fun buildSearchIndex(songs: List<Song>): SearchIndex {
    // Artista agrupado pela chave normalizada, grafia e genero
    // mais frequentes: acento ou caixa diferente nao divide o
    // artista em dois resultados.
    val byArtist = LinkedHashMap<String, MutableList<Song>>()
    val byAlbum = LinkedHashMap<String, MutableList<Song>>()
    for (song in songs) {
        byArtist.getOrPut(song.artistKey) { mutableListOf() } += song
        byAlbum.getOrPut(song.albumKey) { mutableListOf() } += song
    }
    val artists = byArtist.values.map { group ->
        SearchArtist(
            name = mostFrequent(group.map { it.artist }) ?: group.first().artist,
            genre = mostFrequent(
                group.map { it.genre }.filter { it.isNotBlank() }
            ) ?: "",
            songs = group.size,
            albums = group.distinctBy { it.albumKey }.size
        )
    }
    val albums = byAlbum.values.map { group ->
        SearchAlbum(albumRepresentative(group), group.size)
    }
    return SearchIndex(artists, artists.map { normalize(it.name) }, albums, songs)
}

private fun isSearchWordChar(c: Char): Boolean = c in 'a'..'z' || c in '0'..'9'

/** Alguma palavra do nome comeca com w, sem split nem regex: as
 *  palavras sao os pedacos de [a-z0-9] do nome normalizado, igual
 *  ao split antigo. Palavra da consulta com pontuacao nunca casa
 *  com o comeco de uma palavra, como no split antigo. */
private fun wordStartsWith(name: String, w: String): Boolean {
    if (w.any { !isSearchWordChar(it) }) return false
    if (name.startsWith(w)) return true
    var i = 1
    while (i + w.length <= name.length) {
        if (!isSearchWordChar(name[i - 1]) && isSearchWordChar(name[i]) &&
            name.startsWith(w, i)
        ) return true
        i++
    }
    return false
}

/** Ranking da previa: exato, comeca com, palavra comeca com, contem,
 *  todas as palavras, pedaco do nome por ultimo. Entradas ja vem
 *  normalizadas, sem acento e sem caixa, das chaves prontas. As
 *  palavras da consulta vem prontas de fora: antes cada chamada
 *  compilava duas regex e fazia dois splits, umas 14 mil regex
 *  por letra na biblioteca dele, na thread principal. */
internal fun searchScore(name: String, q: String, qwords: List<String>): Float {
    if (q.isEmpty()) return Float.POSITIVE_INFINITY
    if (name == q) return 0f
    if (name.startsWith(q)) return 1f
    // Todo acerto daqui para baixo tem alguma palavra da consulta
    // dentro do nome: sem isso, nem varre as palavras.
    if (qwords.none { name.contains(it) }) return Float.POSITIVE_INFINITY
    if (qwords.all { wordStartsWith(name, it) }) return 2f
    if (name.contains(q)) return 3f
    if (qwords.all { name.contains(it) }) return 4f
    if (qwords.any { wordStartsWith(name, it) }) return 5f
    return Float.POSITIVE_INFINITY
}

/** Artista e nome na mesma busca, "bruno magic": cada palavra
 *  comeca uma palavra do nome ou do artista. Vale acima de quem so
 *  contem o texto ou casa uma palavra solta. */
private fun combinedScore(
    name: String, artist: String, qwords: List<String>, score: Float
): Float {
    if (score <= 2.2f || qwords.size < 2) return score
    return if (qwords.all { wordStartsWith(name, it) || wordStartsWith(artist, it) }) {
        2.2f
    } else score
}

private val QUERY_SPLIT = Regex("\\s+")

internal fun buildSearch(index: SearchIndex, query: String): SearchData {
    val q = normalize(query)
    if (q.isEmpty()) return SearchData(emptyList(), emptyList(), emptyList())
    val qwords = q.split(QUERY_SPLIT).filter { it.isNotEmpty() }
    // So quem casa entra na lista ordenada: antes cada letra
    // montava pares para a biblioteca inteira e ordenava tudo.
    // A tela mostra o comeco e expande ate o teto daqui; o total
    // guardado e o de verdade, mesmo acima do teto.
    val artistMatches = ArrayList<Pair<Int, Float>>()
    for (i in index.artists.indices) {
        val score = searchScore(index.artistKeys[i], q, qwords)
        if (score != Float.POSITIVE_INFINITY) artistMatches += i to score
    }
    artistMatches.sortWith(
        compareBy<Pair<Int, Float>> { it.second }
            .thenBy { index.artistKeys[it.first] }
    )
    val albumMatches = ArrayList<Pair<SearchAlbum, Float>>()
    for (album in index.albums) {
        val first = album.first
        // Titulo casa antes do nome do artista, como na previa.
        val score = combinedScore(
            first.albumTitleKey, first.artistKey, qwords,
            minOf(
                searchScore(first.albumTitleKey, q, qwords),
                searchScore(first.artistKey, q, qwords).let {
                    if (it == Float.POSITIVE_INFINITY) it else it + 0.4f
                }
            )
        )
        if (score != Float.POSITIVE_INFINITY) albumMatches += album to score
    }
    albumMatches.sortWith(
        compareBy<Pair<SearchAlbum, Float>> { it.second }
            .thenBy { it.first.first.albumTitleKey }
    )
    val songMatches = ArrayList<Pair<Song, Float>>()
    for (song in index.songs) {
        val score = combinedScore(
            song.titleKey, song.artistKey, qwords,
            minOf(
                searchScore(song.titleKey, q, qwords),
                searchScore(song.artistKey, q, qwords).let {
                    if (it == Float.POSITIVE_INFINITY) it else it + 0.4f
                }
            )
        )
        if (score != Float.POSITIVE_INFINITY) songMatches += song to score
    }
    songMatches.sortWith(
        compareBy<Pair<Song, Float>> { it.second }.thenBy { it.first.titleKey }
    )
    return SearchData(
        artists = artistMatches.take(48).map { index.artists[it.first] },
        albums = albumMatches.take(64).map { it.first },
        songs = songMatches.take(120).map { it.first },
        artistsTotal = artistMatches.size,
        albumsTotal = albumMatches.size,
        songsTotal = songMatches.size
    )
}

/** Secoes expandidas por texto buscado, guardadas fora da tela:
 *  abrir um artista do resultado e voltar nao recolhe a secao. */
internal object SearchExpandState {
    private val expanded = mutableMapOf<String, MutableSet<String>>()
    fun isExpanded(query: String, section: String): Boolean =
        expanded[normalize(query)]?.contains(section) == true
    fun toggle(query: String, section: String): Boolean {
        val set = expanded.getOrPut(normalize(query)) { mutableSetOf() }
        return if (section in set) {
            set.remove(section); false
        } else {
            set.add(section); true
        }
    }
}

@Composable
internal fun SearchSectionHead(title: String, count: Int) {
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
internal fun SearchScreen(
    query: String,
    data: SearchData,
    songs: List<Song>,
    currentId: Long,
    favorites: Set<Long>,
    onFavorite: (Song) -> Unit,
    onArtist: (String) -> Unit,
    onAlbum: (String) -> Unit,
    onPlay: (Song) -> Unit,
    onMore: (Song) -> Unit,
    onArtistOptions: (String) -> Unit = {},
    onAlbumOptions: (String) -> Unit = {},
    // Rolagem guardada no App, para voltar do artista ou do
    // album aberto pela busca onde estava nos resultados.
    listState: LazyListState = rememberLazyListState(),
    playlists: List<UserPlaylist> = emptyList(),
    onPlaylist: (Long) -> Unit = {},
    onPlaylistOptions: (Long) -> Unit = {}
) {
    ReportTopVeil(listState)
    // Playlists sao poucas e mudam fora do indice: filtradas aqui.
    val foundPlaylists = remember(query, playlists) {
        val q = normalize(query)
        val qwords = q.split(QUERY_SPLIT).filter { it.isNotEmpty() }
        playlists.map { it to searchScore(normalize(it.name), q, qwords) }
            .filter { it.second != Float.POSITIVE_INFINITY }
            .sortedBy { it.second }
            .map { it.first }
    }
    val songsById = remember(songs) { songs.associateBy { it.id } }
    var artistsExpanded by remember(query) {
        mutableStateOf(SearchExpandState.isExpanded(query, "artistas"))
    }
    var albumsExpanded by remember(query) {
        mutableStateOf(SearchExpandState.isExpanded(query, "albuns"))
    }
    var songsExpanded by remember(query) {
        mutableStateOf(SearchExpandState.isExpanded(query, "musicas"))
    }
    // Resultado vazio so vira "nada encontrado" depois da busca
    // ter tido tempo de responder: no primeiro instante de cada
    // texto a tela ainda nao sabe, e nao pode afirmar que nao ha.
    var emptyReady by remember(query) { mutableStateOf(query.isBlank()) }
    LaunchedEffect(query) {
        if (query.isNotBlank()) {
            delay(320)
            emptyReady = true
        }
    }
    val visibleArtists = if (artistsExpanded) data.artists else data.artists.take(6)
    val visibleAlbums = if (albumsExpanded) data.albums else data.albums.take(8)
    val visibleSongs = if (songsExpanded) data.songs else data.songs.take(12)
    // Com o teclado aberto os ultimos resultados ainda rolam
    // para cima dele.
    val keyboard = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = LayoutState.topPad, bottom = maxOf(LayoutState.bottomPad, keyboard) + 18.dp)
    ) {
        if (data.artists.isEmpty() && data.albums.isEmpty() && data.songs.isEmpty() &&
            foundPlaylists.isEmpty() && emptyReady
        ) {
            item(contentType = "vazio") {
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
                        if (query.isBlank()) {
                            "Busque por música, álbum ou artista"
                        } else {
                            "Nada encontrado para \u201C${query.trim()}\u201D"
                        },
                        color = ThemeState.colors.text, fontSize = 19.sp, lineHeight = 25.sp,
                        fontWeight = FontWeight.Bold, fontFamily = EmeryFont,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 20.dp)
                    )
                    Text(
                        if (query.isBlank()) {
                            "Os resultados aparecem aqui, por artista, álbum e música."
                        } else {
                            "Confira a grafia ou tente só o primeiro nome do artista."
                        },
                        color = ThemeState.colors.muted, fontSize = 14.5.sp, lineHeight = 21.sp,
                        fontWeight = FontWeight.Medium, fontFamily = EmeryFont,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
        if (data.artists.isNotEmpty()) {
            item(contentType = "cabeca") { SearchSectionHead("Artistas", data.artistsTotal) }
            items(visibleArtists, key = { "artista-" + normalize(it.name) }, contentType = { "artista" }) { artist ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(16.dp)).press(onClick = { onArtist(artist.name) }, onLongPress = { onArtistOptions(artist.name) })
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
                                songsLabel(artist.songs),
                                albumsLabel(artist.albums)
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
            if (data.artistsTotal > 6) {
                item(contentType = "expandir") {
                    SearchExpandRow(
                        expanded = artistsExpanded,
                        total = data.artistsTotal,
                        shown = visibleArtists.size
                    ) {
                        artistsExpanded = SearchExpandState.toggle(query, "artistas")
                    }
                }
            }
        }
        if (data.albums.isNotEmpty()) {
            item(contentType = "cabeca") { SearchSectionHead("Álbuns", data.albumsTotal) }
            items(visibleAlbums, key = { "album-" + it.first.albumKey }, contentType = { "album" }) { album ->
                val first = album.first
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(16.dp)).press(onClick = { onAlbum(first.albumKey) }, onLongPress = { onAlbumOptions(first.albumKey) })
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
            if (data.albumsTotal > 8) {
                item(contentType = "expandir") {
                    SearchExpandRow(
                        expanded = albumsExpanded,
                        total = data.albumsTotal,
                        shown = visibleAlbums.size
                    ) {
                        albumsExpanded = SearchExpandState.toggle(query, "albuns")
                    }
                }
            }
        }
        if (foundPlaylists.isNotEmpty()) {
            item(contentType = "cabeca") { SearchSectionHead("Playlists", foundPlaylists.size) }
            items(foundPlaylists, key = { "playlist-" + it.id }, contentType = { "playlist" }) { playlist ->
                val found = playlist.songIds.mapNotNull { songsById[it] }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(16.dp)).press(onClick = { onPlaylist(playlist.id) }, onLongPress = { onPlaylistOptions(playlist.id) })
                        .padding(vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlaylistMosaic(
                        found.distinctBy { it.albumKey }.take(4), playlist.name,
                        Modifier.size(52.dp).clip(RoundedCornerShape(12.dp))
                    )
                    Column(modifier = Modifier.weight(1f).padding(start = 13.dp, end = 10.dp)) {
                        Text(
                            playlist.name, color = ThemeState.colors.text, fontSize = 15.5.sp,
                            fontWeight = FontWeight.SemiBold, letterSpacing = (-0.15).sp,
                            fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "Playlist · " + songsLabel(found.size),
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
            item(contentType = "cabeca") { SearchSectionHead("Músicas", data.songsTotal) }
            items(visibleSongs, key = { "musica-" + it.id }, contentType = { "musica" }) { song ->
                SongRow(
                    song, song.id == currentId, song.id in favorites,
                    { onFavorite(song) }, { onPlay(song) },
                    onMore = { onMore(song) }
                )
            }
            if (data.songsTotal > 12) {
                item(contentType = "expandir") {
                    SearchExpandRow(
                        expanded = songsExpanded,
                        total = data.songsTotal,
                        shown = visibleSongs.size
                    ) {
                        songsExpanded = SearchExpandState.toggle(query, "musicas")
                    }
                }
            }
        }
    }
}

@Composable
internal fun SearchExpandRow(
    expanded: Boolean,
    total: Int,
    shown: Int,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(14.dp)).tap { onToggle() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            when {
                expanded && shown < total -> "Mostrando $shown de $total · Mostrar menos"
                expanded -> "Mostrar menos"
                else -> "Ver todos os $total"
            },
            color = TintState.accent, fontSize = 14.5.sp,
            fontWeight = FontWeight.Bold, fontFamily = EmeryFont,
            modifier = Modifier.weight(1f)
        )
        LineIcon(
            if (expanded) LineIcons.chevronDown else LineIcons.chevronRight,
            TintState.accent,
            Modifier.size(16.dp).graphicsLayer {
                rotationZ = if (expanded) 180f else 0f
            },
            2f
        )
    }
}

