package com.emery.music

import android.content.Context
import java.io.File
import java.util.concurrent.atomic.AtomicLong

/**
 * Tudo que o aplicativo baixa ou extrai e pode baixar de novo mora no
 * cache do Android: fotos de artista, miniaturas, capas embutidas da
 * pasta, letras, biografias e o resultado da deteccao de rostos.
 * Nos dados ficam so preferencias, favoritas, playlists, recentes e
 * a fila de retomar, nas SharedPreferences.
 *
 * Antes os downloads iam para filesDir e contavam como dados: 46 MB
 * e crescendo, sem o Android poder limpar e sem limite nenhum. Cada
 * troca de versao do cache de fotos ainda abandonava a pasta antiga
 * nos dados. Agora o cache tem teto e limpa os arquivos mais antigos
 * sem uso quando passa dele.
 */
object CacheStore {
    /** Opcoes do limite de imagens, em MB, escolhido em
     *  Configuracoes. O Coil fica com 24 MB dentro dele. */
    val LIMITS = listOf(64, 128, 256, 512)
    const val LIMIT_KEY = "cache-limite-mb"
    private const val COIL_MB = 24

    fun limitMb(context: Context): Int =
        context.getSharedPreferences("emery", Context.MODE_PRIVATE).getInt(LIMIT_KEY, 64)

    private fun maxBytes(context: Context): Long =
        (limitMb(context) - COIL_MB).coerceAtLeast(16) * 1024L * 1024

    /** Letras e tags sao texto pequeno e fazem falta sem internet:
     *  nao entram no limite, so saem quando ele limpa. */
    private val KEPT = listOf("letra-v5", "pasta-tags")

    /** Pastas gerenciadas dentro do cache do Android. */
    private val MANAGED = listOf(
        // artista-v14 e artista-thumb-v8 sao os caches atuais; os
        // anteriores ficam gerenciados so para a limpeza apagar as
        // fotos erradas ja baixadas, como a fanart do Joe Jonas na
        // pagina do Jonas Blue.
        "artista-v14", "artista-v13", "artista-v12", "artista-v11", "artista-v10", "artista-v9", "artista-v8", "artista-v7",
        "artista-thumb-v8", "artista-thumb-v7", "artista-thumb-v6", "capas-pasta",
        "letra-v5", "letra-v4", "letra-v3", "letra-v2", "letra-v1", "sobre-v3", "sobre-v2", "rostos-v1", "pasta-tags"
    )

    /** Versoes antigas do cache: nao sao mais lidas, so ocupam o
     *  teto. A poda apaga o conteudo delas sempre, nao so quando
     *  estoura o limite. */
    private val OBSOLETE = listOf(
        "artista-v13", "artista-v12", "artista-v11", "artista-v10", "artista-v9",
        "artista-v8", "artista-v7", "artista-thumb-v7", "artista-thumb-v6",
        "letra-v4", "letra-v3", "letra-v2", "letra-v1", "sobre-v2"
    )

    private val lastPruneAt = AtomicLong(0L)

    fun dir(context: Context, name: String): File =
        File(context.cacheDir, name).apply { mkdirs() }

    /** Escreve sem disputar temporario nem deixar arquivo pela
     *  metade: cada escrita usa um temporario unico na mesma pasta
     *  e so troca pelo destino no fim, com rename. Duas buscas ao
     *  mesmo tempo, pular faixas rapido ou o aplicativo fechar no
     *  meio nao corrompem o cache que ja estava bom. */
    fun writeAtomically(file: File, bytes: ByteArray): Boolean {
        val parent = file.parentFile ?: return false
        var tmp: File? = null
        return try {
            parent.mkdirs()
            tmp = File.createTempFile(file.name + ".", ".tmp", parent)
            tmp.writeBytes(bytes)
            if (!tmp.renameTo(file)) {
                tmp.copyTo(file, overwrite = true)
                tmp.delete()
            }
            true
        } catch (_: Exception) {
            try { tmp?.delete() } catch (_: Exception) {}
            false
        }
    }

    fun writeTextAtomically(file: File, text: String): Boolean =
        writeAtomically(file, text.toByteArray(Charsets.UTF_8))

    /** Marca uso recente para a limpeza apagar primeiro o que ninguem
     *  abre ha mais tempo. So mexe no arquivo se ele ja estiver velho,
     *  para nao escrever metadado a cada abertura de tela. */
    fun touch(file: File) {
        try {
            val now = System.currentTimeMillis()
            if (file.exists() && now - file.lastModified() > 24L * 3600 * 1000) {
                file.setLastModified(now)
            }
        } catch (_: Exception) {}
    }

    /**
     * Limpa os arquivos mais antigos sem uso ate voltar para baixo do
     * teto. Chamado depois de baixar, no maximo uma vez por minuto:
     * varrer o cache a cada miniatura da grade seria desperdicio.
     * Marcadores .ok entram na conta e na limpeza como qualquer
     * arquivo: marcador apagado so faz a busca tentar de novo.
     */
    fun prune(context: Context, force: Boolean = false) {
        val now = System.currentTimeMillis()
        val last = lastPruneAt.get()
        if (!force && now - last < 60_000L) return
        if (!lastPruneAt.compareAndSet(last, now)) return
        try {
            // Cache de versao antiga nao e mais lido: apaga sempre,
            // para nao roubar o teto das fotos e letras atuais.
            // Temporario velho e resto de escrita interrompida.
            for (name in OBSOLETE) {
                File(context.cacheDir, name).walkTopDown().forEach { file ->
                    if (file.isFile) try { file.delete() } catch (_: Exception) {}
                }
            }
            val files = mutableListOf<File>()
            var total = 0L
            for (name in MANAGED) {
                if (name in OBSOLETE || name in KEPT) continue
                val dir = File(context.cacheDir, name)
                dir.walkTopDown().forEach { file ->
                    if (!file.isFile) return@forEach
                    if (file.name.endsWith(".tmp") &&
                        now - file.lastModified() > 3600_000L
                    ) {
                        try { file.delete() } catch (_: Exception) {}
                        return@forEach
                    }
                    files += file
                    total += file.length()
                }
            }
            val limit = maxBytes(context)
            if (total <= limit) return
            // Apaga ate 90% do teto, para nao limpar de novo no
            // proximo download pequeno. Arquivo recem-baixado nao
            // entra: a poda roda logo depois do download e nao pode
            // apagar justamente o que acabou de chegar e esta em uso.
            val target = limit * 9 / 10
            for (file in files.sortedBy { it.lastModified() }) {
                if (total <= target) break
                if (now - file.lastModified() < 60_000L) continue
                val size = file.length()
                if (file.delete()) total -= size
            }
        } catch (_: Exception) {}
    }

    /**
     * Migracao unica dos downloads que estavam nos dados (filesDir)
     * para o cache, na primeira abertura da 0.3.15. Miniaturas,
     * capas da pasta, letras e biografias sao movidas e continuam
     * valendo offline. A galeria de fotos antiga e descartada: a
     * selecao mudou para horizontal e quadrada, e as pastas de
     * versoes anteriores do cache de fotos, abandonadas nos dados a
     * cada troca de versao, sao apagadas. Favoritas, playlists,
     * recentes, fila e preferencias nao sao tocados.
     */
    fun migrate(context: Context) {
        val prefs = context.getSharedPreferences("emery", Context.MODE_PRIVATE)
        if (prefs.getBoolean("cache-v1-migrado", false)) return
        try {
            val move = listOf("artista-thumb-v8", "capas-pasta", "letra-v1", "sobre-v2", "rostos-v1")
            for (name in move) {
                moveDir(File(context.filesDir, name), File(context.cacheDir, name))
            }
            // Pastas de download abandonadas nos dados: galerias de
            // todas as versoes e qualquer outra versao antiga de
            // miniatura, letra e biografia que tenha sobrado.
            context.filesDir.listFiles()?.forEach { entry ->
                if (!entry.isDirectory) return@forEach
                val name = entry.name
                val abandoned = name.startsWith("artista-v") ||
                    name.startsWith("artista-thumb-") ||
                    name.startsWith("sobre-") ||
                    name.startsWith("letra-") ||
                    name == "capas-pasta" || name == "rostos-v1"
                if (abandoned) entry.deleteRecursively()
            }
        } catch (_: Exception) {
            // Migracao falhou no meio: nao marca como feita, a proxima
            // abertura tenta de novo. Nada do usuario se perde, so
            // download que pode ser refeito.
            return
        }
        prefs.edit().putBoolean("cache-v1-migrado", true).apply()
    }

    /** Move arquivo a arquivo: renomear dentro do mesmo aparelho e
     *  instantaneo, e destino ja existente vence a copia antiga. */
    private fun moveDir(source: File, target: File) {
        if (!source.isDirectory) return
        target.mkdirs()
        source.walkTopDown().forEach { file ->
            if (!file.isFile) return@forEach
            val relative = file.relativeTo(source).path
            val dest = File(target, relative)
            try {
                dest.parentFile?.mkdirs()
                if (dest.exists()) {
                    file.delete()
                } else if (!file.renameTo(dest)) {
                    file.copyTo(dest, overwrite = true)
                    file.delete()
                }
            } catch (_: Exception) {}
        }
        source.deleteRecursively()
    }

    /** Espaco ocupado por um tipo de download. */
    fun size(context: Context, kind: CacheKind): Long =
        folders(context, kind).sumOf { dir ->
            dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }

    /** Apaga os downloads de um tipo; voltam quando forem pedidos. */
    fun clear(context: Context, kind: CacheKind) {
        try {
            folders(context, kind).forEach { dir ->
                // So os arquivos: a pasta fica, para uma escrita em
                // andamento nao ficar sem destino.
                dir.walkTopDown().filter { it.isFile }.forEach { it.delete() }
            }
        } catch (_: Exception) {}
    }

    private fun folders(context: Context, kind: CacheKind): List<File> =
        context.cacheDir.listFiles().orEmpty().filter { dir ->
            dir.isDirectory && kind.prefixes.any { dir.name.startsWith(it) }
        }
}

/** Os tipos mostrados na tela de armazenamento. */
enum class CacheKind(val label: String, val prefixes: List<String>) {
    PHOTOS("Fotos de artistas", listOf("artista-", "rostos-")),
    COVERS("Capas", listOf("capas-pasta", "image_cache")),
    LYRICS("Letras", listOf("letra-")),
    BIOS("Biografias", listOf("sobre-"))
}
