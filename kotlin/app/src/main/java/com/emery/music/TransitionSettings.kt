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

/* Transicoes: fades de tocar e buscar, troca manual e crossfade. */

@Composable
private fun DurationSlider(
    title: String, detail: String, value: Int, range: IntRange, step: Int,
    label: (Int) -> String, onDone: (Int) -> Unit
) {
    val c = ThemeState.colors
    // Valor local durante o arrasto, gravado ao soltar.
    var draft by remember(value) { mutableIntStateOf(value) }
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = c.text, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont, modifier = Modifier.weight(1f))
            Text(label(draft), color = c.muted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont)
        }
        Text(detail, color = c.muted, fontSize = 13.sp, lineHeight = 18.sp, fontFamily = EmeryFont, modifier = Modifier.padding(top = 3.dp))
        Slider(
            value = draft.toFloat(),
            onValueChange = { v ->
                draft = ((v / step).roundToInt() * step).coerceIn(range.first, range.last)
            },
            onValueChangeFinished = { onDone(draft) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = TintState.accent,
                activeTrackColor = TintState.accent,
                inactiveTrackColor = c.surface2
            )
        )
    }
}

private fun msLabel(ms: Int): String = if (ms == 0) "Desligado" else "$ms ms"

@Composable
internal fun TransitionsScreen(
    config: AppConfig,
    onChanged: () -> Unit,
    onBack: () -> Unit,
    listState: LazyListState = rememberLazyListState()
) {
    val c = ThemeState.colors
    val context = LocalContext.current
    val store = remember { context.getSharedPreferences("emery", Context.MODE_PRIVATE) }
    var playFade by remember { mutableIntStateOf(store.getInt(TransitionKeys.PLAY_FADE, TransitionKeys.PLAY_FADE_DEFAULT)) }
    var seekFade by remember { mutableIntStateOf(store.getInt(TransitionKeys.SEEK_FADE, TransitionKeys.SEEK_FADE_DEFAULT)) }
    var manual by remember { mutableStateOf(store.getString(TransitionKeys.MANUAL, TransitionKeys.MANUAL_OFF) ?: TransitionKeys.MANUAL_OFF) }
    var manualShort by remember { mutableIntStateOf(store.getInt(TransitionKeys.MANUAL_SHORT, TransitionKeys.MANUAL_SHORT_DEFAULT)) }
    var keepAlbums by remember { mutableStateOf(store.getBoolean(TransitionKeys.KEEP_ALBUMS, true)) }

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
                Text("Voltar", color = c.muted, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont)
            }
            Text(
                "Transições", color = c.text, fontSize = 38.sp, lineHeight = 46.sp,
                letterSpacing = (-1.1).sp, fontWeight = FontWeight.ExtraLight,
                fontFamily = EmeryFont, modifier = Modifier.padding(top = 8.dp)
            )
            SettingsGroup("Quando a música acaba") {
                DurationSlider(
                    "Crossfade", "Mistura o fim de uma música com o começo da próxima.",
                    config.crossfadeSeconds, 0..10, 1,
                    { if (it == 0) "Desligado" else if (it == 1) "1 segundo" else "$it segundos" }
                ) { config.crossfadeSeconds = it; onChanged() }
                SettingsDivider()
                SettingsSwitch(
                    Color(0xFF5B4A8A), LineIcons.music, "Manter álbuns emendados", keepAlbums
                ) { keepAlbums = it; store.edit().putBoolean(TransitionKeys.KEEP_ALBUMS, it).apply() }
                Text(
                    "Faixas seguidas do mesmo álbum tocam sem crossfade, como foram gravadas.",
                    color = c.muted, fontSize = 13.sp, lineHeight = 18.sp, fontFamily = EmeryFont,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
                )
            }
            SettingsGroup("Quando você troca de música") {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            TransitionKeys.MANUAL_OFF to "Sem fade",
                            TransitionKeys.MANUAL_QUICK to "Curto",
                            TransitionKeys.MANUAL_FULL to "Crossfade"
                        ).forEach { (value, label) ->
                            val chosen = manual == value
                            Box(
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                                    .background(if (chosen) TintState.accent else c.surface2)
                                    .tap {
                                        manual = value
                                        store.edit().putString(TransitionKeys.MANUAL, value).apply()
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = if (chosen) Color.White else c.muted, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont)
                            }
                        }
                    }
                    Text(
                        when (manual) {
                            TransitionKeys.MANUAL_QUICK -> "A anterior some rápido enquanto a escolhida entra."
                            TransitionKeys.MANUAL_FULL -> "Mistura com a mesma duração do crossfade acima, ou 5 segundos se ele estiver desligado."
                            else -> "A música escolhida começa na hora."
                        },
                        color = c.muted, fontSize = 13.sp, lineHeight = 18.sp, fontFamily = EmeryFont,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
                if (manual == TransitionKeys.MANUAL_QUICK) {
                    SettingsDivider()
                    DurationSlider(
                        "Duração curta", "Tempo da mistura na troca manual.",
                        manualShort, 100..1000, 50, ::msLabel
                    ) { manualShort = it; store.edit().putInt(TransitionKeys.MANUAL_SHORT, it).apply() }
                }
            }
            SettingsGroup("Controles") {
                DurationSlider(
                    "Fade ao tocar e pausar", "O som sobe e desce suave.",
                    playFade, 0..1000, 50, ::msLabel
                ) { playFade = it; store.edit().putInt(TransitionKeys.PLAY_FADE, it).apply() }
                SettingsDivider()
                DurationSlider(
                    "Fade na busca", "Evita o estalo ao pular para outro trecho.",
                    seekFade, 0..500, 25, ::msLabel
                ) { seekFade = it; store.edit().putInt(TransitionKeys.SEEK_FADE, it).apply() }
            }
            Spacer(Modifier.height(20.dp))
            Box(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(c.surface2)
                    .tap {
                        playFade = TransitionKeys.PLAY_FADE_DEFAULT
                        seekFade = TransitionKeys.SEEK_FADE_DEFAULT
                        manual = TransitionKeys.MANUAL_OFF
                        manualShort = TransitionKeys.MANUAL_SHORT_DEFAULT
                        keepAlbums = true
                        store.edit()
                            .remove(TransitionKeys.PLAY_FADE).remove(TransitionKeys.SEEK_FADE)
                            .remove(TransitionKeys.MANUAL).remove(TransitionKeys.MANUAL_SHORT)
                            .remove(TransitionKeys.KEEP_ALBUMS).apply()
                        config.crossfadeSeconds = 0
                        onChanged()
                    }
                    .padding(vertical = 15.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Restaurar padrões", color = c.text, fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont)
            }
        }
    }
}
