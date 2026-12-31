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
internal fun SettingsScreen(
    config: AppConfig,
    onChanged: () -> Unit,
    onBack: () -> Unit,
    onFolder: () -> Unit,
    usingFolder: Boolean = false,
    onUseAll: () -> Unit = {},
    songCount: Int,
    onLyricSources: () -> Unit = {},
    onCarMode: () -> Unit = {},
    onBackup: () -> Unit = {},
    onRestore: () -> Unit = {},
    // Rolagem guardada na pilha do App, para voltar das fontes
    // de letras onde estava nas configuracoes.
    listState: LazyListState = rememberLazyListState()
) {
    var eqOpen by remember { mutableStateOf(false) }
    var crossfadeOpen by remember { mutableStateOf(false) }
    var timerOpen by remember { mutableStateOf(false) }
    var bluetoothDenied by remember { mutableStateOf(false) }
    val context = LocalContext.current
    // Entrar pelo Bluetooth do carro precisa da permissao de
    // dispositivos proximos no Android 12 em diante para enxergar
    // que quem conectou e um som de carro, e nao um fone.
    val bluetoothPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        config.carBluetoothAuto = granted
        bluetoothDenied = !granted
        onChanged()
    }
    val c = ThemeState.colors
    val topVeilState = listState
    ReportTopVeil(topVeilState)
    LazyColumn(
        state = topVeilState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = LayoutState.topPad + 12.dp, bottom = LayoutState.bottomPad + 36.dp)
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
                "Configurações", color = c.text, fontSize = 38.sp, lineHeight = 46.sp,
                letterSpacing = (-1.1).sp, fontWeight = FontWeight.ExtraLight, fontFamily = EmeryFont,
                modifier = Modifier.padding(top = 8.dp)
            )

            SettingsGroup("Aparência") {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SettingsIcon(Color(0xFF3A3F4A), LineIcons.sun)
                        Text("Tema", color = c.text, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.16).sp, fontFamily = EmeryFont)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 52.dp)
                            .clip(RoundedCornerShape(999.dp)).background(c.surface2)
                            .border(1.dp, c.line, RoundedCornerShape(999.dp)).padding(3.dp)
                    ) {
                        listOf("claro" to "Claro", "escuro" to "Escuro", "sistema" to "Sistema").forEach { (value, label) ->
                            val active = config.theme == value
                            val segBg by animateColorAsState(
                                if (active) c.text else Color.Transparent,
                                spring(dampingRatio = 0.9f, stiffness = 340f), label = "tema-fundo"
                            )
                            val segText by animateColorAsState(
                                if (active) c.bg else c.muted,
                                spring(dampingRatio = 0.9f, stiffness = 340f), label = "tema-texto"
                            )
                            Box(
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(999.dp))
                                    .background(segBg)
                                    .tap { config.theme = value; onChanged() }
                                    .padding(horizontal = 6.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    label,
                                    color = segText,
                                    fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SettingsIcon(Color(0xFF8A3B54), LineIcons.album)
                        Text("Reprodutor", color = c.text, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.16).sp, fontFamily = EmeryFont)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 52.dp)
                            .clip(RoundedCornerShape(999.dp)).background(c.surface2)
                            .border(1.dp, c.line, RoundedCornerShape(999.dp)).padding(3.dp)
                    ) {
                        listOf("classico" to "Clássico", "moderno" to "Moderno").forEach { (value, label) ->
                            val active = config.playerTheme == value
                            val segBg by animateColorAsState(
                                if (active) c.text else Color.Transparent,
                                spring(dampingRatio = 0.9f, stiffness = 340f), label = "reprodutor-fundo"
                            )
                            val segText by animateColorAsState(
                                if (active) c.bg else c.muted,
                                spring(dampingRatio = 0.9f, stiffness = 340f), label = "reprodutor-texto"
                            )
                            Box(
                                modifier = Modifier.weight(1f).clip(RoundedCornerShape(999.dp))
                                    .background(segBg)
                                    .tap { config.playerTheme = value; onChanged() }
                                    .padding(horizontal = 6.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    label,
                                    color = segText,
                                    fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                                )
                            }
                        }
                    }
                    Text(
                        "Clássico é a capa do álbum sobre o fundo nas cores dele. " +
                            "Moderno é a foto do artista em tela cheia.",
                        color = c.muted, fontSize = 13.sp, lineHeight = 18.sp,
                        fontFamily = EmeryFont,
                        modifier = Modifier.padding(start = 52.dp, top = 10.dp)
                    )
                }
            }

            SettingsGroup("Reprodução") {
                // Nome honesto: o interruptor manda no reprodutor
                // e no modo carro. Grade de artistas, busca e
                // pagina do artista continuam mostrando a foto.
                SettingsSwitch(Color(0xFF7A3A20), LineIcons.photo, "Foto do artista no reprodutor", config.photos) {
                    config.photos = it; onChanged()
                }
                Text(
                    "Desligado, o reprodutor e o modo carro usam a capa do álbum. " +
                        "A grade de artistas e a página do artista continuam mostrando a foto.",
                    color = c.muted, fontSize = 13.sp, lineHeight = 18.sp,
                    fontFamily = EmeryFont,
                    modifier = Modifier.padding(start = 68.dp, end = 16.dp, top = 2.dp, bottom = 14.dp)
                )
                SettingsDivider()
                SettingsRow(Color(0xFF8A3B54), LineIcons.equalizer, "Equalizador", config.eqPreset) { eqOpen = !eqOpen }
                AnimatedVisibility(
                    visible = eqOpen,
                    enter = fadeIn(spring(dampingRatio = 0.9f, stiffness = 320f)) +
                        expandVertically(spring(dampingRatio = 0.88f, stiffness = 320f)),
                    exit = fadeOut(tween(200)) + shrinkVertically(tween(200))
                ) { EqualizerPanel(config, onChanged) }
                SettingsDivider()
                // Como no Samsung Music: na secao de reproducao,
                // "Crossfade entre faixas" com o valor em segundos
                // e a barra de 0 a 10, com zero desligando.
                var crossfadeDraft by remember(config.crossfadeSeconds) {
                    mutableIntStateOf(config.crossfadeSeconds)
                }
                val crossfadeLabel = when (crossfadeDraft) {
                    0 -> "Desligado"
                    1 -> "1 segundo"
                    else -> "$crossfadeDraft segundos"
                }
                SettingsRow(
                    Color(0xFF3E6B8A), LineIcons.crossfade,
                    "Crossfade entre faixas", crossfadeLabel
                ) { crossfadeOpen = !crossfadeOpen }
                AnimatedVisibility(
                    visible = crossfadeOpen,
                    enter = fadeIn(spring(dampingRatio = 0.9f, stiffness = 320f)) +
                        expandVertically(spring(dampingRatio = 0.88f, stiffness = 320f)),
                    exit = fadeOut(tween(200)) + shrinkVertically(tween(200))
                ) {
                    // Valor local durante o arrasto: gravar todas
                    // as preferencias a cada passo da barra era
                    // trabalho jogado fora. Grava ao soltar.
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "0", color = c.muted, fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                            )
                            Slider(
                                value = crossfadeDraft.toFloat(),
                                onValueChange = { v ->
                                    crossfadeDraft = v.roundToInt().coerceIn(0, 10)
                                },
                                onValueChangeFinished = {
                                    config.crossfadeSeconds = crossfadeDraft
                                    onChanged()
                                },
                                valueRange = 0f..10f,
                                steps = 9,
                                colors = SliderDefaults.colors(
                                    thumbColor = TintState.accent,
                                    activeTrackColor = TintState.accent,
                                    inactiveTrackColor = c.surface2
                                ),
                                modifier = Modifier.weight(1f).padding(horizontal = 10.dp)
                            )
                            Text(
                                "10", color = c.muted, fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                            )
                        }
                        Text(
                            "Mistura o fim de uma música com o começo da próxima. " +
                                "Zero desliga e a troca volta a ser direta. " +
                                "Pausar no meio da mistura congela as duas músicas; " +
                                "retomar continua a mistura de onde parou.",
                            color = c.muted, fontSize = 13.sp, lineHeight = 18.sp,
                            fontFamily = EmeryFont, modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
                SettingsDivider()
                // O timer conta tempo de reproducao: a chave
                // guarda o restante em milissegundos, atualizado
                // pelo servico enquanto toca e congelado ao
                // pausar. O rotulo le esse restante, entao nao
                // fica velho nem anda com a musica parada. Valor
                // grande demais e o prazo absoluto da versao
                // antiga, ainda nao convertido pelo servico: ai
                // o restante sai do relogio, com tique so nesse
                // caso, ate a conversao gravar o restante.
                var timerTick by remember { mutableLongStateOf(System.currentTimeMillis()) }
                LaunchedEffect(config.timerEndsAt) {
                    timerTick = System.currentTimeMillis()
                    while (config.timerEndsAt > 86_400_000L) {
                        delay(20_000)
                        timerTick = System.currentTimeMillis()
                    }
                }
                val timerRemainingMs = if (config.timerEndsAt > 86_400_000L) {
                    (config.timerEndsAt - timerTick).coerceAtLeast(0)
                } else {
                    config.timerEndsAt.coerceAtLeast(0)
                }
                val timerLabel = when {
                    config.timerEndOfSong -> "Fim da música"
                    config.timerMinutes > 0 && timerRemainingMs > 0 -> {
                        // Teto, nao piso: com 14 min e 59 s
                        // tocando pela frente, o rotulo e 15 min,
                        // e so cai para 14 quando falta 14 cheios.
                        val left = (timerRemainingMs + 59_999L) / 60_000L
                        "Pausa em $left min"
                    }
                    else -> "Desligado"
                }
                SettingsRow(Color(0xFF5B4A8A), LineIcons.timer, "Timer de sono", timerLabel) { timerOpen = !timerOpen }
                AnimatedVisibility(
                    visible = timerOpen,
                    enter = fadeIn(spring(dampingRatio = 0.9f, stiffness = 320f)) +
                        expandVertically(spring(dampingRatio = 0.88f, stiffness = 320f)),
                    exit = fadeOut(tween(200)) + shrinkVertically(tween(200))
                ) {
                    Column {
                    val options = listOf(
                        0 to "Desligado", -1 to "No fim desta música",
                        15 to "15 minutos", 30 to "30 minutos", 45 to "45 minutos", 60 to "1 hora"
                    )
                    options.forEach { (value, label) ->
                        val chosen = if (config.timerEndOfSong) value == -1 else config.timerMinutes == value
                        Row(
                            modifier = Modifier.fillMaxWidth().tap {
                                when (value) {
                                    0 -> { config.timerMinutes = 0; config.timerEndOfSong = false; config.timerEndsAt = 0 }
                                    -1 -> { config.timerEndOfSong = true; config.timerMinutes = 0; config.timerEndsAt = 0 }
                                    else -> {
                                        config.timerEndOfSong = false
                                        config.timerMinutes = value
                                        // Restante de reproducao, nao
                                        // prazo no relogio: pausar
                                        // congela a contagem.
                                        config.timerEndsAt = value * 60000L
                                    }
                                }
                                onChanged()
                                timerOpen = false
                            }.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label, color = c.text, fontSize = 15.5.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont, modifier = Modifier.weight(1f))
                            if (chosen) LineIcon(LineIcons.check, TintState.accent, Modifier.size(18.dp), 2.2f)
                        }
                    }
                    Text(
                        "O timer conta só o tempo tocando: pausar, ligação ou " +
                            "carregamento congelam a contagem. No fim desta música, " +
                            "vale a música mais alta no momento de ligar: durante o " +
                            "crossfade, se for a que está saindo, pausa quando ela " +
                            "termina; se for a que está entrando, pausa no fim dela. " +
                            "Se a mistura for interrompida por pulo, busca, ligação " +
                            "ou carregamento, o timer passa para a música que ficou tocando.",
                        color = c.muted, fontSize = 13.sp, lineHeight = 18.sp,
                        fontFamily = EmeryFont,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 14.dp)
                    )
                    }
                }
            }

            SettingsGroup("Modo carro") {
                // Sem valor: modo carro ja e paisagem, a setinha
                // sozinha ja diz que e um botao.
                SettingsRow(Color(0xFF2E6E5E), LineIcons.car, "Abrir modo carro", "") {
                    onCarMode()
                }
                SettingsDivider()
                SettingsSwitch(
                    Color(0xFF3E6B8A), LineIcons.timer,
                    "Tela sempre acesa", config.carKeepAwake
                ) {
                    config.carKeepAwake = it; onChanged()
                }
                SettingsDivider()
                SettingsSwitch(
                    Color(0xFF5B4A8A), LineIcons.bluetooth,
                    "Entrar pelo Bluetooth do carro", config.carBluetoothAuto
                ) { enabled ->
                    bluetoothDenied = false
                    if (!enabled) {
                        config.carBluetoothAuto = false; onChanged()
                    } else if (Build.VERSION.SDK_INT < 31 ||
                        androidx.core.content.ContextCompat.checkSelfPermission(
                            context, Manifest.permission.BLUETOOTH_CONNECT
                        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                    ) {
                        config.carBluetoothAuto = true; onChanged()
                    } else {
                        bluetoothPermission.launch(Manifest.permission.BLUETOOTH_CONNECT)
                    }
                }
                Text(
                    if (bluetoothDenied) {
                        "Sem a permissão de dispositivos próximos, o e. music " +
                            "não consegue saber que quem conectou é o carro."
                    } else {
                        "Abre quando um som de carro Bluetooth conectar. " +
                            "Fones e caixas de som não entram."
                    },
                    color = c.muted, fontSize = 13.sp, lineHeight = 18.sp,
                    fontFamily = EmeryFont,
                    modifier = Modifier.padding(start = 68.dp, end = 16.dp, top = 2.dp, bottom = 14.dp)
                )
            }

            SettingsGroup("Letras") {
                SettingsSwitch(TintState.accent, LineIcons.quotes, "Letras", config.lyrics) {
                    config.lyrics = it; onChanged()
                }
                SettingsDivider()
                SettingsSwitch(Color(0xFF3A3F4A), LineIcons.contrast, "Contraste da letra", config.contrast) {
                    config.contrast = it; onChanged()
                }
                SettingsDivider()
                val firstSource = config.lyricSources.firstOrNull { it.enabled }?.source?.name
                SettingsRow(
                    Color(0xFF2E6E5E), LineIcons.listPlay, "Fontes de letras",
                    firstSource ?: "Desligadas"
                ) { onLyricSources() }
            }

            SettingsGroup("Biblioteca") {
                SettingsRow(
                    TintState.accent, LineIcons.folder,
                    if (usingFolder) "Pasta das músicas" else "Usar uma pasta",
                    songsLabel(songCount)
                ) { onFolder() }
                if (usingFolder) {
                    SettingsDivider()
                    SettingsRow(Color(0xFF3A3F4A), LineIcons.music, "Usar todas as músicas do aparelho", "") { onUseAll() }
                }
                SettingsDivider()
                SettingsRow(Color(0xFF2E6E5E), LineIcons.share, "Salvar cópia das playlists", "") { onBackup() }
                SettingsDivider()
                SettingsRow(Color(0xFF5B4A8A), LineIcons.queueAdd, "Restaurar cópia", "") { onRestore() }
            }

            SettingsGroup("Permissões") {
                // Estado real de cada permissao, conferido ao
                // voltar das configuracoes do Android. Tocar
                // abre a pagina do aplicativo la, que e onde a
                // permissao negada pode ser concedida de novo.
                var permissionTick by remember { mutableIntStateOf(0) }
                DisposableEffect(context) {
                    val activity = context as? ComponentActivity
                    val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
                        if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                            permissionTick += 1
                        }
                    }
                    activity?.lifecycle?.addObserver(observer)
                    onDispose { activity?.lifecycle?.removeObserver(observer) }
                }
                fun granted(permission: String): Boolean =
                    permissionTick.let {
                        androidx.core.content.ContextCompat.checkSelfPermission(
                            context, permission
                        ) == PackageManager.PERMISSION_GRANTED
                    }
                fun openAppSettings() {
                    try {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", context.packageName, null)
                            )
                        )
                    } catch (_: Exception) {}
                }
                val audioPermission = if (Build.VERSION.SDK_INT >= 33) {
                    Manifest.permission.READ_MEDIA_AUDIO
                } else {
                    Manifest.permission.READ_EXTERNAL_STORAGE
                }
                SettingsRow(
                    Color(0xFF3E6B8A), LineIcons.music, "Músicas do aparelho",
                    if (granted(audioPermission)) "Permitida" else "Não permitida"
                ) { openAppSettings() }
                if (Build.VERSION.SDK_INT >= 33) {
                    SettingsDivider()
                    SettingsRow(
                        Color(0xFF5B4A8A), LineIcons.timer, "Notificações",
                        if (granted(Manifest.permission.POST_NOTIFICATIONS)) {
                            "Permitida"
                        } else {
                            "Não permitida"
                        }
                    ) { openAppSettings() }
                }
                if (Build.VERSION.SDK_INT >= 31) {
                    SettingsDivider()
                    SettingsRow(
                        Color(0xFF2E6E5E), LineIcons.bluetooth, "Dispositivos próximos",
                        if (granted(Manifest.permission.BLUETOOTH_CONNECT)) {
                            "Permitida"
                        } else {
                            "Não permitida"
                        }
                    ) { openAppSettings() }
                }
                Text(
                    "Toque numa permissão para abrir as configurações do e. music " +
                        "no Android, onde ela pode ser permitida ou retirada.",
                    color = c.muted, fontSize = 13.sp, lineHeight = 18.sp,
                    fontFamily = EmeryFont,
                    modifier = Modifier.padding(start = 68.dp, end = 16.dp, top = 2.dp, bottom = 14.dp)
                )
            }

            SettingsGroup("Sobre") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 30.dp, bottom = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    var cursorVisible by remember { mutableStateOf(true) }
                    LaunchedEffect(Unit) {
                        while (true) {
                            delay(400)
                            cursorVisible = !cursorVisible
                        }
                    }
                    Text(
                        buildAnnotatedString {
                            // Sobre mostra so a marca: emery.| no
                            // desenho da identidade, eme leve, ry azul,
                            // ponto preto no claro e branco no escuro, e
                            // o cursor cinza #999, leve e um pouco menor,
                            // depois de um espaco fino proporcional,
                            // piscando no ciclo de 0,8 s da identidade.
                            withStyle(SpanStyle(color = c.text, fontWeight = FontWeight.Light)) { append("eme") }
                            withStyle(SpanStyle(color = Blue, fontWeight = FontWeight.Medium)) { append("ry") }
                            withStyle(SpanStyle(color = if (ThemeState.light) Color.Black else Color.White, fontWeight = FontWeight.Medium)) { append(".") }
                            withStyle(SpanStyle(color = Color(0xFF999999).copy(alpha = if (cursorVisible) 1f else 0f), fontWeight = FontWeight.Light, fontSize = 29.14.sp)) { append("\u2009|") }
                        },
                        fontSize = 34.sp, letterSpacing = (-1.19).sp, fontFamily = BrandFont
                    )
                    Text("Versão " + BuildConfig.VERSION_NAME, color = c.muted, fontSize = 13.5.sp, fontWeight = FontWeight.Medium, fontFamily = EmeryFont, modifier = Modifier.padding(top = 10.dp))
                }
            }
        }
    }
}


/** Interruptor azul emery. com mola, o mesmo das Configuracoes. */
@Composable
internal fun EmerySwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    val c = ThemeState.colors
    val trackColor by animateColorAsState(
        if (checked) TintState.accent else c.surface2,
        spring(dampingRatio = 0.9f, stiffness = 380f), label = "interruptor-trilha"
    )
    val thumbX by animateDpAsState(
        if (checked) 21.dp else 0.dp,
        spring(dampingRatio = 0.68f, stiffness = 460f), label = "interruptor-bolinha"
    )
    Box(
        modifier = Modifier.size(width = 52.dp, height = 31.dp).clip(RoundedCornerShape(999.dp))
            .background(trackColor)
            .border(1.dp, if (checked) TintState.accent else c.line, RoundedCornerShape(999.dp))
            .tap { onChange(!checked) }
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier.offset(x = thumbX).size(25.dp)
                .shadow(4.dp, CircleShape).clip(CircleShape).background(Color.White)
        )
    }
}

/**
 * Fontes de letras em cascata, como na previa aprovada: arrastar
 * pelo icone reordena, o interruptor liga e desliga, e o emery.
 * tenta de cima para baixo parando na primeira que entrega. Ordem
 * e interruptores ficam guardados nas preferencias.
 */
@Composable
internal fun LyricSourcesScreen(
    config: AppConfig,
    onChanged: () -> Unit,
    onBack: () -> Unit,
    listState: LazyListState = rememberLazyListState()
) {
    val c = ThemeState.colors
    val topVeilState = listState
    ReportTopVeil(topVeilState)
    var dragId by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    val rowHeight = 80.dp
    // Ordem local durante o arrasto: gravar todas as
    // preferencias a cada troca de lugar era trabalho jogado
    // fora. A ordem nova grava uma vez, ao soltar.
    var draftSources by remember(config.lyricSources) {
        mutableStateOf(config.lyricSources)
    }
    fun swap(from: Int, to: Int) {
        val list = draftSources.toMutableList()
        if (from !in list.indices || to !in list.indices) return
        val item = list.removeAt(from)
        list.add(to, item)
        draftSources = list
    }
    fun commitSources() {
        if (draftSources != config.lyricSources) {
            config.lyricSources = draftSources
            onChanged()
        }
    }
    LazyColumn(
        state = topVeilState,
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
                "Fontes de letras", color = c.text, fontSize = 38.sp, lineHeight = 46.sp,
                letterSpacing = (-1.1).sp, fontWeight = FontWeight.ExtraLight,
                fontFamily = EmeryFont, modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                "Arraste pelo ícone ao lado do nome para reordenar. " +
                    "O e. music tenta de cima para baixo e para na primeira fonte que entregar.",
                color = c.muted, fontSize = 14.5.sp, lineHeight = 21.sp,
                fontFamily = EmeryFont, modifier = Modifier.padding(top = 10.dp, bottom = 22.dp)
            )
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(c.surface).border(1.dp, c.line, RoundedCornerShape(20.dp))
            ) {
                draftSources.forEachIndexed { index, state ->
                    androidx.compose.runtime.key(state.source.id) {
                        val dragging = dragId == state.source.id
                        Row(
                            modifier = Modifier.fillMaxWidth().height(rowHeight)
                                .graphicsLayer {
                                    translationY = if (dragging) dragOffset else 0f
                                    shadowElevation = if (dragging) 18f else 0f
                                    shape = RoundedCornerShape(16.dp)
                                    clip = dragging
                                }
                                .background(if (dragging) c.surface2 else Color.Transparent)
                                .padding(start = 6.dp, end = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(40.dp)
                                    .pointerInput(state.source.id) {
                                        detectVerticalDragGestures(
                                            onDragStart = {
                                                dragId = state.source.id
                                                dragOffset = 0f
                                            },
                                            onDragEnd = {
                                                dragId = null; dragOffset = 0f
                                                commitSources()
                                            },
                                            onDragCancel = {
                                                dragId = null; dragOffset = 0f
                                                commitSources()
                                            }
                                        ) { change, dragAmount ->
                                            change.consume()
                                            dragOffset += dragAmount
                                            val rowPx = rowHeight.toPx()
                                            // Passou da metade da linha
                                            // vizinha, troca de lugar e o
                                            // dedo continua de onde esta.
                                            while (dragOffset > rowPx / 2) {
                                                val current = draftSources
                                                    .indexOfFirst { it.source.id == state.source.id }
                                                if (current >= draftSources.lastIndex) break
                                                swap(current, current + 1)
                                                dragOffset -= rowPx
                                            }
                                            while (dragOffset < -rowPx / 2) {
                                                val current = draftSources
                                                    .indexOfFirst { it.source.id == state.source.id }
                                                if (current <= 0) break
                                                swap(current, current - 1)
                                                dragOffset += rowPx
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                LineIcon(
                                    LineIcons.grip,
                                    if (state.enabled) c.faint else c.faint.copy(alpha = 0.45f),
                                    Modifier.size(20.dp), 1.8f
                                )
                            }
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(
                                    state.source.name,
                                    color = if (state.enabled) c.text else c.muted,
                                    fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold,
                                    letterSpacing = (-0.16).sp, fontFamily = EmeryFont
                                )
                                Text(
                                    state.source.description,
                                    color = c.muted.copy(alpha = if (state.enabled) 1f else 0.6f),
                                    fontSize = 13.sp, lineHeight = 17.sp,
                                    fontFamily = EmeryFont,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            EmerySwitch(state.enabled) { enabled ->
                                draftSources = draftSources.map {
                                    if (it.source.id == state.source.id) {
                                        it.copy(enabled = enabled)
                                    } else it
                                }
                                commitSources()
                            }
                        }
                        if (index < draftSources.lastIndex) SettingsDivider()
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 18.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .tap {
                        val enabledById = draftSources
                            .associate { it.source.id to it.enabled }
                        draftSources = Lyrics.defaultConfig().map {
                            it.copy(enabled = enabledById[it.source.id] ?: true)
                        }
                        commitSources()
                    }
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    "Restaurar ordem sugerida", color = TintState.accent,
                    fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                )
            }
            Text(
                "A letra fica guardada no aparelho depois da primeira busca, " +
                    "com a fonte que entregou.",
                color = c.faint, fontSize = 13.sp, lineHeight = 18.sp,
                fontFamily = EmeryFont, modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

@Composable
internal fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    // .config-grupo do aprovado: rotulo 12.5sp extra bold espacado, apagado.
    val c = ThemeState.colors
    Text(
        title.uppercase(), color = c.faint, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold,
        letterSpacing = 1.75.sp, fontFamily = EmeryFont,
        modifier = Modifier.padding(start = 4.dp, top = 30.dp, bottom = 10.dp)
    )
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
            .background(c.surface).border(1.dp, c.line, RoundedCornerShape(20.dp))
    ) { content() }
}
@Composable
internal fun SettingsIcon(color: Color, paths: List<String>) {
    // .config-icone do aprovado: 38dp, raio 11, desenho de linha branco 19dp.
    Box(
        modifier = Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(color),
        contentAlignment = Alignment.Center
    ) {
        LineIcon(paths, Color.White, Modifier.size(19.dp), 1.9f)
    }
    Spacer(Modifier.size(14.dp))
}
@Composable
internal fun SettingsDivider() {
    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(ThemeState.colors.line))
}
@Composable
internal fun SettingsSwitch(color: Color, paths: List<String>, name: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    // .config-linha + .interruptor do aprovado: min 64dp, interruptor
    // 52x31 azul emery quando ligado, bolinha branca de 25dp. Sem o
    // interruptor verde do Material.
    val c = ThemeState.colors
    Row(
        modifier = Modifier.fillMaxWidth().tap { onChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp).height(40.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIcon(color, paths)
        Text(name, color = c.text, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.16).sp, fontFamily = EmeryFont, modifier = Modifier.weight(1f))
        // Mesmo interruptor das fontes de letras, um desenho so.
        EmerySwitch(checked, onChange)
    }
}
@Composable
internal fun SettingsRow(color: Color, paths: List<String>, name: String, value: String, onClick: () -> Unit) {
    val c = ThemeState.colors
    Row(
        modifier = Modifier.fillMaxWidth().tap { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp).height(40.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIcon(color, paths)
        Text(name, color = c.text, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.16).sp, fontFamily = EmeryFont, modifier = Modifier.weight(1f))
        if (value.isNotEmpty()) {
            Text(value, color = c.muted, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont)
            Spacer(Modifier.size(6.dp))
        }
        LineIcon(LineIcons.chevronRight, c.faint, Modifier.size(17.dp), 2f)
    }
}
private val equalizerPresets = listOf(
    "Plano" to listOf(0, 0, 0, 0, 0),
    "Graves" to listOf(7, 5, 1, 0, 1),
    "Voz" to listOf(-2, 1, 5, 4, 1),
    "Brilho" to listOf(1, 0, 1, 4, 7),
    "Personalizado" to null
)
private val equalizerLabels = listOf("60 Hz", "230 Hz", "910 Hz", "3.6 kHz", "14 kHz")

@Composable
internal fun EqualizerPanel(config: AppConfig, onChanged: () -> Unit) {
    val c = ThemeState.colors
    val presets = equalizerPresets
    val labels = equalizerLabels
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            presets.forEach { (name, bands) ->
                val active = config.eqPreset == name
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(999.dp))
                        .background(if (active) c.text else c.surface2)
                        .tap {
                            config.eqPreset = name
                            if (bands != null) {
                                config.eqBands = bands
                                Eq.apply(bands)
                            }
                            onChanged()
                        }
                        .padding(horizontal = 13.dp, vertical = 8.dp)
                ) {
                    Text(name, color = if (active) c.bg else c.text, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        labels.forEachIndexed { index, label ->
            val value = config.eqBands.getOrElse(index) { 0 }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, color = c.muted, fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont, modifier = Modifier.size(width = 62.dp, height = 20.dp))
                Slider(
                    value = value.toFloat(),
                    onValueChange = { v ->
                        val bands = config.eqBands.toMutableList()
                        bands[index] = v.roundToInt()
                        config.eqBands = bands
                        config.eqPreset = "Personalizado"
                        Eq.apply(bands)
                    },
                    onValueChangeFinished = { onChanged() },
                    valueRange = -12f..12f,
                    steps = 23,
                    colors = SliderDefaults.colors(
                        thumbColor = TintState.accent,
                        activeTrackColor = TintState.accent,
                        inactiveTrackColor = c.surface2
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    (if (value > 0) "+$value" else "$value") + " dB",
                    color = c.muted, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont,
                    modifier = Modifier.size(width = 52.dp, height = 20.dp)
                )
            }
        }
    }
}

