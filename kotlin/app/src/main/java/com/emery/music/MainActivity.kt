package com.emery.music

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Repeat
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import coil.compose.AsyncImage
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar

private val Blue = Color(0xFF0066FF)
private val Bg = Color(0xFF08090B)
private val Bg2 = Color(0xFF101216)
private val Card = Color(0xFF14161B)
private val SurfaceSoft = Color.White.copy(alpha = 0.055f)
private val SurfaceSoft2 = Color.White.copy(alpha = 0.10f)
private val TextMain = Color(0xFFF5F6F8)
private val Muted = Color(0xFF9EA3AB)
private val TextFaint = Color.White.copy(alpha = 0.42f)
private val Line = Color.White.copy(alpha = 0.09f)
private val Glass = Color(0xFF0E1014).copy(alpha = 0.82f)
private val PhotoColor = Color(0xFF7A3A20)
private val PhotoLight = Color(0xFFE8A06A)
private val EmeryFont = FontFamily.SansSerif

class MainActivity : ComponentActivity() {
    private var controllerFuture: ListenableFuture<MediaController>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val token = SessionToken(this, ComponentName(this, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(this, token).buildAsync()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(background = Bg, surface = Bg2, primary = Blue, onBackground = TextMain, onSurface = TextMain)) {
                Surface(modifier = Modifier.fillMaxSize(), color = Bg) {
                    EmeryApp(controllerFuture)
                }
            }
        }
    }

    override fun onDestroy() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onDestroy()
    }
}

private enum class Tab(val label: String, val icon: ImageVector) {
    Inicio("Início", Icons.Outlined.Home),
    Musicas("Músicas", Icons.Outlined.MusicNote),
    Albuns("Álbuns", Icons.Outlined.Album),
    Artistas("Artistas", Icons.Outlined.Person),
    Generos("Gêneros", Icons.Outlined.LocalOffer),
}

private sealed interface Detail {
    data class Artist(val name: String) : Detail
    data class Album(val key: String) : Detail
    data class Genre(val name: String) : Detail
    data object Settings : Detail
}

@Composable
private fun EmeryApp(controllerFuture: ListenableFuture<MediaController>?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var controller by remember { mutableStateOf<MediaController?>(null) }
    var songs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var tab by remember { mutableStateOf(Tab.Inicio) }
    var detail by remember { mutableStateOf<Detail?>(null) }
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var playerOpen by remember { mutableStateOf(false) }
    var lyricsOpen by remember { mutableStateOf(false) }
    var currentId by remember { mutableLongStateOf(Long.MIN_VALUE) }
    var playing by remember { mutableStateOf(false) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var shuffle by remember { mutableStateOf(false) }
    var repeat by remember { mutableIntStateOf(Player.REPEAT_MODE_OFF) }
    val prefs = remember { context.getSharedPreferences("emery", Context.MODE_PRIVATE) }
    var favorites by remember {
        mutableStateOf(prefs.getStringSet("favoritos", emptySet())?.mapNotNull { it.toLongOrNull() }?.toSet() ?: emptySet())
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
            permissionLauncher.launch(needed.toTypedArray())
        } else {
            loadLibrary()
        }
    }

    DisposableEffect(controllerFuture) {
        val future = controllerFuture
        val listener = object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                currentId = mediaItem?.mediaId?.toLongOrNull() ?: Long.MIN_VALUE
                positionMs = 0
            }
            override fun onIsPlayingChanged(isPlaying: Boolean) { playing = isPlaying }
            override fun onShuffleModeEnabledChanged(enabled: Boolean) { shuffle = enabled }
            override fun onRepeatModeChanged(mode: Int) { repeat = mode }
        }
        future?.addListener({
            try {
                val c = future.get()
                controller = c
                c.addListener(listener)
                currentId = c.currentMediaItem?.mediaId?.toLongOrNull() ?: Long.MIN_VALUE
                playing = c.isPlaying
                shuffle = c.shuffleModeEnabled
                repeat = c.repeatMode
            } catch (_: Exception) {}
        }, ContextCompat.getMainExecutor(context))
        onDispose { controller?.removeListener(listener) }
    }

    LaunchedEffect(playing, playerOpen) {
        while (true) {
            controller?.let {
                positionMs = it.currentPosition.coerceAtLeast(0)
                durationMs = it.duration.takeIf { d -> d > 0 } ?: 0
            }
            delay(if (playerOpen) 100 else 500)
        }
    }

    fun playQueue(queue: List<Song>, start: Song, shuffleStart: Boolean = false) {
        val c = controller ?: return
        val items = queue.map { song ->
            MediaItem.Builder()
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
        }
        val index = queue.indexOfFirst { it.id == start.id }.coerceAtLeast(0)
        c.shuffleModeEnabled = shuffleStart
        c.setMediaItems(items, index, 0)
        c.prepare()
        c.play()
        currentId = start.id
    }

    val currentSong = songs.firstOrNull { it.id == currentId }

    Box(modifier = Modifier.fillMaxSize().background(Bg)) {
        // Brilho tingido no topo, como na prévia aprovada.
        Box(
            modifier = Modifier.fillMaxWidth().height(420.dp).background(
                Brush.radialGradient(
                    colors = listOf(PhotoColor.copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(900f, -80f), radius = 760f
                )
            )
        )
        Box(
            modifier = Modifier.fillMaxWidth().height(380.dp).background(
                Brush.radialGradient(
                    colors = listOf(PhotoLight.copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(40f, -100f), radius = 620f
                )
            )
        )
        Column(modifier = Modifier.fillMaxSize()) {
            Header(
                onSearch = { searchOpen = !searchOpen; detail = null },
                onSettings = { detail = Detail.Settings }
            )
            if (searchOpen) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)
                        .height(54.dp).clip(RoundedCornerShape(16.dp))
                        .background(SurfaceSoft).border(1.dp, Line, RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Search, null, tint = Muted, modifier = Modifier.size(20.dp))
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(color = TextMain, fontSize = 16.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont),
                        cursorBrush = SolidColor(PhotoLight),
                        modifier = Modifier.weight(1f).padding(start = 11.dp),
                        decorationBox = { inner ->
                            if (query.isEmpty()) Text("Buscar música, artista ou álbum", color = TextFaint, fontSize = 16.sp)
                            inner()
                        }
                    )
                }
            }
            Box(modifier = Modifier.weight(1f)) {
                when {
                    loading -> LoadingScreen()
                    songs.isEmpty() -> EmptyLibrary(
                        onRetry = { scope.launch { loadLibrary() } },
                        onFolder = { folderLauncher.launch(null) }
                    )
                    detail is Detail.Settings -> SettingsScreen(
                        onBack = { detail = null },
                        onFolder = { folderLauncher.launch(null) },
                        songCount = songs.size
                    )
                    detail is Detail.Artist -> ArtistScreen(
                        name = (detail as Detail.Artist).name,
                        songs = songs,
                        currentId = currentId,
                        onBack = { detail = null },
                        onPlay = { queue, song, sh -> playQueue(queue, song, sh) },
                        onAlbum = { detail = Detail.Album(it) }
                    )
                    detail is Detail.Album -> AlbumScreen(
                        albumKey = (detail as Detail.Album).key,
                        songs = songs,
                        currentId = currentId,
                        onBack = { detail = null },
                        onPlay = { queue, song, sh -> playQueue(queue, song, sh) },
                        onArtist = { detail = Detail.Artist(it) }
                    )
                    detail is Detail.Genre -> GenreScreen(
                        name = (detail as Detail.Genre).name,
                        songs = songs,
                        currentId = currentId,
                        onBack = { detail = null },
                        onPlay = { queue, song, sh -> playQueue(queue, song, sh) }
                    )
                    searchOpen && query.isNotBlank() -> SongList(
                        title = "Busca",
                        songs = songs.filter {
                            normalize(it.title + " " + it.artist + " " + it.album)
                                .contains(normalize(query))
                        },
                        currentId = currentId,
                        favorites = favorites,
                        onFavorite = { toggleFavorite(it) },
                        onPlay = { song -> playQueue(songs, song) }
                    )
                    else -> when (tab) {
                        Tab.Inicio -> HomeScreen(
                            songs = songs,
                            favorites = favorites,
                            currentId = currentId,
                            onPlay = { queue, song, sh -> playQueue(queue, song, sh) },
                            onAlbum = { detail = Detail.Album(it) },
                            onArtist = { detail = Detail.Artist(it) },
                            onFavorite = { toggleFavorite(it) }
                        )
                        Tab.Musicas -> SongList(
                            title = "Músicas",
                            subtitle = "${songs.size} músicas · ${formatTotalDuration(songs.sumOf { it.durationMs })}",
                            songs = songs,
                            currentId = currentId,
                            favorites = favorites,
                            onFavorite = { toggleFavorite(it) },
                            onPlay = { song -> playQueue(songs, song) },
                            onPlayAll = { playQueue(songs, songs.first()) },
                            onShuffle = { playQueue(songs, songs.random(), true) }
                        )
                        Tab.Albuns -> AlbumsScreen(songs) { detail = Detail.Album(it) }
                        Tab.Artistas -> ArtistsScreen(songs) { detail = Detail.Artist(it) }
                        Tab.Generos -> GenresScreen(songs) { detail = Detail.Genre(it) }
                    }
                }
            }
            if (currentSong != null && !playerOpen) {
                MiniPlayer(
                    song = currentSong,
                    playing = playing,
                    progress = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f,
                    onToggle = { if (playing) controller?.pause() else controller?.play() },
                    onNext = { controller?.seekToNextMediaItem() },
                    onOpen = { playerOpen = true }
                )
            }
            BottomBar(tab = tab, detailOpen = detail != null) { item ->
                tab = item; detail = null
            }
        }

        if (playerOpen && currentSong != null) {
            PlayerScreen(
                song = currentSong,
                playing = playing,
                positionMs = positionMs,
                durationMs = if (durationMs > 0) durationMs else currentSong.durationMs,
                shuffle = shuffle,
                repeat = repeat,
                favorite = currentSong.id in favorites,
                lyricsOpen = lyricsOpen,
                onClose = { playerOpen = false; lyricsOpen = false },
                onToggle = { if (playing) controller?.pause() else controller?.play() },
                onNext = { controller?.seekToNextMediaItem() },
                onPrevious = { controller?.seekToPreviousMediaItem() },
                onSeek = { controller?.seekTo(it) },
                onShuffle = { controller?.shuffleModeEnabled = !shuffle },
                onRepeat = {
                    controller?.repeatMode = when (repeat) {
                        Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                        Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                        else -> Player.REPEAT_MODE_OFF
                    }
                },
                onFavorite = { toggleFavorite(currentSong) },
                onLyrics = { lyricsOpen = !lyricsOpen },
                onArtist = { playerOpen = false; lyricsOpen = false; detail = Detail.Artist(currentSong.artist) }
            )
        }
    }
}

@Composable
private fun BottomBar(tab: Tab, detailOpen: Boolean, onSelect: (Tab) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().background(Glass)) {
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Line))
        Row(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Tab.entries.forEach { item ->
                val active = tab == item && !detailOpen
                Column(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                        .clickable { onSelect(item) }.padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        item.icon, item.label,
                        tint = if (active) PhotoLight else TextFaint,
                        modifier = Modifier.size(if (active) 25.dp else 23.dp)
                    )
                    Text(
                        item.label,
                        color = if (active) TextMain else TextFaint,
                        fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                    )
                }
            }
        }
    }
}

@Composable
private fun Header(onSearch: () -> Unit, onSettings: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().statusBarsPadding().height(62.dp).padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(color = TextMain, fontWeight = FontWeight.Light)) { append("eme") }
                withStyle(SpanStyle(color = Blue, fontWeight = FontWeight.Medium)) { append("ry") }
                withStyle(SpanStyle(color = TextMain, fontWeight = FontWeight.Medium)) { append(".") }
                withStyle(SpanStyle(color = Muted, fontWeight = FontWeight.Light, fontSize = 21.sp)) { append(" music") }
            },
            fontSize = 26.sp, letterSpacing = (-0.9).sp, fontFamily = EmeryFont,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onSearch, modifier = Modifier.size(42.dp)) { Icon(Icons.Outlined.Search, "Buscar", tint = TextMain, modifier = Modifier.size(21.dp)) }
        IconButton(onClick = onSettings, modifier = Modifier.size(42.dp)) { Icon(Icons.Outlined.Settings, "Configurações", tint = TextMain, modifier = Modifier.size(21.dp)) }
    }
}

@Composable
private fun LoadingScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = Blue)
        Spacer(Modifier.height(18.dp))
        Text("Lendo suas músicas", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text("Um instante, estamos olhando a biblioteca do aparelho.", color = Muted)
    }
}

@Composable
private fun EmptyLibrary(onRetry: () -> Unit, onFolder: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Nenhuma música encontrada", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        Text(
            "Permita o acesso às músicas ou selecione a pasta onde elas estão.",
            color = Muted
        )
        Spacer(Modifier.height(22.dp))
        Button(onClick = onFolder, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black)) {
            Text("Selecionar pasta das músicas")
        }
        TextButton(onClick = onRetry) { Text("Tentar de novo", color = Color.White) }
    }
}

@Composable
private fun SettingsScreen(onBack: () -> Unit, onFolder: () -> Unit, songCount: Int) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp)) {
        item {
            BackTitle("Configurações", onBack)
            Spacer(Modifier.height(18.dp))
            Text("Biblioteca", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text("$songCount músicas encontradas neste aparelho.", color = Muted)
            Spacer(Modifier.height(14.dp))
            OutlinedButton(onClick = onFolder) { Text("Pasta das músicas", color = Color.White) }
            Spacer(Modifier.height(28.dp))
            Text("Sobre", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text("emery. music 0.3.1, versão Kotlin.", color = Muted)
        }
    }
}

@Composable
private fun BackTitle(title: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Voltar", tint = Color.White) }
        Text(title, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Light)
    }
}

@Composable
private fun PlayButtons(onPlay: () -> Unit, onShuffle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onPlay,
            modifier = Modifier.weight(1f).height(46.dp),
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TextMain, contentColor = Bg)
        ) {
            Icon(Icons.Filled.PlayArrow, null)
            Text(" Tocar", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
        }
        OutlinedButton(
            onClick = onShuffle,
            modifier = Modifier.weight(1f).height(46.dp),
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = SurfaceSoft, contentColor = TextMain)
        ) {
            Icon(Icons.Filled.Shuffle, null, tint = Color.White)
            Text(" Aleatório", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
        }
    }
}

@Composable
private fun SongRow(
    song: Song,
    current: Boolean,
    favorite: Boolean,
    onFavorite: () -> Unit,
    onPlay: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).clip(RoundedCornerShape(16.dp)).clickable { onPlay() }.padding(horizontal = 8.dp, vertical = 7.dp).height(52.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = song.albumArtUri,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(SurfaceSoft2)
        )
        Column(modifier = Modifier.weight(1f).padding(horizontal = 13.dp)) {
            Text(
                song.title,
                color = if (current) PhotoLight else TextMain,
                fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.15).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${song.artist} · ${song.album}",
                color = Muted,
                fontSize = 13.sp, fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(formatDuration(song.durationMs), color = TextFaint, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        IconButton(onClick = onFavorite) {
            Icon(
                if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                "Favorito",
                tint = if (favorite) PhotoLight else TextFaint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun SongList(
    title: String,
    subtitle: String? = null,
    songs: List<Song>,
    currentId: Long,
    favorites: Set<Long>,
    onFavorite: (Song) -> Unit,
    onPlay: (Song) -> Unit,
    onPlayAll: (() -> Unit)? = null,
    onShuffle: (() -> Unit)? = null
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                Text(title, color = TextMain, fontSize = 38.sp, lineHeight = 46.sp, letterSpacing = (-1.1).sp, fontWeight = FontWeight.ExtraLight, fontFamily = EmeryFont)
                if (subtitle != null) Text(subtitle, color = Muted)
            }
            if (onPlayAll != null && onShuffle != null && songs.isNotEmpty()) {
                PlayButtons(onPlayAll, onShuffle)
            }
        }
        items(songs, key = { it.id }) { song ->
            SongRow(song, song.id == currentId, song.id in favorites, { onFavorite(song) }) { onPlay(song) }
        }
    }
}

private fun albumKey(song: Song): String = normalize(song.album) + "|" + normalize(song.artist)

@Composable
private fun HomeScreen(
    songs: List<Song>,
    favorites: Set<Long>,
    currentId: Long,
    onPlay: (List<Song>, Song, Boolean) -> Unit,
    onAlbum: (String) -> Unit,
    onArtist: (String) -> Unit,
    onFavorite: (Song) -> Unit
) {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when (hour) {
        in 5..11 -> "Bom dia"
        in 12..17 -> "Boa tarde"
        in 18..23 -> "Boa noite"
        else -> "Boa madrugada"
    }
    val albums = remember(songs) { songs.groupBy { albumKey(it) }.values.map { it.first() } }
    val artists = remember(songs) { songs.map { it.artist }.distinct().sortedBy { normalize(it) } }
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Text(
                greeting,
                color = TextMain,
                fontSize = 32.sp,
                lineHeight = 39.sp,
                letterSpacing = (-1).sp,
                fontWeight = FontWeight.ExtraLight,
                fontFamily = EmeryFont,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
            )
            Text(
                "Álbuns",
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
            )
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(albums.take(30), key = { albumKey(it) }) { song ->
                    Column(modifier = Modifier.size(width = 150.dp, height = 196.dp).clickable { onAlbum(albumKey(song)) }) {
                        AsyncImage(
                            model = song.albumArtUri,
                            contentDescription = song.album,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(150.dp).clip(RoundedCornerShape(18.dp)).background(SurfaceSoft2)
                        )
                        Text(song.album, color = TextMain, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(song.artist, color = Muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Text(
                "Artistas",
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
            )
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(artists.take(30), key = { it }) { artist ->
                    Column(
                        modifier = Modifier.size(width = 130.dp, height = 166.dp).clickable { onArtist(artist) },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ArtistPhoto(artist, Modifier.size(130.dp).clip(CircleShape))
                        Text(artist, color = TextMain, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Text(
                "Músicas",
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)
            )
        }
        items(songs.take(40), key = { it.id }) { song ->
            SongRow(song, song.id == currentId, song.id in favorites, { onFavorite(song) }) { onPlay(songs, song, false) }
        }
    }
}

@Composable
private fun ArtistPhoto(artist: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val photos by produceState<List<File>>(emptyList(), artist) {
        value = withContext(Dispatchers.IO) { ArtistArt.photos(context, artist) }
    }
    Box(modifier = modifier.background(Card), contentAlignment = Alignment.Center) {
        if (photos.isNotEmpty()) {
            AsyncImage(
                model = photos.first(),
                contentDescription = artist,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(Icons.Outlined.Person, artist, tint = Muted, modifier = Modifier.size(48.dp))
        }
    }
}

@Composable
private fun AlbumsScreen(songs: List<Song>, onAlbum: (String) -> Unit) {
    val albums = remember(songs) {
        songs.groupBy { albumKey(it) }.values
            .sortedBy { normalize(it.first().album) }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            "Álbuns",
            color = Color.White,
            fontSize = 38.sp,
            fontWeight = FontWeight.Light,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            items(albums, key = { albumKey(it.first()) }) { albumSongs ->
                val first = albumSongs.first()
                Column(modifier = Modifier.clickable { onAlbum(albumKey(first)) }) {
                    AsyncImage(
                        model = first.albumArtUri,
                        contentDescription = first.album,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                            .clip(RoundedCornerShape(18.dp)).background(SurfaceSoft2)
                    )
                    Text(first.album, color = TextMain, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${first.artist} · ${albumSongs.size} músicas",
                        color = Muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ArtistsScreen(songs: List<Song>, onArtist: (String) -> Unit) {
    val artists = remember(songs) {
        songs.groupBy { it.artist }.entries.sortedBy { normalize(it.key) }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            "Artistas",
            color = Color.White,
            fontSize = 38.sp,
            fontWeight = FontWeight.Light,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            items(artists, key = { it.key }) { (artist, artistSongs) ->
                Column(modifier = Modifier.clickable { onArtist(artist) }) {
                    ArtistPhoto(
                        artist,
                        Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(18.dp))
                    )
                    Text(artist, color = TextMain, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${artistSongs.size} músicas · ${artistSongs.map { normalize(it.album) }.distinct().size} álbuns",
                        color = Muted, fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun GenresScreen(songs: List<Song>, onGenre: (String) -> Unit) {
    val genres = remember(songs) {
        songs.groupBy { it.genre }.entries.sortedByDescending { it.value.size }
    }
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
                Text("Gêneros", color = TextMain, fontSize = 38.sp, lineHeight = 46.sp, letterSpacing = (-1.1).sp, fontWeight = FontWeight.ExtraLight, fontFamily = EmeryFont)
                Text("${genres.size} gêneros · ${songs.size} músicas", color = Muted)
            }
        }
        items(genres, key = { it.key }) { (genre, genreSongs) ->
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onGenre(genre) }
                    .padding(horizontal = 20.dp, vertical = 8.dp).height(40.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(genre, color = TextMain, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Text(
                    "${genreSongs.size} músicas",
                    color = Muted, fontSize = 13.5.sp, fontWeight = FontWeight.Medium
                )
                Text("›", color = TextFaint, fontSize = 18.sp, modifier = Modifier.padding(start = 8.dp))
            }
            Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(1.dp).background(Line))
        }
    }
}

@Composable
private fun ArtistScreen(
    name: String,
    songs: List<Song>,
    currentId: Long,
    onBack: () -> Unit,
    onPlay: (List<Song>, Song, Boolean) -> Unit,
    onAlbum: (String) -> Unit
) {
    val context = LocalContext.current
    val artistSongs = remember(songs, name) {
        songs.filter { it.artist == name }
            .sortedWith(compareBy({ normalize(it.album) }, { it.track }))
    }
    val albums = remember(artistSongs) { artistSongs.groupBy { albumKey(it) }.values.map { it.first() } }
    val photos by produceState<List<File>>(emptyList(), name) {
        value = withContext(Dispatchers.IO) { ArtistArt.photos(context, name) }
    }
    val biography by produceState<String?>(null, name) {
        value = withContext(Dispatchers.IO) { Biography.fetch(context, name) }
    }
    var expanded by remember(name) { mutableStateOf(false) }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Box(modifier = Modifier.fillMaxWidth().height(520.dp)) {
                if (photos.isNotEmpty()) {
                    AsyncImage(
                        model = photos.first(),
                        contentDescription = name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize().background(Card))
                }
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Transparent, Bg)
                        )
                    )
                )
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                        .background(Color.Black.copy(alpha = 0.35f), CircleShape)
                ) { Icon(Icons.Filled.ArrowBack, "Voltar", tint = Color.White) }
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(start = 20.dp, end = 20.dp, bottom = 38.dp)) {
                    Text(name, color = Color.White, fontSize = 46.sp, lineHeight = 50.sp, letterSpacing = (-1.6).sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${artistSongs.firstOrNull()?.genre ?: ""} · ${artistSongs.size} músicas · ${albums.size} álbuns",
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
            if (artistSongs.isNotEmpty()) {
                PlayButtons(
                    onPlay = { onPlay(artistSongs, artistSongs.first(), false) },
                    onShuffle = { onPlay(artistSongs, artistSongs.random(), true) }
                )
            }
            Text(
                "Álbuns", color = TextMain, fontSize = 21.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )
            LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(albums, key = { albumKey(it) }) { song ->
                    Column(modifier = Modifier.size(width = 150.dp, height = 196.dp).clickable { onAlbum(albumKey(song)) }) {
                        AsyncImage(
                            model = song.albumArtUri,
                            contentDescription = song.album,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(150.dp).clip(RoundedCornerShape(18.dp)).background(SurfaceSoft2)
                        )
                        Text(song.album, color = TextMain, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (song.year > 0) Text(song.year.toString(), color = Muted, fontSize = 13.sp)
                    }
                }
            }
            Text(
                "Músicas", color = TextMain, fontSize = 21.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )
        }
        items(artistSongs, key = { it.id }) { song ->
            SongRow(song, song.id == currentId, false, {}) { onPlay(artistSongs, song, false) }
        }
        item {
            val bio = biography
            if (!bio.isNullOrBlank()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Sobre", color = TextMain, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                            .background(SurfaceSoft).border(1.dp, Line, RoundedCornerShape(22.dp)).clickable { expanded = !expanded }.padding(20.dp)
                    ) {
                        Column {
                            Text(
                                bio,
                                color = Muted, fontSize = 15.5.sp, lineHeight = 26.sp, fontWeight = FontWeight.Medium,
                                maxLines = if (expanded) Int.MAX_VALUE else 4,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                if (expanded) "Ler menos" else "Ler mais",
                                color = Blue,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(30.dp))
        }
    }
}

@Composable
private fun AlbumScreen(
    albumKey: String,
    songs: List<Song>,
    currentId: Long,
    onBack: () -> Unit,
    onPlay: (List<Song>, Song, Boolean) -> Unit,
    onArtist: (String) -> Unit
) {
    val albumSongs = remember(songs, albumKey) {
        songs.filter { albumKey(it) == albumKey }.sortedBy { it.track }
    }
    val first = albumSongs.firstOrNull() ?: return
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Voltar", tint = Color.White) }
                }
                AsyncImage(
                    model = first.albumArtUri,
                    contentDescription = first.album,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(264.dp).clip(RoundedCornerShape(22.dp)).background(SurfaceSoft2)
                )
                Spacer(Modifier.height(18.dp))
                Text(first.album, color = TextMain, fontSize = 32.sp, lineHeight = 39.sp, letterSpacing = (-0.9).sp, fontWeight = FontWeight.Light)
                Text(
                    first.artist, color = Blue, fontSize = 17.sp,
                    modifier = Modifier.clickable { onArtist(first.artist) }.padding(6.dp)
                )
                Text(
                    listOf(
                        first.genre,
                        if (first.year > 0) first.year.toString() else "",
                        "${albumSongs.size} músicas",
                        formatTotalDuration(albumSongs.sumOf { it.durationMs })
                    ).filter { it.isNotBlank() }.joinToString(" · "),
                    color = Muted
                )
            }
            PlayButtons(
                onPlay = { onPlay(albumSongs, albumSongs.first(), false) },
                onShuffle = { onPlay(albumSongs, albumSongs.random(), true) }
            )
        }
        itemsIndexed(albumSongs, key = { _, song -> song.id }) { index, song ->
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onPlay(albumSongs, song, false) }
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${index + 1}", color = Muted, modifier = Modifier.size(width = 34.dp, height = 20.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        song.title,
                        color = if (song.id == currentId) Blue else Color.White,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(song.artist, color = Muted, fontSize = 13.sp)
                }
                Text(formatDuration(song.durationMs), color = Muted)
            }
        }
    }
}

@Composable
private fun GenreScreen(
    name: String,
    songs: List<Song>,
    currentId: Long,
    onBack: () -> Unit,
    onPlay: (List<Song>, Song, Boolean) -> Unit
) {
    val genreSongs = remember(songs, name) { songs.filter { it.genre == name } }
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                BackTitle(name, onBack)
                Text(
                    "${genreSongs.size} músicas · ${formatTotalDuration(genreSongs.sumOf { it.durationMs })}",
                    color = Muted,
                    modifier = Modifier.padding(start = 56.dp)
                )
            }
            if (genreSongs.isNotEmpty()) {
                PlayButtons(
                    onPlay = { onPlay(genreSongs, genreSongs.first(), false) },
                    onShuffle = { onPlay(genreSongs, genreSongs.random(), true) }
                )
            }
        }
        items(genreSongs, key = { it.id }) { song ->
            SongRow(song, song.id == currentId, false, {}) { onPlay(genreSongs, song, false) }
        }
    }
}

@Composable
private fun MiniPlayer(
    song: Song,
    playing: Boolean,
    progress: Float,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onOpen: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(PhotoColor.copy(alpha = 0.34f))
            .background(Glass.copy(alpha = 0.72f))
            .border(1.dp, Line, RoundedCornerShape(20.dp))
            .clickable { onOpen() }
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(2.5.dp)
                .align(Alignment.TopStart).background(PhotoLight, RoundedCornerShape(999.dp))
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 9.dp, end = 10.dp, top = 9.dp, bottom = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = song.albumArtUri, contentDescription = null, contentScale = ContentScale.Crop,
                modifier = Modifier.size(50.dp).clip(RoundedCornerShape(13.dp)).background(SurfaceSoft2)
            )
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(song.title, color = TextMain, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(song.artist, color = Muted, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onToggle, modifier = Modifier.size(46.dp)) {
                OutlinePlayPause(playing, Modifier.size(22.dp))
            }
            IconButton(onClick = onNext, modifier = Modifier.size(46.dp)) {
                OutlineSkip(next = true, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun OutlinePlayPause(playing: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.09f
        if (playing) {
            drawLine(Color.White, Offset(size.width * 0.34f, size.height * 0.18f), Offset(size.width * 0.34f, size.height * 0.82f), stroke, StrokeCap.Round)
            drawLine(Color.White, Offset(size.width * 0.66f, size.height * 0.18f), Offset(size.width * 0.66f, size.height * 0.82f), stroke, StrokeCap.Round)
        } else {
            val path = Path().apply {
                moveTo(size.width * 0.30f, size.height * 0.16f)
                lineTo(size.width * 0.82f, size.height * 0.50f)
                lineTo(size.width * 0.30f, size.height * 0.84f)
                close()
            }
            drawPath(path, Color.White, style = Stroke(width = stroke, join = StrokeJoin.Round))
        }
    }
}

@Composable
private fun OutlineSkip(next: Boolean, modifier: Modifier = Modifier) {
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
        drawPath(path, Color.White, style = Stroke(width = stroke, join = StrokeJoin.Round))
        drawLine(Color.White, Offset(x(0.78f), size.height * 0.20f), Offset(x(0.78f), size.height * 0.80f), stroke, StrokeCap.Round)
    }
}

@Composable
private fun PlayerScreen(
    song: Song,
    playing: Boolean,
    positionMs: Long,
    durationMs: Long,
    shuffle: Boolean,
    repeat: Int,
    favorite: Boolean,
    lyricsOpen: Boolean,
    onClose: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onFavorite: () -> Unit,
    onLyrics: () -> Unit,
    onArtist: () -> Unit
) {
    val context = LocalContext.current
    val photos by produceState<List<File>>(emptyList(), song.artist) {
        value = withContext(Dispatchers.IO) { ArtistArt.photos(context, song.artist) }
    }
    var photoIndex by remember(song.artist) { mutableIntStateOf(0) }
    var interfaceVisible by remember(song.id) { mutableStateOf(true) }
    var dragTotal by remember { mutableStateOf(0f) }

    LaunchedEffect(photos, song.artist) {
        photoIndex = 0
        while (photos.size > 1) {
            delay(8000)
            photoIndex = (photoIndex + 1) % photos.size
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().background(Bg)
            .pointerInput(lyricsOpen) {
                detectVerticalDragGestures(
                    onDragStart = { dragTotal = 0f },
                    onVerticalDrag = { _, amount -> dragTotal += amount },
                    onDragEnd = {
                        if (dragTotal > 140f) {
                            if (lyricsOpen) onLyrics() else onClose()
                        }
                    }
                )
            }
    ) {
        // Foto do artista sangrando a tela inteira, estilo Groove Music.
        Crossfade(
            targetState = photos.getOrNull(photoIndex),
            animationSpec = tween(1400),
            label = "foto-artista"
        ) { photo ->
            if (photo != null) {
                AsyncImage(
                    model = photo,
                    contentDescription = song.artist,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                AsyncImage(
                    model = song.albumArtUri,
                    contentDescription = song.album,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().alpha(0.55f)
                )
            }
        }
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(
                        PhotoColor.copy(alpha = 0.30f),
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.88f)
                    )
                )
            )
        )

        if (!interfaceVisible && !lyricsOpen) {
            Box(
                modifier = Modifier.fillMaxSize().clickable { interfaceVisible = true }
                    .padding(22.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Text(
                    "${song.artist}  •  ${song.title}",
                    color = Color.White.copy(alpha = 0.94f),
                    fontSize = 26.sp, lineHeight = 36.sp, fontWeight = FontWeight.Light, letterSpacing = (-0.4).sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            return@Box
        }

        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.Filled.KeyboardArrowDown, "Fechar", tint = Color.White, modifier = Modifier.size(32.dp))
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onLyrics) {
                    Icon(
                        Icons.Filled.MenuBook, "Letra",
                        tint = if (lyricsOpen) Blue else Color.White
                    )
                }
                IconButton(onClick = onFavorite) {
                    Icon(
                        if (favorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        "Favorito",
                        tint = Color.White
                    )
                }
            }

            if (lyricsOpen) {
                LyricsView(song, positionMs, Modifier.weight(1f))
            } else {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth()
                        .clickable { interfaceVisible = false }
                        .padding(horizontal = 22.dp, vertical = 6.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Column {
                        Text(
                            song.artist.uppercase(),
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 13.sp, fontWeight = FontWeight.Bold,
                            letterSpacing = 4.4.sp,
                            modifier = Modifier.clickable { onArtist() }.padding(vertical = 6.dp)
                        )
                        Text(
                            song.title,
                            color = Color.White,
                            fontSize = 54.sp,
                            lineHeight = 62.sp,
                            letterSpacing = (-1.7).sp,
                            fontWeight = FontWeight.ExtraLight,
                            fontFamily = EmeryFont
                        )
                        Text(
                            listOf(song.album, if (song.year > 0) song.year.toString() else "")
                                .filter { it.isNotBlank() }.joinToString(" · "),
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 15.sp, fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(top = 15.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 22.dp, end = 22.dp, top = 28.dp, bottom = 18.dp)
            ) {
                var seeking by remember(song.id) { mutableStateOf<Float?>(null) }
                val progress = seeking ?: if (durationMs > 0) {
                    (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                } else 0f
                // Barra fina aprovada: trilho de 2dp, preenchido branco e bolinha de 9dp.
                Box(
                    modifier = Modifier.fillMaxWidth().height(26.dp)
                        .pointerInput(durationMs) {
                            detectTapGestures { offset ->
                                if (durationMs > 0) onSeek((offset.x / size.width * durationMs).toLong())
                            }
                        }
                        .pointerInput(durationMs) {
                            detectHorizontalDragGestures(
                                onDragStart = { seeking = (it.x / size.width).coerceIn(0f, 1f) },
                                onHorizontalDrag = { change, _ ->
                                    seeking = (change.position.x / size.width).coerceIn(0f, 1f)
                                },
                                onDragEnd = {
                                    seeking?.let { onSeek((it * durationMs).toLong()) }
                                    seeking = null
                                },
                                onDragCancel = { seeking = null }
                            )
                        },
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(modifier = Modifier.fillMaxWidth().height(2.dp).clip(RoundedCornerShape(999.dp)).background(Color.White.copy(alpha = 0.30f)))
                    Box(modifier = Modifier.fillMaxWidth(progress).height(2.dp).clip(RoundedCornerShape(999.dp)).background(Color.White.copy(alpha = 0.95f)))
                    Box(
                        modifier = Modifier.fillMaxWidth(progress).height(9.dp),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(Color.White))
                    }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(formatDuration((progress * durationMs).toLong()), color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Text(
                        "-" + formatDuration((durationMs - progress * durationMs).toLong().coerceAtLeast(0)),
                        color = Color.White.copy(alpha = 0.78f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(contentAlignment = Alignment.BottomCenter) {
                        IconButton(onClick = onShuffle, modifier = Modifier.size(54.dp)) {
                            Icon(Icons.Outlined.Shuffle, "Aleatório", tint = Color.White.copy(alpha = if (shuffle) 1f else 0.72f), modifier = Modifier.size(20.dp))
                        }
                        if (shuffle) Box(modifier = Modifier.size(4.dp).offset(y = (-6).dp).clip(CircleShape).background(Blue))
                    }
                    IconButton(onClick = onPrevious, modifier = Modifier.size(54.dp)) {
                        OutlineSkip(next = false, modifier = Modifier.size(25.dp))
                    }
                    IconButton(onClick = onToggle, modifier = Modifier.size(68.dp)) {
                        OutlinePlayPause(playing, Modifier.size(38.dp))
                    }
                    IconButton(onClick = onNext, modifier = Modifier.size(54.dp)) {
                        OutlineSkip(next = true, modifier = Modifier.size(25.dp))
                    }
                    Box(contentAlignment = Alignment.BottomCenter) {
                        IconButton(onClick = onRepeat, modifier = Modifier.size(54.dp)) {
                            Icon(Icons.Outlined.Repeat, "Repetir", tint = Color.White.copy(alpha = if (repeat != Player.REPEAT_MODE_OFF) 1f else 0.72f), modifier = Modifier.size(20.dp))
                        }
                        if (repeat == Player.REPEAT_MODE_ONE) {
                            Text("1", color = Blue, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.align(Alignment.TopEnd).offset(x = (-8).dp, y = 7.dp))
                        }
                        if (repeat != Player.REPEAT_MODE_OFF) Box(modifier = Modifier.size(4.dp).offset(y = (-6).dp).clip(CircleShape).background(Blue))
                    }
                }
            }
        }
    }
}

@Composable
private fun LyricsView(song: Song, positionMs: Long, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lines by produceState<List<LyricLine>?>(null, song.id) {
        value = withContext(Dispatchers.IO) { Lyrics.fetch(context, song) }
    }
    val listState = rememberLazyListState()
    val currentIndex = remember(lines, positionMs) {
        val list = lines ?: return@remember -1
        var index = -1
        for ((i, line) in list.withIndex()) {
            if (line.timeMs <= positionMs + 200) index = i else break
        }
        index
    }

    LaunchedEffect(currentIndex) {
        if (currentIndex >= 0) {
            listState.animateScrollToItem((currentIndex - 1).coerceAtLeast(0))
        }
    }

    val loaded = lines
    when {
        loaded == null -> Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color.White)
        }
        loaded.isEmpty() -> Box(modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
            Text("Letra não encontrada para esta música.", color = Color.White.copy(alpha = 0.85f), fontSize = 18.sp)
        }
        else -> LazyColumn(
            state = listState,
            modifier = modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(PhotoColor.copy(alpha=0.55f), Bg.copy(alpha=0.72f), Bg))),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 90.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            itemsIndexed(loaded, key = { index, line -> "$index-${line.timeMs}" }) { index, line ->
                val isCurrent = index == currentIndex
                val nextTime = loaded.getOrNull(index + 1)?.timeMs ?: (line.timeMs + 4000)
                val lineProgress = if (isCurrent && nextTime > line.timeMs) {
                    ((positionMs - line.timeMs).toFloat() / (nextTime - line.timeMs).toFloat())
                        .coerceIn(0f, 1f)
                } else if (index < currentIndex) 1f else 0f
                val words = line.text.ifBlank { "♪" }.split(" ")
                Text(
                    buildAnnotatedString {
                        words.forEachIndexed { wordIndex, word ->
                            val wordStart = wordIndex.toFloat() / words.size.coerceAtLeast(1)
                            val wordEnd = (wordIndex + 1).toFloat() / words.size.coerceAtLeast(1)
                            val lit = when {
                                !isCurrent && index < currentIndex -> 0.42f
                                !isCurrent -> 0.34f
                                lineProgress >= wordEnd -> 1f
                                lineProgress <= wordStart -> 0.38f
                                else -> 0.38f + 0.62f * ((lineProgress - wordStart) / (wordEnd - wordStart))
                            }
                            withStyle(SpanStyle(color = Color.White.copy(alpha = lit))) {
                                append(word)
                            }
                            if (wordIndex < words.lastIndex) append(" ")
                        }
                    },
                    fontSize = if (isCurrent) 34.sp else 30.sp,
                    lineHeight = 40.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
