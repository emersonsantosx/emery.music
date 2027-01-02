package com.emery.music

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

    companion object {
        const val TOGGLE = "com.emery.music.widget.TOGGLE"
        const val NEXT = "com.emery.music.widget.NEXT"
        const val PREVIOUS = "com.emery.music.widget.PREVIOUS"
        private const val STORE = "emery-widget"

        // Uma fila so: as atualizacoes chegam na ordem em que saem.
        private val worker = Executors.newSingleThreadExecutor()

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
            val views = RemoteViews(context.packageName, R.layout.widget_player)
            val empty = state.title.isEmpty()
            views.setTextViewText(R.id.widget_title, if (empty) "e. music" else state.title)
            views.setTextViewText(R.id.widget_artist, if (empty) "Toque para abrir" else state.artist)
            val cover = cover(context, state.art)
            if (cover != null) views.setImageViewBitmap(R.id.widget_art, cover)
            else views.setImageViewResource(R.id.widget_art, R.drawable.widget_note)
            views.setImageViewResource(
                R.id.widget_toggle,
                if (state.playing) R.drawable.widget_pause else R.drawable.widget_play
            )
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
            manager.updateAppWidget(ids, views)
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
                while (minOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 180) sample *= 2
                val options = BitmapFactory.Options().apply { inSampleSize = sample }
                val source = context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, options)
                } ?: return null
                val size = 180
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
                Canvas(out).drawRoundRect(RectF(0f, 0f, size.toFloat(), size.toFloat()), 38f, 38f, paint)
                out
            } catch (_: Exception) {
                null
            }
        }
    }
}
