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
internal fun BottomBar(tab: Tab, detailOpen: Boolean, onSelect: (Tab) -> Unit) {
    Box(modifier = Modifier.fillMaxWidth()) {
        BottomBarContent(tab, detailOpen, onSelect)
        // Pilula de desfazer sobre a barra: desfavoritar, remover
        // da playlist e mexer na fila nao sao caminho sem volta.
        // Dentro da folha da fila a mesma pilula aparece nela,
        // porque esta fica atras do veu da folha.
        val undoMessage = UndoState.message
        var lastUndoMessage by remember { mutableStateOf("") }
        LaunchedEffect(undoMessage) {
            if (undoMessage != null) lastUndoMessage = undoMessage
        }
        LaunchedEffect(UndoState.serial) {
            if (UndoState.message != null) {
                delay(4200)
                UndoState.dismiss()
            }
        }
        AnimatedVisibility(
            visible = undoMessage != null,
            enter = fadeIn(tween(260)) +
                slideInVertically(spring(dampingRatio = 0.82f, stiffness = 340f)) { it / 2 },
            exit = fadeOut(tween(220)) + slideOutVertically(tween(220)) { it / 2 },
            modifier = Modifier.align(Alignment.TopCenter)
                .offset(y = (-64).dp)
        ) {
            Row(
                modifier = Modifier.clip(RoundedCornerShape(999.dp))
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
    }
}

@Composable
private fun BottomBarContent(tab: Tab, detailOpen: Boolean, onSelect: (Tab) -> Unit) {
    // .barra-inferior + .nav-item do aprovado: vidro, linha no topo,
    // icone de linha 23dp, ativo sobe e cresce um fio na cor clara,
    // rotulo 11sp bold. Sem pilula do Material.
    val glass = ThemeState.colors.glass
    Column(
        modifier = Modifier.fillMaxWidth()
            .liveBackground { lerp(glass, TintState.deep.copy(alpha = 0.55f), if (TintState.active) 0.30f else 0f) }
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(ThemeState.colors.line))
        Row(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding()
                .padding(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 8.dp)
        ) {
            Tab.entries.forEach { item ->
                val active = tab == item && !detailOpen
                Column(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                        .tap { onSelect(item) }
                        .padding(top = 7.dp, bottom = 5.dp, start = 2.dp, end = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    val iconColor by animateColorAsState(
                        if (active) TintState.accent else ThemeState.colors.faint,
                        spring(dampingRatio = 0.9f, stiffness = 380f), label = "nav-icone"
                    )
                    val iconScale by animateFloatAsState(
                        if (active) 1.1f else 1f,
                        spring(dampingRatio = 0.62f, stiffness = 420f), label = "nav-escala"
                    )
                    val labelColor by animateColorAsState(
                        if (active) ThemeState.colors.text else ThemeState.colors.faint,
                        spring(dampingRatio = 0.9f, stiffness = 380f), label = "nav-rotulo"
                    )
                    LineIcon(
                        when (item) {
                            Tab.Inicio -> LineIcons.home
                            Tab.Musicas -> LineIcons.music
                            Tab.Albuns -> LineIcons.album
                            Tab.Artistas -> LineIcons.person
                            Tab.Generos -> LineIcons.genres
                        },
                        color = iconColor,
                        modifier = Modifier.size(23.dp).graphicsLayer {
                            scaleX = iconScale; scaleY = iconScale
                            translationY = if (active) -1f else 0f
                        }
                    )
                    Text(
                        item.label,
                        color = labelColor,
                        fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        letterSpacing = 0.11.sp, fontFamily = EmeryFont
                    )
                }
            }
        }
    }
}
@Composable
internal fun Header(searchOpen: Boolean = false, settingsOpen: Boolean = false, onSearch: () -> Unit, onSettings: () -> Unit) {
    // .cabecalho + .marca + .icone-topo do aprovado.
    Row(
        modifier = Modifier.fillMaxWidth()
            .statusBarsPadding().height(62.dp).padding(start = 20.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            buildAnnotatedString {
                // Nome do aplicativo: e. music, e com o ponto azul
                // como no icone, music apagado.
                withStyle(SpanStyle(color = ThemeState.colors.text, fontWeight = FontWeight.Medium)) { append("e") }
                withStyle(SpanStyle(color = Blue, fontWeight = FontWeight.Medium)) { append(".") }
                withStyle(SpanStyle(color = ThemeState.colors.muted, fontWeight = FontWeight.Light, fontSize = 21.sp)) { append(" music") }
            },
            fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.91).sp, fontFamily = BrandFont,
            modifier = Modifier.weight(1f)
        )
        // Ativo so iluminado na cor do album, sem circulo generico e
        // sem pontinho embaixo: iluminado ja basta.
        val accent = TintState.accent
        val searchColor by animateColorAsState(
            if (searchOpen) accent else ThemeState.colors.text,
            spring(dampingRatio = 0.9f, stiffness = 380f), label = "lupa-cor"
        )
        val searchScale by animateFloatAsState(
            if (searchOpen) 1.12f else 1f,
            spring(dampingRatio = 0.62f, stiffness = 420f), label = "lupa-escala"
        )
        val settingsColor by animateColorAsState(
            if (settingsOpen) accent else ThemeState.colors.text,
            spring(dampingRatio = 0.9f, stiffness = 380f), label = "engrenagem-cor"
        )
        val settingsScale by animateFloatAsState(
            if (settingsOpen) 1.12f else 1f,
            spring(dampingRatio = 0.62f, stiffness = 420f), label = "engrenagem-escala"
        )
        // Toque duplo rapido nao alterna a busca duas vezes nem
        // empilha configuracoes: a navegacao em si mora no App,
        // aqui so o dedo repetido e ignorado por um instante.
        var lastTapAt by remember { mutableLongStateOf(0L) }
        fun guarded(action: () -> Unit) {
            val now = System.currentTimeMillis()
            if (now - lastTapAt < 350L) return
            lastTapAt = now
            action()
        }
        Box(
            modifier = Modifier.size(42.dp).clip(CircleShape).tap { guarded(onSearch) },
            contentAlignment = Alignment.Center
        ) {
            LineIcon(
                LineIcons.search, searchColor,
                Modifier.size(21.dp).graphicsLayer { scaleX = searchScale; scaleY = searchScale }, 1.9f
            )
        }
        Spacer(Modifier.size(4.dp))
        Box(
            modifier = Modifier.size(42.dp).clip(CircleShape).tap { guarded(onSettings) },
            contentAlignment = Alignment.Center
        ) {
            LineIcon(
                LineIcons.settings, settingsColor,
                Modifier.size(21.dp).graphicsLayer { scaleX = settingsScale; scaleY = settingsScale }, 1.8f
            )
        }
    }
}
@Composable
internal fun LoadingScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = TintState.accent)
        Spacer(Modifier.height(18.dp))
        Text("Lendo suas músicas", color = ThemeState.colors.text, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Text("Um instante, estamos olhando a biblioteca do aparelho.", color = ThemeState.colors.muted)
    }
}

@Composable
internal fun EmptyLibrary(onRetry: () -> Unit, onFolder: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Nenhuma música encontrada", color = ThemeState.colors.text, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        Text(
            "Permita o acesso às músicas ou selecione a pasta onde elas estão.",
            color = ThemeState.colors.muted
        )
        Spacer(Modifier.height(22.dp))
        Button(onClick = onFolder, colors = ButtonDefaults.buttonColors(containerColor = ThemeState.colors.text, contentColor = ThemeState.colors.bg)) {
            Text("Selecionar pasta das músicas")
        }
        TextButton(onClick = onRetry) { Text("Permitir acesso às músicas", color = ThemeState.colors.text) }
    }
}

