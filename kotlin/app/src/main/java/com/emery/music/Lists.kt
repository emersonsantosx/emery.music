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
internal fun BackTitle(title: String, onBack: () -> Unit) {
    Column {
        Row(
            modifier = Modifier.clip(RoundedCornerShape(999.dp)).tap { onBack() }
                .padding(start = 6.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LineIcon(LineIcons.chevronLeft, ThemeState.colors.muted, Modifier.size(19.dp), 2f)
            Spacer(Modifier.size(4.dp))
            Text("Voltar", color = ThemeState.colors.muted, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont)
        }
        Text(
            title, color = ThemeState.colors.text, fontSize = 38.sp, lineHeight = 46.sp,
            letterSpacing = (-1.14).sp, fontWeight = FontWeight.ExtraLight, fontFamily = EmeryFont,
            modifier = Modifier.padding(start = 8.dp, top = 6.dp)
        )
    }
}
@Composable
internal fun PlayButtons(onPlay: () -> Unit, onShuffle: () -> Unit, tall: Boolean = false) {
    // .acoes-lista + .botao-acao do aprovado: pilulas de 46dp, principal
    // na cor do texto, secundaria em superficie com linha, icone 17dp.
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.weight(1f).height(if (tall) 52.dp else 46.dp).clip(RoundedCornerShape(999.dp))
                .background(ThemeState.colors.text).tap { onPlay() },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LineIcon(LineIcons.playFill, ThemeState.colors.bg, Modifier.size(17.dp))
            Spacer(Modifier.size(8.dp))
            Text("Tocar", color = ThemeState.colors.bg, fontWeight = FontWeight.Bold, fontSize = if (tall) 15.5.sp else 14.5.sp, fontFamily = EmeryFont)
        }
        Row(
            modifier = Modifier.weight(1f).height(if (tall) 52.dp else 46.dp).clip(RoundedCornerShape(999.dp))
                .background(ThemeState.colors.surface)
                .border(1.dp, ThemeState.colors.line, RoundedCornerShape(999.dp))
                .tap { onShuffle() },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LineIcon(LineIcons.shuffle, ThemeState.colors.text, Modifier.size(17.dp), 1.9f)
            Spacer(Modifier.size(8.dp))
            Text("Aleatório", color = ThemeState.colors.text, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, fontFamily = EmeryFont)
        }
    }
}
/** Mosaico de playlist preenchendo o cartao inteiro: duas capas
 *  lado a lado em altura cheia, tres com a primeira em altura
 *  cheia e as outras duas empilhadas, quatro em grade. Antes 2
 *  ou 3 capas deixavam quartos cinza vazios no cartao. */
@Composable
internal fun PlaylistMosaic(covers: List<Song>, title: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(ThemeState.colors.surface2),
        contentAlignment = Alignment.Center
    ) {
        when {
            covers.isEmpty() ->
                LineIcon(LineIcons.listPlay, ThemeState.colors.faint, Modifier.size(40.dp), 1.7f)
            covers.size == 1 ->
                SizedImage(covers[0].albumArtUri, 540, Modifier.fillMaxSize(), title)
            covers.size == 2 -> Row(modifier = Modifier.fillMaxSize()) {
                covers.forEach { cover ->
                    SizedImage(cover.albumArtUri, 384, Modifier.weight(1f).fillMaxSize(), title)
                }
            }
            covers.size == 3 -> Row(modifier = Modifier.fillMaxSize()) {
                SizedImage(covers[0].albumArtUri, 384, Modifier.weight(1f).fillMaxSize(), title)
                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    SizedImage(covers[1].albumArtUri, 384, Modifier.weight(1f).fillMaxSize(), title)
                    SizedImage(covers[2].albumArtUri, 384, Modifier.weight(1f).fillMaxSize(), title)
                }
            }
            else -> Column(modifier = Modifier.fillMaxSize()) {
                covers.take(4).chunked(2).forEach { rowCovers ->
                    Row(modifier = Modifier.weight(1f)) {
                        rowCovers.forEach { cover ->
                            SizedImage(cover.albumArtUri, 384, Modifier.weight(1f).fillMaxSize(), title)
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun SongRow(
    song: Song,
    current: Boolean,
    favorite: Boolean,
    onFavorite: () -> Unit,
    onPlay: () -> Unit,
    onMore: (() -> Unit)? = null,
    onRemove: (() -> Unit)? = null,
    showFavorite: Boolean = true,
    // Arrastar para reordenar, so onde a ordem e do usuario,
    // a playlist: pegada a direita no mesmo desenho da fila,
    // linha levantada acompanhando o dedo. Sem pegada a linha
    // fica exatamente como aprovada.
    dragModifier: Modifier? = null,
    dragging: Boolean = false,
    dragOffset: Float = 0f,
    itemModifier: Modifier = Modifier
) {
    // Chamadas estaveis por musica: lambda nova a cada
    // recomposicao impedia a linha de ser pulada na rolagem.
    val latestFavorite by rememberUpdatedState(favorite)
    val latestOnFavorite by rememberUpdatedState(onFavorite)
    val latestOnPlay by rememberUpdatedState(onPlay)
    val latestOnMore by rememberUpdatedState(onMore)
    val latestOnRemove by rememberUpdatedState(onRemove)
    val favoriteClick = remember(song.id) {
        {
            val wasFavorite = latestFavorite
            latestOnFavorite()
            // Desfavoritar sem volta era toque perdido: aviso com
            // desfazer, que favorita de novo pelo mesmo caminho.
            if (wasFavorite) {
                UndoState.show("Removida das Favoritas") { latestOnFavorite() }
            }
        }
    }
    val playClick = remember(song.id) { { latestOnPlay() } }
    // Tipo explicito: sem ele a lambda infere Unit anulavel do
    // invoke seguro e o press, que espera Unit, nao compila.
    val moreClick: () -> Unit = remember(song.id) { { latestOnMore?.invoke() } }
    val removeClick: () -> Unit = remember(song.id) { { latestOnRemove?.invoke() } }
    // Grade fixa da linha: capa alinhada a 20 da esquerda, duracao
    // numa coluna de 40 alinhada a direita, respiro de 4, coracao e
    // tres pontos em caixas iguais de 36, icone dos pontos terminando
    // a 20 da direita. Antes cada elemento tinha um respiro proprio
    // e o conjunto ficava proximo e afastado sem sentido.
    Row(
        // Segurar abre a mesma folha dos tres pontinhos, como no
        // Apple Music e no YouTube Music, em toda tela com a linha.
        modifier = itemModifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp)
            .then(
                // So a linha reordenavel ganha a camada do
                // arrasto; nas outras telas nada muda.
                if (dragModifier != null) Modifier.graphicsLayer {
                    translationY = if (dragging) dragOffset else 0f
                    shadowElevation = if (dragging) 10f else 0f
                    shape = RoundedCornerShape(16.dp)
                    clip = dragging
                } else Modifier
            )
            .clip(RoundedCornerShape(16.dp))
            // Fundo opaco ao arrastar, igual a fila: o translucido
            // deixava a vizinha aparecer por dentro da linha.
            .background(if (dragging) ThemeState.colors.card else Color.Transparent)
            .then(
                if (dragging) Modifier.border(
                    1.dp, ThemeState.colors.line, RoundedCornerShape(16.dp)
                ) else Modifier
            )
            .press(onClick = playClick, onLongPress = moreClick)
            .padding(vertical = 7.dp).height(52.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SizedImage(song.albumArtUri, 156, Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(ThemeState.colors.surface2))
        Column(modifier = Modifier.weight(1f).padding(start = 13.dp, end = 10.dp)) {
            val titleColor by animateColorAsState(
                if (current) TintState.accent else ThemeState.colors.text,
                spring(dampingRatio = 0.9f, stiffness = 340f), label = "musica-atual"
            )
            Text(
                song.title,
                color = titleColor,
                fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.15).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${song.artist} · ${song.album}",
                color = ThemeState.colors.muted,
                fontSize = 13.sp, fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            formatDuration(song.durationMs), color = ThemeState.colors.faint,
            fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont,
            textAlign = TextAlign.End,
            modifier = Modifier.width(40.dp)
        )
        Spacer(Modifier.width(4.dp))
        // Coracao honesto: antes eram tres pontos que alternavam favorito
        // sem dizer nada, toque que parecia nao fazer o que prometia.
        Scoped {
            if (showFavorite) Box(
                modifier = Modifier.size(width = 36.dp, height = 44.dp).clip(CircleShape)
                    .press(haptic = false, onClick = favoriteClick, onLongPress = {}),
                contentAlignment = Alignment.Center
            ) {
                LineIcon(
                    if (favorite) LineIcons.heartFill else LineIcons.heart,
                    if (favorite) TintState.accent else ThemeState.colors.faint,
                    Modifier.size(19.dp), 1.8f
                )
            }
        }
        if (onMore != null) Box(
            modifier = Modifier.size(width = 36.dp, height = 44.dp).clip(CircleShape)
                .press(haptic = false, onClick = moreClick, onLongPress = {}),
            contentAlignment = Alignment.Center
        ) {
            LineIcon(LineIcons.points, ThemeState.colors.muted, Modifier.size(19.dp))
        }
        if (onRemove != null) Box(
            modifier = Modifier.size(width = 36.dp, height = 44.dp).clip(CircleShape)
                .press(haptic = false, onClick = removeClick, onLongPress = {}),
            contentAlignment = Alignment.Center
        ) {
            LineIcon(LineIcons.close, ThemeState.colors.muted, Modifier.size(16.dp), 2f)
        }
        if (dragModifier != null) Box(
            modifier = Modifier.size(width = 36.dp, height = 44.dp)
                .then(dragModifier),
            contentAlignment = Alignment.Center
        ) {
            LineIcon(LineIcons.grip, ThemeState.colors.faint, Modifier.size(19.dp), 1.8f)
        }
    }
}

@Composable
internal fun SongList(
    title: String,
    subtitle: String? = null,
    songs: List<Song>,
    currentId: Long,
    favorites: Set<Long>,
    onFavorite: (Song) -> Unit,
    onPlay: (Song) -> Unit,
    onPlayAll: (() -> Unit)? = null,
    onShuffle: (() -> Unit)? = null,
    onMore: ((Song) -> Unit)? = null,
    sortLabel: String? = null,
    onSort: (() -> Unit)? = null,
    // Secao da ordenacao: musicas e favoritas dividem a lista,
    // mas trocar a ordem de uma nao pode rolar a outra ao topo.
    sortSection: String = "musicas",
    // Rolagem guardada no App, para voltar de uma pagina onde estava.
    listState: LazyListState = rememberLazyListState()
) {
    val topVeilState = listState
    ReportTopVeil(topVeilState)
    if (sortLabel != null) {
        ScrollTopOnSortChange(sortSection, sortLabel) { listState.scrollToItem(0) }
    }
    LazyColumn(
        state = topVeilState,
        modifier = Modifier.fillMaxSize(),
        // Titulo e contagem fixos no cabecalho, respiro reservado;
        // Tocar e Aleatorio rolam e derretem no veu como o resto.
        contentPadding = PaddingValues(top = LayoutState.topPad + LayoutState.fixedBlock, bottom = LayoutState.bottomPad + 18.dp)
    ) {
        item(contentType = "cabeca") {
            if (onPlayAll != null && onShuffle != null && songs.isNotEmpty()) {
                PlayButtons(onPlayAll, onShuffle)
            }
            if (sortLabel != null && onSort != null && songs.isNotEmpty()) {
                // Sem Tocar e Aleatorio acima, Favoritas, a
                // pilula ganha o respiro que os botoes dariam.
                Row(
                    modifier = Modifier.padding(
                        start = 20.dp,
                        top = if (onPlayAll == null) 18.dp else 0.dp,
                        bottom = 14.dp
                    )
                ) {
                    SortPill(sortLabel, onSort)
                }
            }
        }
        if (songs.isEmpty()) {
            // Favoritas vazia era tela em branco sem saida: estado
            // vazio dizendo como a primeira musica entra aqui. A
            // barra de baixo continua sendo a saida da pagina.
            item(contentType = "vazio") {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .padding(start = 32.dp, end = 32.dp, top = 64.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(76.dp).clip(CircleShape)
                            .border(1.5.dp, ThemeState.colors.line, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        LineIcon(LineIcons.heart, ThemeState.colors.faint, Modifier.size(30.dp), 1.8f)
                    }
                    Text(
                        if (title == "Favoritas") {
                            "Nenhuma música nas Favoritas ainda"
                        } else {
                            "Nada por aqui ainda"
                        },
                        color = ThemeState.colors.text, fontSize = 19.sp, lineHeight = 25.sp,
                        fontWeight = FontWeight.Bold, fontFamily = EmeryFont,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 20.dp)
                    )
                    Text(
                        if (title == "Favoritas") {
                            "Toque no coração de uma música para ela aparecer aqui."
                        } else {
                            "Volte pela barra de baixo para continuar ouvindo."
                        },
                        color = ThemeState.colors.muted, fontSize = 14.5.sp, lineHeight = 21.sp,
                        fontWeight = FontWeight.Medium, fontFamily = EmeryFont,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
        items(songs, key = { it.id }, contentType = { "musica" }) { song ->
            SongRow(song, song.id == currentId, song.id in favorites, { onFavorite(song) }, { onPlay(song) },
                onMore = onMore?.let { more -> { more(song) } })
        }
    }
}


