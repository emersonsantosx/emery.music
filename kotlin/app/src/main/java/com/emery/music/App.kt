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
    data object Favorites : Detail
    data class Playlist(val id: Long) : Detail
}

internal data class UserPlaylist(val id: Long, val name: String, val songIds: List<Long>)

internal class AppConfig {
    var theme by mutableStateOf("escuro")
    var photos by mutableStateOf(true)
    var lyrics by mutableStateOf(true)
    var contrast by mutableStateOf(false)
    var eqPreset by mutableStateOf("Plano")
    var eqBands by mutableStateOf(listOf(0, 0, 0, 0, 0))
    var timerMinutes by mutableIntStateOf(0)
    var timerEndOfSong by mutableStateOf(false)
    var timerEndsAt by mutableLongStateOf(0L)
    var lyricSources by mutableStateOf(Lyrics.defaultConfig())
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
    fun pushDetail(d: Detail) { detailStack = detailStack + d }
    fun popDetail() { detailStack = detailStack.dropLast(1) }
    fun clearDetail() { detailStack = emptyList() }
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var playerOpen by remember { mutableStateOf(false) }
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

    var playlists by remember {
        mutableStateOf<List<UserPlaylist>>(try {
            val arr = JSONArray(prefs.getString("playlists-v1", "[]") ?: "[]")
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val ids = o.optJSONArray("musicas") ?: JSONArray()
                UserPlaylist(o.getLong("id"), o.getString("nome"),
                    (0 until ids.length()).map { ids.getLong(it) })
            }
        } catch (_: Exception) { emptyList() })
    }
    var recents by remember {
        mutableStateOf<List<Long>>(prefs.getString("recentes-v1", "")?.split(",")
            ?.mapNotNull { it.toLongOrNull() } ?: emptyList())
    }
    var usingFolder by remember { mutableStateOf(prefs.getString("pasta", null) != null) }
    // Ordem de cada secao completa, guardada por secao como nas
    // referencias. Padrao e a ordem que ja existia, nada muda
    // sozinho na atualizacao. O Inicio fica fora, sempre recentes.
    var songSort by remember { mutableStateOf(prefs.getString("ordem-musicas", "artista") ?: "artista") }
    var albumSort by remember { mutableStateOf(prefs.getString("ordem-albuns", "titulo-az") ?: "titulo-az") }
    var artistSort by remember { mutableStateOf(prefs.getString("ordem-artistas", "nome-az") ?: "nome-az") }
    var sortSheet by remember { mutableStateOf<Tab?>(null) }
    var pickerSong by remember { mutableStateOf<Song?>(null) }
    var optionsSong by remember { mutableStateOf<Song?>(null) }
    var queueOpen by remember { mutableStateOf(false) }
    // Fila na ordem fisica que o reprodutor segue e fila de origem,
    // a ordem da lista de onde ela nasceu. O aleatorio embaralha a
    // fisica de verdade: o aleatorio do Media3 sorteia uma ordem e
    // comeca no meio dela, entao as musicas antes do ponto de
    // partida na ordem sorteada nunca tocavam e a fila morria na
    // ultima posicao da lista mesmo com musicas sobrando.
    var queueSongs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var queueSource by remember { mutableStateOf<List<Song>>(emptyList()) }
    var createForSong by remember { mutableStateOf<Song?>(null) }
    var creatingPlaylist by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<UserPlaylist?>(null) }
    var deleteTarget by remember { mutableStateOf<UserPlaylist?>(null) }
    fun savePlaylists() {
        val arr = JSONArray()
        playlists.forEach { pl ->
            arr.put(JSONObject().put("id", pl.id).put("nome", pl.name)
                .put("musicas", JSONArray(pl.songIds)))
        }
        prefs.edit().putString("playlists-v1", arr.toString()).apply()
    }
    fun addToPlaylist(pl: UserPlaylist, song: Song) {
        if (song.id in pl.songIds) return
        playlists = playlists.map { if (it.id == pl.id) it.copy(songIds = it.songIds + song.id) else it }
        savePlaylists()
    }

    // Voltar do Android na ordem certa: folha, letra, reprodutor,
    // busca, pagina de detalhe, aba inicial. So fecha o aplicativo
    // na tela inicial sem nada aberto.
    BackHandler(
        enabled = pickerSong != null || optionsSong != null || queueOpen || sortSheet != null ||
            creatingPlaylist || renameTarget != null ||
            deleteTarget != null || lyricsOpen || playerOpen || searchOpen ||
            detailStack.isNotEmpty() || tab != Tab.Inicio
    ) {
        when {
            sortSheet != null -> sortSheet = null
            pickerSong != null -> pickerSong = null
            optionsSong != null -> optionsSong = null
            queueOpen -> queueOpen = false
            creatingPlaylist -> { creatingPlaylist = false; createForSong = null }
            renameTarget != null -> renameTarget = null
            deleteTarget != null -> deleteTarget = null
            lyricsOpen -> lyricsOpen = false
            playerOpen -> { playerOpen = false; playerDrag = 0f }
            // Pagina aberta a partir da busca volta para a busca, com o
            // texto mantido. Fechar a busca vem depois do detalhe.
            detailStack.isNotEmpty() -> popDetail()
            searchOpen -> { searchOpen = false; query = "" }
            tab != Tab.Inicio -> tab = Tab.Inicio
        }
    }

    val config = remember {
        AppConfig().apply {
            theme = prefs.getString("tema", "escuro") ?: "escuro"
            photos = prefs.getBoolean("fotosFundo", true)
            lyrics = prefs.getBoolean("letras", true)
            contrast = prefs.getBoolean("contrasteLetra", false)
            eqPreset = prefs.getString("eqPreset", "Plano") ?: "Plano"
            eqBands = (prefs.getString("eqBandas", null)?.split(",")?.mapNotNull { it.toIntOrNull() }
                ?.takeIf { it.size == 5 }) ?: listOf(0, 0, 0, 0, 0)
            // Padrao antigo gravado sem o usuario mexer vira Plano
            // uma vez. Depois disso a escolha dele fica.
            if (!prefs.getBoolean("eq-padrao-plano-v1", false)) {
                if (eqPreset == "Personalizado" && eqBands == listOf(4, 2, 0, 1, 3)) {
                    eqPreset = "Plano"
                    eqBands = listOf(0, 0, 0, 0, 0)
                    prefs.edit().putString("eqPreset", eqPreset)
                        .putString("eqBandas", eqBands.joinToString(",")).apply()
                }
                prefs.edit().putBoolean("eq-padrao-plano-v1", true).apply()
            }
            timerMinutes = prefs.getInt("timer-minutos", 0)
            timerEndOfSong = prefs.getBoolean("timer-fim-musica", false)
            timerEndsAt = prefs.getLong("timer-termina-em", 0)
            lyricSources = Lyrics.loadConfig(prefs.getString("fontes-letra-v1", null))
        }
    }
    fun saveConfig() {
        prefs.edit()
            .putString("tema", config.theme)
            .putBoolean("fotosFundo", config.photos)
            .putBoolean("letras", config.lyrics)
            .putBoolean("contrasteLetra", config.contrast)
            .putString("eqPreset", config.eqPreset)
            .putString("eqBandas", config.eqBands.joinToString(","))
            .putInt("timer-minutos", config.timerMinutes)
            .putBoolean("timer-fim-musica", config.timerEndOfSong)
            .putLong("timer-termina-em", config.timerEndsAt)
            .putString("fontes-letra-v1", Lyrics.saveConfig(config.lyricSources))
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

    fun toggleFavorite(song: Song) {
        favorites = if (song.id in favorites) favorites - song.id else favorites + song.id
        prefs.edit().putStringSet("favoritos", favorites.map { it.toString() }.toSet()).apply()
    }

    suspend fun loadLibrary() {
        loading = true
        val folder = prefs.getString("pasta", null)
        val loaded = withContext(Dispatchers.IO) {
            if (folder != null) {
                val fromFolder = Library.loadFromFolder(context, Uri.parse(folder))
                if (fromFolder.isNotEmpty()) fromFolder else Library.loadFromMediaStore(context)
            } else {
                Library.loadFromMediaStore(context)
            }
        }
        songs = loaded
        loading = false
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { scope.launch { loadLibrary() } }

    val folderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            prefs.edit().putString("pasta", uri.toString()).apply()
            usingFolder = true
            scope.launch { loadLibrary() }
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
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            needed += Manifest.permission.POST_NOTIFICATIONS
        }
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

    // Play no fim da fila recomeca do inicio em vez de nao fazer nada.
    fun togglePlay() {
        val c = controller ?: return
        if (pb.playing) {
            c.pause()
        } else {
            if (c.playbackState == Player.STATE_ENDED) c.seekTo(0, 0)
            c.play()
        }
    }

    DisposableEffect(controllerFuture) {
        val future = controllerFuture
        val listener = object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                pb.currentId = mediaItem?.mediaId?.toLongOrNull() ?: Long.MIN_VALUE
                pb.positionMs = 0
            }
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                pb.playing = isPlaying
                if (!isPlaying) controller?.let { c ->
                    prefs.edit()
                        .putLong("retomar-posicao", c.currentPosition.coerceAtLeast(0))
                        .putLong("retomar-musica", pb.currentId)
                        .apply()
                }
            }
            override fun onRepeatModeChanged(mode: Int) { pb.repeat = mode }
        }
        future?.addListener({
            try {
                val c = future.get()
                controller = c
                c.addListener(listener)
                pb.currentId = c.currentMediaItem?.mediaId?.toLongOrNull() ?: Long.MIN_VALUE
                pb.playing = c.isPlaying
                pb.repeat = c.repeatMode
            } catch (_: Exception) {}
        }, ContextCompat.getMainExecutor(context))
        onDispose { controller?.removeListener(listener) }
    }

    LaunchedEffect(playerOpen) {
        var ticks = 0
        while (true) {
            controller?.let {
                if (it.isPlaying || playerOpen) {
                    pb.positionMs = it.currentPosition.coerceAtLeast(0)
                    pb.durationMs = it.duration.takeIf { d -> d > 0 } ?: 0
                }
                // Retomar onde parou: posicao guardada a cada poucos
                // segundos e ao pausar, para fechar o app nao perder.
                if (++ticks % 10 == 0 && pb.currentId != Long.MIN_VALUE) {
                    prefs.edit()
                        .putLong("retomar-posicao", it.currentPosition.coerceAtLeast(0))
                        .putLong("retomar-musica", pb.currentId)
                        .putBoolean("retomar-aleatorio", pb.shuffle)
                        .putInt("retomar-repetir", pb.repeat)
                        .apply()
                }
            }
            delay(if (playerOpen) 100 else 500)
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
        prefs.edit()
            .putString("retomar-fila", queueSongs.joinToString(",") { it.id.toString() })
            .putString("retomar-fila-origem", queueSource.joinToString(",") { it.id.toString() })
            .putBoolean("retomar-aleatorio", pb.shuffle)
            .apply()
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
        val shuffle = shuffleStart ?: pb.shuffle
        val source = queue.distinctBy { it.id }
        val physical = if (shuffle) {
            listOf(start) + source.filter { it.id != start.id }.shuffled()
        } else source
        // Montar a fila de 2.000 musicas fora da thread principal:
        // tocar numa musica travava a tela ate a fila ficar pronta.
        scope.launch {
            val items = withContext(Dispatchers.Default) { physical.map { mediaItemOf(it) } }
            val index = physical.indexOfFirst { it.id == start.id }.coerceAtLeast(0)
            queueSongs = physical
            queueSource = source
            pb.shuffle = shuffle
            prefs.edit()
                .putLong("retomar-musica", start.id)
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
        val turningOn = !pb.shuffle
        pb.shuffle = turningOn
        if (c == null || queueSongs.isEmpty()) { persistQueue(); return }
        val currentIndex = queueSongs.indexOfFirst { it.id == pb.currentId }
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
            // Movimentos um a um nao interrompem a reproducao.
            val order = oldOrder.toMutableList()
            for (target in currentIndex + 1 until newPhysical.size) {
                val from = order.indexOf(newPhysical[target].id)
                if (from >= 0 && from != target) {
                    c.moveMediaItem(from, target)
                    order.removeAt(from)
                    order.add(target, newPhysical[target].id)
                }
            }
        } else if (newPhysical.size > 1) {
            val wasPlaying = c.isPlaying
            val position = c.currentPosition.coerceAtLeast(0)
            scope.launch {
                val items = withContext(Dispatchers.Default) {
                    newPhysical.map { mediaItemOf(it) }
                }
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
        val c = controller
        if (c == null || queueSongs.isEmpty() || pb.currentId == Long.MIN_VALUE) {
            playQueue(listOf(song), song, false)
            return
        }
        if (song.id == pb.currentId) { notice = "Já está tocando"; return }
        val physical = queueSongs.toMutableList()
        val source = queueSource.toMutableList()
        val existing = physical.indexOfFirst { it.id == song.id }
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
        source.add(if (next) sourceCurrent + 1 else source.size, song)
        queueSongs = physical
        queueSource = source
        persistQueue()
        if (announce) notice = if (next) "Tocará a seguir" else "Adicionada à fila"
    }

    fun playNow(song: Song) {
        val c = controller
        val index = queueSongs.indexOfFirst { it.id == song.id }
        when {
            c == null || queueSongs.isEmpty() ->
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
        val c = controller ?: return
        val index = queueSongs.indexOfFirst { it.id == song.id }
        if (index < 0 || song.id == pb.currentId) return
        c.removeMediaItem(index)
        queueSongs = queueSongs.filter { it.id != song.id }
        queueSource = queueSource.filter { it.id != song.id }
        persistQueue()
        notice = "Removida da fila"
    }

    fun clearUpcoming() {
        val c = controller ?: return
        val currentIndex = queueSongs.indexOfFirst { it.id == pb.currentId }
        if (currentIndex < 0 || currentIndex >= queueSongs.lastIndex) return
        c.removeMediaItems(currentIndex + 1, queueSongs.size)
        queueSongs = queueSongs.take(currentIndex + 1)
        val kept = queueSongs.map { it.id }.toSet()
        queueSource = queueSource.filter { it.id in kept }
        persistQueue()
        notice = "Fila limpa"
    }

    fun moveInQueue(from: Int, to: Int) {
        val c = controller ?: return
        if (from !in queueSongs.indices || to !in queueSongs.indices) return
        c.moveMediaItem(from, to)
        val physical = queueSongs.toMutableList()
        val song = physical.removeAt(from)
        physical.add(to, song)
        queueSongs = physical
        persistQueue()
    }

    // Restaurar ao reabrir: fila, musica, posicao, aleatorio e
    // repetir, com o mini player pronto para tocar, sem tocar sozinho.
    var restored by remember { mutableStateOf(false) }
    LaunchedEffect(controller, songs) {
        val c = controller ?: return@LaunchedEffect
        if (restored || songs.isEmpty()) return@LaunchedEffect
        restored = true
        val songsById = songs.associateBy { it.id }
        val sourceIds = prefs.getString("retomar-fila-origem", null)?.split(",")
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
                queueSource = sourceIds?.mapNotNull { songsById[it] }
                    ?.takeIf { it.isNotEmpty() } ?: timeline
            }
            return@LaunchedEffect
        }
        val queueIds = prefs.getString("retomar-fila", "")?.split(",")
            ?.mapNotNull { it.toLongOrNull() } ?: emptyList()
        // Indice por id: varrer a biblioteca inteira para cada id da
        // fila, dos recentes e das playlists era quadratico.
        val savedQueue = queueIds.mapNotNull { id -> songsById[id] }
        val startId = prefs.getLong("retomar-musica", Long.MIN_VALUE)
        val start = savedQueue.firstOrNull { it.id == startId } ?: return@LaunchedEffect
        // Fila guardada antes da 0.3.39 era a ordem de origem com o
        // aleatorio do Media3: sem origem guardada e com aleatorio
        // ligado, embaralha o resto a partir da atual, para a fila
        // restaurada nao morrer na ultima posicao.
        val queue = if (sourceIds == null && pb.shuffle) {
            listOf(start) + savedQueue.filter { it.id != start.id }.shuffled()
        } else savedQueue
        val items = withContext(Dispatchers.Default) { queue.map { mediaItemOf(it) } }
        c.shuffleModeEnabled = false
        c.repeatMode = prefs.getInt("retomar-repetir", Player.REPEAT_MODE_OFF)
        c.setMediaItems(
            items, queue.indexOfFirst { it.id == start.id }.coerceAtLeast(0),
            prefs.getLong("retomar-posicao", 0)
        )
        c.prepare()
        c.pause()
        queueSongs = queue
        queueSource = sourceIds?.mapNotNull { songsById[it] }
            ?.takeIf { it.isNotEmpty() } ?: savedQueue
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
    // exato primeiro, sem acento e sem caixa.
    val searchData = remember(songs, query, searchOpen) {
        if (!searchOpen || query.isBlank()) SearchData(emptyList(), emptyList(), emptyList())
        else buildSearch(songs, query)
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
            FixedTabTitle("Favoritas", "${favorites.size} músicas")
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

    Box(modifier = Modifier.fillMaxSize().background(ThemeState.colors.bg)) {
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
                    onLyricSources = { pushDetail(Detail.LyricSources) }
                )
                detail is Detail.LyricSources -> LyricSourcesScreen(
                    config = config,
                    onChanged = { saveConfig() },
                    onBack = { popDetail() }
                )
                detail is Detail.Favorites -> SongList(
                    title = "Favoritas",
                    subtitle = "${favorites.size} músicas",
                    songs = songs.filter { it.id in favorites },
                    currentId = highlightId,
                    favorites = favorites,
                    onFavorite = { toggleFavorite(it) },
                    onPlay = { song -> playQueue(songs.filter { it.id in favorites }, song) },
                    onMore = { optionsSong = it }
                )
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
                                    if (it.id == pl.id) it.copy(songIds = it.songIds - song.id) else it
                                }
                                savePlaylists()
                            },
                            onRename = { renameTarget = pl },
                            onDelete = { deleteTarget = pl }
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
                    onMore = { optionsSong = it }
                )
                detail is Detail.Album -> AlbumScreen(
                    albumKey = (detail as Detail.Album).key,
                    songs = songs,
                    currentId = highlightId,
                    onBack = { popDetail() },
                    onPlay = { queue, song, sh -> playQueue(queue, song, sh) },
                    onArtist = { pushDetail(Detail.Artist(it)) },
                    onMore = { optionsSong = it }
                )
                detail is Detail.Genre -> GenreScreen(
                    name = (detail as Detail.Genre).name,
                    songs = songs,
                    currentId = highlightId,
                    favorites = favorites,
                    onFavorite = { toggleFavorite(it) },
                    onBack = { popDetail() },
                    onPlay = { queue, song, sh -> playQueue(queue, song, sh) },
                    onMore = { optionsSong = it }
                )
                searchOpen && query.isNotBlank() -> SearchScreen(
                    query = query,
                    data = searchData,
                    songs = songs,
                    currentId = highlightId,
                    favorites = favorites,
                    onFavorite = { toggleFavorite(it) },
                    onArtist = { pushDetail(Detail.Artist(it)) },
                    onAlbum = { pushDetail(Detail.Album(it)) },
                    onPlay = { song -> playQueue(searchData.songs, song) },
                    onMore = { optionsSong = it }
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
                        onSeeAll = { tab = it },
                        onFavorites = { pushDetail(Detail.Favorites) },
                        recents = recentSongs,
                        playlists = playlists,
                        onPlaylist = { pushDetail(Detail.Playlist(it)) },
                        onNewPlaylist = { createForSong = null; creatingPlaylist = true },
                        onMore = { optionsSong = it }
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
                        onSort = { sortSheet = Tab.Musicas }
                    )
                    Tab.Albuns -> AlbumsScreen(
                        songs, { pushDetail(Detail.Album(it)) },
                        sort = albumSort, onSort = { sortSheet = Tab.Albuns }
                    )
                    Tab.Artistas -> ArtistsScreen(
                        songs, { pushDetail(Detail.Artist(it)) },
                        sort = artistSort, onSort = { sortSheet = Tab.Artistas }
                    )
                    Tab.Generos -> GenresScreen(songs) { pushDetail(Detail.Genre(it)) }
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
            // Veu longo da previa aprovada: 250dp derretendo, opaco na
            // zona da marca e sumindo embaixo, so materializa ao rolar.
            // Em repouso nao existe, a primeira fileira nasce inteira.
            if (LayoutState.topVeil > 0f) {
                val veilAlpha = LayoutState.topVeil
                // Com titulo fixo, o veu fica opaco ate abaixo da
                // contagem e derrete nos 120dp seguintes, para o
                // titulo ficar legivel e o cartao nao passar legivel
                // atras dele nem cortar seco. Sem titulo fixo, o veu
                // de 250dp da previa aprovada fica como estava.
                val veilHeight = if (fixedTitle != null) 320.dp else 250.dp
                val veilStops = if (fixedTitle != null) arrayOf(
                    0f to scrimBase.copy(alpha = veilAlpha),
                    0.55f to scrimBase.copy(alpha = 0.98f * veilAlpha),
                    0.625f to scrimBase.copy(alpha = 0.95f * veilAlpha),
                    0.75f to scrimBase.copy(alpha = 0.68f * veilAlpha),
                    0.875f to scrimBase.copy(alpha = 0.32f * veilAlpha),
                    1f to Color.Transparent
                ) else arrayOf(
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
                        .background(Brush.verticalGradient(*veilStops))
                )
            }
            Column(
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth()
            ) {
                Header(
                    searchOpen = searchOpen,
                    settingsOpen = detail is Detail.Settings,
                    onSearch = {
                        searchOpen = !searchOpen
                        if (!searchOpen) query = ""
                        clearDetail()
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
                            modifier = Modifier.weight(1f).padding(start = 11.dp),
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
                    if (playerOpen) {
                        alpha = (playerFraction * 2.4f).coerceIn(0f, 1f)
                        translationY = (1f - (playerFraction * 2.4f).coerceIn(0f, 1f)) * 46f
                    }
                }
        ) {
            AnimatedVisibility(
                visible = currentSong != null && !miniClosed && (!playerOpen || playerDrag > 0f),
                enter = fadeIn(spring(dampingRatio = 0.9f, stiffness = 320f)) +
                    slideInVertically(spring(dampingRatio = 0.82f, stiffness = 320f)) { it / 2 },
                exit = fadeOut(tween(220)) + slideOutVertically(tween(220)) { it / 2 }
            ) {
                if (currentSong != null) Box {
                    MiniPlayer(
                        song = currentSong,
                        pb = pb,
                        onToggle = { togglePlay() },
                        onNext = { controller?.seekToNextMediaItem() },
                        onPrevious = { controller?.seekToPreviousMediaItem() },
                        onOpen = { playerOpen = true },
                        onDismiss = { controller?.pause(); miniClosed = true }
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
                lyricsEnabled = config.lyrics,
                contrast = config.contrast,
                favorite = currentSong.id in favorites,
                lyricsOpen = lyricsOpen,
                grooveState = grooveGalleryState,
                onClose = { playerOpen = false; lyricsOpen = false; playerDrag = 0f },
                onToggle = { togglePlay() },
                onNext = { controller?.seekToNextMediaItem() },
                onPrevious = { controller?.seekToPreviousMediaItem() },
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
                onLyrics = { lyricsOpen = !lyricsOpen },
                onArtist = { playerOpen = false; lyricsOpen = false; pushDetail(Detail.Artist(currentSong.artist)) },
                onAlbum = { playerOpen = false; lyricsOpen = false; pushDetail(Detail.Album(currentSong.albumKey)) },
                onDragChange = { playerDrag = it }
            )
        }
        val sorting = sortSheet
        if (sorting != null) {
            SortSheet(
                title = when (sorting) {
                    Tab.Albuns -> "Ordenar álbuns"
                    Tab.Artistas -> "Ordenar artistas"
                    else -> "Ordenar músicas"
                },
                options = when (sorting) {
                    Tab.Albuns -> albumSortOptions
                    Tab.Artistas -> artistSortOptions
                    else -> songSortOptions
                },
                current = when (sorting) {
                    Tab.Albuns -> albumSort
                    Tab.Artistas -> artistSort
                    else -> songSort
                },
                onDismiss = { sortSheet = null },
                onPick = { picked ->
                    when (sorting) {
                        Tab.Albuns -> {
                            albumSort = picked
                            prefs.edit().putString("ordem-albuns", picked).apply()
                        }
                        Tab.Artistas -> {
                            artistSort = picked
                            prefs.edit().putString("ordem-artistas", picked).apply()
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
        // Menu completo da musica e folha da fila, no desenho da
        // WebView aprovada, por cima de tudo inclusive do reprodutor.
        val optSong = optionsSong
        if (optSong != null) {
            SongOptionsSheet(
                song = optSong,
                favorite = optSong.id in favorites,
                onDismiss = { optionsSong = null },
                onPlayNow = { optionsSong = null; playNow(optSong) },
                onPlayNext = { optionsSong = null; queueInsert(optSong, next = true) },
                onAddToQueue = { optionsSong = null; queueInsert(optSong, next = false) },
                onPlaylist = { optionsSong = null; pickerSong = optSong },
                onFavorite = { optionsSong = null; toggleFavorite(optSong) },
                onAlbum = {
                    optionsSong = null
                    if ((detail as? Detail.Album)?.key != optSong.albumKey) {
                        pushDetail(Detail.Album(optSong.albumKey))
                    }
                },
                onArtist = {
                    optionsSong = null
                    if ((detail as? Detail.Artist)?.name != optSong.artist) {
                        pushDetail(Detail.Artist(optSong.artist))
                    }
                },
                onShare = {
                    optionsSong = null
                    try {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "${optSong.title}, ${optSong.artist}")
                        }
                        context.startActivity(Intent.createChooser(send, null))
                    } catch (_: Exception) {}
                }
            )
        }
        if (queueOpen) {
            QueueSheet(
                queue = queueSongs,
                currentId = pb.currentId,
                repeatMode = pb.repeat,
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
                onDismiss = { pickerSong = null },
                onNew = { createForSong = sheetSong; pickerSong = null; creatingPlaylist = true },
                onPick = { pl ->
                    notice = if (sheetSong.id in pl.songIds) "Já está em ${pl.name}"
                        else "Adicionada a ${pl.name}"
                    addToPlaylist(pl, sheetSong); pickerSong = null
                }
            )
        }
        if (creatingPlaylist) {
            PlaylistNameSheet(
                title = "Nova playlist",
                initial = "",
                existing = playlists.map { it.name },
                confirmLabel = "Criar",
                onDismiss = { creatingPlaylist = false; createForSong = null },
                onConfirm = { name ->
                    val pl = UserPlaylist(System.currentTimeMillis(), name,
                        createForSong?.let { listOf(it.id) } ?: emptyList())
                    playlists = playlists + pl
                    savePlaylists()
                    creatingPlaylist = false
                    createForSong = null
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
                .padding(bottom = if (playerOpen) 118.dp else bottomPad + 14.dp)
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

