package com.emery.music

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.os.Handler
import android.os.SystemClock
import android.os.Looper
import android.provider.MediaStore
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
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
import androidx.compose.ui.input.pointer.PointerEventPass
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
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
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


internal enum class Tab(val label: String) {
    Inicio("Início"), Musicas("Músicas"), Albuns("Álbuns"),
    Artistas("Artistas"), Generos("Gêneros")
}

internal sealed interface Detail {
    data class Artist(val name: String) : Detail
    data class Album(val key: String) : Detail
    data class Genre(val name: String) : Detail
    data object Settings : Detail
    data object LyricSources : Detail
    data object Equalizer : Detail
    data object Favorites : Detail
    data class Playlist(val id: Long) : Detail
}

internal data class UserPlaylist(
    val id: Long,
    val name: String,
    val songIds: List<Long>,
    // Chave reserva titulo/artista/album de cada musica, na mesma
    // ordem dos ids (item 14): id muda quando o arquivo muda de
    // lugar ou o MediaStore e refeito, a chave reconhece a musica.
    val songKeys: List<String> = emptyList()
)

internal fun songReserveKey(song: Song): String = listOf(
    normalize(song.title), normalize(song.artist), normalize(song.album)
).joinToString("\u0001")

/** Chave reserva como ela era guardada antes do reparo de
 *  mojibake, com o titulo quebrado. Registro antigo de favorita,
 *  playlist, recente, fila e ajuste de letra casa por ela e
 *  passa a guardar a chave nova. */
internal fun legacySongReserveKey(song: Song): String = listOf(
    normalizeLegacy(asMojibake(song.title)),
    normalizeLegacy(asMojibake(song.artist)),
    normalizeLegacy(asMojibake(song.album))
).joinToString("\u0001")

/** So chave que aponta para uma musica so resolve reserva:
 *  homonima de verdade continua dependendo do id. A chave antiga
 *  de titulo quebrado entra no mesmo mapa, sem atropelar chave
 *  nova de outra musica. */
internal fun uniqueSongsByReserveKey(songs: List<Song>): Map<String, Song> {
    val byKey = mutableMapOf<String, MutableSet<Long>>()
    val songById = songs.associateBy { it.id }
    for (song in songs) {
        byKey.getOrPut(songReserveKey(song)) { mutableSetOf() } += song.id
        byKey.getOrPut(legacySongReserveKey(song)) { mutableSetOf() } += song.id
    }
    return byKey.filterValues { it.size == 1 }
        .mapValues { songById.getValue(it.value.first()) }
}

/** Rolagem de uma pagina da pilha de detalhes: a lista da pagina
 *  e, na pagina do artista, a fileira horizontal de albuns. */
internal class DetailScrollState {
    val list = LazyListState()
    val albumsRow = LazyListState()
}

/** Bloco pressionado e segurado: album, artista, genero ou playlist
 *  inteiros, na ordem da pagina ou da lista de onde nasceu. */
internal data class BlockTarget(
    val title: String,
    val subtitle: String,
    val previewSubtitle: String,
    val previewMeta: String,
    val circular: Boolean,
    val songs: List<Song>,
    val coverSong: Song?,
    val artistPhoto: String?,
    val showPlaylist: Boolean,
    val artistName: String?
)

internal class AppConfig {
    var theme by mutableStateOf("escuro")
    // Tema do reprodutor: "moderno" e o atual, foto do artista em
    // tela cheia, e o padrao. "classico" e o estilo Apple Music,
    // capa grande sobre fundo nas cores do album.
    var playerTheme by mutableStateOf("moderno")
    var photos by mutableStateOf(true)
    var lyrics by mutableStateOf(true)
    var contrast by mutableStateOf(false)
    var crossfadeSeconds by mutableIntStateOf(0)
    var timerMinutes by mutableIntStateOf(0)
    var timerEndOfSong by mutableStateOf(false)
    var timerEndsAt by mutableLongStateOf(0L)
    var lyricSources by mutableStateOf(Lyrics.defaultConfig())
    // Modo carro: tela sempre acesa por padrao e entrada
    // automatica pelo Bluetooth do carro desligada ate ele ligar.
    var carKeepAwake by mutableStateOf(true)
    var carBluetoothAuto by mutableStateOf(false)
    // So vale com a entrada ligada: fecha o modo carro quando o
    // som do carro desconecta.
    var carBluetoothExit by mutableStateOf(true)
}

@Composable
internal fun EmeryApp(controllerFuture: ListenableFuture<MediaController>?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var controller by remember { mutableStateOf<MediaController?>(null) }
    var songs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var tab by remember { mutableStateOf(Tab.Inicio) }
    // Pilha de navegacao de verdade: artista -> album -> artista
    // volta um degrau de cada vez, nao fecha o aplicativo.
    var detailStack by remember { mutableStateOf<List<Detail>>(emptyList()) }
    val detail: Detail? = detailStack.lastOrNull()
    // Rolagem de cada pagina da pilha, na mesma ordem dela: abrir
    // um album de dentro do artista e voltar encontra o artista
    // onde estava. Pagina nova nasce no topo e o estado morre
    // junto com ela no voltar, sem reabrir pagina velha no meio.
    var detailScrollStates by remember {
        mutableStateOf<List<DetailScrollState>>(emptyList())
    }
    fun pushDetail(d: Detail) {
        // Ir para a pagina onde ja esta nao empilha outra igual:
        // o voltar parecia nao funcionar (auditoria 30/31).
        if (detailStack.lastOrNull() == d) return
        detailScrollStates = detailScrollStates + DetailScrollState()
        detailStack = detailStack + d
    }
    fun popDetail() {
        detailScrollStates = detailScrollStates.dropLast(1)
        detailStack = detailStack.dropLast(1)
    }
    fun clearDetail() {
        detailScrollStates = emptyList()
        detailStack = emptyList()
    }
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    // Pilha guardada enquanto a busca esta aberta: fechar a busca
    // volta para a pagina de onde ela foi aberta (auditoria 30).
    var searchReturnStack by remember { mutableStateOf<List<Detail>?>(null) }
    var searchReturnScroll by remember { mutableStateOf<List<DetailScrollState>?>(null) }
    val searchFocus = remember { FocusRequester() }
    LaunchedEffect(searchOpen) {
        if (searchOpen) runCatching { searchFocus.requestFocus() }
    }
    // Rolagem de cada aba e da busca mora aqui, fora das telas:
    // abrir artista, album, genero ou playlist, trocar de aba ou
    // buscar tira a tela da composicao, e com o estado dentro
    // dela voltar caia sempre no inicio da pagina. Aqui o estado
    // sobrevive e cada lista volta exatamente onde estava.
    val homeScrollState = rememberLazyListState()
    val songsScrollState = rememberLazyListState()
    val albumsGridState = rememberLazyGridState()
    val artistsGridState = rememberLazyGridState()
    val genresScrollState = rememberLazyListState()
    val searchScrollState = rememberLazyListState()
    // Reserva para a pagina do topo da pilha, que sempre tem o
    // estado dela: so entra se a pilha e a rolagem desencontrarem.
    val fallbackScrollState = rememberLazyListState()
    val detailScrollState = detailScrollStates.lastOrNull()
    var playerOpen by remember { mutableStateOf(false) }
    var carOpen by remember { mutableStateOf(false) }
    // Sair do carro volta ao reprodutor so se ele estava aberto
    // antes de entrar; pelas Configuracoes, volta as Configuracoes.
    // A letra em si atravessa pelo retorno pendente (item 66).
    var returnToPlayerAfterCar by remember { mutableStateOf(false) }
    // Estado da galeria do reprodutor mora fora dele: minimizar e
    // voltar pelo mini na mesma musica continua a foto que estava
    // rolando, no mesmo ponto do movimento, sem voltar a primeira.
    val grooveGalleryState = remember { GrooveGalleryState() }
    var miniClosed by remember { mutableStateOf(false) }
    var playerDrag by remember { mutableStateOf(0f) }
    var lyricsOpen by remember { mutableStateOf(false) }
    val pb = remember { PlaybackState() }
    // Aviso em pilula: notice dispara, lastNotice guarda o texto
    // durante a saida, quando notice ja voltou a null.
    var notice by remember { mutableStateOf<String?>(null) }
    var lastNotice by remember { mutableStateOf("") }
    LaunchedEffect(notice) {
        if (notice != null) {
            lastNotice = notice!!
            delay(2300); notice = null
        }
    }
    LaunchedEffect(pb.currentId, pb.playing) { if (pb.playing) miniClosed = false }
    val prefs = remember { context.getSharedPreferences("emery", Context.MODE_PRIVATE) }
    var favorites by remember {
        mutableStateOf(prefs.getStringSet("favoritos", emptySet())?.mapNotNull { it.toLongOrNull() }?.toSet() ?: emptySet())
    }
    var favoriteKeys by remember {
        mutableStateOf(prefs.getStringSet("favoritos-chaves-v2", emptySet())?.toSet() ?: emptySet())
    }
    // Data de favoritar de cada musica, pela chave reserva para
    // sobreviver a troca de id igual as chaves acima. Favorita
    // antiga, de antes da data existir, ganha a data base na
    // migracao quando a biblioteca chega, sem sair das
    // Favoritas e sem embaralhar a ordem que a tela mostrava.
    var favoriteDates by remember {
        mutableStateOf<Map<String, Long>>(try {
            val obj = JSONObject(prefs.getString("favoritos-datas-v1", "{}") ?: "{}")
            obj.keys().asSequence().mapNotNull { key ->
                obj.optLong(key, 0L).takeIf { it > 0L }?.let { key to it }
            }.toMap()
        } catch (_: Exception) { emptyMap() })
    }
    fun saveFavoriteDates() {
        val obj = JSONObject()
        favoriteDates.forEach { (key, date) -> obj.put(key, date) }
        prefs.edit().putString("favoritos-datas-v1", obj.toString()).apply()
    }
    // Data da favorita recem removida, guardada so na memoria
    // durante a janela do desfazer: desfazer devolve a musica
    // com a data original, no mesmo lugar da ordem, e favoritar
    // de novo depois da janela conta como favoritar novo.
    val removedFavoriteDates = remember {
        mutableMapOf<String, Pair<Long, Long>>()
    }
    // Playlist corrompida nao apaga as outras (item 15): entrada
    // ruim e pulada uma a uma, e se nem a lista inteira abre,
    // nada e salvo por cima do que esta guardado.
    var playlistsParseFailed by remember { mutableStateOf(false) }
    var playlistsPartiallySkipped by remember { mutableStateOf(false) }
    var playlists by remember {
        mutableStateOf<List<UserPlaylist>>(try {
            val arr = JSONArray(prefs.getString("playlists-v1", "[]") ?: "[]")
            (0 until arr.length()).mapNotNull { i ->
                try {
                    val o = arr.getJSONObject(i)
                    val ids = o.optJSONArray("musicas") ?: JSONArray()
                    val keys = o.optJSONArray("chaves") ?: JSONArray()
                    UserPlaylist(
                        o.getLong("id"), o.getString("nome"),
                        (0 until ids.length()).mapNotNull { j ->
                            try { ids.getLong(j) } catch (_: Exception) { null }
                        },
                        (0 until keys.length()).map { keys.optString(it) }
                    )
                } catch (_: Exception) {
                    playlistsPartiallySkipped = true
                    null
                }
            }
        } catch (_: Exception) {
            playlistsParseFailed = true
            emptyList()
        })
    }
    var recents by remember {
        mutableStateOf<List<Long>>(prefs.getString("recentes-v1", "")?.split(",")
            ?.mapNotNull { it.toLongOrNull() } ?: emptyList())
    }
    var recentKeys by remember {
        mutableStateOf<List<String>>(try {
            val arr = JSONArray(prefs.getString("recentes-chaves-v2", "[]") ?: "[]")
            (0 until arr.length()).map { arr.optString(it) }
        } catch (_: Exception) { emptyList() })
    }
    var usingFolder by remember { mutableStateOf(prefs.getString("pasta", null) != null) }
    // Ordem de cada secao completa, guardada por secao como nas
    // referencias. Padrao e a ordem que ja existia, nada muda
    // sozinho na atualizacao. O Inicio fica fora, sempre recentes.
    var songSort by remember { mutableStateOf(prefs.getString("ordem-musicas", "artista") ?: "artista") }
    var albumSort by remember { mutableStateOf(prefs.getString("ordem-albuns", "titulo-az") ?: "titulo-az") }
    var artistSort by remember { mutableStateOf(prefs.getString("ordem-artistas", "nome-az") ?: "nome-az") }
    // Favoritas nasce pela data de favoritar, mais recentes
    // primeiro, e genero na ordem da biblioteca que a tela
    // sempre teve. As duas escolhas ficam guardadas.
    var favoriteSort by remember {
        mutableStateOf(prefs.getString("ordem-favoritas", "favoritada-recente") ?: "favoritada-recente")
    }
    var genreSort by remember {
        mutableStateOf(prefs.getString("ordem-genero", "biblioteca") ?: "biblioteca")
    }
    // Folha de ordenacao aberta: musicas, albuns, artistas,
    // favoritas ou genero. Favoritas e genero sao detalhe, nao
    // aba, por isso o nome da secao e nao a aba.
    var sortSheet by remember { mutableStateOf<String?>(null) }
    var pickerSong by remember { mutableStateOf<Song?>(null) }
    var optionsSong by remember { mutableStateOf<Song?>(null) }
    var blockOptions by remember { mutableStateOf<BlockTarget?>(null) }
    var pickerBlock by remember { mutableStateOf<BlockTarget?>(null) }
    var queueOpen by remember { mutableStateOf(false) }
    // Segurar um bloco vazio, Favoritas ou playlist sem musica,
    // avisa na pilula e nao abre menu: ao soltar o dedo o pedido
    // flutuante limpa, para o proximo toque nos tres pontinhos
    // abrir a folha aprovada e nao a previa.
    LaunchedEffect(FloatingPressState.releaseSerial) {
        if (optionsSong == null && blockOptions == null) {
            FloatingPressState.clearRequest()
        }
    }
    // Fila na ordem fisica que o reprodutor segue e fila de origem,
    // a ordem da lista de onde ela nasceu. O aleatorio embaralha a
    // fisica de verdade: o aleatorio do Media3 sorteia uma ordem e
    // comeca no meio dela, entao as musicas antes do ponto de
    // partida na ordem sorteada nunca tocavam e a fila morria na
    // ultima posicao da lista mesmo com musicas sobrando.
    var queueSongs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var queueSource by remember { mutableStateOf<List<Song>>(emptyList()) }
    // Geracao da fila (item 9): toda escolha nova anda a geracao,
    // e operacao assincrona que volta com geracao velha desiste
    // em vez de sobrescrever o que o usuario escolheu depois.
    var queueGeneration by remember { mutableIntStateOf(0) }
    var libraryGeneration by remember { mutableIntStateOf(0) }
    var syncSong by remember { mutableStateOf<Song?>(null) }
    var testSong by remember { mutableStateOf<Song?>(null) }
    var createForSong by remember { mutableStateOf<Song?>(null) }
    var createForSongs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var creatingPlaylist by remember { mutableStateOf(false) }
    var namingEqPreset by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<UserPlaylist?>(null) }
    var deleteTarget by remember { mutableStateOf<UserPlaylist?>(null) }
    fun savePlaylists() {
        // Parse falho nunca e salvo por cima (item 15): o que
        // esta guardado continua la para uma recuperacao, em vez
        // de virar lista vazia na primeira mudanca qualquer.
        if (playlistsParseFailed) return
        if (playlistsPartiallySkipped &&
            !prefs.contains("playlists-v1-reserva-corrompida")
        ) {
            // Entrada pulada fica guardada na reserva antes do
            // primeiro salvamento, nao some em silencio.
            prefs.edit().putString(
                "playlists-v1-reserva-corrompida",
                prefs.getString("playlists-v1", "[]") ?: "[]"
            ).apply()
            playlistsPartiallySkipped = false
        }
        val arr = JSONArray()
        playlists.forEach { pl ->
            arr.put(
                JSONObject().put("id", pl.id).put("nome", pl.name)
                    .put("musicas", JSONArray(pl.songIds))
                    .put(
                        "chaves",
                        JSONArray(pl.songIds.indices.map { pl.songKeys.getOrElse(it) { "" } })
                    )
            )
        }
        prefs.edit().putString("playlists-v1", arr.toString()).apply()
    }
    fun addToPlaylist(pl: UserPlaylist, song: Song) {
        if (song.id in pl.songIds || songReserveKey(song) in pl.songKeys) return
        playlists = playlists.map {
            if (it.id == pl.id) it.copy(
                songIds = it.songIds + song.id,
                songKeys = it.songIds.indices.map { index -> it.songKeys.getOrElse(index) { "" } } +
                    songReserveKey(song)
            ) else it
        }
        savePlaylists()
    }
    // Bloco inteiro na playlist: entram so as que faltam, na ordem
    // do bloco, e o retorno diz quantas entraram para o aviso.
    fun addManyToPlaylist(pl: UserPlaylist, block: List<Song>): Int {
        val missing = block.distinctBy { it.id }.filter {
            it.id !in pl.songIds && songReserveKey(it) !in pl.songKeys
        }
        if (missing.isEmpty()) return 0
        playlists = playlists.map {
            if (it.id == pl.id) it.copy(
                songIds = it.songIds + missing.map { song -> song.id },
                songKeys = it.songIds.indices.map { index -> it.songKeys.getOrElse(index) { "" } } +
                    missing.map { song -> songReserveKey(song) }
            ) else it
        }
        savePlaylists()
        return missing.size
    }

    // Voltar do Android na ordem certa: folha, letra, reprodutor,
    // busca, pagina de detalhe, aba inicial. So fecha o aplicativo
    // na tela inicial sem nada aberto.
    BackHandler(
        enabled = pickerSong != null || pickerBlock != null || optionsSong != null || blockOptions != null || queueOpen || sortSheet != null ||
            syncSong != null || testSong != null ||
            creatingPlaylist || namingEqPreset || renameTarget != null ||
            deleteTarget != null || lyricsOpen || playerOpen || carOpen || searchOpen ||
            detailStack.isNotEmpty() || tab != Tab.Inicio
    ) {
        when {
            sortSheet != null -> sortSheet = null
            syncSong != null -> syncSong = null
            testSong != null -> testSong = null
            pickerSong != null -> pickerSong = null
            pickerBlock != null -> pickerBlock = null
            optionsSong != null -> {
                optionsSong = null
                FloatingPressState.clearRequest()
            }
            blockOptions != null -> {
                blockOptions = null
                FloatingPressState.clearRequest()
            }
            queueOpen -> queueOpen = false
            namingEqPreset -> namingEqPreset = false
            creatingPlaylist -> { creatingPlaylist = false; createForSong = null; createForSongs = emptyList() }
            renameTarget != null -> renameTarget = null
            deleteTarget != null -> deleteTarget = null
            lyricsOpen -> lyricsOpen = false
            carOpen -> {
                carOpen = false
                if (returnToPlayerAfterCar) {
                    playerOpen = true; playerDrag = 0f
                }
                returnToPlayerAfterCar = false
            }
            playerOpen -> { playerOpen = false; playerDrag = 0f }
            // Pagina aberta a partir da busca volta para a busca, com o
            // texto mantido. Fechar a busca vem depois do detalhe.
            detailStack.isNotEmpty() -> popDetail()
            searchOpen -> {
                searchOpen = false; query = ""
                searchReturnStack?.let { detailStack = it }
                searchReturnScroll?.let { detailScrollStates = it }
                searchReturnStack = null; searchReturnScroll = null
            }
            tab != Tab.Inicio -> tab = Tab.Inicio
        }
    }

    // Tambem usado depois de restaurar uma copia.
    fun AppConfig.readPrefs() {
        theme = prefs.getString("tema", "escuro") ?: "escuro"
        playerTheme = prefs.getString("tema-reprodutor", "moderno") ?: "moderno"
        photos = prefs.getBoolean("fotosFundo", true)
        lyrics = prefs.getBoolean("letras", true)
        contrast = prefs.getBoolean("contrasteLetra", false)
        Eq.init(context)
        // O padrao antigo (5 s) ficava gravado em qualquer ajuste,
        // entao e desligado uma unica vez. Quem quiser religa.
        if (!prefs.getBoolean("crossfade-desligado-v1", false)) {
            val migration = prefs.edit().putBoolean("crossfade-desligado-v1", true)
            if (prefs.getInt("crossfade-segundos", 5) == 5) {
                migration.putInt("crossfade-segundos", 0)
            }
            migration.apply()
        }
        crossfadeSeconds = prefs.getInt("crossfade-segundos", 0).coerceIn(0, 10)
        timerMinutes = prefs.getInt("timer-minutos", 0)
        timerEndOfSong = prefs.getBoolean("timer-fim-musica", false)
        timerEndsAt = prefs.getLong("timer-termina-em", 0)
        lyricSources = Lyrics.loadConfig(prefs.getString("fontes-letra-v1", null))
        carKeepAwake = prefs.getBoolean("carro-tela-acesa", true)
        carBluetoothAuto = prefs.getBoolean("carro-bluetooth", false)
        carBluetoothExit = prefs.getBoolean("carro-bluetooth-sair", true)
    }
    val config = remember { AppConfig().apply { readPrefs() } }
    fun saveConfig() {
        prefs.edit()
            .putString("tema", config.theme)
            .putString("tema-reprodutor", config.playerTheme)
            .putBoolean("fotosFundo", config.photos)
            .putBoolean("letras", config.lyrics)
            .putBoolean("contrasteLetra", config.contrast)
            .putInt("crossfade-segundos", config.crossfadeSeconds.coerceIn(0, 10))
            .putInt("timer-minutos", config.timerMinutes)
            .putBoolean("timer-fim-musica", config.timerEndOfSong)
            .putLong("timer-termina-em", config.timerEndsAt)
            .putString("fontes-letra-v1", Lyrics.saveConfig(config.lyricSources))
            .putBoolean("carro-tela-acesa", config.carKeepAwake)
            .putBoolean("carro-bluetooth", config.carBluetoothAuto)
            .putBoolean("carro-bluetooth-sair", config.carBluetoothExit)
            .apply()
    }
    val systemDark = isSystemInDarkTheme()
    var themeInitialized by remember { mutableStateOf(false) }
    LaunchedEffect(config.theme, systemDark) {
        val light = config.theme == "claro" || (config.theme == "sistema" && !systemDark)
        val target = if (light) LightColors else DarkColors
        ThemeState.light = light
        if (!themeInitialized) {
            ThemeState.colors = target
            themeInitialized = true
        } else {
            // Troca de tema com transicao suave de cor, sem corte seco.
            val from = ThemeState.colors
            Animatable(0f).animateTo(1f, tween(560)) {
                ThemeState.colors = lerpColors(from, target, value)
            }
        }
    }
    // Timer de sono mora no PlaybackService, gravado nas preferencias
    // pelo saveConfig: na tela ele parava com a tela apagada.
    // Recentes tambem sao gravados no servico. A tela so escuta as
    // preferencias e reflete o que o servico gravou em segundo plano.
    DisposableEffect(prefs) {
        val listener = android.content.SharedPreferences
            .OnSharedPreferenceChangeListener { _, key ->
                when (key) {
                    "recentes-v1" -> recents =
                        prefs.getString("recentes-v1", "")?.split(",")
                            ?.mapNotNull { it.toLongOrNull() } ?: emptyList()
                    "recentes-chaves-v2" -> recentKeys = try {
                        val arr = JSONArray(
                            prefs.getString("recentes-chaves-v2", "[]") ?: "[]"
                        )
                        (0 until arr.length()).map { arr.optString(it) }
                    } catch (_: Exception) { emptyList() }
                    "timer-minutos" ->
                        config.timerMinutes = prefs.getInt("timer-minutos", 0)
                    "timer-fim-musica" ->
                        config.timerEndOfSong = prefs.getBoolean("timer-fim-musica", false)
                    "timer-termina-em" ->
                        config.timerEndsAt = prefs.getLong("timer-termina-em", 0)
                }
            }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }

    fun toggleFavorite(song: Song, announce: Boolean = false) {
        val adding = song.id !in favorites
        val key = songReserveKey(song)
        favorites = if (adding) favorites + song.id else favorites - song.id
        favoriteKeys = if (adding) {
            favoriteKeys + key
        } else {
            favoriteKeys - key
        }
        // Data de favoritar acompanha: entrar grava agora, ou a
        // data original se e o desfazer de uma remocao recem
        // feita; sair guarda a data na memoria para esse
        // desfazer e tira do guardado, favoritar depois da
        // janela e data nova.
        val now = System.currentTimeMillis()
        // Homonima de verdade, mesmo titulo, artista e album,
        // divide a chave: enquanto outra continua favorita, a
        // chave e a data dela nao saem junto com esta.
        val keyStillFavorite = songs.any {
            it.id != song.id && it.id in favorites &&
                songReserveKey(it) == key
        }
        if (!adding && keyStillFavorite) {
            favoriteKeys = favoriteKeys + key
        }
        favoriteDates = when {
            adding && keyStillFavorite && key in favoriteDates ->
                favoriteDates
            adding -> {
                val stashed = removedFavoriteDates.remove(key)
                val date = if (stashed != null && now - stashed.second <= 10_000L) {
                    stashed.first
                } else now
                favoriteDates + (key to date)
            }
            keyStillFavorite -> favoriteDates
            else -> {
                favoriteDates[key]?.let { removedFavoriteDates[key] = it to now }
                favoriteDates - key
            }
        }
        prefs.edit()
            .putStringSet("favoritos", favorites.map { it.toString() }.toSet())
            .putStringSet("favoritos-chaves-v2", favoriteKeys)
            .apply()
        saveFavoriteDates()
        // Pelo menu o coracao da linha pode nao estar na tela,
        // album e playlist nao mostram: a pilula confirma.
        if (announce) notice =
            if (adding) "Adicionada às Favoritas" else "Removida das Favoritas"
    }

    // Copia de playlists, favoritas e ajustes de letra num arquivo
    // que ele escolhe onde guardar.
    val backupSaveLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val byId = songs.associateBy { it.id }
        val data = BackupData(
            favoriteKeys = favoriteKeys +
                favorites.mapNotNull { byId[it] }.map { songReserveKey(it) },
            favoriteDates = favoriteDates,
            playlists = playlists.map { pl ->
                pl.copy(songKeys = pl.songIds.mapIndexed { index, id ->
                    byId[id]?.let { songReserveKey(it) }
                        ?: pl.songKeys.getOrElse(index) { "" }
                })
            },
            lyricOffsets = LyricOffsets.all(context),
            eqPresets = Eq.saved.map { (name, eq) -> name to eq.encode() },
            settings = backupSettings(
                mapOf<String, Any?>("eqGeral" to Eq.generalEncoded(context)) + prefs.all
            )
        )
        scope.launch {
            val saved = withContext(Dispatchers.IO) {
                try {
                    context.contentResolver.openOutputStream(uri, "wt")?.use {
                        it.write(encodeBackup(data).toByteArray())
                        true
                    } ?: false
                } catch (_: Exception) { false }
            }
            notice = if (saved) "Cópia salva" else "Não foi possível salvar a cópia"
        }
    }
    val backupOpenLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val data = withContext(Dispatchers.IO) {
                try {
                    context.contentResolver.openInputStream(uri)?.use {
                        decodeBackup(it.readBytes().decodeToString())
                    }
                } catch (_: Exception) { null }
            }
            if (data == null) {
                notice = "Esse arquivo não é uma cópia do e. music"
                return@launch
            }
            if (songs.isEmpty()) {
                notice = "Espere as músicas carregarem e tente de novo"
                return@launch
            }
            // So acrescenta: nada do que ja existe e apagado.
            // Copia antiga pode trazer a chave de titulo quebrado.
            val byKey = songs.flatMap {
                listOf(songReserveKey(it) to it, legacySongReserveKey(it) to it)
            }.groupBy({ it.first }, { it.second })
            favoriteKeys = favoriteKeys + data.favoriteKeys +
                data.favoriteKeys.flatMap { key ->
                    byKey[key].orEmpty().map { songReserveKey(it) }
                }
            favorites = favorites +
                data.favoriteKeys.flatMap { key -> byKey[key].orEmpty().map { it.id } }
            favoriteDates = data.favoriteDates.entries.flatMap { (key, date) ->
                listOf(key to date) + byKey[key].orEmpty()
                    .map { songReserveKey(it) to date }
            }.toMap() + favoriteDates
            prefs.edit()
                .putStringSet("favoritos", favorites.map { it.toString() }.toSet())
                .putStringSet("favoritos-chaves-v2", favoriteKeys)
                .apply()
            saveFavoriteDates()
            LyricOffsets.merge(context, data.lyricOffsets)
            Eq.restorePresets(data.eqPresets.map { (name, eq) -> name to EqSettings.decode(eq) })
            if (data.settings.isNotEmpty()) {
                val editor = prefs.edit()
                data.settings.forEach { (key, value) ->
                    when (value) {
                        is Boolean -> editor.putBoolean(key, value)
                        is Int -> editor.putInt(key, value)
                        is String -> editor.putString(key, value)
                    }
                }
                // Num aparelho novo a permissao do Bluetooth ainda
                // nao foi dada: a opcao volta desligada.
                if (Build.VERSION.SDK_INT >= 31 &&
                    androidx.core.content.ContextCompat.checkSelfPermission(
                        context, Manifest.permission.BLUETOOTH_CONNECT
                    ) != android.content.pm.PackageManager.PERMISSION_GRANTED
                ) {
                    editor.putBoolean("carro-bluetooth", false)
                }
                editor.apply()
                config.readPrefs()
                Eq.reload()
                songSort = prefs.getString("ordem-musicas", songSort) ?: songSort
                albumSort = prefs.getString("ordem-albuns", albumSort) ?: albumSort
                artistSort = prefs.getString("ordem-artistas", artistSort) ?: artistSort
                favoriteSort = prefs.getString("ordem-favoritas", favoriteSort) ?: favoriteSort
                genreSort = prefs.getString("ordem-genero", genreSort) ?: genreSort
            }
            if (playlistsParseFailed) {
                notice = "Favoritas restauradas. As playlists guardadas estão com erro."
            } else {
                playlists = mergePlaylists(playlists, data.playlists, songs)
                savePlaylists()
                notice = "Cópia restaurada"
            }
        }
    }

    // Quando foi a ultima leitura, e se o MediaStore avisou
    // mudanca que o modo pasta ainda nao releu.
    val libraryReadAt = remember { longArrayOf(0L) }
    val libraryDirty = remember { booleanArrayOf(false) }

    suspend fun loadLibrary(silent: Boolean = false) {
        libraryReadAt[0] = SystemClock.elapsedRealtime()
        libraryDirty[0] = false
        val generation = ++libraryGeneration
        if (!silent || songs.isEmpty()) loading = true
        val folder = prefs.getString("pasta", null)
        // Pasta vazia e pasta inacessivel sao coisas diferentes e
        // nenhuma das duas cai em silencio para todas as musicas
        // do aparelho (item 13): o modo pasta continua sendo o
        // modo pasta, com aviso do que aconteceu.
        val (loaded, folderProblem) = withContext(Dispatchers.IO) {
            if (folder == null) {
                Library.loadFromMediaStore(context) to null
            } else {
                val uri = Uri.parse(folder)
                val permitted = context.contentResolver.persistedUriPermissions
                    .any { it.uri == uri && it.isReadPermission }
                val root = if (permitted) {
                    try { DocumentFile.fromTreeUri(context, uri) }
                    catch (_: Exception) { null }
                } else null
                when {
                    !permitted || root == null || !root.exists() || !root.canRead() ->
                        emptyList<Song>() to "inacessivel"
                    else -> {
                        val fromFolder = Library.loadFromFolder(context, uri)
                        if (fromFolder.isEmpty()) {
                            emptyList<Song>() to "vazia"
                        } else {
                            fromFolder to null
                        }
                    }
                }
            }
        }
        // Leitura velha nao sobrescreve a mais nova (item 9).
        if (generation != libraryGeneration) return
        val hadSongs = songs.isNotEmpty()
        songs = loaded
        loading = false
        // Recarga silenciosa nao repete o aviso a cada volta ao
        // aplicativo; avisa quando a pasta some debaixo da
        // biblioteca que estava na tela.
        if (silent && !hadSongs) return
        when (folderProblem) {
            "inacessivel" ->
                notice = "Pasta sem acesso. Escolha a pasta de novo."
            "vazia" ->
                notice = "Nenhuma música encontrada na pasta escolhida"
        }
    }

    // Id que mudou se resolve pela chave reserva quando a
    // biblioteca chega (item 14): favoritas, playlists, recentes
    // e a fila guardada reconhecem a musica pelo titulo, artista
    // e album, e as chaves sao completadas para a proxima vez.
    // Id sem par fica guardado, nao e apagado: trocar de modo de
    // biblioteca nao pode destruir a escolha.
    LaunchedEffect(songs) {
        if (songs.isEmpty()) return@LaunchedEffect
        val byId = songs.associateBy { it.id }
        val byKey = uniqueSongsByReserveKey(songs)
        val resolvedFavorites = favorites +
            favoriteKeys.mapNotNull { byKey[it]?.id }
        val completedFavoriteKeys = favoriteKeys +
            resolvedFavorites.mapNotNull { byId[it] }.map { songReserveKey(it) }
        if (resolvedFavorites != favorites ||
            completedFavoriteKeys != favoriteKeys
        ) {
            favorites = resolvedFavorites
            favoriteKeys = completedFavoriteKeys
            prefs.edit()
                .putStringSet(
                    "favoritos", favorites.map { it.toString() }.toSet()
                )
                .putStringSet("favoritos-chaves-v2", favoriteKeys)
                .apply()
        }
        // Migracao das datas: favorita sem data, de antes dela
        // existir ou resolvida agora pela chave, ganha a mesma
        // data base, o instante da migracao. Todas empatadas,
        // a ordem estavel mantem a ordem da biblioteca que a
        // tela sempre mostrou, nada some e nada embaralha;
        // favoritar depois disso entra na frente, como deve.
        // Nada e apagado aqui: favorita fora da biblioteca
        // atual, troca de pasta, mantem a data dela guardada.
        // Data guardada na chave antiga de titulo quebrado passa
        // para a chave nova, sem perder a ordem das favoritas.
        val migratedDates = favorites.mapNotNull { byId[it] }
            .mapNotNull { song ->
                val newKey = songReserveKey(song)
                val oldDate = favoriteDates[legacySongReserveKey(song)]
                if (oldDate != null && newKey !in favoriteDates) newKey to oldDate else null
            }.toMap()
        if (migratedDates.isNotEmpty()) {
            favoriteDates = favoriteDates + migratedDates
            saveFavoriteDates()
        }
        val favoriteDateKeys = favoriteKeys +
            favorites.mapNotNull { byId[it] }.map { songReserveKey(it) }
        val missingDateKeys = favoriteDateKeys - favoriteDates.keys
        if (missingDateKeys.isNotEmpty()) {
            val base = System.currentTimeMillis()
            favoriteDates = favoriteDates +
                missingDateKeys.associateWith { base }
            saveFavoriteDates()
        }
        var playlistsChanged = false
        val resolvedPlaylists = playlists.map { pl ->
            val ids = pl.songIds.mapIndexed { index, id ->
                if (id in byId) id
                else byKey[pl.songKeys.getOrElse(index) { "" }]?.id ?: id
            }
            val keys = ids.mapIndexed { index, id ->
                byId[id]?.let { songReserveKey(it) }
                    ?: pl.songKeys.getOrElse(index) { "" }
            }
            if (ids != pl.songIds || keys != pl.songKeys) {
                playlistsChanged = true
                pl.copy(songIds = ids, songKeys = keys)
            } else pl
        }
        if (playlistsChanged) {
            playlists = resolvedPlaylists
            savePlaylists()
        }
        val resolvedRecents = recents.mapIndexed { index, id ->
            if (id in byId) id
            else byKey[recentKeys.getOrElse(index) { "" }]?.id ?: id
        }
        val completedRecentKeys = resolvedRecents.mapIndexed { index, id ->
            byId[id]?.let { songReserveKey(it) }
                ?: recentKeys.getOrElse(index) { "" }
        }
        if (resolvedRecents != recents || completedRecentKeys != recentKeys) {
            recents = resolvedRecents
            recentKeys = completedRecentKeys
            prefs.edit()
                .putString("recentes-v1", recents.joinToString(","))
                .putString(
                    "recentes-chaves-v2",
                    JSONArray(recentKeys).toString()
                )
                .apply()
        }
        // Biblioteca recarregada com o aplicativo aberto (item
        // 27): a fila viva passa a apontar para os objetos novos
        // da mesma musica, sem trocar ordem nem posicao.
        if (queueSongs.isNotEmpty()) {
            val refreshed = queueSongs.map { song ->
                byId[song.id] ?: byKey[songReserveKey(song)] ?: song
            }
            if (refreshed != queueSongs) queueSongs = refreshed
            val refreshedSource = queueSource.map { song ->
                byId[song.id] ?: byKey[songReserveKey(song)] ?: song
            }
            if (refreshedSource != queueSource) queueSource = refreshedSource
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { scope.launch { loadLibrary() } }

    val folderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            val persisted = try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
                true
            } catch (_: Exception) {
                false
            }
            if (!persisted) {
                // Sem permissao guardada a pasta nao e salva
                // (item 13): salvar era dessincronizar em silencio
                // na proxima abertura, quando o acesso sumia.
                notice = "Não foi possível guardar o acesso a essa pasta"
            } else {
                prefs.edit().putString("pasta", uri.toString()).apply()
                usingFolder = true
                scope.launch { loadLibrary() }
            }
        }
    }

    // Notificacao so no primeiro play (item 24), nao na abertura
    // junto da permissao das musicas: quem ainda nem tocou nada
    // nao precisa decidir isso. Negada uma vez, nao pede de novo
    // a cada musica.
    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}
    fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT < 33) return
        if (ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        ) return
        if (prefs.getBoolean("notificacao-pedida", false)) return
        prefs.edit().putBoolean("notificacao-pedida", true).apply()
        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    // Biblioteca muda com o aplicativo aberto (item 27): musica
    // nova no aparelho entra pelo observador do MediaStore, com
    // respiro para nao reler a cada arquivo, e voltar para o
    // aplicativo recarrega em silencio, o que cobre o modo pasta.
    DisposableEffect(Unit) {
        var reloadJob: Job? = null
        fun scheduleReload() {
            reloadJob?.cancel()
            reloadJob = scope.launch {
                delay(800)
                loadLibrary(silent = true)
            }
        }
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                if (prefs.getString("pasta", null) == null) scheduleReload()
                else libraryDirty[0] = true
            }
        }
        try {
            context.contentResolver.registerContentObserver(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, true, observer
            )
        } catch (_: Exception) {}
        var firstResume = true
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                // Reler a cada volta pesava, mais ainda no modo pasta.
                // Os dez minutos cobrem arquivo que o MediaStore
                // nao enxerga.
                val stale = SystemClock.elapsedRealtime() - libraryReadAt[0] > 600_000L
                if (firstResume) firstResume = false
                else if (libraryDirty[0] || songs.isEmpty() || stale) scheduleReload()
            }
        }
        val lifecycle = (context as? ComponentActivity)?.lifecycle
        lifecycle?.addObserver(lifecycleObserver)
        onDispose {
            reloadJob?.cancel()
            try {
                context.contentResolver.unregisterContentObserver(observer)
            } catch (_: Exception) {}
            lifecycle?.removeObserver(lifecycleObserver)
        }
    }

    LaunchedEffect(Unit) {
        val needed = mutableListOf<String>()
        val audioPermission = if (Build.VERSION.SDK_INT >= 33) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        if (ContextCompat.checkSelfPermission(context, audioPermission) != PackageManager.PERMISSION_GRANTED) {
            needed += audioPermission
        }
        // Notificacao fica para o primeiro play (item 24).
        if (needed.isNotEmpty() && prefs.getString("pasta", null) == null) {
            prefs.edit().putBoolean("permissao-pedida", true).apply()
            permissionLauncher.launch(needed.toTypedArray())
        } else {
            loadLibrary()
        }
    }

    // Tentar de novo pede a permissao de verdade. Negada em
    // definitivo, abre as configuracoes do aplicativo.
    fun retryLibrary() {
        val audioPermission = if (Build.VERSION.SDK_INT >= 33) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        val activity = context as? Activity
        when {
            ContextCompat.checkSelfPermission(context, audioPermission) ==
                PackageManager.PERMISSION_GRANTED ->
                scope.launch { loadLibrary() }
            prefs.getBoolean("permissao-pedida", false) && activity != null &&
                !activity.shouldShowRequestPermissionRationale(audioPermission) -> {
                try {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null)
                        )
                    )
                } catch (_: Exception) {}
            }
            else -> {
                prefs.edit().putBoolean("permissao-pedida", true).apply()
                permissionLauncher.launch(arrayOf(audioPermission))
            }
        }
    }

    // Volta do modo pasta para todas as musicas do aparelho.
    fun useAllSongs() {
        prefs.edit().remove("pasta").apply()
        usingFolder = false
        val audioPermission = if (Build.VERSION.SDK_INT >= 33) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        if (ContextCompat.checkSelfPermission(context, audioPermission) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            prefs.edit().putBoolean("permissao-pedida", true).apply()
            permissionLauncher.launch(arrayOf(audioPermission))
        } else {
            scope.launch { loadLibrary() }
        }
    }

    // Quem esta tocando de verdade e o controlador (item 52):
    // no comeco do crossfade a sessao ja trocou para a musica
    // nova, e editar a fila pelo indice velho removia justamente
    // a que estava tocando. Sincroniza e devolve o indice dele.
    fun syncCurrentFromController(): Int {
        val c = controller ?: return -1
        val controllerId = c.currentMediaItem?.mediaId?.toLongOrNull()
        if (controllerId != null && controllerId != pb.currentId) {
            pb.currentId = controllerId
        }
        return c.currentMediaItemIndex
    }

    // Play no fim da fila recomeca do inicio em vez de nao fazer nada.
    // O botao segue o playWhenReady, nao o isPlaying (item 17):
    // em buffering a intencao ja e tocar, e o botao mostra pausa
    // em vez de convidar a tocar de novo por cima.
    fun togglePlay() {
        val c = controller ?: return
        if (c.playWhenReady) {
            c.pause()
            pb.playing = false
        } else {
            ensureNotificationPermission()
            if (c.playbackState == Player.STATE_ENDED) c.seekTo(0, 0)
            c.play()
            pb.playing = true
        }
    }

    // Proxima e anterior manuais vao ao vizinho explicito (item
    // 39): com repetir uma, o proximo do Media3 e a mesma musica,
    // e pular nao pulava nada.
    fun nextManual() {
        val c = controller ?: return
        val index = syncCurrentFromController()
        val wasPlaying = c.playWhenReady
        val target = when {
            index in 0 until c.mediaItemCount - 1 -> index + 1
            index == c.mediaItemCount - 1 &&
                c.repeatMode == Player.REPEAT_MODE_ALL &&
                c.mediaItemCount > 1 -> 0
            else -> -1
        }
        if (target < 0) {
            // Ultima da fila sem repetir a fila: nao ha vizinha, e
            // repetir uma nao pode fingir que ha.
            if (c.repeatMode != Player.REPEAT_MODE_ONE) c.seekToNextMediaItem()
            return
        }
        c.seekTo(target, 0)
        if (wasPlaying) c.play()
        queueSongs.getOrNull(target)?.let { pb.currentId = it.id }
        miniClosed = false
    }

    fun previousManual() {
        val c = controller ?: return
        val index = syncCurrentFromController()
        val wasPlaying = c.playWhenReady
        if (c.repeatMode == Player.REPEAT_MODE_ONE && index > 0) {
            c.seekTo(index - 1, 0)
            queueSongs.getOrNull(index - 1)?.let { pb.currentId = it.id }
        } else {
            // Fora do repetir uma fica a regra aprovada do botao:
            // voltar ao inicio depois de alguns segundos.
            c.seekToPreviousMediaItem()
        }
        if (wasPlaying) c.play()
        miniClosed = false
    }

    // Anterior direta do arrasto do modo carro: volta para a
    // musica anterior mesmo com a atual ja andando, sem a regra
    // do botao de voltar ao inicio depois de alguns segundos.
    fun previousDirect(keepPaused: Boolean = false) {
        val c = controller ?: return
        val index = syncCurrentFromController()
        // No mini reprodutor quem estava pausado continua pausado.
        val resume = !keepPaused || c.playWhenReady
        when {
            index > 0 -> {
                c.seekTo(index - 1, 0)
                if (resume) c.play()
                queueSongs.getOrNull(index - 1)?.let { pb.currentId = it.id }
            }
            index == 0 && c.repeatMode == Player.REPEAT_MODE_ALL &&
                c.mediaItemCount > 1 -> {
                c.seekTo(c.mediaItemCount - 1, 0)
                if (resume) c.play()
                queueSongs.lastOrNull()?.let { pb.currentId = it.id }
            }
            else -> c.seekToPreviousMediaItem()
        }
        miniClosed = false
    }

    DisposableEffect(controllerFuture) {
        val future = controllerFuture
        val listener = object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                pb.currentId = mediaItem?.mediaId?.toLongOrNull() ?: Long.MIN_VALUE
                pb.positionMs = 0
            }
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                // pb.playing e a intencao, playWhenReady (item
                // 17): buffering nao volta o botao para play.
                if (!isPlaying) controller?.let { c ->
                    prefs.edit()
                        .putLong("retomar-posicao", c.currentPosition.coerceAtLeast(0))
                        .putLong("retomar-musica", pb.currentId)
                        .apply()
                }
            }
            override fun onPlayWhenReadyChanged(
                playWhenReady: Boolean,
                reason: Int
            ) {
                pb.playing = playWhenReady
            }
            override fun onShuffleModeEnabledChanged(enabled: Boolean) {
                // Aleatorio externo nao entra (item 67): o daqui e
                // a ordem fisica da fila.
                if (enabled) controller?.shuffleModeEnabled = false
            }
            override fun onRepeatModeChanged(mode: Int) {
                pb.repeat = mode
                prefs.edit().putInt("retomar-repetir", mode).apply()
            }
        }
        future?.addListener({
            try {
                val c = future.get()
                controller = c
                c.addListener(listener)
                pb.currentId = c.currentMediaItem?.mediaId?.toLongOrNull() ?: Long.MIN_VALUE
                pb.playing = c.playWhenReady
                pb.repeat = c.repeatMode
                if (c.shuffleModeEnabled) c.shuffleModeEnabled = false
            } catch (_: Exception) {}
        }, ContextCompat.getMainExecutor(context))
        onDispose { controller?.removeListener(listener) }
    }

    // Polling so com reproducao ou reprodutor aberto (O17):
    // pausado e com a tela nas listas, uma sincronizacao e para;
    // play de fora volta pelo listener e religa o efeito. Salvar
    // so quando algo mudou de verdade.
    val appVisible by rememberScreenActive()
    LaunchedEffect(playerOpen, carOpen, pb.playing, appVisible) {
        var lastSaveAt = SystemClock.elapsedRealtime()
        var lastSavedPosition = -1L
        var lastSavedId = Long.MIN_VALUE
        var lastSavedRepeat = -1
        var lastSavedShuffle: Boolean? = null
        while (true) {
            controller?.let {
                // No crossfade a sessao troca de reprodutor no
                // comeco do fade: a musica atual vem do controlador
                // a cada volta, para tela, letra e foto ja serem da
                // musica nova enquanto a antiga some por baixo.
                val controllerId = it.currentMediaItem?.mediaId?.toLongOrNull()
                if (controllerId != null && controllerId != pb.currentId) {
                    pb.currentId = controllerId
                }
                if (appVisible && (it.playWhenReady || playerOpen || carOpen)) {
                    val position = it.currentPosition.coerceAtLeast(0)
                    if (position != pb.positionMs) pb.positionMs = position
                    val duration = it.duration.takeIf { d -> d > 0 } ?: 0
                    if (duration != pb.durationMs) pb.durationMs = duration
                }
                // Retomar onde parou: posicao guardada a cada poucos
                // segundos e ao pausar, para fechar o app nao perder.
                if (SystemClock.elapsedRealtime() - lastSaveAt >= 5000 &&
                    pb.currentId != Long.MIN_VALUE
                ) {
                    lastSaveAt = SystemClock.elapsedRealtime()
                    val position = it.currentPosition.coerceAtLeast(0)
                    if (position != lastSavedPosition ||
                        pb.currentId != lastSavedId ||
                        pb.repeat != lastSavedRepeat ||
                        pb.shuffle != lastSavedShuffle
                    ) {
                        lastSavedPosition = position
                        lastSavedId = pb.currentId
                        lastSavedRepeat = pb.repeat
                        lastSavedShuffle = pb.shuffle
                        prefs.edit()
                            .putLong("retomar-posicao", position)
                            .putLong("retomar-musica", pb.currentId)
                            .putBoolean("retomar-aleatorio", pb.shuffle)
                            .putInt("retomar-repetir", pb.repeat)
                            .apply()
                    }
                }
            }
            if (!pb.playing && !playerOpen && !carOpen) break
            delay(
                when {
                    !appVisible -> 1000L
                    playerOpen || carOpen -> 100L
                    else -> 500L
                }
            )
        }
    }

    fun mediaItemOf(song: Song): MediaItem = MediaItem.Builder()
        .setMediaId(song.id.toString())
        .setUri(song.uri)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(song.title)
                .setArtist(song.artist)
                .setAlbumTitle(song.album)
                .setArtworkUri(song.albumArtUri)
                .build()
        )
        .build()

    fun persistQueue() {
        // Ids e chaves reserva lado a lado (item 14): restaurar
        // reconhece a fila mesmo se os ids mudaram. As listas nao
        // mudam no lugar, entao a foto de agora pode ser montada
        // em outra thread sem travar a tela em fila grande.
        val queue = queueSongs
        val source = queueSource
        prefs.edit().putBoolean("retomar-aleatorio", pb.shuffle).apply()
        val appContext = context.applicationContext
        queueSaver.execute {
            queuePrefs(appContext).edit()
                .putString("retomar-fila", queue.joinToString(",") { it.id.toString() })
                .putString(
                    "retomar-fila-chaves",
                    JSONArray(queue.map { songReserveKey(it) }).toString()
                )
                .putString("retomar-fila-origem", source.joinToString(",") { it.id.toString() })
                .putString(
                    "retomar-fila-origem-chaves",
                    JSONArray(source.map { songReserveKey(it) }).toString()
                )
                .apply()
            saveQueueItems(appContext, queue)
        }
    }

    // shuffleStart nulo e toque numa faixa: mantem o aleatorio como
    // esta. Tocar passa false, Aleatorio passa true. No aleatorio a
    // fila fisica nasce embaralhada com a musica escolhida primeiro
    // e todas as outras depois, sem repetir ate esgotar: fim
    // natural e pulo manual rodam a fila inteira, de artista, album,
    // playlist, genero e musicas, sem morrer na ultima posicao da
    // lista. Repetir fila volta ao inicio da ordem embaralhada e
    // repetir uma continua no Media3, intactos.
    fun playQueue(queue: List<Song>, start: Song, shuffleStart: Boolean? = null) {
        val c = controller ?: return
        ensureNotificationPermission()
        val generation = ++queueGeneration
        val shuffle = shuffleStart ?: pb.shuffle
        val source = queue.distinctBy { it.id }
        val physical = if (shuffle) {
            listOf(start) + source.filter { it.id != start.id }.shuffled()
        } else source
        // Montar a fila de 2.000 musicas fora da thread principal:
        // tocar numa musica travava a tela ate a fila ficar pronta.
        scope.launch {
            val items = withContext(Dispatchers.Default) { physical.map { mediaItemOf(it) } }
            // Escolha mais recente vence (item 9): montar a fila
            // grande demorava e a volta sobrescrevia o toque novo.
            if (generation != queueGeneration) return@launch
            val index = physical.indexOfFirst { it.id == start.id }.coerceAtLeast(0)
            queueSongs = physical
            queueSource = source
            pb.shuffle = shuffle
            prefs.edit()
                .putLong("retomar-musica", start.id)
                .putString("retomar-musica-chave", songReserveKey(start))
                .putLong("retomar-posicao", 0)
                .apply()
            persistQueue()
            // O aleatorio e da fila fisica, nao do Media3.
            c.shuffleModeEnabled = false
            c.setMediaItems(items, index, 0)
            c.prepare()
            c.play()
            pb.currentId = start.id
            miniClosed = false
        }
    }

    // Ligar o aleatorio embaralha so o que vem depois da atual, sem
    // mexer no historico nem interromper a musica. Desligar volta a
    // ordem de origem, com a atual na posicao dela e o resto da
    // lista depois. Fila grande reconstroi de uma vez na mesma
    // posicao, em vez de centenas de movimentos um a um.
    fun toggleShuffle() {
        val c = controller
        val generation = ++queueGeneration
        val turningOn = !pb.shuffle
        pb.shuffle = turningOn
        if (c == null || queueSongs.isEmpty()) { persistQueue(); return }
        val controllerIndex = syncCurrentFromController()
        val currentIndex = if (queueSongs.getOrNull(controllerIndex)?.id == pb.currentId) {
            controllerIndex
        } else {
            queueSongs.indexOfFirst { it.id == pb.currentId }
        }
        if (currentIndex < 0) { persistQueue(); return }
        val current = queueSongs[currentIndex]
        val newPhysical = if (turningOn) {
            queueSongs.take(currentIndex + 1) +
                queueSongs.drop(currentIndex + 1).shuffled()
        } else {
            val inQueue = queueSongs.map { it.id }.toSet()
            val restored = queueSource.filter { it.id in inQueue }
            val missing = queueSongs.filter { song -> restored.none { it.id == song.id } }
            restored + missing
        }
        val newIndex = newPhysical.indexOfFirst { it.id == current.id }
            .coerceAtLeast(0)
        if (newPhysical.map { it.id } == queueSongs.map { it.id }) {
            persistQueue(); return
        }
        val oldOrder = queueSongs.map { it.id }
        queueSongs = newPhysical
        persistQueue()
        val upcoming = newPhysical.size - currentIndex - 1
        if (upcoming in 1..120 && turningOn) {
            // Movimentos um a um nao interrompem a reproducao, com
            // posicao de cada musica pronta em vez de varrer a
            // ordem a cada movimento (O28).
            val order = oldOrder.toMutableList()
            val positions = HashMap<Long, Int>(order.size)
            order.forEachIndexed { index, id -> positions[id] = index }
            for (target in currentIndex + 1 until newPhysical.size) {
                val id = newPhysical[target].id
                val from = positions[id] ?: -1
                if (from >= 0 && from != target) {
                    c.moveMediaItem(from, target)
                    order.removeAt(from)
                    order.add(target, id)
                    for (index in minOf(from, target)..maxOf(from, target)) {
                        positions[order[index]] = index
                    }
                }
            }
        } else if (newPhysical.size > 1) {
            val wasPlaying = c.playWhenReady
            scope.launch {
                val items = withContext(Dispatchers.Default) {
                    newPhysical.map { mediaItemOf(it) }
                }
                if (generation != queueGeneration) return@launch
                // Posicao de agora, nao a de quando comecou a
                // montar: a musica andou durante a montagem.
                val position = if (c.currentMediaItem?.mediaId?.toLongOrNull() == current.id) {
                    c.currentPosition.coerceAtLeast(0)
                } else 0
                c.shuffleModeEnabled = false
                c.setMediaItems(items, newIndex, position)
                c.prepare()
                if (wasPlaying) c.play() else c.pause()
            }
        }
    }

    // Tocar a seguir e adicionar a fila, como na folha aprovada da
    // WebView e nos players de referencia: sem duplicar, a musica
    // sai de onde estava na fila e entra no lugar pedido. A origem
    // acompanha, para desligar o aleatorio nao perder a escolha.
    fun queueInsert(song: Song, next: Boolean, announce: Boolean = true) {
        queueGeneration++
        val c = controller
        if (c == null || queueSongs.isEmpty() || pb.currentId == Long.MIN_VALUE ||
            queueSongs.none { it.id == pb.currentId }
        ) {
            // Sem fila viva nao ha onde inserir: a musica comeca
            // agora e o aviso diz isso, em vez de prometer uma
            // posicao numa fila que nao existe.
            playQueue(listOf(song), song, false)
            if (announce) notice = "Tocando agora"
            return
        }
        val controllerIndex = syncCurrentFromController()
        if (song.id == pb.currentId) { notice = "Já está tocando"; return }
        val physical = queueSongs.toMutableList()
        val source = queueSource.toMutableList()
        val existing = physical.indexOfFirst { it.id == song.id }
        if (existing >= 0 && existing == controllerIndex) {
            // E a que o controlador esta tocando agora, mesmo que
            // a tela ainda nao soubesse (item 52).
            notice = "Já está tocando"
            return
        }
        if (existing >= 0) {
            c.removeMediaItem(existing)
            physical.removeAt(existing)
        }
        source.removeAll { it.id == song.id }
        val currentIndex = physical.indexOfFirst { it.id == pb.currentId }
        val insertAt = if (next) currentIndex + 1 else physical.size
        c.addMediaItem(insertAt, mediaItemOf(song))
        physical.add(insertAt, song)
        val sourceCurrent = source.indexOfFirst { it.id == pb.currentId }
        source.add(
            if (next && sourceCurrent >= 0) sourceCurrent + 1 else source.size,
            song
        )
        queueSongs = physical
        queueSource = source
        persistQueue()
        if (announce) notice = if (next) "Tocará a seguir" else "Adicionada à fila"
    }

    // Tocar a seguir e adicionar a fila com o bloco inteiro, album,
    // artista, genero ou playlist: entra na ordem do bloco, sem
    // duplicar o que ja esta na fila, a musica sai de onde estava
    // e entra com o bloco, igual a regra de uma faixa so. A atual
    // nunca entra de novo. A origem acompanha, para desligar o
    // aleatorio nao perder a escolha.
    fun queueInsertBlock(block: List<Song>, next: Boolean) {
        queueGeneration++
        val distinct = block.distinctBy { it.id }
        if (distinct.isEmpty()) return
        val c = controller
        if (c == null || queueSongs.isEmpty() || pb.currentId == Long.MIN_VALUE ||
            queueSongs.none { it.id == pb.currentId }
        ) {
            playQueue(distinct, distinct.first(), false)
            notice = "Tocando agora"
            return
        }
        val controllerIndex = syncCurrentFromController()
        val controllerId = queueSongs.getOrNull(controllerIndex)?.id
        val entering = distinct.filter { it.id != pb.currentId && it.id != controllerId }
        if (entering.isEmpty()) { notice = "Já está tocando"; return }
        val enteringIds = entering.map { it.id }.toSet()
        val physical = queueSongs.toMutableList()
        // Remover de tras para frente: os indices de quem fica nao
        // andam durante a remocao, e a atual continua a mesma.
        for (index in physical.lastIndex downTo 0) {
            if (index != controllerIndex && physical[index].id in enteringIds) {
                c.removeMediaItem(index)
                physical.removeAt(index)
            }
        }
        val source = queueSource.filter { it.id !in enteringIds }.toMutableList()
        val currentIndex = physical.indexOfFirst { it.id == pb.currentId }
        val insertAt = if (next) currentIndex + 1 else physical.size
        c.addMediaItems(insertAt, entering.map { mediaItemOf(it) })
        physical.addAll(insertAt, entering)
        val sourceCurrent = source.indexOfFirst { it.id == pb.currentId }
        source.addAll(
            if (next && sourceCurrent >= 0) sourceCurrent + 1 else source.size,
            entering
        )
        queueSongs = physical
        queueSource = source
        persistQueue()
        notice = when {
            entering.size == 1 && next -> "Tocará a seguir"
            entering.size == 1 -> "Adicionada à fila"
            next -> "${entering.size} músicas tocarão a seguir"
            else -> "${entering.size} músicas adicionadas à fila"
        }
    }

    // Alvos do pressionar e segurar, montados da biblioteca viva:
    // album na ordem das faixas, artista na ordem da pagina dele,
    // genero e playlist na ordem das telas deles.
    fun albumTarget(key: String): BlockTarget? {
        val albumSongs = songs.filter { it.albumKey == key }.sortedBy { it.track }
        val first = albumSongs.firstOrNull() ?: return null
        return BlockTarget(
            title = first.album,
            subtitle = listOf(
                first.artist,
                if (albumSongs.size == 1) "1 música" else "${albumSongs.size} músicas"
            ).joinToString(" · "),
            previewSubtitle = first.artist,
            previewMeta = listOfNotNull(
                first.year.takeIf { it > 0 }?.toString(),
                if (albumSongs.size == 1) "1 música" else "${albumSongs.size} músicas"
            ).joinToString(" · "),
            circular = false,
            songs = albumSongs,
            coverSong = first,
            artistPhoto = null,
            showPlaylist = true,
            artistName = first.artist
        )
    }
    fun artistTarget(name: String): BlockTarget? {
        val artistSongs = artistSongsOrdered(songs, name)
        if (artistSongs.isEmpty()) return null
        val albumCount = artistSongs.distinctBy { it.albumKey }.size
        val artistSubtitle = listOf(
            if (artistSongs.size == 1) "1 música" else "${artistSongs.size} músicas",
            if (albumCount == 1) "1 álbum" else "$albumCount álbuns"
        ).joinToString(" · ")
        return BlockTarget(
            title = name,
            subtitle = artistSubtitle,
            previewSubtitle = "Artista",
            previewMeta = artistSubtitle,
            circular = true,
            songs = artistSongs,
            coverSong = null,
            artistPhoto = name,
            showPlaylist = true,
            artistName = null
        )
    }
    fun genreTarget(name: String): BlockTarget? {
        // Mesma chave normalizada e mesma ordenacao da tela do
        // genero: segurar o bloco monta a fila na ordem exibida.
        val key = normalize(name)
        val genreSongs = sortSongs(
            songs.filter { normalize(it.genre) == key }, genreSort
        )
        val first = genreSongs.firstOrNull() ?: return null
        return BlockTarget(
            title = name,
            subtitle = if (genreSongs.size == 1) "1 música" else "${genreSongs.size} músicas",
            previewSubtitle = "Gênero",
            previewMeta = if (genreSongs.size == 1) "1 música" else "${genreSongs.size} músicas",
            circular = false,
            songs = genreSongs,
            coverSong = first,
            artistPhoto = null,
            showPlaylist = false,
            artistName = null
        )
    }
    fun playlistTarget(id: Long?): BlockTarget? {
        val byId = songs.associateBy { it.id }
        if (id == null) {
            // Na ordem exibida nas Favoritas, data incluida:
            // segurar o bloco toca a fila como a tela mostra.
            val favoriteSongs = sortFavorites(
                songs.filter { it.id in favorites },
                favoriteSort, favoriteDates
            )
            if (favoriteSongs.isEmpty()) {
                notice = "Nenhuma música nas Favoritas ainda"
                return null
            }
            return BlockTarget(
                title = "Favoritas",
                subtitle = if (favoriteSongs.size == 1) "1 música" else "${favoriteSongs.size} músicas",
                previewSubtitle = "Playlist",
                previewMeta = if (favoriteSongs.size == 1) "1 música" else "${favoriteSongs.size} músicas",
                circular = false,
                songs = favoriteSongs,
                coverSong = null,
                artistPhoto = null,
                showPlaylist = false,
                artistName = null
            )
        }
        val pl = playlists.firstOrNull { it.id == id } ?: return null
        val playlistSongs = pl.songIds.mapNotNull { byId[it] }
        if (playlistSongs.isEmpty()) {
            notice = "Nenhuma música em ${pl.name} ainda"
            return null
        }
        return BlockTarget(
            title = pl.name,
            subtitle = if (playlistSongs.size == 1) "1 música" else "${playlistSongs.size} músicas",
            previewSubtitle = "Playlist",
            previewMeta = if (playlistSongs.size == 1) "1 música" else "${playlistSongs.size} músicas",
            circular = false,
            songs = playlistSongs,
            coverSong = playlistSongs.first(),
            artistPhoto = null,
            showPlaylist = false,
            artistName = null
        )
    }

    fun playNow(song: Song) {
        queueGeneration++
        ensureNotificationPermission()
        val c = controller
        syncCurrentFromController()
        val index = queueSongs.indexOfFirst { it.id == song.id }
        when {
            c == null || queueSongs.isEmpty() ||
                queueSongs.none { it.id == pb.currentId } ->
                playQueue(listOf(song), song, false)
            index >= 0 -> {
                c.seekTo(index, 0)
                c.play()
                pb.currentId = song.id
                miniClosed = false
            }
            else -> {
                // Fora da fila: entra a seguir e pula para ela, a
                // fila continua depois sem ser trocada.
                queueInsert(song, next = true, announce = false)
                val inserted = queueSongs.indexOfFirst { it.id == song.id }
                if (inserted >= 0) {
                    c.seekTo(inserted, 0)
                    c.play()
                    pb.currentId = song.id
                    miniClosed = false
                }
            }
        }
    }

    fun removeFromQueue(song: Song) {
        queueGeneration++
        val c = controller ?: return
        val controllerIndex = syncCurrentFromController()
        val index = queueSongs.indexOfFirst { it.id == song.id }
        // Nunca remove a do indice do controlador (item 52): no
        // inicio do crossfade ela ja e a nova, mesmo que a folha
        // ainda marcasse a antiga como atual.
        if (index < 0 || song.id == pb.currentId || index == controllerIndex) {
            if (index == controllerIndex) notice = "Já está tocando"
            return
        }
        // Retrato exato para o desfazer: posicao na fila fisica
        // e na origem. Desfazer so vale se nada mais mexeu na
        // fila no meio, geracao igual, e a musica continua fora
        // dela; a atual pode ter virado sozinha, a ordem
        // restaurada continua a mesma de antes da remocao.
        val sourceIndex = queueSource.indexOfFirst { it.id == song.id }
        c.removeMediaItem(index)
        queueSongs = queueSongs.filter { it.id != song.id }
        queueSource = queueSource.filter { it.id != song.id }
        persistQueue()
        val generation = queueGeneration
        UndoState.show("Removida da fila") {
            val ctrl = controller
            if (ctrl == null || generation != queueGeneration ||
                queueSongs.any { it.id == song.id }
            ) {
                notice = "Não foi possível desfazer"
                return@show
            }
            queueGeneration++
            val at = index.coerceIn(0, queueSongs.size)
            ctrl.addMediaItem(at, mediaItemOf(song))
            queueSongs = queueSongs.toMutableList().apply { add(at, song) }
            if (sourceIndex >= 0) {
                queueSource = queueSource.toMutableList().apply {
                    add(sourceIndex.coerceIn(0, size), song)
                }
            }
            persistQueue()
        }
    }

    // Limpar a fila tira anteriores e proximas e mantem so a
    // atual tocando, sem interromper: o passado nao volta no
    // repetir fila e o rotulo da folha diz exatamente isso.
    // Remover as proximas primeiro mantem o indice da atual
    // parado para remover as anteriores depois, e ela cai no
    // indice zero. Repetir e aleatorio ficam como estao, com
    // uma musica so repetir fila repete a atual.
    fun clearUpcoming() {
        queueGeneration++
        val c = controller ?: return
        val controllerIndex = syncCurrentFromController()
        val currentIndex = if (controllerIndex in queueSongs.indices &&
            queueSongs[controllerIndex].id == pb.currentId
        ) {
            controllerIndex
        } else {
            queueSongs.indexOfFirst { it.id == pb.currentId }
        }
        if (currentIndex < 0 || queueSongs.size <= 1) return
        val current = queueSongs[currentIndex]
        val previous = queueSongs.take(currentIndex)
        val upcoming = queueSongs.drop(currentIndex + 1)
        val oldSource = queueSource
        if (upcoming.isNotEmpty()) {
            c.removeMediaItems(currentIndex + 1, queueSongs.size)
        }
        if (previous.isNotEmpty()) {
            c.removeMediaItems(0, currentIndex)
        }
        queueSongs = listOf(current)
        queueSource = listOf(current)
        persistQueue()
        // Desfazer devolve anteriores e proximas em volta da
        // atual sem remontar o reprodutor, a musica nao para
        // nem volta: entram os itens antes e depois dela, a
        // origem volta inteira e repetir e aleatorio nao foram
        // tocados. So vale com a fila ainda so com a atual e
        // nenhuma outra mexida no meio.
        val generation = queueGeneration
        UndoState.show("Fila limpa, mantida a atual") {
            val ctrl = controller
            if (ctrl == null || generation != queueGeneration ||
                queueSongs.map { it.id } != listOf(current.id) ||
                pb.currentId != current.id
            ) {
                notice = "Não foi possível desfazer"
                return@show
            }
            queueGeneration++
            if (previous.isNotEmpty()) {
                ctrl.addMediaItems(0, previous.map { mediaItemOf(it) })
            }
            if (upcoming.isNotEmpty()) {
                ctrl.addMediaItems(
                    previous.size + 1, upcoming.map { mediaItemOf(it) }
                )
            }
            queueSongs = previous + current + upcoming
            queueSource = oldSource
            persistQueue()
        }
    }

    fun moveInQueue(from: Int, to: Int) {
        queueGeneration++
        val c = controller ?: return
        if (from !in queueSongs.indices || to !in queueSongs.indices) return
        if (from == syncCurrentFromController()) return
        c.moveMediaItem(from, to)
        val physical = queueSongs.toMutableList()
        val song = physical.removeAt(from)
        physical.add(to, song)
        queueSongs = physical
        // A origem acompanha a reordenacao manual: sem isso,
        // desligar o aleatorio desfazia o arrasto na fila.
        val source = queueSource.toMutableList()
        val sourceFrom = source.indexOfFirst { it.id == song.id }
        if (sourceFrom >= 0) {
            source.removeAt(sourceFrom)
            source.add(to.coerceIn(0, source.size), song)
            queueSource = source
        }
        persistQueue()
    }

    // Restaurar ao reabrir: fila, musica, posicao, aleatorio e
    // repetir, com o mini player pronto para tocar, sem tocar sozinho.
    var restored by remember { mutableStateOf(false) }
    LaunchedEffect(controller, songs) {
        val c = controller ?: return@LaunchedEffect
        if (restored || songs.isEmpty()) return@LaunchedEffect
        restored = true
        val generation = queueGeneration
        val songsById = songs.associateBy { it.id }
        val songsByKey = uniqueSongsByReserveKey(songs)
        val queueStore = queuePrefs(context)
        fun savedKeys(prefKey: String): List<String> = try {
            val arr = JSONArray(queueStore.getString(prefKey, "[]") ?: "[]")
            (0 until arr.length()).map { arr.optString(it) }
        } catch (_: Exception) { emptyList() }
        fun resolveSaved(ids: List<Long>, keys: List<String>): List<Song> =
            ids.mapIndexedNotNull { index, id ->
                songsById[id] ?: songsByKey[keys.getOrElse(index) { "" }]
            }
        val sourceIds = queueStore.getString("retomar-fila-origem", null)?.split(",")
            ?.mapNotNull { it.toLongOrNull() }
        pb.shuffle = prefs.getBoolean("retomar-aleatorio", false)
        if (c.currentMediaItem != null) {
            // Servico seguiu tocando com a tela recriada: a fila vem
            // da linha do tempo do reprodutor, nao recomeca.
            val timeline = (0 until c.mediaItemCount).mapNotNull { i ->
                c.getMediaItemAt(i).mediaId.toLongOrNull()?.let { songsById[it] }
            }
            if (timeline.isNotEmpty()) {
                queueSongs = timeline
                queueSource = sourceIds?.let {
                    resolveSaved(it, savedKeys("retomar-fila-origem-chaves"))
                }?.takeIf { it.isNotEmpty() } ?: timeline
            }
            return@LaunchedEffect
        }
        val queueIds = queueStore.getString("retomar-fila", "")?.split(",")
            ?.mapNotNull { it.toLongOrNull() } ?: emptyList()
        // Indice por id: varrer a biblioteca inteira para cada id da
        // fila, dos recentes e das playlists era quadratico.
        val savedQueue = resolveSaved(queueIds, savedKeys("retomar-fila-chaves"))
        val startId = prefs.getLong("retomar-musica", Long.MIN_VALUE)
        val startKey = prefs.getString("retomar-musica-chave", "") ?: ""
        val start = savedQueue.firstOrNull { it.id == startId }
            ?: savedQueue.firstOrNull { songReserveKey(it) == startKey }
            ?: return@LaunchedEffect
        // Fila guardada antes da 0.3.39 era a ordem de origem com o
        // aleatorio do Media3: sem origem guardada e com aleatorio
        // ligado, embaralha o resto a partir da atual, para a fila
        // restaurada nao morrer na ultima posicao.
        val queue = if (sourceIds == null && pb.shuffle) {
            listOf(start) + savedQueue.filter { it.id != start.id }.shuffled()
        } else savedQueue
        val items = withContext(Dispatchers.Default) { queue.map { mediaItemOf(it) } }
        // Usuario ja escolheu outra coisa enquanto restaurava:
        // a restauracao desiste (item 9).
        if (generation != queueGeneration) return@LaunchedEffect
        c.shuffleModeEnabled = false
        c.repeatMode = prefs.getInt("retomar-repetir", Player.REPEAT_MODE_OFF)
        c.setMediaItems(
            items, queue.indexOfFirst { it.id == start.id }.coerceAtLeast(0),
            prefs.getLong("retomar-posicao", 0)
        )
        c.prepare()
        c.pause()
        queueSongs = queue
        queueSource = sourceIds?.let {
            resolveSaved(it, savedKeys("retomar-fila-origem-chaves"))
        }?.takeIf { it.isNotEmpty() } ?: savedQueue
        // Fila de antes desta versao: guarda ja os itens para o
        // servico retomar pelo fone.
        val appContext = context.applicationContext
        queueSaver.execute {
            if (!hasQueueItems(appContext)) saveQueueItems(appContext, queue)
        }
        pb.currentId = start.id
        pb.positionMs = prefs.getLong("retomar-posicao", 0)
        pb.durationMs = start.durationMs
        pb.repeat = c.repeatMode
        miniClosed = false
    }

    val currentSong = remember(songs, pb.currentId) { songs.firstOrNull { it.id == pb.currentId } }
    // Identidade local para conferir a foto do artista contra a
    // discografia da biblioteca, nao so pelo nome.
    val playerIdentity = remember(songs, currentSong?.artist) {
        currentSong?.let { artistIdentity(it.artist, songs) }
            ?: ArtistIdentity(emptyList(), emptyList(), emptyList())
    }
    // Entrar pelo Bluetooth do carro: so quando quem conecta se
    // apresenta como som de carro. Fone e caixa de som tem outra
    // classe e nao abrem o modo carro. Sem musica atual nao abre
    // tela morta. A permissao e pedida nas Configuracoes ao ligar.
    val latestCurrentSong by rememberUpdatedState(currentSong)
    DisposableEffect(config.carBluetoothAuto) {
        if (!config.carBluetoothAuto) return@DisposableEffect onDispose {}
        if (Build.VERSION.SDK_INT >= 31 &&
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.BLUETOOTH_CONNECT
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Ligado mas sem permissao, o recurso nao funciona e
            // isso e dito com o caminho, nao em silencio (item
            // 24). O receptor continua registrado: concedida a
            // permissao, ele passa a funcionar sem religar nada.
            notice = "Bluetooth do carro sem permissão. Ative em " +
                "Configurações do Android, Apps, e. music, Permissões."
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context, intent: Intent) {
                val connected = intent.action == BluetoothDevice.ACTION_ACL_CONNECTED
                if (!connected &&
                    intent.action != BluetoothDevice.ACTION_ACL_DISCONNECTED
                ) return
                val device: BluetoothDevice? = try {
                    if (Build.VERSION.SDK_INT >= 33) {
                        intent.getParcelableExtra(
                            BluetoothDevice.EXTRA_DEVICE,
                            BluetoothDevice::class.java
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    }
                } catch (_: Exception) {
                    null
                }
                val deviceClass = try {
                    device?.bluetoothClass?.deviceClass
                } catch (_: SecurityException) {
                    null
                }
                if (deviceClass != BluetoothClass.Device.AUDIO_VIDEO_CAR_AUDIO) return
                if (!connected) {
                    // Saiu do carro: volta para onde estava.
                    if (config.carBluetoothExit && carOpen) {
                        carOpen = false
                        if (returnToPlayerAfterCar) {
                            playerOpen = true; playerDrag = 0f
                        }
                        returnToPlayerAfterCar = false
                    }
                } else if (latestCurrentSong != null && !carOpen) {
                    returnToPlayerAfterCar = playerOpen
                    playerOpen = false
                    lyricsOpen = false
                    playerDrag = 0f
                    carOpen = true
                }
            }
        }
        try {
            context.registerReceiver(
                receiver,
                IntentFilter(BluetoothDevice.ACTION_ACL_CONNECTED).apply {
                    addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
                }
            )
        } catch (_: Exception) {
        }
        onDispose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: Exception) {
            }
        }
    }
    // Tocadas recentemente sao gravadas no servico, em
    // onMediaItemTransition, inclusive com a tela apagada.
    val recentSongs = remember(songs, recents) {
        val songsById = songs.associateBy { it.id }
        recents.mapNotNull { id -> songsById[id] }
    }
    // Fechar o card limpa o destaque: sem mini player, nenhuma musica
    // fica iluminada como se ainda estivesse reproduzindo.
    val highlightId = if (miniClosed) Long.MIN_VALUE else pb.currentId

    // Tinta do album tocando: extrai fora da thread principal, guarda em
    // cache por album e anima a troca de cor do app inteiro. Fechar o
    // card volta a cor aprovada, como o destaque da musica.
    val tintSong = if (miniClosed) null else currentSong
    var rawTint by remember { mutableStateOf<Color?>(null) }
    LaunchedEffect(tintSong?.albumKey) {
        rawTint = tintSong?.let { song ->
            withContext(Dispatchers.IO) { extractAlbumColor(context, song) }
        }
    }
    val targetAccent = adjustedTint(if (tintSong == null) null else rawTint, ThemeState.light, deep = false)
    val targetDeep = adjustedTint(if (tintSong == null) null else rawTint, ThemeState.light, deep = true)
    LaunchedEffect(targetAccent, targetDeep) {
        TintState.active = tintSong != null && rawTint != null
        val fromAccent = TintState.accent
        val fromDeep = TintState.deep
        Animatable(0f).animateTo(1f, tween(720)) {
            TintState.accent = lerp(fromAccent, targetAccent, value)
            TintState.deep = lerp(fromDeep, targetDeep, value)
        }
    }

    // Busca por secoes da previa aprovada: artista primeiro, para ir
    // direto a pagina dele, depois albuns e musicas. Ranking de nome
    // exato primeiro, sem acento e sem caixa. O filtro roda fora da
    // thread principal, sobre o indice pronto, esperando um instante
    // entre letras: antes cada letra filtrava a biblioteca inteira
    // dentro da composicao, junto da animacao do teclado, e travava.
    // Enquanto a letra nova nao volta, o resultado anterior fica na
    // tela, sem piscar Nada encontrado no meio da digitacao.
    val searchIndex = remember(songs) { buildSearchIndex(songs) }
    var searchData by remember { mutableStateOf(SearchData(emptyList(), emptyList(), emptyList())) }
    LaunchedEffect(searchIndex, query, searchOpen) {
        if (!searchOpen || query.isBlank()) {
            searchData = SearchData(emptyList(), emptyList(), emptyList())
        } else {
            delay(90)
            searchData = withContext(Dispatchers.Default) { buildSearch(searchIndex, query) }
        }
    }
    // Texto novo, resultados novos desde o topo: sem isto a busca
    // seguinte nascia na posicao da anterior, as vezes alem do
    // fim da lista nova. Voltar de artista ou album aberto pela
    // busca nao muda o texto, entao nao passa por aqui e a
    // posicao nos resultados fica onde estava.
    var lastSearchQuery by remember { mutableStateOf("") }
    LaunchedEffect(query) {
        if (query != lastSearchQuery) {
            lastSearchQuery = query
            if (searchScrollState.firstVisibleItemIndex > 0 ||
                searchScrollState.firstVisibleItemScrollOffset > 0
            ) {
                searchScrollState.scrollToItem(0)
            }
        }
    }
    val totalDuration = remember(songs) { formatTotalDuration(songs.sumOf { it.durationMs }) }
    val sortedSongs = remember(songs, songSort) { sortSongs(songs, songSort) }
    // Titulo e contagem fixos de cada aba, desenhados no cabecalho
    // acima do veu. Busca, configuracoes e detalhes com voltar
    // proprio nao tem titulo fixo: o comportamento deles nao muda.
    val albumCount = remember(songs) { songs.distinctBy { it.albumKey }.size }
    val artistCount = remember(songs) { songs.distinctBy { it.artist }.size }
    val genreCount = remember(songs) { songs.distinctBy { it.genre }.size }
    val fixedTitle: FixedTabTitle? = when {
        loading || songs.isEmpty() || searchOpen -> null
        detail is Detail.Favorites ->
            FixedTabTitle("Favoritas", songsLabel(songs.count { it.id in favorites }))
        detail != null -> null
        else -> when (tab) {
            Tab.Inicio -> FixedTabTitle(
                when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
                    in 0..5 -> "Boa madrugada"
                    in 6..11 -> "Bom dia"
                    in 12..17 -> "Boa tarde"
                    else -> "Boa noite"
                }, null, greeting = true
            )
            Tab.Musicas -> FixedTabTitle("Músicas", "${songs.size} músicas · $totalDuration")
            Tab.Albuns -> FixedTabTitle("Álbuns", "$albumCount álbuns")
            Tab.Artistas -> FixedTabTitle("Artistas", "$artistCount artistas")
            Tab.Generos -> FixedTabTitle("Gêneros", "$genreCount gêneros · ${songs.size} músicas")
        }
    }

    // Previa flutuante aberta: o fundo desfoca e encolhe de leve,
    // como na previa aprovada, e a barra de baixo apaga e desce.
    // Abaixo do Android 12 o desfoque nao existe e fica so o veu
    // escuro da previa, como ja acontece nas letras e na foto.
    // Fechando ja conta como fechado para o fundo: o blur, a escala
    // e a barra voltam nos mesmos 200ms da saida do cartao, junto
    // com ele, sem atraso depois que ele some. A entrada continua
    // como aprovada, 450ms no fundo e 350ms na barra.
    val floatingOpen = FloatingPressState.requested &&
        !FloatingPressState.closing &&
        (optionsSong != null || blockOptions != null)
    val backdropBlur by animateFloatAsState(
        if (floatingOpen) 20f else 0f,
        tween(if (floatingOpen) 450 else 200), label = "flutuante-fundo"
    )
    val backdropScale by animateFloatAsState(
        if (floatingOpen) 0.965f else 1f,
        tween(if (floatingOpen) 450 else 200), label = "flutuante-escala"
    )
    val dockAlpha by animateFloatAsState(
        if (floatingOpen) 0.35f else 1f,
        tween(if (floatingOpen) 350 else 200), label = "flutuante-barra"
    )
    val dockOffset by animateFloatAsState(
        if (floatingOpen) 8f else 0f,
        tween(if (floatingOpen) 450 else 200), label = "flutuante-barra-desce"
    )

    Box(
        modifier = Modifier.fillMaxSize().background(ThemeState.colors.bg)
            // Observa o dedo na passagem inicial, sem consumir
            // nada: e a posicao que destaca a opcao da previa
            // flutuante enquanto o dedo arrasta depois de segurar.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull {
                            it.id == FloatingPressState.pointerId
                        } ?: event.changes.firstOrNull { it.pressed }
                            ?: event.changes.firstOrNull()
                        if (change != null) {
                            FloatingPressState.observePointer(
                                change.id, change.position
                            )
                        }
                    }
                }
            }
    ) {
        // Brilho tingido no topo, como na previa aprovada. Uma camada so:
        // duas radiais em tela cheia custavam desenho a cada rolagem.
        Box(modifier = Modifier.fillMaxWidth().height(420.dp)) {
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.radialGradient(
                        colors = listOf(TintState.deep.copy(alpha = if (ThemeState.light) 0.30f else 0.46f), Color.Transparent),
                        center = Offset(980f, -60f), radius = 780f
                    )
                )
            )
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.radialGradient(
                        colors = listOf(TintState.accent.copy(alpha = if (ThemeState.light) 0.16f else 0.22f), Color.Transparent),
                        center = Offset(40f, -90f), radius = 640f
                    )
                )
            )
        }
        // Veu da cor do album descendo pela tela, sem competir com o texto.
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to TintState.deep.copy(alpha = if (ThemeState.light) 0.10f else 0.16f),
                    0.42f to TintState.deep.copy(alpha = if (ThemeState.light) 0.04f else 0.06f),
                    0.75f to Color.Transparent
                )
            )
        )
        // Conteudo rola por baixo do cabecalho e da barra, como no aprovado.
        val screenKey = "${tab.name}|${detail?.toString() ?: ""}|$searchOpen"
        val screenEnter = remember(screenKey) { Animatable(0f) }
        LaunchedEffect(screenKey) {
            screenEnter.animateTo(1f, spring(dampingRatio = 0.86f, stiffness = 300f))
        }
        // Respiro do topo: o conteudo comeca abaixo do cabecalho com
        // margem harmonica, sem colar o titulo no logotipo. Embaixo, o
        // respiro acompanha o mini player: sem card, o conteudo flui
        // ate a barra, sem faixa vazia onde o card ficava.
        val topPad by animateDpAsState(
            targetValue = when {
                detail is Detail.Artist || detail is Detail.Album -> 0.dp
                searchOpen -> 156.dp
                else -> 104.dp
            },
            animationSpec = spring(dampingRatio = 0.9f, stiffness = 320f), label = "respiro-topo"
        )
        val bottomPad by animateDpAsState(
            targetValue = if (currentSong != null && !miniClosed) 156.dp else 82.dp,
            animationSpec = spring(dampingRatio = 0.9f, stiffness = 320f), label = "respiro-base"
        )
        val fixedBlock by animateDpAsState(
            targetValue = when {
                fixedTitle == null -> 0.dp
                fixedTitle.greeting -> FixedGreetingBlock
                else -> FixedTitleBlock
            },
            animationSpec = spring(dampingRatio = 0.9f, stiffness = 320f), label = "respiro-titulo"
        )
        LayoutState.topPad = topPad
        LayoutState.bottomPad = bottomPad
        LayoutState.fixedBlock = fixedBlock
        // Sem padding no conteiner: padding recortava a lista com corte
        // seco em cima e embaixo, e sobrava faixa branca acima da barra.
        // Agora o conteudo rola por baixo do cabecalho e da barra, com
        // respiro dentro das listas e desvanecimento nas bordas.
        Box(
            modifier = Modifier.fillMaxSize().graphicsLayer {
                alpha = screenEnter.value
                translationY = (1f - screenEnter.value) * 26f
                scaleX = backdropScale
                scaleY = backdropScale
                renderEffect = if (backdropBlur > 0.05f &&
                    Build.VERSION.SDK_INT >= 31
                ) {
                    BlurEffect(
                        backdropBlur * density, backdropBlur * density,
                        TileMode.Clamp
                    )
                } else null
            }
        ) {
            when {
                loading -> LoadingScreen()
                songs.isEmpty() -> EmptyLibrary(
                    onRetry = { retryLibrary() },
                    onFolder = { folderLauncher.launch(null) }
                )
                detail is Detail.Settings -> SettingsScreen(
                        config = config,
                        onChanged = { saveConfig() },
                    onBack = { popDetail() },
                    onFolder = { folderLauncher.launch(null) },
                    usingFolder = usingFolder,
                    onUseAll = { useAllSongs() },
                    songCount = songs.size,
                    onLyricSources = { pushDetail(Detail.LyricSources) },
                    onEqualizer = { pushDetail(Detail.Equalizer) },
                    onBackup = { backupSaveLauncher.launch("emery-music-copia.json") },
                    onRestore = { backupOpenLauncher.launch(arrayOf("*/*")) },
                    onCarMode = {
                        if (currentSong == null) {
                            notice = "Toque uma música para abrir o modo carro"
                        } else {
                            returnToPlayerAfterCar = playerOpen
                            playerOpen = false
                            lyricsOpen = false
                            playerDrag = 0f
                            carOpen = true
                        }
                    },
                    listState = detailScrollState?.list ?: fallbackScrollState
                )
                detail is Detail.Equalizer -> EqualizerScreen(
                    onSavePreset = { namingEqPreset = true },
                    onBack = { popDetail() },
                    listState = detailScrollState?.list ?: fallbackScrollState
                )
                detail is Detail.LyricSources -> LyricSourcesScreen(
                    config = config,
                    onChanged = { saveConfig() },
                    onBack = { popDetail() },
                    listState = detailScrollState?.list ?: fallbackScrollState
                )
                detail is Detail.Favorites -> {
                    // Ordem exibida e ordem da fila, a mesma lista
                    // ordenada alimenta a tela e o tocar.
                    val favoriteSongs = sortFavorites(
                        songs.filter { it.id in favorites },
                        favoriteSort, favoriteDates
                    )
                    SongList(
                        title = "Favoritas",
                        subtitle = "${favorites.size} músicas",
                        songs = favoriteSongs,
                        currentId = highlightId,
                        favorites = favorites,
                        onFavorite = { toggleFavorite(it) },
                        onPlay = { song -> playQueue(favoriteSongs, song) },
                        onMore = { optionsSong = it },
                        sortLabel = favoriteSortOptions
                            .firstOrNull { it.id == favoriteSort }?.short
                            ?: "Favoritadas",
                        onSort = { sortSheet = "favoritas" },
                        sortSection = "favoritas",
                        listState = detailScrollState?.list ?: fallbackScrollState
                    )
                }
                detail is Detail.Playlist -> {
                    val pl = playlists.firstOrNull { it.id == (detail as Detail.Playlist).id }
                    if (pl == null) {
                        LaunchedEffect(Unit) { popDetail() }
                    } else {
                        PlaylistScreen(
                            playlist = pl,
                            songs = songs,
                            currentId = highlightId,
                            onBack = { popDetail() },
                            onPlay = { queue, song, sh -> playQueue(queue, song, sh) },
                            onMore = { optionsSong = it },
                            onRemove = { song ->
                                playlists = playlists.map {
                                    if (it.id == pl.id) {
                                        val index = it.songIds.indexOf(song.id)
                                        it.copy(
                                            songIds = it.songIds - song.id,
                                            songKeys = it.songKeys.filterIndexed { i, _ ->
                                                i != index
                                            }
                                        )
                                    } else it
                                }
                                savePlaylists()
                            },
                            onReorder = { orderedIds ->
                                // A ordem nova encaixa nos lugares
                                // das musicas exibidas: quem esta
                                // fora da biblioteca, ou esperando
                                // o desfazer da remocao, fica no
                                // lugar dela, e a chave reserva
                                // acompanha cada id.
                                playlists = playlists.map {
                                    if (it.id == pl.id) {
                                        val displayed = orderedIds.toSet()
                                        val queue = orderedIds.iterator()
                                        val ids = it.songIds.map { id ->
                                            if (id in displayed && queue.hasNext()) {
                                                queue.next()
                                            } else id
                                        }
                                        val keyById = it.songIds.indices
                                            .associate { index ->
                                                it.songIds[index] to
                                                    it.songKeys.getOrElse(index) { "" }
                                            }
                                        val byId = songs.associateBy { song -> song.id }
                                        it.copy(
                                            songIds = ids,
                                            songKeys = ids.map { id ->
                                                keyById[id]?.takeIf { key ->
                                                    key.isNotEmpty()
                                                } ?: byId[id]?.let { song ->
                                                    songReserveKey(song)
                                                } ?: ""
                                            }
                                        )
                                    } else it
                                }
                                savePlaylists()
                            },
                            onRename = { renameTarget = pl },
                            onDelete = { deleteTarget = pl },
                            listState = detailScrollState?.list ?: fallbackScrollState
                        )
                    }
                }
                detail is Detail.Artist -> ArtistScreen(
                    name = (detail as Detail.Artist).name,
                    songs = songs,
                    currentId = highlightId,
                    favorites = favorites,
                    onFavorite = { toggleFavorite(it) },
                    onBack = { popDetail() },
                    onPlay = { queue, song, sh -> playQueue(queue, song, sh) },
                    onAlbum = { pushDetail(Detail.Album(it)) },
                    onMore = { optionsSong = it },
                    onAlbumOptions = { blockOptions = albumTarget(it) },
                    listState = detailScrollState?.list ?: fallbackScrollState,
                    albumsRowState = detailScrollState?.albumsRow ?: fallbackScrollState
                )
                detail is Detail.Album -> AlbumScreen(
                    albumKey = (detail as Detail.Album).key,
                    songs = songs,
                    currentId = highlightId,
                    onBack = { popDetail() },
                    onPlay = { queue, song, sh -> playQueue(queue, song, sh) },
                    onArtist = { pushDetail(Detail.Artist(it)) },
                    onMore = { optionsSong = it },
                    favorites = favorites,
                    onFavorite = { toggleFavorite(it) },
                    onArtistOptions = { blockOptions = artistTarget(it) },
                    listState = detailScrollState?.list ?: fallbackScrollState
                )
                detail is Detail.Genre -> GenreScreen(
                    name = (detail as Detail.Genre).name,
                    songs = songs,
                    currentId = highlightId,
                    favorites = favorites,
                    onFavorite = { toggleFavorite(it) },
                    onBack = { popDetail() },
                    onPlay = { queue, song, sh -> playQueue(queue, song, sh) },
                    onMore = { optionsSong = it },
                    sort = genreSort,
                    onSort = { sortSheet = "genero" },
                    listState = detailScrollState?.list ?: fallbackScrollState
                )
                searchOpen -> SearchScreen(
                    query = query,
                    data = searchData,
                    songs = songs,
                    currentId = highlightId,
                    favorites = favorites,
                    onFavorite = { toggleFavorite(it) },
                    onArtist = { pushDetail(Detail.Artist(it)) },
                    onAlbum = { pushDetail(Detail.Album(it)) },
                    onPlay = { song -> playQueue(searchData.songs, song) },
                    onMore = { optionsSong = it },
                    onArtistOptions = { blockOptions = artistTarget(it) },
                    onAlbumOptions = { blockOptions = albumTarget(it) },
                    listState = searchScrollState,
                    playlists = playlists,
                    onPlaylist = { pushDetail(Detail.Playlist(it)) },
                    onPlaylistOptions = { blockOptions = playlistTarget(it) }
                )
                else -> when (tab) {
                    Tab.Inicio -> HomeScreen(
                        songs = songs,
                        favorites = favorites,
                        currentId = highlightId,
                        onPlay = { queue, song, sh -> playQueue(queue, song, sh) },
                        onAlbum = { pushDetail(Detail.Album(it)) },
                        onArtist = { pushDetail(Detail.Artist(it)) },
                        onFavorite = { toggleFavorite(it) },
                        onSeeAll = { target ->
                            // Ver todas abre na mesma ordem da secao do
                            // Inicio, sem gravar por cima da preferencia
                            // guardada da aba (auditoria 57).
                            when (target) {
                                Tab.Musicas -> songSort = "recentes"
                                Tab.Albuns -> albumSort = "faixas"
                                Tab.Artistas -> artistSort = "faixas"
                                else -> {}
                            }
                            tab = target
                        },
                        onFavorites = { pushDetail(Detail.Favorites) },
                        recents = recentSongs,
                        playlists = playlists,
                        onPlaylist = { pushDetail(Detail.Playlist(it)) },
                        onNewPlaylist = { createForSong = null; createForSongs = emptyList(); creatingPlaylist = true },
                        onMore = { optionsSong = it },
                        onAlbumOptions = { blockOptions = albumTarget(it) },
                        onArtistOptions = { blockOptions = artistTarget(it) },
                        onPlaylistOptions = { blockOptions = playlistTarget(it) },
                        listState = homeScrollState
                    )
                    Tab.Musicas -> SongList(
                        title = "Músicas",
                        subtitle = "${songs.size} músicas · $totalDuration",
                        songs = sortedSongs,
                        currentId = highlightId,
                        favorites = favorites,
                        onFavorite = { toggleFavorite(it) },
                        onPlay = { song -> playQueue(sortedSongs, song) },
                        onPlayAll = { playQueue(sortedSongs, sortedSongs.first(), false) },
                        onShuffle = { playQueue(sortedSongs, sortedSongs.random(), true) },
                        onMore = { optionsSong = it },
                        sortLabel = songSortOptions.firstOrNull { it.id == songSort }?.short ?: "Artista",
                        onSort = { sortSheet = "musicas" },
                        listState = songsScrollState
                    )
                    Tab.Albuns -> AlbumsScreen(
                        songs, { pushDetail(Detail.Album(it)) },
                        sort = albumSort, onSort = { sortSheet = "albuns" },
                        onAlbumOptions = { blockOptions = albumTarget(it) },
                        gridState = albumsGridState
                    )
                    Tab.Artistas -> ArtistsScreen(
                        songs, { pushDetail(Detail.Artist(it)) },
                        sort = artistSort, onSort = { sortSheet = "artistas" },
                        onArtistOptions = { blockOptions = artistTarget(it) },
                        gridState = artistsGridState
                    )
                    Tab.Generos -> GenresScreen(
                        songs,
                        onGenre = { pushDetail(Detail.Genre(it)) },
                        onGenreOptions = { blockOptions = genreTarget(it) },
                        listState = genresScrollState
                    )
                }
            }
        }
        if (detail !is Detail.Artist && detail !is Detail.Album) {
            // Veu unico do topo, nos dois temas: quase opaco so na zona
            // da marca e desvanecendo logo abaixo do cabecalho. A cauda
            // longa anterior descia 72dp alem do respiro e apagava o
            // titulo recem-nascido, Boa noite e os titulos das abas,
            // mesmo sem rolar. Agora o titulo nasce legivel e so
            // desvanece quando rola por baixo do cabecalho.
            val scrimBase = lerp(
                ThemeState.colors.bg, TintState.deep,
                if (ThemeState.light) 0.10f else 0.18f
            )
            Box(
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth()
                    .height(topPad + 16.dp)
                    .then(if (backdropBlur > 0.05f) Modifier.blur(backdropBlur.dp) else Modifier)
                    .background(
                        Brush.verticalGradient(
                            0f to scrimBase.copy(alpha = 0.98f),
                            0.66f to scrimBase.copy(alpha = 0.96f),
                            0.78f to scrimBase.copy(alpha = 0.66f),
                            0.88f to scrimBase.copy(alpha = 0.26f),
                            0.96f to scrimBase.copy(alpha = 0.05f),
                            1f to Color.Transparent
                        )
                    )
            )
            // Veu do topo, so materializa ao rolar: em repouso nao
            // existe e a primeira fileira nasce inteira.
            if (LayoutState.topVeil > 0f) {
                val veilAlpha = LayoutState.topVeil
                // Com titulo fixo, o veu fica opaco so ate logo
                // abaixo do titulo e da contagem e derrete numa
                // cauda curta de 40dp, terminando perto da frase:
                // a cauda longa anterior descia ate 320dp e lavava
                // os cartoes bem abaixo do titulo. A saudacao do
                // Inicio nao tem contagem, entao o veu dela e 43dp
                // mais curto, a diferenca exata dos blocos fixos.
                // Sem titulo fixo, o veu de 250dp da previa aprovada
                // fica como estava.
                val veilHeight = when {
                    fixedTitle == null -> 250.dp
                    fixedTitle.greeting -> 184.dp
                    else -> 227.dp
                }
                val veilStops = if (fixedTitle != null) {
                    val h = veilHeight.value
                    val tail = 40f
                    arrayOf(
                        0f to scrimBase.copy(alpha = veilAlpha),
                        (h - tail) / h to scrimBase.copy(alpha = 0.98f * veilAlpha),
                        (h - tail * 0.8f) / h to scrimBase.copy(alpha = 0.90f * veilAlpha),
                        (h - tail * 0.6f) / h to scrimBase.copy(alpha = 0.72f * veilAlpha),
                        (h - tail * 0.4f) / h to scrimBase.copy(alpha = 0.48f * veilAlpha),
                        (h - tail * 0.2f) / h to scrimBase.copy(alpha = 0.22f * veilAlpha),
                        (h - tail * 0.07f) / h to scrimBase.copy(alpha = 0.07f * veilAlpha),
                        1f to Color.Transparent
                    )
                } else arrayOf(
                    0f to scrimBase.copy(alpha = veilAlpha),
                    0.52f to scrimBase.copy(alpha = 0.98f * veilAlpha),
                    0.64f to scrimBase.copy(alpha = 0.88f * veilAlpha),
                    0.77f to scrimBase.copy(alpha = 0.58f * veilAlpha),
                    0.89f to scrimBase.copy(alpha = 0.28f * veilAlpha),
                    1f to Color.Transparent
                )
                Box(
                    modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth()
                        .height(veilHeight)
                        .then(if (backdropBlur > 0.05f) Modifier.blur(backdropBlur.dp) else Modifier)
                        .background(Brush.verticalGradient(*veilStops))
                )
            }
            Column(
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth()
                    .then(if (backdropBlur > 0.05f) Modifier.blur(backdropBlur.dp) else Modifier)
            ) {
                Header(
                    searchOpen = searchOpen,
                    settingsOpen = detail is Detail.Settings,
                    onSearch = {
                        if (!searchOpen) {
                            searchReturnStack = detailStack
                            searchReturnScroll = detailScrollStates
                            clearDetail()
                            searchOpen = true
                        } else {
                            searchOpen = false
                            query = ""
                            searchReturnStack?.let { detailStack = it }
                            searchReturnScroll?.let { detailScrollStates = it }
                            searchReturnStack = null
                            searchReturnScroll = null
                        }
                    },
                    onSettings = { searchOpen = false; query = ""; pushDetail(Detail.Settings) }
                )
                AnimatedVisibility(
                    visible = searchOpen,
                    enter = fadeIn(spring(dampingRatio = 0.9f, stiffness = 320f)) +
                        slideInVertically(spring(dampingRatio = 0.86f, stiffness = 320f)) { -it / 3 },
                    exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { -it / 3 }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 14.dp)
                            .height(54.dp).clip(RoundedCornerShape(16.dp))
                            .background(ThemeState.colors.surface)
                            .border(
                                1.dp,
                                if (query.isNotEmpty()) TintState.accent.copy(alpha = 0.65f) else ThemeState.colors.line,
                                RoundedCornerShape(16.dp)
                            )
                            .padding(start = 16.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LineIcon(LineIcons.search, ThemeState.colors.muted, Modifier.size(20.dp), 1.9f)
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = TextStyle(color = ThemeState.colors.text, fontSize = 16.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont),
                            cursorBrush = SolidColor(TintState.accent),
                            modifier = Modifier.weight(1f).padding(start = 11.dp).focusRequester(searchFocus),
                            decorationBox = { inner ->
                                if (query.isEmpty()) Text("Músicas, álbuns e artistas", color = ThemeState.colors.faint, fontSize = 16.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont)
                                inner()
                            }
                        )
                        if (query.isNotEmpty()) {
                            Box(
                                modifier = Modifier.size(38.dp).clip(CircleShape)
                                    .background(ThemeState.colors.surface2)
                                    .tap { query = "" },
                                contentAlignment = Alignment.Center
                            ) { LineIcon(LineIcons.close, ThemeState.colors.muted, Modifier.size(16.dp), 2.2f) }
                        }
                    }
                }
                // Titulo da aba e contagem fixos, acima do veu: ficam
                // ao rolar, os cartoes derretem por baixo. Largura so
                // do texto e toque consumido nele, para nao abrir o
                // cartao escondido atras do titulo; arrastar fora do
                // texto continua rolando a lista por baixo.
                AnimatedVisibility(
                    visible = fixedTitle != null,
                    enter = fadeIn(spring(dampingRatio = 0.9f, stiffness = 320f)) +
                        slideInVertically(spring(dampingRatio = 0.86f, stiffness = 320f)) { -it / 3 },
                    exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { -it / 3 }
                ) {
                    val ft = fixedTitle
                    if (ft != null) Column(
                        modifier = Modifier
                            .padding(
                                start = 20.dp, end = 20.dp,
                                top = if (ft.greeting) 10.dp else 12.dp,
                                bottom = if (ft.greeting) 0.dp else 6.dp
                            )
                            .pointerInput(Unit) { detectTapGestures { } }
                    ) {
                        Text(
                            ft.title, color = ThemeState.colors.text,
                            fontSize = if (ft.greeting) 32.sp else 38.sp,
                            lineHeight = if (ft.greeting) 39.sp else 46.sp,
                            letterSpacing = if (ft.greeting) (-0.96).sp else (-1.14).sp,
                            fontWeight = FontWeight.ExtraLight, fontFamily = EmeryFont,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        if (ft.subtitle != null) Text(
                            ft.subtitle, color = ThemeState.colors.muted,
                            fontSize = 14.sp, lineHeight = 20.sp,
                            fontWeight = FontWeight.Medium, fontFamily = EmeryFont,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
        // Desvanecimento da base: o conteudo some suave sob o mini
        // player e a barra, sem corte seco nem faixa branca vazia.
        val baseBase = lerp(
            ThemeState.colors.bg, TintState.deep,
            if (ThemeState.light) 0.08f else 0.14f
        )
        Box(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .height(bottomPad + 72.dp)
                .then(if (backdropBlur > 0.05f) Modifier.blur(backdropBlur.dp) else Modifier)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.38f to baseBase.copy(alpha = 0.42f),
                        0.62f to baseBase.copy(alpha = 0.78f),
                        0.82f to baseBase.copy(alpha = 0.96f),
                        1f to baseBase
                    )
                )
        )
        val screenHeightPx = with(LocalDensity.current) {
            LocalConfiguration.current.screenHeightDp.dp.toPx()
        }
        val playerFraction = (playerDrag / screenHeightPx).coerceIn(0f, 1f)
        Column(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .graphicsLayer {
                    val playerAlpha = if (playerOpen) {
                        (playerFraction * 2.4f).coerceIn(0f, 1f)
                    } else 1f
                    alpha = dockAlpha * playerAlpha
                    translationY = dockOffset * density + if (playerOpen) {
                        (1f - playerAlpha) * 46f
                    } else 0f
                    renderEffect = if (backdropBlur > 0.05f &&
                        Build.VERSION.SDK_INT >= 31
                    ) {
                        BlurEffect(
                            backdropBlur * density, backdropBlur * density,
                            TileMode.Clamp
                        )
                    } else null
                }
        ) {
            AnimatedVisibility(
                visible = currentSong != null && !miniClosed && !carOpen && (!playerOpen || playerDrag > 0f),
                enter = fadeIn(spring(dampingRatio = 0.9f, stiffness = 320f)) +
                    slideInVertically(spring(dampingRatio = 0.82f, stiffness = 320f)) { it / 2 },
                exit = fadeOut(tween(220)) + slideOutVertically(tween(220)) { it / 2 }
            ) {
                if (currentSong != null) Box {
                    // Vizinhas na ordem da fila, as mesmas que o
                    // arrasto do mini reprodutor vai tocar.
                    val at = queueSongs.indexOfFirst { it.id == currentSong.id }
                    val loops = pb.repeat == Player.REPEAT_MODE_ALL && queueSongs.size > 1
                    val before = if (at < 0) null else queueSongs.getOrNull(at - 1)
                        ?: queueSongs.lastOrNull().takeIf { loops }
                    val after = if (at < 0) null else queueSongs.getOrNull(at + 1)
                        ?: queueSongs.firstOrNull().takeIf { loops }
                    MiniPlayer(
                        song = currentSong,
                        pb = pb,
                        onToggle = { togglePlay() },
                        onNext = { nextManual() },
                        onPrevious = { previousManual() },
                        onOpen = { playerOpen = true },
                        onDismiss = { controller?.pause(); miniClosed = true },
                        previousSong = before,
                        nextSong = after,
                        onSwipePrevious = { previousDirect(keepPaused = true) }
                    )
                }
            }
            BottomBar(tab = tab, detailOpen = detail != null) { item ->
                tab = item; clearDetail(); searchOpen = false; query = ""
            }
        }

        if (playerOpen && currentSong != null) {
            val playerScrim by animateFloatAsState(
                targetValue = if (playerDrag > 0f) (1f - playerFraction * 1.5f).coerceIn(0f, 1f) else 1f,
                animationSpec = tween(320), label = "veu-reprodutor"
            )
            Box(
                modifier = Modifier.fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.38f * playerScrim))
            )
            PlayerScreen(
                song = currentSong,
                identity = playerIdentity,
                pb = pb,
                showPhotos = config.photos,
                classicTheme = config.playerTheme == "classico",
                lyricsEnabled = config.lyrics,
                contrast = config.contrast,
                favorite = currentSong.id in favorites,
                lyricsOpen = lyricsOpen,
                queueOpen = queueOpen,
                grooveState = grooveGalleryState,
                onClose = { playerOpen = false; lyricsOpen = false; playerDrag = 0f },
                onToggle = { togglePlay() },
                onNext = { nextManual() },
                onPrevious = { previousManual() },
                onSeek = { controller?.seekTo(it) },
                onShuffle = { toggleShuffle() },
                onQueue = { queueOpen = true },
                onRepeat = {
                    controller?.repeatMode = when (pb.repeat) {
                        Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                        Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                        else -> Player.REPEAT_MODE_OFF
                    }
                },
                onFavorite = { toggleFavorite(currentSong) },
                onMore = { optionsSong = currentSong },
                onLyrics = { lyricsOpen = !lyricsOpen },
                onArtist = { playerOpen = false; lyricsOpen = false; pushDetail(Detail.Artist(currentSong.artist)) },
                onAlbum = { playerOpen = false; lyricsOpen = false; pushDetail(Detail.Album(currentSong.albumKey)) },
                onDragChange = { playerDrag = it }
            )
        }
        if (carOpen && currentSong != null) {
            CarModeScreen(
                song = currentSong,
                identity = playerIdentity,
                pb = pb,
                queue = queueSongs,
                showPhotos = config.photos,
                lyricsEnabled = config.lyrics,
                contrast = config.contrast,
                favorite = currentSong.id in favorites,
                keepAwake = config.carKeepAwake,
                grooveState = grooveGalleryState,
                onExit = {
                    carOpen = false
                    if (returnToPlayerAfterCar) {
                        playerOpen = true; playerDrag = 0f
                    }
                    returnToPlayerAfterCar = false
                },
                onToggle = { togglePlay() },
                onNext = { nextManual() },
                onPreviousDirect = { previousDirect() },
                onSeek = { controller?.seekTo(it) },
                onShuffle = { toggleShuffle() },
                onRepeat = {
                    controller?.repeatMode = when (pb.repeat) {
                        Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                        Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                        else -> Player.REPEAT_MODE_OFF
                    }
                },
                onFavorite = { toggleFavorite(currentSong) },
                onJump = { song -> playNow(song) }
            )
        }
        val sorting = sortSheet
        if (sorting != null) {
            SortSheet(
                title = when (sorting) {
                    "albuns" -> "Ordenar álbuns"
                    "artistas" -> "Ordenar artistas"
                    "favoritas" -> "Ordenar Favoritas"
                    "genero" -> "Ordenar gênero"
                    else -> "Ordenar músicas"
                },
                options = when (sorting) {
                    "albuns" -> albumSortOptions
                    "artistas" -> artistSortOptions
                    "favoritas" -> favoriteSortOptions
                    "genero" -> genreSortOptions
                    else -> songSortOptions
                },
                current = when (sorting) {
                    "albuns" -> albumSort
                    "artistas" -> artistSort
                    "favoritas" -> favoriteSort
                    "genero" -> genreSort
                    else -> songSort
                },
                onDismiss = { sortSheet = null },
                onPick = { picked ->
                    when (sorting) {
                        "albuns" -> {
                            albumSort = picked
                            prefs.edit().putString("ordem-albuns", picked).apply()
                        }
                        "artistas" -> {
                            artistSort = picked
                            prefs.edit().putString("ordem-artistas", picked).apply()
                        }
                        "favoritas" -> {
                            favoriteSort = picked
                            prefs.edit().putString("ordem-favoritas", picked).apply()
                        }
                        "genero" -> {
                            genreSort = picked
                            prefs.edit().putString("ordem-genero", picked).apply()
                        }
                        else -> {
                            songSort = picked
                            prefs.edit().putString("ordem-musicas", picked).apply()
                        }
                    }
                    sortSheet = null
                }
            )
        }
        // Menu completo da musica, por cima de tudo inclusive do
        // reprodutor. Segurar abre a previa flutuante estilo Apple,
        // com arrastar e soltar sobre a opcao executando; os tres
        // pontinhos continuam abrindo a folha aprovada. As acoes
        // sao as mesmas nos dois desenhos.
        val optSong = optionsSong
        if (optSong != null) {
            val favorite = optSong.id in favorites
            val playNowAction = { optionsSong = null; playNow(optSong) }
            val playNextAction = { optionsSong = null; queueInsert(optSong, next = true) }
            val addToQueueAction = { optionsSong = null; queueInsert(optSong, next = false) }
            val playlistAction = { optionsSong = null; pickerSong = optSong }
            val favoriteAction = {
                optionsSong = null
                toggleFavorite(optSong, announce = true)
            }
            val albumAction = {
                optionsSong = null
                playerOpen = false; lyricsOpen = false; playerDrag = 0f
                if ((detail as? Detail.Album)?.key != optSong.albumKey) {
                    pushDetail(Detail.Album(optSong.albumKey))
                }
            }
            val artistAction = {
                optionsSong = null
                playerOpen = false; lyricsOpen = false; playerDrag = 0f
                if ((detail as? Detail.Artist)?.name != optSong.artist) {
                    pushDetail(Detail.Artist(optSong.artist))
                }
            }
            val shareAction = {
                optionsSong = null
                try {
                    // Compartilha o arquivo de audio de verdade, nao
                    // texto: tipo do proprio arquivo, URI no
                    // EXTRA_STREAM e permissao de leitura concedida
                    // ao app escolhido, tambem pelo ClipData para a
                    // concessao atravessar a folha do sistema. Vale
                    // para MediaStore e para o modo pasta, os dois
                    // guardam a musica como URI de conteudo.
                    val mime = context.contentResolver.getType(optSong.uri)
                        ?.takeIf { it.startsWith("audio/") } ?: "audio/*"
                    val label = "${optSong.title}, ${optSong.artist}"
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = mime
                        putExtra(Intent.EXTRA_STREAM, optSong.uri)
                        putExtra(Intent.EXTRA_TITLE, label)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        clipData = ClipData.newUri(
                            context.contentResolver, label, optSong.uri
                        )
                    }
                    context.startActivity(
                        Intent.createChooser(send, null).apply {
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                    )
                } catch (_: Exception) {
                    notice = "Não foi possível compartilhar"
                }
            }
            if (FloatingPressState.requested) {
                FloatingOptionsOverlay(
                    preview = FloatingPreview(
                        title = optSong.title,
                        subtitle = optSong.artist,
                        meta = "${optSong.album} · ${formatDuration(optSong.durationMs)}",
                        image = { modifier ->
                            SizedImage(
                                optSong.albumArtUri, 480,
                                modifier.background(ThemeState.colors.surface2),
                                optSong.title
                            )
                        }
                    ),
                    actions = listOf(
                        FloatingMenuAction(LineIcons.playNow, "Tocar agora", playNowAction),
                        FloatingMenuAction(LineIcons.listPlay, "Tocar a seguir", playNextAction),
                        FloatingMenuAction(LineIcons.queueAdd, "Adicionar à fila", addToQueueAction),
                        FloatingMenuAction(LineIcons.plus, "Adicionar à playlist", playlistAction),
                        FloatingMenuAction(
                            if (favorite) LineIcons.heartFill else LineIcons.heart,
                            if (favorite) "Remover das Favoritas" else "Adicionar às Favoritas",
                            {
                                // Desfavoritar pelo menu flutuante
                                // tem o mesmo desfazer da folha
                                // normal e do coracao da linha,
                                // com a data original de volta.
                                val wasFavorite = favorite
                                favoriteAction()
                                if (wasFavorite) {
                                    UndoState.show("Removida das Favoritas") {
                                        favoriteAction()
                                    }
                                }
                            }
                        ),
                        FloatingMenuAction(LineIcons.album, "Ir para o álbum", albumAction),
                        FloatingMenuAction(LineIcons.person, "Ir para o artista", artistAction),
                        FloatingMenuAction(LineIcons.share, "Compartilhar", shareAction)
                    ),
                    onDismiss = { optionsSong = null }
                )
            } else {
                SongOptionsSheet(
                    song = optSong,
                    favorite = favorite,
                    onDismiss = { optionsSong = null },
                    onPlayNow = playNowAction,
                    onPlayNext = playNextAction,
                    onAddToQueue = addToQueueAction,
                    onPlaylist = playlistAction,
                    onFavorite = favoriteAction,
                    onAlbum = albumAction,
                    onArtist = artistAction,
                    onShare = shareAction,
                    onCarMode = if (playerOpen && optSong.id == pb.currentId) ({
                        optionsSong = null
                        returnToPlayerAfterCar = true
                        playerOpen = false
                        lyricsOpen = false
                        playerDrag = 0f
                        carOpen = true
                    }) else null,
                    onLyricSync = if (optSong.id == pb.currentId && config.lyrics) ({
                        optionsSong = null
                        syncSong = optSong
                    }) else null,
                    onTestLyrics = if (optSong.id == pb.currentId && config.lyrics) ({
                        optionsSong = null
                        testSong = optSong
                    }) else null
                )
            }
        }

        testSong?.let { song ->
            LyricTestSheet(song) { testSong = null }
        }

        syncSong?.let { song ->
            LyricSyncSheet(song) { syncSong = null }
        }

        // Bloco pressionado e segurado, album, artista, genero ou
        // playlist, na previa flutuante por cima de tudo. Tocar e
        // aleatorio montam a fila do bloco inteiro; a seguir e fila
        // entram sem duplicar. A folha aprovada continua como
        // reserva se o pedido nao veio do segurar.
        val block = blockOptions
        if (block != null) {
            val playBlock = {
                blockOptions = null
                playQueue(block.songs, block.songs.first(), false)
            }
            val shuffleBlock = {
                blockOptions = null
                playQueue(block.songs, block.songs.random(), true)
            }
            val playNextBlock = {
                blockOptions = null
                queueInsertBlock(block.songs, next = true)
            }
            val addToQueueBlock = {
                blockOptions = null
                queueInsertBlock(block.songs, next = false)
            }
            val playlistBlock = if (block.showPlaylist) ({
                blockOptions = null
                pickerBlock = block
            }) else null
            val artistBlock = block.artistName?.let { artist ->
                {
                    blockOptions = null
                    if ((detail as? Detail.Artist)?.name != artist) {
                        pushDetail(Detail.Artist(artist))
                    }
                }
            }
            if (FloatingPressState.requested) {
                FloatingOptionsOverlay(
                    preview = FloatingPreview(
                        title = block.title,
                        subtitle = block.previewSubtitle,
                        meta = block.previewMeta,
                        circular = block.circular,
                        image = { modifier ->
                            BlockHeaderImage(
                                block, songs, modifier, iconSize = 44.dp
                            )
                        }
                    ),
                    actions = buildList {
                        add(FloatingMenuAction(LineIcons.playNow, "Tocar", playBlock))
                        add(FloatingMenuAction(LineIcons.shuffle, "Aleatório", shuffleBlock))
                        add(FloatingMenuAction(LineIcons.listPlay, "Tocar a seguir", playNextBlock))
                        add(FloatingMenuAction(LineIcons.queueAdd, "Adicionar à fila", addToQueueBlock))
                        if (playlistBlock != null) {
                            add(FloatingMenuAction(LineIcons.plus, "Adicionar à playlist", playlistBlock))
                        }
                        if (artistBlock != null) {
                            add(FloatingMenuAction(LineIcons.person, "Ir para o artista", artistBlock))
                        }
                    },
                    onDismiss = { blockOptions = null }
                )
            } else {
                BlockOptionsSheet(
                    title = block.title,
                    subtitle = block.subtitle,
                    headerImage = { BlockHeaderImage(block, songs) },
                    onDismiss = { blockOptions = null },
                    onPlay = playBlock,
                    onShuffle = shuffleBlock,
                    onPlayNext = playNextBlock,
                    onAddToQueue = addToQueueBlock,
                    onPlaylist = playlistBlock,
                    onArtist = artistBlock
                )
            }
        }
        val pickingBlock = pickerBlock
        if (pickingBlock != null) {
            BlockPlaylistPickerSheet(
                title = pickingBlock.title,
                subtitle = pickingBlock.subtitle,
                headerImage = { BlockHeaderImage(pickingBlock, songs) },
                songIds = pickingBlock.songs.map { it.id },
                playlists = playlists,
                existingIds = songs.mapTo(HashSet()) { it.id },
                onDismiss = { pickerBlock = null },
                onNew = {
                    createForSong = null
                    createForSongs = pickingBlock.songs
                    pickerBlock = null
                    creatingPlaylist = true
                },
                onPick = { pl ->
                    val added = addManyToPlaylist(pl, pickingBlock.songs)
                    notice = when {
                        added == 0 -> "Já estão em ${pl.name}"
                        added == 1 -> "1 música adicionada a ${pl.name}"
                        else -> "$added músicas adicionadas a ${pl.name}"
                    }
                    pickerBlock = null
                }
            )
        }
        if (queueOpen) {
            QueueSheet(
                queue = queueSongs,
                currentId = pb.currentId,
                repeatMode = pb.repeat,
                shuffle = pb.shuffle,
                onShuffle = { toggleShuffle() },
                onRepeat = {
                    controller?.repeatMode = when (pb.repeat) {
                        Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                        Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                        else -> Player.REPEAT_MODE_OFF
                    }
                },
                onDismiss = { queueOpen = false },
                onJump = { song -> playNow(song) },
                onRemove = { removeFromQueue(it) },
                onClear = { clearUpcoming() },
                onMove = { from, to -> moveInQueue(from, to) }
            )
        }
        // Folha de playlist por cima de tudo, no desenho do aprovado,
        // nada de dialogo generico do sistema.
        val sheetSong = pickerSong
        if (sheetSong != null) {
            PlaylistPickerSheet(
                song = sheetSong,
                playlists = playlists,
                existingIds = songs.mapTo(HashSet()) { it.id },
                onDismiss = { pickerSong = null },
                onNew = { createForSong = sheetSong; createForSongs = emptyList(); pickerSong = null; creatingPlaylist = true },
                onPick = { pl ->
                    notice = if (sheetSong.id in pl.songIds) "Já está em ${pl.name}"
                        else "Adicionada a ${pl.name}"
                    addToPlaylist(pl, sheetSong); pickerSong = null
                }
            )
        }
        if (namingEqPreset) {
            PlaylistNameSheet(
                title = "Salvar predefinição",
                initial = "",
                existing = EQ_PRESETS.map { it.first } + EQ_CUSTOM + Eq.saved.map { it.first },
                confirmLabel = "Salvar",
                what = "predefinição",
                onDismiss = { namingEqPreset = false },
                onConfirm = { name ->
                    Eq.savePreset(name)
                    namingEqPreset = false
                    notice = "Predefinição salva"
                }
            )
        }
        if (creatingPlaylist) {
            PlaylistNameSheet(
                title = "Nova playlist",
                initial = "",
                existing = playlists.map { it.name },
                confirmLabel = "Criar",
                onDismiss = {
                    creatingPlaylist = false
                    createForSong = null
                    createForSongs = emptyList()
                },
                onConfirm = { name ->
                    val initialSongs = createForSong?.let { listOf(it) }
                        ?: createForSongs
                    val pl = UserPlaylist(
                        System.currentTimeMillis(), name,
                        initialSongs.map { it.id },
                        initialSongs.map { songReserveKey(it) }
                    )
                    playlists = playlists + pl
                    savePlaylists()
                    notice = when {
                        createForSong != null -> "Adicionada a $name"
                        createForSongs.size == 1 -> "1 música adicionada a $name"
                        createForSongs.isNotEmpty() ->
                            "${createForSongs.size} músicas adicionadas a $name"
                        else -> "Playlist $name criada"
                    }
                    creatingPlaylist = false
                    createForSong = null
                    createForSongs = emptyList()
                }
            )
        }
        val renaming = renameTarget
        if (renaming != null) {
            PlaylistNameSheet(
                title = "Renomear playlist",
                initial = renaming.name,
                existing = playlists.filter { it.id != renaming.id }.map { it.name },
                confirmLabel = "Salvar",
                onDismiss = { renameTarget = null },
                onConfirm = { name ->
                    playlists = playlists.map { if (it.id == renaming.id) it.copy(name = name) else it }
                    savePlaylists()
                    renameTarget = null
                }
            )
        }
        AnimatedVisibility(
            visible = notice != null,
            enter = fadeIn(tween(300)) +
                slideInVertically(spring(dampingRatio = 0.82f, stiffness = 340f)) { it / 2 },
            exit = fadeOut(tween(240)) + slideOutVertically(tween(240)) { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter)
                .padding(bottom = if (playerOpen || carOpen) 118.dp else bottomPad + 14.dp)
        ) {
            Row(
                modifier = Modifier.clip(RoundedCornerShape(999.dp))
                    .background(Color(0xEB16191F))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LineIcon(LineIcons.check, TintState.accent, Modifier.size(17.dp), 2.2f)
                Text(
                    lastNotice, color = Color.White, fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont,
                    modifier = Modifier.padding(start = 9.dp)
                )
            }
        }
        val deleting = deleteTarget
        if (deleting != null) {
            PlaylistDeleteSheet(
                playlist = deleting,
                onDismiss = { deleteTarget = null },
                onConfirm = {
                    playlists = playlists.filter { it.id != deleting.id }
                    savePlaylists()
                    deleteTarget = null
                    popDetail()
                }
            )
        }
    }
}

