package com.emery.music

/** Formato do widget conforme o tamanho que a pessoa escolheu. */
internal enum class WidgetShape { ROW, SIDE, TALL }

/** Medidas em dp. cover == 0 quer dizer que a capa nao cabe. */
internal data class WidgetPlan(val shape: WidgetShape, val cover: Int)

private const val NARROW = 250
// Espaco que titulo, artista, botoes e margens ocupam no formato alto.
private const val TALL_REST = 150
// Menor coluna ao lado da capa em que os tres botoes cabem.
private const val SIDE_REST = 170

internal fun widgetPlan(width: Int, height: Int): WidgetPlan {
    val narrow = width < NARROW
    if (height < 110) {
        val cover = minOf(height - 16, 84, width * 27 / 100)
        return WidgetPlan(WidgetShape.ROW, if (cover < 32) 0 else cover)
    }
    val tall = minOf(width - 32, height - TALL_REST)
    if (narrow) {
        // Sem artista sobra um pouco mais para a capa.
        val cover = if (tall >= 56) tall else minOf(width - 32, height - TALL_REST + 20)
        return WidgetPlan(WidgetShape.TALL, if (cover < 44) 0 else cover)
    }
    val side = minOf(height - 28, width - SIDE_REST, 200)
    return if (tall >= side) WidgetPlan(WidgetShape.TALL, tall)
    else WidgetPlan(WidgetShape.SIDE, side)
}
