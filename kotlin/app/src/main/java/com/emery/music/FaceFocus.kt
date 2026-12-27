package com.emery.music

import android.content.Context
import android.graphics.BitmapFactory
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Semaphore

/**
 * Ponto focal da foto do artista, em fracoes da imagem (0..1).
 * x e y sao o centro do conjunto de rostos; span e a largura que os
 * rostos ocupam, usada para o deslocamento nao empurrar o grupo para
 * fora da tela. found=false e o enquadramento padrao, um pouco acima
 * do centro, quando a foto nao tem rosto detectavel.
 */
data class FaceFocus(val x: Float, val y: Float, val span: Float, val found: Boolean) {
    companion object {
        val Default = FaceFocus(0.5f, 0.40f, 0f, false)
    }
}

/**
 * Deteccao de rostos no aparelho com o ML Kit, modelo do Google
 * Play Services declarado no AndroidManifest: o APK nao carrega o
 * modelo, que baixa uma vez pelo Play Services. Enquanto o modelo
 * nao chegou, a deteccao falha com UNAVAILABLE, nada entra no cache
 * e a proxima abertura tenta de novo com o enquadramento padrao.
 * O resultado de cada foto fica em cache em arquivo, entao a
 * deteccao roda uma unica vez por imagem; nas aberturas seguintes
 * o enquadramento ja nasce centrado.
 */
object FaceFocusCache {
    private val memory = ConcurrentHashMap<String, FaceFocus>()
    // Uma deteccao por vez: a galeria tem ate 6 fotos e nao precisa
    // disputar CPU com a reproducao nem com a animacao da troca.
    private val gate = Semaphore(1)

    private val detector: FaceDetector by lazy {
        FaceDetection.getClient(
            FaceDetectorOptions.Builder()
                // Foto parada e resultado em cache: precisao vale mais
                // que velocidade, e rosto pequeno de grupo tambem conta.
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
                .setContourMode(FaceDetectorOptions.CONTOUR_MODE_NONE)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
                .setMinFaceSize(0.04f)
                .build()
        )
    }

    /** Resultado ja conhecido, sem detectar: memoria ou arquivo. */
    fun cached(context: Context, file: File): FaceFocus? {
        val key = keyOf(file)
        memory[key]?.let { return it }
        val stored = readCache(context, key) ?: return null
        memory[key] = stored
        return stored
    }

    /**
     * Detecta (ou le do cache) o ponto focal. Chamar fora da thread
     * principal. Falha de deteccao nao entra no cache: devolve o
     * padrao e a proxima abertura tenta de novo. Foto sem rosto e
     * resultado valido e fica guardada, para nao redetectar sempre.
     */
    fun focus(context: Context, file: File): FaceFocus {
        cached(context, file)?.let { return it }
        gate.acquire()
        try {
            cached(context, file)?.let { return it }
            val detected = detect(file) ?: return FaceFocus.Default
            memory[keyOf(file)] = detected
            writeCache(context, keyOf(file), detected)
            return detected
        } catch (_: Exception) {
            return FaceFocus.Default
        } finally {
            gate.release()
        }
    }

    private fun detect(file: File): FaceFocus? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        // Amostra ate cerca de 1280px no maior lado: rosto continua
        // bem acima do minimo do ML Kit e a deteccao fica leve.
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 1280) sample *= 2
        val bitmap = BitmapFactory.decodeFile(
            file.absolutePath,
            BitmapFactory.Options().apply { inSampleSize = sample }
        ) ?: return null
        try {
            val faces = Tasks.await(detector.process(InputImage.fromBitmap(bitmap, 0)))
            if (faces.isEmpty()) return FaceFocus.Default
            // Centro do conjunto: num grupo, o enquadramento centra o
            // grupo inteiro, nao so o rosto mais perto da camera.
            var left = Float.MAX_VALUE
            var top = Float.MAX_VALUE
            var right = -Float.MAX_VALUE
            var bottom = -Float.MAX_VALUE
            for (face in faces) {
                val box = face.boundingBox
                left = minOf(left, box.left.toFloat())
                top = minOf(top, box.top.toFloat())
                right = maxOf(right, box.right.toFloat())
                bottom = maxOf(bottom, box.bottom.toFloat())
            }
            val w = bitmap.width.toFloat().coerceAtLeast(1f)
            val h = bitmap.height.toFloat().coerceAtLeast(1f)
            return FaceFocus(
                x = ((left + right) / 2f / w).coerceIn(0f, 1f),
                y = ((top + bottom) / 2f / h).coerceIn(0f, 1f),
                span = ((right - left) / w).coerceIn(0f, 1f),
                found = true
            )
        } finally {
            bitmap.recycle()
        }
    }

    /** Chave pela identidade do arquivo: foto substituida no cache do
     *  artista muda tamanho ou data e ganha deteccao nova. */
    private fun keyOf(file: File): String {
        val raw = "${file.absolutePath}|${file.length()}|${file.lastModified()}"
        return MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
            .joinToString("") { "%02x".format(it) }.take(24)
    }

    private fun cacheFile(context: Context, key: String): File =
        File(CacheStore.dir(context, "rostos-v1"), "$key.txt")

    private fun readCache(context: Context, key: String): FaceFocus? = try {
        val file = cacheFile(context, key)
        if (!file.exists()) null else {
            val parts = file.readText().trim().split(",")
            if (parts.size == 4) {
                FaceFocus(
                    parts[0].toFloat().coerceIn(0f, 1f),
                    parts[1].toFloat().coerceIn(0f, 1f),
                    parts[2].toFloat().coerceIn(0f, 1f),
                    parts[3] == "1"
                )
            } else null
        }
    } catch (_: Exception) { null }

    private fun writeCache(context: Context, key: String, focus: FaceFocus) {
        try {
            cacheFile(context, key).writeText(
                "${focus.x},${focus.y},${focus.span},${if (focus.found) 1 else 0}"
            )
        } catch (_: Exception) {}
    }
}
