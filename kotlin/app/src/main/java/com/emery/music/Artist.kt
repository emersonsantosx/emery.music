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


/** Musicas do artista na ordem da pagina dele: album mais novo
 *  primeiro, sem ano no fim, faixas na ordem do disco. Segurar o
 *  artista usa a mesma ordem, sem inventar outra. */
internal fun artistSongsOrdered(songs: List<Song>, name: String): List<Song> {
    // Pela chave normalizada: grafia com ou sem acento e o mesmo
    // artista, igual a grade e a busca agrupam.
    val key = normalize(name)
    val mine = songs.filter { it.artistKey == key }
    val albumYear = mine.groupBy { it.albumKey }.mapValues { (_, group) ->
        mostFrequent(group.map { it.year }.filter { it > 0 }) ?: 0
    }
    val albums = mine.distinctBy { it.albumKey }
        .sortedWith(
            compareByDescending<Song> { albumYear[it.albumKey] ?: 0 }
                .thenBy { it.albumTitleKey }
        )
    val order = albums.mapIndexed { index, song -> song.albumKey to index }.toMap()
    return mine.distinctBy { it.id }
        .sortedWith(compareBy<Song> { order[it.albumKey] ?: 0 }.thenBy { it.track })
}

/** Ver todas e Sobre expandido guardados por artista, fora da
 *  tela: abrir um album e voltar encontra a pagina como estava,
 *  sem recolher as musicas nem perder a posicao. */
internal object ArtistPageState {
    private val allSongs = mutableMapOf<String, Boolean>()
    private val expandedBio = mutableMapOf<String, Boolean>()
    fun allSongs(name: String): Boolean = allSongs[normalize(name)] == true
    fun setAllSongs(name: String, value: Boolean) {
        allSongs[normalize(name)] = value
    }
    fun expandedBio(name: String): Boolean = expandedBio[normalize(name)] == true
    fun setExpandedBio(name: String, value: Boolean) {
        expandedBio[normalize(name)] = value
    }
}

@Composable
internal fun ArtistScreen(
    name: String,
    songs: List<Song>,
    currentId: Long,
    favorites: Set<Long>,
    onFavorite: (Song) -> Unit,
    onBack: () -> Unit,
    onPlay: (List<Song>, Song, Boolean?) -> Unit,
    onAlbum: (String) -> Unit,
    onMore: ((Song) -> Unit)? = null,
    onAlbumOptions: (String) -> Unit = {},
    // Rolagem da pagina e da fileira de albuns guardadas na pilha
    // do App: abrir um album e voltar encontra o artista onde
    // estava, sem cair no topo.
    listState: LazyListState = rememberLazyListState(),
    albumsRowState: LazyListState = rememberLazyListState()
) {
    val context = LocalContext.current
    // Album mais novo primeiro; sem ano fica no fim. Faixas na ordem do disco.
    val albums = remember(songs, name) {
        val key = normalize(name)
        val mine = songs.filter { it.artistKey == key }
        val byAlbum = mine.groupBy { it.albumKey }
        // Representante e ano frequente por album, nao a primeira
        // faixa que aparecer com a tag divergente.
        byAlbum.values.map { albumRepresentative(it) }
            .sortedWith(
                compareByDescending<Song> { song ->
                    mostFrequent(
                        byAlbum[song.albumKey].orEmpty()
                            .map { it.year }.filter { it > 0 }
                    ) ?: 0
                }.thenBy { it.albumTitleKey }
            )
    }
    val albumYears = remember(songs, name) {
        val key = normalize(name)
        songs.filter { it.artistKey == key }.groupBy { it.albumKey }
            .mapValues { (_, group) ->
                mostFrequent(group.map { it.year }.filter { it > 0 }) ?: 0
            }
    }
    val artistSongs = remember(songs, name, albums) {
        artistSongsOrdered(songs, name)
    }
    val identity = remember(songs, name) {
        ArtistIdentityCache.identity(name, songs)
    }
    // Foto e biografia nunca derrubam a pagina: erro vira ausencia.
    // A pagina usa so a foto principal (thumb): baixar a galeria
    // inteira do reprodutor aqui gastava rede e bateria sem uso.
    // O cache ja guardado entra como reserva imediata, lido uma vez
    // por artista, nao a cada recomposicao na thread principal.
    // Cache lido fora da thread principal; a miniatura ja vista
    // na grade entra na hora, sem piscar o fundo vazio.
    val cachedPhotos by produceState<List<File>>(emptyList(), name) {
        value = try {
            withContext(Dispatchers.IO) { ArtistArt.cachedPhotos(context, name) }
        } catch (_: Exception) { emptyList() }
    }
    val mainPhoto by produceState<File?>(ArtistThumbCache.get(name), name, identity) {
        value = try {
            withContext(Dispatchers.IO) { ArtistArt.thumb(context, name, identity) }
        } catch (_: Exception) { null }
        ArtistThumbCache.put(name, value)
    }
    val hero = mainPhoto ?: cachedPhotos.firstOrNull()
    // Enquadramento ajustado da previa aprovada: a foto entra inteira
    // na largura e a altura acompanha a proporcao dela, quadrada na
    // foto oficial da Deezer. Antes a caixa era mais alta que a foto,
    // ampliava e cortava cerca de 5% de cada lateral, justo quem
    // estava na ponta do grupo.
    val heroAspect = remember(hero?.absolutePath, hero?.length()) {
        hero?.let { photoAspect(it) }?.takeIf { it > 0f } ?: 1f
    }
    val heroAspectAnimated by animateFloatAsState(heroAspect, tween(520), label = "foto-artista-proporcao")
    val photoColor by produceState<Color?>(null, hero) {
        value = withContext(Dispatchers.IO) { hero?.let { extractPhotoColor(it) } }
    }
    val biography by produceState<String?>(null, name, identity) {
        value = null
        value = try {
            withContext(Dispatchers.IO) { Biography.fetch(context, name, identity) }
        } catch (_: Exception) { null }
    }
    var expanded by remember(name) {
        mutableStateOf(ArtistPageState.expandedBio(name))
    }
    var allSongs by remember(name) {
        mutableStateOf(ArtistPageState.allSongs(name))
    }

    val c = ThemeState.colors
    val light = ThemeState.light
    val target = photoColor?.let {
        lerp(c.bg, adjustedTint(it, light, deep = true), if (light) 0.16f else 0.34f)
    } ?: c.bg
    val page by animateColorAsState(target, tween(520), label = "fundo-artista")
    val scrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }
    val barAlpha by animateFloatAsState(if (scrolled) 1f else 0f, tween(220), label = "barra-artista")

    Box(modifier = Modifier.fillMaxSize().background(page)) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = LayoutState.bottomPad + 18.dp)
        ) {
            item(contentType = "topo") {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Foto inteira na largura, sem corte lateral, que se
                    // desfaz na cor dela mais embaixo, com o nome por cima.
                    Box(modifier = Modifier.fillMaxWidth().aspectRatio(heroAspectAnimated)) {
                        val image = hero
                        if (image != null) {
                            SizedImage(image, 1200, Modifier.fillMaxSize(), name)
                        } else {
                            Box(modifier = Modifier.fillMaxSize().background(c.card))
                        }
                        Box(
                            modifier = Modifier.fillMaxSize().background(
                                Brush.verticalGradient(
                                    0.68f to Color.Transparent,
                                    0.89f to page.copy(alpha = 0.72f),
                                    1f to page
                                )
                            )
                        )
                        Text(
                            name, color = c.text, fontSize = 40.sp, lineHeight = 46.sp,
                            letterSpacing = (-1.2).sp, fontWeight = FontWeight.ExtraBold,
                            fontFamily = EmeryFont, maxLines = 2, overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        )
                    }
                    Text(
                        listOf(
                            mostFrequent(
                                artistSongs.map { it.genre }.filter { it.isNotBlank() }
                            ) ?: "",
                            songsLabel(artistSongs.size),
                            albumsLabel(albums.size)
                        ).filter { it.isNotBlank() }.joinToString(" · "),
                        color = c.muted, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold,
                        fontFamily = EmeryFont, modifier = Modifier.padding(top = 4.dp)
                    )
                    if (artistSongs.isNotEmpty()) {
                        Row(
                            modifier = Modifier.padding(top = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.height(48.dp).width(156.dp)
                                    .clip(RoundedCornerShape(999.dp)).background(c.text)
                                    .tap { onPlay(artistSongs, artistSongs.first(), false) },
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinePlayPause(false, Modifier.size(18.dp), c.bg)
                                Text(
                                    "Tocar", color = c.bg, fontSize = 15.5.sp, fontWeight = FontWeight.Bold,
                                    fontFamily = EmeryFont, modifier = Modifier.padding(start = 10.dp)
                                )
                            }
                            Box(
                                modifier = Modifier.size(48.dp).clip(CircleShape)
                                    .background(c.text.copy(alpha = 0.10f))
                                    .tap { onPlay(artistSongs, artistSongs.random(), true) },
                                contentAlignment = Alignment.Center
                            ) { LineIcon(LineIcons.shuffle, c.text, Modifier.size(20.dp), 1.8f) }
                        }
                    }
                    if (artistSongs.isEmpty()) {
                        Text(
                            "Este artista não está mais na biblioteca.",
                            color = c.muted, fontSize = 14.5.sp, lineHeight = 21.sp,
                            fontWeight = FontWeight.Medium, fontFamily = EmeryFont,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(
                                start = 32.dp, end = 32.dp, top = 16.dp
                            )
                        )
                    }
                    Spacer(Modifier.height(28.dp))
                }
            }
            item(contentType = "cabeca") {
                SectionHead(
                    "Músicas",
                    actionLabel = if (allSongs) "Mostrar menos" else "Ver todas",
                    onSeeAll = if (artistSongs.size > 5) ({
                        allSongs = !allSongs
                        ArtistPageState.setAllSongs(name, allSongs)
                    }) else null
                )
                Spacer(Modifier.height(8.dp))
            }
            items(
                if (allSongs) artistSongs else artistSongs.take(5),
                key = { it.id }, contentType = { "musica" }
            ) { song ->
                SongRow(song, song.id == currentId, song.id in favorites, { onFavorite(song) },
                    { onPlay(artistSongs, song, null) },
                    onMore = onMore?.let { more -> { more(song) } })
            }
            item(contentType = "albuns") {
                Spacer(Modifier.height(28.dp))
                SectionHead("Álbuns")
                Spacer(Modifier.height(12.dp))
                LazyRow(
                    state = albumsRowState,
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(albums, key = { it.albumKey }, contentType = { "album" }) { song ->
                        Column(modifier = Modifier.width(158.dp).clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)).press(onClick = { onAlbum(song.albumKey) }, onLongPress = { onAlbumOptions(song.albumKey) })) {
                            SizedImage(
                                song.albumArtUri, 480,
                                Modifier.size(158.dp).clip(RoundedCornerShape(14.dp)).background(c.surface2),
                                song.album
                            )
                            Text(song.album, color = c.text, fontWeight = FontWeight.Bold, fontSize = 14.sp, fontFamily = EmeryFont, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 9.dp))
                            val albumYear = albumYears[song.albumKey] ?: 0
                            if (albumYear > 0) Text(albumYear.toString(), color = c.muted, fontSize = 12.5.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont)
                        }
                    }
                }
            }
            item(contentType = "sobre") {
                val bio = biography
                if (!bio.isNullOrBlank()) {
                    Column(
                        modifier = Modifier.padding(top = 28.dp).tap {
                            expanded = !expanded
                            ArtistPageState.setExpandedBio(name, expanded)
                        }
                    ) {
                        SectionHead("Sobre")
                        val bioText = remember(bio) {
                            bio.take(5000).split(Regex("\\n\\s*\\n"))
                                .map { it.trim().replace(Regex("\\s*\\n\\s*"), " ") }
                                .filter { it.isNotBlank() }
                                .joinToString("\n\n")
                        }
                        Text(
                            bioText,
                            color = c.muted, fontSize = 15.sp, lineHeight = 23.sp,
                            fontWeight = FontWeight.Medium, fontFamily = EmeryFont,
                            maxLines = if (expanded) Int.MAX_VALUE else 4,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp)
                        )
                        Text(
                            if (expanded) "Ler menos" else "Ler mais",
                            color = c.text, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                            fontFamily = EmeryFont,
                            modifier = Modifier.padding(start = 20.dp, top = 8.dp, bottom = 8.dp)
                        )
                    }
                }
                Spacer(Modifier.height(30.dp))
            }
        }
        // Barra que surge ao rolar, com o nome do artista.
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(page.copy(alpha = 0.97f * barAlpha))
                .statusBarsPadding().height(60.dp)
        ) {
            Text(
                name, color = c.text.copy(alpha = barAlpha), fontSize = 17.sp,
                fontWeight = FontWeight.Bold, fontFamily = EmeryFont, maxLines = 1,
                overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center).fillMaxWidth().padding(horizontal = 68.dp)
            )
            Box(
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 14.dp)
                    .size(44.dp).clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.34f * (1f - barAlpha)))
                    .tap { onBack() },
                contentAlignment = Alignment.Center
            ) {
                LineIcon(
                    LineIcons.chevronLeft, lerp(Color.White, c.text, barAlpha),
                    Modifier.size(23.dp), 2.1f
                )
            }
        }
    }
}

