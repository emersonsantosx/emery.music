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
import androidx.compose.foundation.lazy.grid.GridItemSpan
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


/** Ordenacao das secoes completas, no espirito das referencias:
 *  Apple Music ordena por titulo, artista, data de adicao e ano;
 *  YouTube Music por adicionadas recentemente e A a Z ou Z a A,
 *  escolha por secao; Poweramp, Oto e Musicolet, players offline,
 *  dao a cada categoria a sua ordem, guardada, com ano, duracao
 *  e data de adicao onde o dado existe. Aqui so entra opcao que
 *  a biblioteca sustenta: titulo, artista, album, ano, duracao,
 *  contagem de faixas e albuns e data de adicao. Sem reproducoes
 *  nem avaliacao, que o app nao guarda. A escolha de cada secao
 *  fica guardada e o Inicio nao muda, continua recentes. */
internal data class SortOption(val id: String, val label: String, val short: String)

internal val songSortOptions = listOf(
    SortOption("artista", "Artista de A a Z", "Artista"),
    SortOption("recentes", "Adicionadas recentemente", "Recentes"),
    SortOption("titulo-az", "Título de A a Z", "Título A a Z"),
    SortOption("titulo-za", "Título de Z a A", "Título Z a A"),
    SortOption("album", "Álbum de A a Z", "Álbum"),
    SortOption("ano", "Ano, mais recentes", "Ano"),
    SortOption("duracao", "Duração, mais curtas", "Duração")
)
/** A aba Musicas tambem ordena pelas contagens. */
internal val musicSortOptions =
    songSortOptions + SortOption("tocadas", "Mais tocadas", "Mais tocadas")

internal val albumSortOptions = listOf(
    SortOption("titulo-az", "Título de A a Z", "Título A a Z"),
    SortOption("recentes", "Adicionados recentemente", "Recentes"),
    SortOption("titulo-za", "Título de Z a A", "Título Z a A"),
    SortOption("artista", "Artista de A a Z", "Artista"),
    SortOption("ano", "Ano, mais recentes", "Ano"),
    SortOption("faixas", "Mais faixas", "Mais faixas")
)
internal val artistSortOptions = listOf(
    SortOption("nome-az", "Nome de A a Z", "Nome A a Z"),
    SortOption("recentes", "Adicionados recentemente", "Recentes"),
    SortOption("nome-za", "Nome de Z a A", "Nome Z a A"),
    SortOption("faixas", "Mais faixas", "Mais faixas"),
    SortOption("albuns", "Mais álbuns", "Mais álbuns")
)
/** Favoritas tem a data de favoritar, que nenhuma outra secao
 *  tem: ela abre a lista e e o padrao, quem favoritou por
 *  ultimo aparece primeiro. O resto e a mesma ordenacao das
 *  musicas, com rotulo dizendo de qual data se trata para nao
 *  confundir com a de entrada na biblioteca. */
internal val favoriteSortOptions = listOf(
    SortOption("favoritada-recente", "Favoritadas recentemente", "Favoritadas"),
    SortOption("favoritada-antiga", "Favoritadas há mais tempo", "Mais antigas"),
    SortOption("titulo-az", "Título de A a Z", "Título A a Z"),
    SortOption("titulo-za", "Título de Z a A", "Título Z a A"),
    SortOption("artista", "Artista de A a Z", "Artista"),
    SortOption("album", "Álbum de A a Z", "Álbum"),
    SortOption("ano", "Ano, mais recentes", "Ano"),
    SortOption("duracao", "Duração, mais curtas", "Duração"),
    SortOption("recentes", "Adicionadas à biblioteca recentemente", "Recentes")
)
/** Genero abre na ordem da biblioteca, a que a tela sempre
 *  teve: atualizar nao embaralha nada sozinho, e quem quiser
 *  outra ordem escolhe na pilula, guardada para a tela. */
internal val genreSortOptions = listOf(
    SortOption("biblioteca", "Ordem da biblioteca", "Biblioteca")
) + songSortOptions

internal fun sortSongs(songs: List<Song>, sort: String): List<Song> = when (sort) {
    // Ordem em que a biblioteca entregou, sem mexer: e o padrao
    // do genero e a base estavel das datas empatadas.
    "biblioteca" -> songs
    "recentes" -> songs.sortedWith(
        compareByDescending<Song> { it.addedAt }
            .thenBy { it.artistKey }.thenBy { it.albumTitleKey }
            .thenBy { it.track }.thenBy { it.titleKey }
    )
    "titulo-az" -> songs.sortedWith(
        compareBy<Song> { it.titleKey }.thenBy { it.artistKey }.thenBy { it.albumTitleKey }
    )
    "titulo-za" -> songs.sortedWith(
        compareByDescending<Song> { it.titleKey }.thenBy { it.artistKey }.thenBy { it.albumTitleKey }
    )
    "album" -> songs.sortedWith(
        compareBy<Song> { it.albumTitleKey }.thenBy { it.artistKey }
            .thenBy { it.track }.thenBy { it.titleKey }
    )
    // Ano desconhecido, zero na tag, vai para o fim.
    "ano" -> songs.sortedWith(
        compareByDescending<Song> { if (it.year > 0) it.year else -1 }
            .thenBy { it.artistKey }.thenBy { it.albumTitleKey }.thenBy { it.track }
    )
    "duracao" -> songs.sortedWith(
        compareBy<Song> { it.durationMs }.thenBy { it.titleKey }
    )
    else -> songs.sortedWith(
        compareBy<Song> { it.artistKey }.thenBy { it.albumTitleKey }
            .thenBy { it.track }.thenBy { it.titleKey }
    )
}

/** Favoritas pela data de favoritar, guardada pela chave
 *  reserva para sobreviver a troca de id. Empate, como as
 *  favoritas antigas migradas com a mesma data base, mantem a
 *  ordem em que a lista chegou, a ordem da biblioteca que a
 *  tela sempre mostrou: a ordenacao e estavel e nenhum
 *  desempate alfabetico embaralha quem ja estava la. Sem data
 *  conhecida vai para o fim nas recentes e para o comeco nas
 *  antigas, nunca some. */
internal fun sortFavorites(
    songs: List<Song>,
    sort: String,
    favoriteDates: Map<String, Long>
): List<Song> = when (sort) {
    "favoritada-recente" -> songs.sortedByDescending {
        favoriteDates[songReserveKey(it)] ?: Long.MIN_VALUE
    }
    "favoritada-antiga" -> songs.sortedBy {
        favoriteDates[songReserveKey(it)] ?: Long.MIN_VALUE
    }
    else -> sortSongs(songs, sort)
}

/** Valor mais frequente, empate pelo primeiro que aparece: genero,
 *  ano e artista de um album ou artista vem da maioria das faixas,
 *  nao da primeira, que pode ser a faixa com a tag errada. */
internal fun <T> mostFrequent(values: List<T>): T? {
    if (values.isEmpty()) return null
    val counts = LinkedHashMap<T, Int>()
    for (value in values) counts[value] = (counts[value] ?: 0) + 1
    return counts.maxByOrNull { it.value }?.key
}

internal fun songsLabel(count: Int): String =
    if (count == 1) "1 música" else "$count músicas"

internal fun albumsLabel(count: Int): String =
    if (count == 1) "1 álbum" else "$count álbuns"

/** Trocar a ordenacao volta ao topo da secao: manter o indice da
 *  ordem antiga caia no meio da lista nova, sem referencia. O
 *  guardado por secao separa troca de verdade de voltar de um
 *  album ou artista, onde a rolagem tem que ficar onde estava. */
internal object SortScrollGuard {
    private val lastSort = mutableMapOf<String, String>()
    fun changed(section: String, sort: String): Boolean {
        val previous = lastSort.put(section, sort)
        return previous != null && previous != sort
    }
}

@Composable
internal fun ScrollTopOnSortChange(section: String, sort: String, scrollToTop: suspend () -> Unit) {
    LaunchedEffect(sort) {
        if (SortScrollGuard.changed(section, sort)) scrollToTop()
    }
}

/** Representante do album: faixa do artista e do ano mais
 *  frequentes do grupo, para grade, busca e pagina mostrarem o
 *  mesmo nome mesmo com uma faixa de tag divergente. */
internal fun albumRepresentative(group: List<Song>): Song {
    val artist = mostFrequent(group.map { it.artist })
    val title = mostFrequent(group.map { it.album })
    val year = mostFrequent(group.map { it.year }.filter { it > 0 }) ?: 0
    return group.minWithOrNull(
        compareBy<Song> { if (it.album == title) 0 else 1 }
            .thenBy { if (it.artist == artist) 0 else 1 }
            .thenBy { if (it.year == year) 0 else 1 }
            .thenBy { if (it.track > 0) it.track else Int.MAX_VALUE }
            .thenBy { it.titleKey }
    ) ?: group.first()
}

internal fun sortAlbums(songs: List<Song>, sort: String): List<List<Song>> {
    // Chaves prontas uma vez por album: o comparador nao
    // normaliza nem varre o grupo a cada comparacao.
    class AlbumGroup(
        val songs: List<Song>, val representative: Song,
        val addedAt: Long, val year: Int
    )
    val groups = songs.groupBy { it.albumKey }.values.map { group ->
        val representative = albumRepresentative(group)
        AlbumGroup(
            // Representante na frente: quem le first() ve o nome
            // frequente, o resto continua na ordem das faixas.
            songs = listOf(representative) +
                group.filter { it.id != representative.id }.sortedBy { it.track },
            representative = representative,
            addedAt = group.maxOf { it.addedAt },
            year = mostFrequent(group.map { it.year }.filter { it > 0 }) ?: -1
        )
    }
    val sorted = when (sort) {
        "recentes" -> groups.sortedWith(
            compareByDescending<AlbumGroup> { it.addedAt }
                .thenBy { it.representative.artistKey }
                .thenBy { it.representative.albumTitleKey }
        )
        "titulo-za" -> groups.sortedWith(
            compareByDescending<AlbumGroup> { it.representative.albumTitleKey }
                .thenBy { it.representative.artistKey }
        )
        "artista" -> groups.sortedWith(
            compareBy<AlbumGroup> { it.representative.artistKey }
                .thenBy { it.representative.albumTitleKey }
        )
        "ano" -> groups.sortedWith(
            compareByDescending<AlbumGroup> { it.year }
                .thenBy { it.representative.artistKey }
                .thenBy { it.representative.albumTitleKey }
        )
        "faixas" -> groups.sortedWith(
            compareByDescending<AlbumGroup> { it.songs.size }
                .thenBy { it.representative.albumTitleKey }
                .thenBy { it.representative.artistKey }
        )
        else -> groups.sortedWith(
            compareBy<AlbumGroup> { it.representative.albumTitleKey }
                .thenBy { it.representative.artistKey }
        )
    }
    return sorted.map { it.songs }
}

internal fun sortArtists(songs: List<Song>, sort: String): List<Triple<String, Int, Int>> {
    // Agrupa pela chave normalizada: "Beyoncé" e "Beyonce" sao o
    // mesmo artista, com a grafia mais frequente na tela. A pagina
    // do artista filtra pela mesma chave, entao nada se perde.
    class ArtistGroup(
        val name: String, val key: String, val songs: Int,
        val albums: Int, val addedAt: Long
    )
    val groups = songs.groupBy { it.artistKey }.map { (key, list) ->
        ArtistGroup(
            name = mostFrequent(list.map { it.artist }) ?: list.first().artist,
            key = key,
            songs = list.size,
            albums = list.distinctBy { it.albumKey }.size,
            addedAt = list.maxOf { it.addedAt }
        )
    }
    val sorted = when (sort) {
        "recentes" -> groups.sortedWith(
            compareByDescending<ArtistGroup> { it.addedAt }.thenBy { it.key }
        )
        "nome-za" -> groups.sortedByDescending { it.key }
        "faixas" -> groups.sortedWith(
            compareByDescending<ArtistGroup> { it.songs }.thenBy { it.key }
        )
        "albuns" -> groups.sortedWith(
            compareByDescending<ArtistGroup> { it.albums }.thenBy { it.key }
        )
        else -> groups.sortedBy { it.key }
    }
    return sorted.map { Triple(it.name, it.songs, it.albums) }
}

/** Pilula de ordenacao no topo da secao: icone de linhas, ordem
 *  atual e seta. Discreta, no padrao das pilulas do aprovado. */
@Composable
internal fun SortPill(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.clip(RoundedCornerShape(999.dp))
            .background(ThemeState.colors.surface)
            .border(1.dp, ThemeState.colors.line, RoundedCornerShape(999.dp))
            .tap { onClick() }
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LineIcon(LineIcons.sort, ThemeState.colors.muted, Modifier.size(16.dp), 1.9f)
        Spacer(Modifier.size(8.dp))
        Text(label, color = ThemeState.colors.text, fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont, maxLines = 1)
        Spacer(Modifier.size(6.dp))
        LineIcon(LineIcons.chevronDown, ThemeState.colors.muted, Modifier.size(14.dp), 2f)
    }
}

/** Folha de ordenacao da secao, mesma folha aprovada das opcoes
 *  da musica: titulo, opcoes com o certo na atual, tocar escolhe
 *  e fecha, tocar fora ou arrastar fecha sem mudar nada. */
@Composable
internal fun SortSheet(
    title: String,
    options: List<SortOption>,
    current: String,
    onDismiss: () -> Unit,
    onPick: (String) -> Unit
) {
    BottomSheet(onDismiss) {
        SheetTitle(title)
        Spacer(Modifier.height(8.dp))
        options.forEach { option ->
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .tap(hold = true) { onPick(option.id) }
                    .padding(horizontal = 6.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(option.label, color = ThemeState.colors.text, fontSize = 15.5.sp,
                    fontWeight = if (option.id == current) FontWeight.Bold else FontWeight.SemiBold,
                    fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f))
                if (option.id == current) {
                    LineIcon(LineIcons.check, TintState.accent, Modifier.size(19.dp), 2.1f)
                }
            }
        }
    }
}

@Composable
internal fun AlbumsScreen(
    songs: List<Song>, onAlbum: (String) -> Unit,
    sort: String = "titulo-az", onSort: () -> Unit = {},
    onAlbumOptions: (String) -> Unit = {},
    // Rolagem guardada no App, para voltar do album onde estava.
    gridState: LazyGridState = rememberLazyGridState()
) {
    val albums = remember(songs, sort) { sortAlbums(songs, sort) }
    ScrollTopOnSortChange("albuns", sort) { gridState.scrollToItem(0) }
    // Grade em tela cheia rolando por baixo do cabecalho e do titulo
    // fixo: a primeira fileira nasce inteira com respiro abaixo da
    // contagem e derrete no veu longo ao rolar, sem corte seco e
    // sem o nome da aba sumir.
    ReportTopVeil(gridState)
    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = LayoutState.topPad + LayoutState.fixedBlock + 14.dp, bottom = LayoutState.bottomPad + 20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }, contentType = "ordenacao") {
            SortPill(albumSortOptions.firstOrNull { it.id == sort }?.short ?: "Título A a Z", onSort)
        }
        items(albums, key = { it.first().albumKey }, contentType = { "album" }) { albumSongs ->
            val first = albumSongs.first()
            Column(modifier = Modifier.clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)).press(onClick = { onAlbum(first.albumKey) }, onLongPress = { onAlbumOptions(first.albumKey) })) {
                SizedImage(first.albumArtUri, 540, Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(18.dp)).background(ThemeState.colors.surface2), first.album)
                Text(first.album, color = ThemeState.colors.text, fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = (-0.15).sp, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 11.dp))
                Text(
                    "${first.artist} · ${songsLabel(albumSongs.size)}",
                    color = ThemeState.colors.muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun ArtistsScreen(
    songs: List<Song>, onArtist: (String) -> Unit,
    sort: String = "nome-az", onSort: () -> Unit = {},
    onArtistOptions: (String) -> Unit = {},
    // Rolagem guardada no App, para voltar do artista onde estava.
    gridState: LazyGridState = rememberLazyGridState()
) {
    val artists = remember(songs, sort) { sortArtists(songs, sort) }
    ScrollTopOnSortChange("artistas", sort) { gridState.scrollToItem(0) }
    // Mesmo cuidado da aba Albuns: grade em tela cheia, titulo e
    // contagem fixos no cabecalho, primeira fileira inteira com
    // respiro e veu longo derretendo os cartoes ao rolar.
    ReportTopVeil(gridState)
    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = LayoutState.topPad + LayoutState.fixedBlock + 14.dp, bottom = LayoutState.bottomPad + 20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }, contentType = "ordenacao") {
            SortPill(artistSortOptions.firstOrNull { it.id == sort }?.short ?: "Nome A a Z", onSort)
        }
        items(artists, key = { normalize(it.first) }, contentType = { "artista" }) { (artist, songCount, albumCount) ->
            Column(modifier = Modifier.clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)).press(onClick = { onArtist(artist) }, onLongPress = { onArtistOptions(artist) })) {
                ArtistPhoto(
                    artist,
                    songs,
                    Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(18.dp))
                )
                Text(artist, color = ThemeState.colors.text, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, letterSpacing = (-0.19).sp, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 11.dp))
                Text(
                    "${songsLabel(songCount)} · ${albumsLabel(albumCount)}",
                    color = ThemeState.colors.muted, fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
internal fun GenresScreen(
    songs: List<Song>, onGenre: (String) -> Unit, onGenreOptions: (String) -> Unit = {},
    // Rolagem guardada no App, para voltar do genero onde estava.
    listState: LazyListState = rememberLazyListState()
) {
    // Mesmo genero com grafia ou acento diferente e um genero so,
    // com a grafia mais frequente; a pagina filtra pela chave.
    val genres = remember(songs) {
        songs.groupBy { normalize(it.genre) }.values
            .map { group ->
                (mostFrequent(group.map { it.genre }) ?: group.first().genre) to group
            }
            .sortedWith(
                compareByDescending<Pair<String, List<Song>>> { it.second.size }
                    .thenBy { normalize(it.first) }
            )
    }
    val topVeilState = listState
    ReportTopVeil(topVeilState)
    LazyColumn(
        state = topVeilState,
        modifier = Modifier.fillMaxSize(),
        // Titulo e contagem fixos no cabecalho, respiro reservado.
        contentPadding = PaddingValues(top = LayoutState.topPad + LayoutState.fixedBlock, bottom = LayoutState.bottomPad + 18.dp)
    ) {
        items(genres, key = { normalize(it.first) }, contentType = { "genero" }) { (genre, genreSongs) ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .press(onClick = { onGenre(genre) }, onLongPress = { onGenreOptions(genre) })
                    .padding(start = 10.dp, end = 12.dp, top = 8.dp, bottom = 8.dp).height(40.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(genre, color = ThemeState.colors.text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Text(
                    songsLabel(genreSongs.size),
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
internal fun extractPhotoColor(file: File): Color? = try {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    var sample = 1
    while (bounds.outWidth / (sample * 2) >= 96 &&
        bounds.outHeight / (sample * 2) >= 96
    ) sample *= 2
    val bitmap = BitmapFactory.decodeFile(
        file.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample }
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

