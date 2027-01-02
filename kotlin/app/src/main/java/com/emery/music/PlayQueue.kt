package com.emery.music

import android.Manifest
import android.app.Activity
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences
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
import androidx.compose.runtime.MutableState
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
import kotlinx.coroutines.CoroutineScope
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

/* A fila de reproducao: montar, embaralhar, inserir, remover,
 * reordenar e pular. A tela so chama; o estado mora aqui. */

internal fun mediaItemOf(song: Song): MediaItem = MediaItem.Builder()
    .setMediaId(song.id.toString())
    .setUri(song.uri)
    .setMediaMetadata(
        MediaMetadata.Builder()
            .setTitle(song.title)
            .setArtist(song.artist)
            .setAlbumTitle(song.album)
            .setTrackNumber(song.track)
            .setArtworkUri(song.albumArtUri)
            .build()
    )
    .build()

/**
 * Ordem da fila ao ligar ou desligar o aleatorio. Ligando, o que
 * ja passou e a atual ficam e so o resto embaralha; desligando,
 * volta a ordem de origem, com o que nao veio dela no fim.
 */
internal fun <T> reorderForShuffle(
    queue: List<T>, source: List<T>, currentIndex: Int, on: Boolean,
    id: (T) -> Long
): List<T> {
    if (on) {
        // No fim da fila nao sobra o que embaralhar: mistura tudo
        // de novo, com a atual na frente.
        if (queue.size - currentIndex - 1 < 2 && currentIndex in queue.indices) {
            val rest = queue.filterIndexed { index, _ -> index != currentIndex }
            return listOf(queue[currentIndex]) + rest.shuffled()
        }
        return queue.take(currentIndex + 1) + queue.drop(currentIndex + 1).shuffled()
    }
    val inQueue = queue.mapTo(HashSet()) { id(it) }
    val restored = source.filter { id(it) in inQueue }
    val found = restored.mapTo(HashSet()) { id(it) }
    return restored + queue.filter { id(it) !in found }
}

internal class PlayQueue(
    private val context: Context,
    private val scope: CoroutineScope,
    private val prefs: SharedPreferences,
    private val pb: PlaybackState,
    controllerState: State<MediaController?>,
    noticeState: MutableState<String?>,
    miniClosedState: MutableState<Boolean>
) {
    // Fila na ordem fisica que o reprodutor segue e fila de origem,
    // a ordem da lista de onde ela nasceu. O aleatorio embaralha a
    // fisica de verdade: o aleatorio do Media3 sorteia uma ordem e
    // comeca no meio dela, entao as musicas antes do ponto de
    // partida na ordem sorteada nunca tocavam.
    var songs by mutableStateOf<List<Song>>(emptyList())
    var source by mutableStateOf<List<Song>>(emptyList())
    // Geracao da fila (item 9): toda escolha nova anda a geracao,
    // e operacao assincrona que volta com geracao velha desiste.
    var generation by mutableIntStateOf(0)
    var askNotification: () -> Unit = {}

    private val controller by controllerState
    private var notice by noticeState
    private var miniClosed by miniClosedState
    private var queueSongs by ::songs
    private var queueSource by ::source
    private var queueGeneration by ::generation

    private fun ensureNotificationPermission() = askNotification()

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
        // Mesma fila que o reprodutor ja tem, o caso de tocar uma
        // musica atras da outra na mesma lista: so pula para ela.
        // Remontar mandava a fila inteira de novo para o servico e
        // segurava a tela por um instante a cada toque.
        val ready = physical == queueSongs && c.mediaItemCount == physical.size &&
            physical.indices.all { c.getMediaItemAt(it).mediaId == physical[it].id.toString() }
        if (ready) {
            val index = physical.indexOfFirst { it.id == start.id }.coerceAtLeast(0)
            val changed = source != queueSource || shuffle != pb.shuffle
            queueSource = source
            pb.shuffle = shuffle
            prefs.edit()
                .putLong("retomar-musica", start.id)
                .putString("retomar-musica-chave", songReserveKey(start))
                .putLong("retomar-posicao", 0)
                .apply()
            if (changed) persistQueue()
            c.shuffleModeEnabled = false
            c.seekTo(index, 0)
            c.prepare()
            c.play()
            pb.currentId = start.id
            miniClosed = false
            return
        }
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
    // lista depois.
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
        val newPhysical = reorderForShuffle(
            queueSongs, queueSource, currentIndex, turningOn
        ) { it.id }
        if (newPhysical.map { it.id } == queueSongs.map { it.id }) {
            persistQueue(); return
        }
        val oldOrder = queueSongs.map { it.id }
        queueSongs = newPhysical
        persistQueue()
        // So as vizinhas sao trocadas: a musica atual nunca sai do
        // reprodutor, entao o som segue sem corte. Antes a fila
        // inteira era remontada, com ela junto.
        scope.launch {
            val items = withContext(Dispatchers.Default) {
                newPhysical.map { mediaItemOf(it) }
            }
            if (generation != queueGeneration) return@launch
            // Lidos agora: a musica pode ter virado na montagem.
            val playingId = c.currentMediaItem?.mediaId?.toLongOrNull()
            val at = c.currentMediaItemIndex
            val target = newPhysical.indexOfFirst { it.id == playingId }
            if (target < 0) return@launch
            c.replaceMediaItems(
                at + 1, c.mediaItemCount,
                items.subList(target + 1, items.size).toList()
            )
            // Ligando, o que ja tocou fica igual e nem e tocado.
            if (newPhysical.take(target).map { it.id } != oldOrder.take(at)) {
                c.replaceMediaItems(0, at, items.subList(0, target).toList())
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
}
