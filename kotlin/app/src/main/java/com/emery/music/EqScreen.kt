package com.emery.music

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val bandLabels = listOf("31", "62", "125", "250", "500", "1k", "2k", "4k", "8k", "16k")

private fun dbText(value: Int) = if (value > 0) "+$value" else "$value"

/** Tela do equalizador, no jeito do Groove Music: lista de predefinicoes e barras em pe. */
@Composable
internal fun EqualizerScreen(
    onSavePreset: () -> Unit,
    onBack: () -> Unit,
    listState: LazyListState = rememberLazyListState()
) {
    val c = ThemeState.colors
    ReportTopVeil(listState)
    var presetsOpen by remember { mutableStateOf(false) }
    // Ouve na hora; grava quando o dedo solta.
    fun change(next: EqSettings, save: Boolean = true) = Eq.update(next, save)
    fun now() = Eq.settings
    val eq = Eq.settings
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
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Equalizador", color = c.text, fontSize = 38.sp, lineHeight = 46.sp,
                    letterSpacing = (-1.1).sp, fontWeight = FontWeight.ExtraLight,
                    fontFamily = EmeryFont, modifier = Modifier.weight(1f)
                )
                EmerySwitch(eq.on) { change(eq.copy(on = it)) }
            }

            // De qual aparelho e o ajuste que esta na tela.
            Row(
                modifier = card.padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Um ajuste para cada aparelho", color = c.text, fontSize = 15.5.sp,
                        fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont
                    )
                    Text(
                        if (Eq.perDevice) "Ajustando agora: ${Eq.device.label}"
                        else "O mesmo som em qualquer saída.",
                        color = c.muted, fontSize = 12.5.sp, fontFamily = EmeryFont
                    )
                }
                Spacer(Modifier.size(10.dp))
                EmerySwitch(Eq.perDevice) { Eq.changePerDevice(it) }
            }
            Spacer(Modifier.height(14.dp))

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
                            if (Eq.changed) "${Eq.presetName} (alterado)" else Eq.presetName, color = c.text, fontSize = 17.sp,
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
                        var deleting by remember { mutableStateOf<String?>(null) }
                        Eq.saved.forEach { (name, _) ->
                            PresetRow(name, Eq.presetName == name, { Eq.pick(name); presetsOpen = false }) {
                                // Um toque pede confirmacao, o segundo apaga.
                                Text(
                                    if (deleting == name) "Confirmar" else "Excluir",
                                    color = if (deleting == name) Color(0xFFFF453A) else c.muted,
                                    fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = EmeryFont,
                                    modifier = Modifier.tap {
                                        if (deleting == name) {
                                            Eq.deletePreset(name)
                                            deleting = null
                                        } else deleting = name
                                    }.padding(horizontal = 8.dp, vertical = 6.dp)
                                )
                            }
                        }
                        (EQ_PRESETS.map { it.first } + EQ_CUSTOM).forEach { name ->
                            PresetRow(name, Eq.presetName == name, { Eq.pick(name); presetsOpen = false }) {}
                        }
                    }
                }
                SettingsDivider()
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Salvar com nome", color = TintState.accent, fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold, fontFamily = EmeryFont,
                        modifier = Modifier.tap { onSavePreset() }
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                    )
                    Spacer(Modifier.weight(1f))
                    if (Eq.changed) {
                        Text(
                            "Salvar alterações", color = TintState.accent, fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold, fontFamily = EmeryFont,
                            modifier = Modifier.tap { Eq.savePreset(Eq.presetName) }
                                .padding(horizontal = 18.dp, vertical = 14.dp)
                        )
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
                                onValue = { change(now().withBand(index, it), save = false) },
                                onDone = Eq::save
                            )
                            Text(
                                label, color = c.faint, fontSize = 11.sp, maxLines = 1,
                                fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                            )
                        }
                    }
                }
                SectionTitle("Efeitos")
                Column(modifier = card.padding(horizontal = 18.dp, vertical = 14.dp)) {
                    EffectSlider(
                        "Reforço de graves", "Mais peso no bumbo e no baixo.", eq.bass,
                        onValue = { change(now().copy(on = true, bass = it), save = false) },
                        onDone = Eq::save
                    )
                    Spacer(Modifier.height(12.dp))
                    EffectSlider(
                        "Som aberto", "Deixa o som mais largo, sem sala.", eq.wide,
                        onValue = { change(now().copy(on = true, wide = it), save = false) },
                        onDone = Eq::save
                    )
                }

                SectionTitle("Surround")
                Column(modifier = card.padding(horizontal = 18.dp, vertical = 14.dp)) {
                    Chips(SURROUND_MODES, SURROUND_MODES[eq.surround]) { name ->
                        change(eq.copy(on = true, surround = SURROUND_MODES.indexOf(name)))
                    }
                    Spacer(Modifier.height(12.dp))
                    EffectSlider(
                        "Intensidade", "Melhor com fones.", eq.surroundAmount,
                        onValue = { change(now().copy(on = true, surroundAmount = it), save = false) },
                        onDone = Eq::save
                    )
                }

                SectionTitle("Reverberação")
                Column(modifier = card.padding(horizontal = 14.dp, vertical = 14.dp)) {
                    Chips(REVERB_PRESETS.map { it.name }, eq.reverbPreset) { name ->
                        change(eq.withReverb(REVERB_PRESETS.first { it.name == name }))
                    }
                    Spacer(Modifier.height(14.dp))
                    fun custom(next: EqSettings) =
                        change(next.copy(on = true, reverbPreset = EQ_CUSTOM), save = false)
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Knob(
                            "Mistura", "${eq.reverbMix}%", eq.reverbMix, 0..100, 0,
                            Modifier.weight(1f), { custom(now().copy(reverbMix = it)) }, Eq::save
                        )
                        Knob(
                            "Tamanho", "${eq.reverbSize}%", eq.reverbSize, 0..100, 50,
                            Modifier.weight(1f), { custom(now().copy(reverbSize = it)) }, Eq::save
                        )
                        Knob(
                            "Abafar", "${eq.reverbDamp}%", eq.reverbDamp, 0..100, 50,
                            Modifier.weight(1f), { custom(now().copy(reverbDamp = it)) }, Eq::save
                        )
                        Knob(
                            "Pré-atraso", "${eq.reverbPre} ms", eq.reverbPre, 0..150, 0,
                            Modifier.weight(1f), { custom(now().copy(reverbPre = it)) }, Eq::save
                        )
                    }
                }

                SectionTitle("Balanço")
                Column(
                    modifier = card.padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val side = when {
                        eq.balance < 0 -> "Esquerda ${-eq.balance}%"
                        eq.balance > 0 -> "Direita ${eq.balance}%"
                        else -> "Centro"
                    }
                    Knob(
                        "E  •  D", side, eq.balance, -100..100, 0, Modifier.size(width = 160.dp, height = 140.dp),
                        // Perto do meio encaixa no centro.
                        { change(now().copy(on = true, balance = if (it in -4..4) 0 else it), save = false) },
                        Eq::save, fromCenter = true, dial = 92
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Mono", color = c.text, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold,
                            fontFamily = EmeryFont, modifier = Modifier.weight(1f)
                        )
                        EmerySwitch(eq.mono) { change(eq.copy(on = true, mono = it)) }
                    }
                }
            }

            SectionTitle("Volume")
            Row(
                modifier = card.padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Nivelar o volume das músicas", color = c.text, fontSize = 15.5.sp,
                        fontWeight = FontWeight.SemiBold, fontFamily = EmeryFont
                    )
                    Text(
                        "Deixa as altas e as baixas parecidas. Vale para todos os aparelhos.",
                        color = c.muted, fontSize = 12.5.sp, lineHeight = 17.sp, fontFamily = EmeryFont
                    )
                }
                Spacer(Modifier.size(10.dp))
                EmerySwitch(Eq.level) { Eq.changeLevel(it) }
            }
            Text(
                "Redefinir este aparelho".takeIf { Eq.perDevice } ?: "Redefinir",
                color = TintState.accent, fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold, fontFamily = EmeryFont,
                modifier = Modifier
                    .tap { change(EqSettings()) }
                    .padding(horizontal = 4.dp, vertical = 16.dp)
            )
        }
    }
}

@Composable
private fun PresetRow(
    name: String,
    active: Boolean,
    onPick: () -> Unit,
    trailing: @Composable () -> Unit
) {
    val c = ThemeState.colors
    SettingsDivider()
    Row(
        modifier = Modifier.fillMaxWidth().tap(onClick = onPick)
            .padding(horizontal = 18.dp, vertical = 9.dp).height(30.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(width = 3.dp, height = 18.dp)
                .background(if (active) TintState.accent else Color.Transparent)
        )
        Spacer(Modifier.size(12.dp))
        Text(
            name, color = if (active) TintState.accent else c.text, fontSize = 15.5.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
            fontFamily = EmeryFont, maxLines = 1, modifier = Modifier.weight(1f)
        )
        trailing()
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text.uppercase(), color = ThemeState.colors.faint, fontSize = 12.5.sp,
        fontWeight = FontWeight.ExtraBold, letterSpacing = 1.75.sp, fontFamily = EmeryFont,
        modifier = Modifier.padding(start = 4.dp, top = 24.dp, bottom = 10.dp)
    )
}

@Composable
private fun Chips(names: List<String>, selected: String, onPick: (String) -> Unit) {
    val c = ThemeState.colors
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        names.forEach { name ->
            val active = name == selected
            Box(
                modifier = Modifier.clip(RoundedCornerShape(999.dp))
                    .background(if (active) c.text else c.surface2)
                    .tap { onPick(name) }
                    .padding(horizontal = 13.dp, vertical = 8.dp)
            ) {
                Text(
                    name, color = if (active) c.bg else c.text, fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold, fontFamily = EmeryFont
                )
            }
        }
    }
}

/**
 * Botao giratorio, como no Poweramp: arrastar para cima ou para a
 * direita aumenta, para baixo ou esquerda diminui. Dois toques
 * voltam ao padrao.
 */
@Composable
private fun Knob(
    label: String,
    text: String,
    value: Int,
    range: IntRange,
    default: Int,
    modifier: Modifier,
    onValue: (Int) -> Unit,
    onDone: () -> Unit,
    fromCenter: Boolean = false,
    dial: Int = 60
) {
    val c = ThemeState.colors
    val accent = TintState.accent
    val latest by rememberUpdatedState(value)
    val latestValue by rememberUpdatedState(onValue)
    val latestDone by rememberUpdatedState(onDone)
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(
            modifier = Modifier.size(dial.dp)
                .pointerInput(range) {
                    var position = 0f
                    detectDragGestures(
                        onDragStart = { position = latest.toFloat() },
                        onDragEnd = { latestDone() },
                        onDragCancel = { latestDone() }
                    ) { event, amount ->
                        event.consume()
                        position = (position + (amount.x - amount.y) / 180.dp.toPx() *
                            (range.last - range.first))
                            .coerceIn(range.first.toFloat(), range.last.toFloat())
                        latestValue(position.roundToInt())
                    }
                }
                .pointerInput(default) {
                    detectTapGestures(onDoubleTap = {
                        latestValue(default)
                        latestDone()
                    })
                }
        ) {
            val stroke = 4.dp.toPx()
            val inset = stroke / 2
            val arc = Size(size.width - stroke, size.height - stroke)
            val fraction = (value - range.first).toFloat() / (range.last - range.first)
            val angle = 135f + 270f * fraction
            val style = Stroke(stroke, cap = StrokeCap.Round)
            drawArc(c.line, 135f, 270f, false, Offset(inset, inset), arc, style = style)
            val start = if (fromCenter) 270f else 135f
            drawArc(accent, start, angle - start, false, Offset(inset, inset), arc, style = style)
            val radius = size.width / 2 - 8.dp.toPx()
            drawCircle(c.surface2, radius)
            val radians = angle * PI.toFloat() / 180f
            drawLine(
                accent,
                center + Offset(cos(radians), sin(radians)) * (radius * 0.4f),
                center + Offset(cos(radians), sin(radians)) * (radius * 0.85f),
                3.dp.toPx(), StrokeCap.Round
            )
        }
        Text(
            label, color = c.text, fontSize = 12.sp, maxLines = 1,
            fontWeight = FontWeight.Bold, fontFamily = EmeryFont,
            modifier = Modifier.padding(top = 6.dp)
        )
        Text(
            text, color = c.muted, fontSize = 11.5.sp, maxLines = 1,
            fontWeight = FontWeight.Bold, fontFamily = EmeryFont
        )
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
