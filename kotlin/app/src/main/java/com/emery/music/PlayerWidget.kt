package com.emery.music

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

    // Abaixo do Android 12 o formato segue a altura informada.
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
            val cover = cover(context, state.art)
            // Claro e escuro de cada tema; no "sistema" o Android
            // troca sozinho, sem o app precisar estar aberto.
            val (light, dark) = when (theme) {
                "claro" -> LightWidget to LightWidget
                "escuro" -> DarkWidget to DarkWidget
                "sistema" -> LightWidget to DarkWidget
                else -> coverColors(cover).let { it to it }
            }
            fun build(layout: Int) = views(context, layout, state, cover, light, dark)
            if (Build.VERSION.SDK_INT >= 31) {
                val sizes = mapOf(
                    SizeF(180f, 40f) to build(R.layout.widget_player),
                    SizeF(180f, 120f) to build(R.layout.widget_player_large)
                )
                manager.updateAppWidget(ids, RemoteViews(sizes))
            } else {
                ids.forEach { id ->
                    val height = manager.getAppWidgetOptions(id)
                        .getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 180)
                    manager.updateAppWidget(
                        id,
                        build(if (height >= 120) R.layout.widget_player_large else R.layout.widget_player)
                    )
                }
            }
        }

        private fun views(
            context: Context, layout: Int, state: WidgetState, cover: Bitmap?,
            light: WidgetColors, dark: WidgetColors
        ): RemoteViews {
            val views = RemoteViews(context.packageName, layout)
            val empty = state.title.isEmpty()
            val large = layout == R.layout.widget_player_large
            views.setTextViewText(R.id.widget_title, if (empty) "e. music" else state.title)
            views.setTextViewText(R.id.widget_artist, if (empty) "Toque para abrir" else state.artist)
            if (cover != null) views.setImageViewBitmap(R.id.widget_art, cover)
            else views.setImageViewResource(R.id.widget_art, R.drawable.widget_note)
            views.setImageViewResource(
                R.id.widget_toggle,
                if (state.playing) R.drawable.widget_pause else R.drawable.widget_play
            )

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
            if (large) paint(R.id.widget_brand, "setTextColor") { it.muted }
            listOf(R.id.widget_previous, R.id.widget_toggle, R.id.widget_next).forEach { id ->
                paint(id, "setColorFilter") { it.text }
            }
            if (cover == null) paint(R.id.widget_art, "setColorFilter") { it.muted }
            else views.setInt(R.id.widget_art, "setColorFilter", 0)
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
                views.setViewVisibility(id, if (empty) View.GONE else View.VISIBLE)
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

        // Capa pequena com os cantos arredondados; o widget nao
        // aceita imagem grande.
        private fun cover(context: Context, art: String): Bitmap? {
            if (art.isEmpty()) return null
            return try {
                val uri = Uri.parse(art)
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, bounds)
                }
                var sample = 1
                while (minOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 360) sample *= 2
                val options = BitmapFactory.Options().apply { inSampleSize = sample }
                val source = context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, options)
                } ?: return null
                val size = 360
                val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                val scale = size.toFloat() / minOf(source.width, source.height)
                val matrix = Matrix().apply {
                    setScale(scale, scale)
                    postTranslate((size - source.width * scale) / 2, (size - source.height * scale) / 2)
                }
                val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                    shader = BitmapShader(source, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
                        .also { it.setLocalMatrix(matrix) }
                }
                Canvas(out).drawRoundRect(RectF(0f, 0f, size.toFloat(), size.toFloat()), 40f, 40f, paint)
                out
            } catch (_: Exception) {
                null
            }
        }
    }
}
