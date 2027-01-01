package com.emery.music

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Consulta todas as fontes para a musica tocando e mostra o que
 *  cada uma respondeu. Nao mexe na letra guardada. */
@Composable
internal fun LyricTestSheet(song: Song, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val results = remember(song.id) { mutableStateMapOf<String, String>() }
    var current by remember(song.id) { mutableStateOf("") }
    val enabled = remember {
        Lyrics.loadConfig(
            context.getSharedPreferences("emery", android.content.Context.MODE_PRIVATE)
                .getString("fontes-letra-v1", null)
        ).filter { it.enabled }.map { it.source.id }.toSet()
    }
    LaunchedEffect(song.id) {
        current = withContext(Dispatchers.IO) { Lyrics.cachedSource(context, song) }
        Lyrics.SOURCES.forEach { source ->
            launch {
                results[source.id] = withContext(Dispatchers.IO) {
                    Lyrics.probe(source.id, song)
                }
            }
        }
    }
    BottomSheet(onDismiss, scrollable = true) {
        Text(
            "Testar fontes da letra", color = ThemeState.colors.text, fontSize = 17.sp,
            fontWeight = FontWeight.Bold, fontFamily = EmeryFont
        )
        Text(
            "${song.title} · ${song.artist}", color = ThemeState.colors.muted,
            fontSize = 13.5.sp, fontFamily = EmeryFont,
            modifier = Modifier.padding(top = 4.dp)
        )
        Spacer(Modifier.height(8.dp))
        Lyrics.SOURCES.forEach { source ->
            val marks = listOfNotNull(
                if (source.id == current) "em uso" else null,
                if (source.id !in enabled) "desligada" else null
            )
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                Text(
                    source.name + if (marks.isEmpty()) "" else " (${marks.joinToString()})",
                    color = ThemeState.colors.text, fontSize = 15.sp,
                    fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                )
                Text(
                    results[source.id] ?: "Consultando…",
                    color = ThemeState.colors.muted, fontSize = 13.5.sp,
                    fontFamily = EmeryFont
                )
            }
        }
    }
}
