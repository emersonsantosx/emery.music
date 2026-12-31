package com.emery.music

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val bandLabels = listOf("31", "62", "125", "250", "500", "1k", "2k", "4k", "8k", "16k")

private fun dbText(value: Int) = if (value > 0) "+$value" else "$value"

/** Tela do equalizador, no jeito do Groove Music: lista de predefinicoes e barras em pe. */
@Composable
internal fun EqualizerScreen(
    config: AppConfig,
    onChanged: () -> Unit,
    onBack: () -> Unit,
    listState: LazyListState = rememberLazyListState()
) {
    val c = ThemeState.colors
    ReportTopVeil(listState)
    var presetsOpen by remember { mutableStateOf(false) }
    // Ouve na hora; grava quando o dedo solta.
    fun change(next: EqSettings, save: Boolean = true) {
        config.eq = next
        Eq.apply(next)
        if (save) onChanged()
    }
    val eq = config.eq
    val card = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
        .background(c.surface).border(1.dp, c.line, RoundedCornerShape(20.dp))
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
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Equalizador", color = c.text, fontSize = 38.sp, lineHeight = 46.sp,
                    letterSpacing = (-1.1).sp, fontWeight = FontWeight.ExtraLight,
                    fontFamily = EmeryFont, modifier = Modifier.weight(1f)
                )
                EmerySwitch(eq.on) { change(eq.copy(on = it)) }
            }

            // Predefinicoes: uma caixa que abre a lista, como no Windows.
            Column(modifier = card) {
                Row(
                    modifier = Modifier.fillMaxWidth().tap { presetsOpen = !presetsOpen }
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Predefinição", color = c.muted, fontSize = 12.sp,
                            fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                        )
                        Text(
                            eq.preset, color = c.text, fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont
                        )
                    }
                    Text(
                        if (presetsOpen) "Fechar" else "Trocar", color = TintState.accent,
                        fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                    )
                }
                AnimatedVisibility(
                    visible = presetsOpen,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column {
                        (EQ_PRESETS.map { it.first } + EQ_CUSTOM).forEach { name ->
                            val active = eq.preset == name
                            SettingsDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .tap { change(eq.withPreset(name)); presetsOpen = false }
                                    .padding(horizontal = 18.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(width = 3.dp, height = 18.dp)
                                        .background(if (active) TintState.accent else Color.Transparent)
                                )
                                Spacer(Modifier.size(12.dp))
                                Text(
                                    name, color = if (active) TintState.accent else c.text,
                                    fontSize = 15.5.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                                    fontFamily = EmeryFont
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))

            Column(modifier = Modifier.alpha(if (eq.on) 1f else 0.45f)) {
                Row(modifier = card.padding(horizontal = 6.dp, vertical = 14.dp)) {
                    bandLabels.forEachIndexed { index, label ->
                        val value = eq.bands[index]
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                dbText(value), color = c.muted, fontSize = 11.5.sp, maxLines = 1,
                                fontWeight = FontWeight.Bold, fontFamily = EmeryFont,
                                textAlign = TextAlign.Center
                            )
                            BandBar(
                                value = value,
                                onValue = { change(config.eq.withBand(index, it), save = false) },
                                onDone = onChanged
                            )
                            Text(
                                label, color = c.faint, fontSize = 11.sp, maxLines = 1,
                                fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Column(modifier = card.padding(horizontal = 18.dp, vertical = 14.dp)) {
                    EffectSlider(
                        "Reforço de graves", "Mais peso no bumbo e no baixo.", eq.bass,
                        onValue = { change(config.eq.copy(on = true, bass = it), save = false) },
                        onDone = onChanged
                    )
                    Spacer(Modifier.height(12.dp))
                    EffectSlider(
                        "Som aberto", "Deixa o som mais espaçoso. Melhor com fones.", eq.wide,
                        onValue = { change(config.eq.copy(on = true, wide = it), save = false) },
                        onDone = onChanged
                    )
                }
            }
            Text(
                "Redefinir", color = TintState.accent, fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold, fontFamily = EmeryFont,
                modifier = Modifier
                    .tap { change(EqSettings()) }
                    .padding(horizontal = 4.dp, vertical = 16.dp)
            )
        }
    }
}

@Composable
private fun BandBar(value: Int, onValue: (Int) -> Unit, onDone: () -> Unit) {
    val c = ThemeState.colors
    val accent = TintState.accent
    val latestValue by rememberUpdatedState(onValue)
    val latestDone by rememberUpdatedState(onDone)
    val thumbHeight = 10.dp
    Canvas(
        modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth().height(230.dp)
            .pointerInput(Unit) {
                val half = thumbHeight.toPx() / 2
                fun at(y: Float) {
                    val t = ((y - half) / (size.height - half * 2)).coerceIn(0f, 1f)
                    latestValue((12 - t * 24).roundToInt())
                }
                detectVerticalDragGestures(
                    onDragStart = { at(it.y) },
                    onDragEnd = { latestDone() },
                    onDragCancel = { latestDone() }
                ) { event, _ ->
                    event.consume()
                    at(event.position.y)
                }
            }
            .pointerInput(Unit) {
                val half = thumbHeight.toPx() / 2
                detectTapGestures { point ->
                    val t = ((point.y - half) / (size.height - half * 2)).coerceIn(0f, 1f)
                    latestValue((12 - t * 24).roundToInt())
                    latestDone()
                }
            }
    ) {
        val thumb = Size(20.dp.toPx(), thumbHeight.toPx())
        val track = 3.dp.toPx()
        val center = size.width / 2
        val middle = size.height / 2
        val y = thumb.height / 2 + (12 - value) / 24f * (size.height - thumb.height)
        drawRect(c.surface2, Offset(center - track / 2, 0f), Size(track, size.height))
        drawRect(c.line, Offset(center - 6.dp.toPx(), middle - 0.5.dp.toPx()), Size(12.dp.toPx(), 1.dp.toPx()))
        drawRect(accent, Offset(center - track / 2, minOf(y, middle)), Size(track, kotlin.math.abs(y - middle)))
        drawRoundRect(
            accent, Offset(center - thumb.width / 2, y - thumb.height / 2), thumb,
            CornerRadius(3.dp.toPx())
        )
    }
}

@Composable
private fun EffectSlider(
    name: String,
    hint: String,
    value: Int,
    onValue: (Int) -> Unit,
    onDone: () -> Unit
) {
    val c = ThemeState.colors
    Column {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(name, color = c.text, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont)
            Text("$value%", color = c.muted, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont)
        }
        Text(hint, color = c.muted, fontSize = 12.5.sp, lineHeight = 17.sp, fontFamily = EmeryFont)
        Slider(
            value = value.toFloat(),
            onValueChange = { onValue(it.roundToInt()) },
            onValueChangeFinished = onDone,
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(
                thumbColor = TintState.accent,
                activeTrackColor = TintState.accent,
                inactiveTrackColor = c.surface2
            )
        )
    }
}
