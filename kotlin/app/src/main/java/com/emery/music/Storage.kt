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
import androidx.compose.foundation.layout.fillMaxHeight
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
import coil.annotation.ExperimentalCoilApi

/* Armazenamento: quanto os downloads ocupam, limpar e limitar. */

internal fun formatBytes(bytes: Long): String {
    val mb = bytes / (1024.0 * 1024.0)
    return when {
        bytes <= 0L -> "0 MB"
        mb < 0.1 -> "menos de 0,1 MB"
        else -> String.format(java.util.Locale("pt", "BR"), "%.1f MB", mb)
    }
}

private val kindColors = mapOf(
    CacheKind.PHOTOS to Color(0xFF8A5CF6),
    CacheKind.COVERS to Color(0xFF2E9E8A),
    CacheKind.LYRICS to Color(0xFFE0784A),
    CacheKind.BIOS to Color(0xFF4A8AE0)
)

@OptIn(ExperimentalCoilApi::class)
@Composable
internal fun StorageScreen(
    onBack: () -> Unit,
    onNotice: (String) -> Unit,
    // Capas tiradas dos arquivos da pasta voltam relendo a biblioteca.
    onCoversCleared: () -> Unit,
    listState: LazyListState = rememberLazyListState()
) {
    val c = ThemeState.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var sizes by remember { mutableStateOf<Map<CacheKind, Long>?>(null) }
    var version by remember { mutableIntStateOf(0) }
    var limit by remember { mutableIntStateOf(CacheStore.limitMb(context)) }
    var confirmAll by remember { mutableStateOf(false) }
    LaunchedEffect(version) {
        sizes = withContext(Dispatchers.IO) {
            CacheKind.entries.associateWith { CacheStore.size(context, it) }
        }
    }
    // O segundo toque vale por alguns segundos so.
    LaunchedEffect(confirmAll) {
        if (confirmAll) { delay(4000); confirmAll = false }
    }

    fun clear(kinds: List<CacheKind>) {
        scope.launch {
            withContext(Dispatchers.IO) {
                if (CacheKind.COVERS in kinds) {
                    context.imageLoaderCaches()
                }
                kinds.forEach { CacheStore.clear(context, it) }
            }
            version++
            onNotice("Espaço liberado")
            if (CacheKind.COVERS in kinds) onCoversCleared()
        }
    }

    val total = sizes?.values?.sum() ?: 0L
    ReportTopVeil(listState)
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp, end = 20.dp,
            top = LayoutState.topPad + 12.dp, bottom = LayoutState.bottomPad + 36.dp
        )
    ) {
        item {
            Row(
                modifier = Modifier.tap { onBack() }.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LineIcon(LineIcons.chevronLeft, c.muted, Modifier.size(19.dp), 2f)
                Text(
                    "Voltar", color = c.muted, fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                )
            }
            Text(
                "Armazenamento", color = c.text, fontSize = 36.sp, lineHeight = 44.sp,
                letterSpacing = (-1.1).sp, fontWeight = FontWeight.ExtraLight,
                fontFamily = EmeryFont, modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                if (sizes == null) "Calculando…"
                else "${formatBytes(total)} em downloads do aplicativo",
                color = c.muted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                fontFamily = EmeryFont, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
            )
            // Barra dividida na proporcao de cada tipo.
            Row(
                modifier = Modifier.fillMaxWidth().height(12.dp)
                    .clip(RoundedCornerShape(999.dp)).background(c.surface2)
            ) {
                sizes?.forEach { (kind, size) ->
                    if (size > 0 && total > 0) {
                        Box(
                            Modifier.weight((size.toFloat() / total).coerceAtLeast(0.01f))
                                .fillMaxHeight().background(kindColors.getValue(kind))
                        )
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            SettingsGroup("Downloads") {
                CacheKind.entries.forEachIndexed { index, kind ->
                    if (index > 0) SettingsDivider()
                    val size = sizes?.get(kind) ?: 0L
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(kindColors.getValue(kind)))
                        Column(modifier = Modifier.weight(1f).padding(horizontal = 14.dp)) {
                            Text(kind.label, color = c.text, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont)
                            Text(formatBytes(size), color = c.muted, fontSize = 13.sp, fontFamily = EmeryFont)
                        }
                        Box(
                            modifier = Modifier.clip(RoundedCornerShape(999.dp))
                                .background(c.surface2)
                                .tap(enabled = size > 0) { clear(listOf(kind)) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("Limpar", color = if (size > 0) c.text else c.faint, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont)
                        }
                    }
                }
            }
            SettingsGroup("Limite das imagens") {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CacheStore.LIMITS.forEach { option ->
                            val chosen = option == limit
                            Box(
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                                    .background(if (chosen) TintState.accent else c.surface2)
                                    .tap {
                                        limit = option
                                        context.getSharedPreferences("emery", Context.MODE_PRIVATE)
                                            .edit().putInt(CacheStore.LIMIT_KEY, option).apply()
                                        scope.launch {
                                            withContext(Dispatchers.IO) {
                                                CacheStore.prune(context, force = true)
                                            }
                                            version++
                                        }
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$option MB", color = if (chosen) Color.White else c.muted, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont)
                            }
                        }
                    }
                    Text(
                        "Vale para fotos, capas e biografias: passando do limite, o que está há mais tempo sem uso sai primeiro. As letras não contam, para continuarem disponíveis sem internet.",
                        color = c.muted, fontSize = 13.sp, lineHeight = 18.sp,
                        fontFamily = EmeryFont, modifier = Modifier.padding(top = 10.dp)
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Box(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(if (confirmAll) Color(0xFFD93A4A) else c.surface2)
                    .tap(enabled = total > 0) {
                        if (confirmAll) {
                            confirmAll = false
                            clear(CacheKind.entries.toList())
                        } else confirmAll = true
                    }
                    .padding(vertical = 15.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (confirmAll) "Toque de novo para limpar tudo" else "Limpar tudo",
                    color = if (confirmAll) Color.White else if (total > 0) c.text else c.faint,
                    fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                )
            }
            Text(
                "Músicas, playlists, favoritas e ajustes não são apagados.",
                color = c.muted, fontSize = 13.sp, fontFamily = EmeryFont,
                modifier = Modifier.padding(top = 10.dp)
            )
        }
    }
}

/** Memoria e disco do Coil, que guarda as capas ja decodificadas. */
@OptIn(ExperimentalCoilApi::class)
private fun Context.imageLoaderCaches() {
    val loader = Coil.imageLoader(this)
    loader.diskCache?.clear()
    loader.memoryCache?.clear()
}
