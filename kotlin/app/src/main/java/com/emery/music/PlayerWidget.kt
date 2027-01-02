package com.emery.music

import android.util.TypedValue
import android.util.SizeF
import android.os.Bundle
import android.os.Build
import android.graphics.Color
import android.content.res.Configuration
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import android.view.View
import android.widget.RemoteViews
import java.util.concurrent.Executors

/** O que o widget mostra. Guardado para sobreviver a reinicio. */
internal data class WidgetState(
    val title: String,
    val artist: String,
    val art: String,
    val playing: Boolean,
    val hasNext: Boolean
)

/** Cores do widget: fundo, texto principal e secundario. */
private data class WidgetColors(val background: Int, val text: Int, val muted: Int)

private val LightWidget = WidgetColors(0xFFF7F5F2.toInt(), 0xFF121318.toInt(), 0xFF6B6D75.toInt())
private val DarkWidget = WidgetColors(0xFF1C1C20.toInt(), 0xFFFFFFFF.toInt(), 0xFFA6A6AE.toInt())

/** Widget da tela inicial: capa, musica e os tres botoes. */
class PlayerWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val app = context.applicationContext
        val pending = goAsync()
        worker.execute {
            try {
                render(app, manager, ids, load(app))
            } finally {
                pending.finish()
            }
        }
    }

    // Redimensionou: recalcula o formato e o tamanho da capa.
    override fun onAppWidgetOptionsChanged(
        context: Context, manager: AppWidgetManager, id: Int, options: Bundle
    ) {
        onUpdate(context, manager, intArrayOf(id))
    }

    companion object {
        const val THEME = "widget-tema"
        const val THEME_COVER = "capa"
        const val TOGGLE = "com.emery.music.widget.TOGGLE"
        const val NEXT = "com.emery.music.widget.NEXT"
        const val PREVIOUS = "com.emery.music.widget.PREVIOUS"
        private const val STORE = "emery-widget"

        // Uma fila so: as atualizacoes chegam na ordem em que saem.
        private val worker = Executors.newSingleThreadExecutor()

        /** Redesenha com o que ja esta guardado, ao trocar o tema. */
        internal fun redraw(context: Context) {
            val app = context.applicationContext
            worker.execute {
                val manager = AppWidgetManager.getInstance(app) ?: return@execute
                val ids = manager.getAppWidgetIds(ComponentName(app, PlayerWidget::class.java))
                if (ids.isNotEmpty()) render(app, manager, ids, load(app))
            }
        }

        /** Chamado pelo servico quando algo visivel muda. */
        internal fun publish(context: Context, state: WidgetState) {
            val app = context.applicationContext
            worker.execute {
                app.getSharedPreferences(STORE, Context.MODE_PRIVATE).edit()
                    .putString("titulo", state.title)
                    .putString("artista", state.artist)
                    .putString("capa", state.art)
                    .putBoolean("tocando", state.playing)
                    .putBoolean("proxima", state.hasNext)
                    .apply()
                val manager = AppWidgetManager.getInstance(app) ?: return@execute
                val ids = manager.getAppWidgetIds(ComponentName(app, PlayerWidget::class.java))
                if (ids.isNotEmpty()) render(app, manager, ids, state)
            }
        }

        private fun load(context: Context): WidgetState {
            val p = context.getSharedPreferences(STORE, Context.MODE_PRIVATE)
            return WidgetState(
                p.getString("titulo", "") ?: "",
                p.getString("artista", "") ?: "",
                p.getString("capa", "") ?: "",
                p.getBoolean("tocando", false),
                p.getBoolean("proxima", true)
            )
        }

        private fun render(context: Context, manager: AppWidgetManager, ids: IntArray, state: WidgetState) {
            val theme = context.getSharedPreferences("emery", Context.MODE_PRIVATE)
                .getString(THEME, THEME_COVER) ?: THEME_COVER
            val source = decode(context, state.art)
            // Claro e escuro de cada tema; no "sistema" o Android
            // troca sozinho, sem o app precisar estar aberto.
            val (light, dark) = when (theme) {
                "claro" -> LightWidget to LightWidget
                "escuro" -> DarkWidget to DarkWidget
                "sistema" -> LightWidget to DarkWidget
                else -> coverColors(source).let { it to it }
            }
            val covers = HashMap<Int, Bitmap>()
            ids.forEach { id ->
                val options = manager.getAppWidgetOptions(id)
                fun build(width: Int, height: Int) =
                    views(context, widgetPlan(width, height), width, height, state, source, covers, light, dark)
                // Em pe, o launcher informa a menor largura e a maior altura.
                val width = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH).takeIf { it > 0 } ?: 300
                val height = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT).takeIf { it > 0 } ?: 160
                if (Build.VERSION.SDK_INT >= 31) {
                    // Um desenho sob medida para cada tamanho possivel.
                    @Suppress("DEPRECATION")
                    val sizes = options.getParcelableArrayList<SizeF>(AppWidgetManager.OPTION_APPWIDGET_SIZES)
                        ?.distinct()?.take(6).orEmpty()
                        .ifEmpty { listOf(SizeF(width.toFloat(), height.toFloat())) }
                    manager.updateAppWidget(
                        id,
                        RemoteViews(sizes.associateWith { build(it.width.toInt(), it.height.toInt()) })
                    )
                } else {
                    manager.updateAppWidget(id, build(width, height))
                }
            }
        }

        private fun views(
            context: Context, plan: WidgetPlan, width: Int, height: Int, state: WidgetState,
            source: Bitmap?, covers: HashMap<Int, Bitmap>, light: WidgetColors, dark: WidgetColors
        ): RemoteViews {
            val layout = when (plan.shape) {
                WidgetShape.ROW -> R.layout.widget_player
                WidgetShape.SIDE -> R.layout.widget_player_large
                WidgetShape.TALL -> R.layout.widget_player_tall
            }
            val views = RemoteViews(context.packageName, layout)
            val empty = state.title.isEmpty()
            val density = context.resources.displayMetrics.density
            fun px(dp: Int) = (dp * density).toInt()
            views.setTextViewText(R.id.widget_title, if (empty) "e. music" else state.title)
            views.setTextViewText(R.id.widget_artist, if (empty) "Toque para abrir" else state.artist)
            views.setImageViewResource(
                R.id.widget_toggle,
                if (state.playing) R.drawable.widget_pause else R.drawable.widget_play
            )

            if (plan.cover > 0) {
                val size = px(plan.cover).coerceIn(96, 600)
                views.setImageViewBitmap(
                    R.id.widget_art,
                    covers.getOrPut(size) { cover(context, source, size) }
                )
                if (Build.VERSION.SDK_INT >= 31) {
                    views.setViewLayoutWidth(R.id.widget_art, plan.cover.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
                    views.setViewLayoutHeight(R.id.widget_art, plan.cover.toFloat(), TypedValue.COMPLEX_UNIT_DIP)
                }
            } else {
                views.setViewVisibility(R.id.widget_art, View.GONE)
            }

            fun textSize(id: Int, sp: Float) = views.setTextViewTextSize(id, TypedValue.COMPLEX_UNIT_SP, sp)
            when (plan.shape) {
                WidgetShape.ROW -> {
                    // Bem baixo ou estreito: sobra o essencial.
                    if (height < 56) views.setViewVisibility(R.id.widget_artist, View.GONE)
                }
                WidgetShape.SIDE -> {
                    // A coluna de texto fica da mesma altura da capa.
                    val vertical = px(maxOf(height - plan.cover, 0)) / 2
                    views.setViewPadding(R.id.widget_content, px(14), vertical, px(14), vertical)
                    textSize(R.id.widget_title, if (plan.cover >= 150) 20f else if (plan.cover >= 120) 18f else 16f)
                    textSize(R.id.widget_artist, if (plan.cover >= 120) 15f else 13f)
                    if (plan.cover >= 134) views.setInt(R.id.widget_title, "setMaxLines", 2)
                    if (plan.cover < 120) views.setViewVisibility(R.id.widget_brand, View.GONE)
                }
                WidgetShape.TALL -> {
                    val inner = width - 24
                    // Os botoes acompanham a largura da capa.
                    val span = maxOf(plan.cover, 220).coerceAtMost(inner)
                    val inset = px(inner - span) / 2
                    views.setViewPadding(R.id.widget_controls, inset, 0, inset, 0)
                    textSize(R.id.widget_title, if (plan.cover >= 180) 21f else if (width >= 250) 18f else 15f)
                    textSize(R.id.widget_artist, if (plan.cover >= 180) 16f else if (width >= 250) 14f else 12f)
                    if (width < 250 && height < 170) views.setViewVisibility(R.id.widget_artist, View.GONE)
                }
            }

            val night = context.resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
            fun paint(id: Int, method: String, pick: (WidgetColors) -> Int) {
                if (Build.VERSION.SDK_INT >= 31) {
                    views.setColorInt(id, method, pick(light), pick(dark))
                } else {
                    views.setInt(id, method, pick(if (night) dark else light))
                }
            }
            paint(R.id.widget_bg, "setColorFilter") { it.background }
            paint(R.id.widget_title, "setTextColor") { it.text }
            paint(R.id.widget_artist, "setTextColor") { it.muted }
            if (plan.shape == WidgetShape.SIDE) paint(R.id.widget_brand, "setTextColor") { it.muted }
            listOf(R.id.widget_previous, R.id.widget_toggle, R.id.widget_next).forEach { id ->
                paint(id, "setColorFilter") { it.text }
            }
            views.setInt(R.id.widget_next, "setImageAlpha", if (state.hasNext) 255 else 76)

            val open = PendingIntent.getActivity(
                context, 10,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            views.setOnClickPendingIntent(R.id.widget_root, open)
            // Sem nada tocado ainda, os botoes somem e o toque abre o app.
            listOf(
                Triple(R.id.widget_previous, PREVIOUS, 11),
                Triple(R.id.widget_toggle, TOGGLE, 12),
                Triple(R.id.widget_next, NEXT, 13)
            ).forEach { (id, action, code) ->
                // Estreito e baixo: o "anterior" da lugar ao titulo.
                val hidden = empty || (id == R.id.widget_previous && plan.shape == WidgetShape.ROW && width < 250)
                views.setViewVisibility(id, if (hidden) View.GONE else View.VISIBLE)
                views.setOnClickPendingIntent(
                    id,
                    PendingIntent.getForegroundService(
                        context, code,
                        Intent(context, PlaybackService::class.java).setAction(action),
                        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                    )
                )
            }
            return views
        }

        // Como no Apple Music: o fundo puxa a cor da capa,
        // escurecida o bastante para o texto branco ler.
        private fun coverColors(cover: Bitmap?): WidgetColors {
            if (cover == null) return DarkWidget
            val small = Bitmap.createScaledBitmap(cover, 24, 24, true)
            val hsv = FloatArray(3)
            var red = 0f
            var green = 0f
            var blue = 0f
            var total = 0f
            for (x in 0 until small.width) {
                for (y in 0 until small.height) {
                    val pixel = small.getPixel(x, y)
                    if (Color.alpha(pixel) < 200) continue
                    Color.colorToHSV(pixel, hsv)
                    // Pixel colorido pesa mais que cinza e preto.
                    val weight = 0.05f + hsv[1] * hsv[2]
                    red += Color.red(pixel) * weight
                    green += Color.green(pixel) * weight
                    blue += Color.blue(pixel) * weight
                    total += weight
                }
            }
            if (total <= 0f) return DarkWidget
            Color.RGBToHSV((red / total).toInt(), (green / total).toInt(), (blue / total).toInt(), hsv)
            hsv[1] = hsv[1].coerceAtMost(0.72f)
            hsv[2] = hsv[2].coerceIn(0.22f, 0.42f)
            return WidgetColors(Color.HSVToColor(hsv), 0xFFFFFFFF.toInt(), 0xBFFFFFFF.toInt())
        }

        private fun decode(context: Context, art: String): Bitmap? {
            if (art.isEmpty()) return null
            return try {
                val uri = Uri.parse(art)
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, bounds)
                }
                var sample = 1
                while (minOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 600) sample *= 2
                val options = BitmapFactory.Options().apply { inSampleSize = sample }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, options)
                }
            } catch (_: Exception) {
                null
            }
        }

        // Capa quadrada de cantos arredondados, no tamanho exato em
        // que aparece. Sem capa, um quadro cinza com a nota.
        private fun cover(context: Context, source: Bitmap?, size: Int): Bitmap {
            val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(out)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            if (source != null) {
                val scale = size.toFloat() / minOf(source.width, source.height)
                val matrix = Matrix().apply {
                    setScale(scale, scale)
                    postTranslate((size - source.width * scale) / 2, (size - source.height * scale) / 2)
                }
                paint.shader = BitmapShader(source, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
                    .also { it.setLocalMatrix(matrix) }
            } else {
                paint.color = 0x33888888
            }
            val radius = size * 0.1f
            canvas.drawRoundRect(RectF(0f, 0f, size.toFloat(), size.toFloat()), radius, radius, paint)
            if (source == null) {
                context.getDrawable(R.drawable.widget_note)?.mutate()?.let { note ->
                    note.setTint(0xFF8E8E93.toInt())
                    note.setBounds(size / 4, size / 4, size * 3 / 4, size * 3 / 4)
                    note.draw(canvas)
                }
            }
            return out
        }
    }
}
