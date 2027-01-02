package com.emery.music

/* Quais ajustes do aplicativo vao na copia de seguranca, sem nada de Android. */

private val BACKUP_BOOLEANS = setOf(
    "fotosFundo", "letras", "contrasteLetra", "carro-tela-acesa", "carro-bluetooth",
    "carro-bluetooth-sair",
    "eqPorAparelho", "eqNivelar", "crossfade-album"
)
private val BACKUP_INTS = setOf(
    "crossfade-segundos", "cache-limite-mb", "fade-tocar-ms", "fade-busca-ms", "troca-manual-ms"
)
private val BACKUP_STRINGS = setOf(
    "tema", "tema-reprodutor", "troca-manual", "widget-tema", "fontes-letra-v1", "eqGeral", "ordem-musicas",
    "ordem-albuns", "ordem-artistas", "ordem-favoritas", "ordem-genero"
)

/**
 * Deixa passar so o que e ajuste conhecido e do tipo certo. Fila,
 * pasta, timer e marcas internas ficam de fora, e um arquivo
 * estragado nao grava um tipo errado.
 */
internal fun backupSettings(values: Map<String, Any?>): Map<String, Any> =
    values.mapNotNull { (key, value) ->
        val ok = when {
            key in BACKUP_BOOLEANS -> value is Boolean
            key in BACKUP_INTS -> value is Int
            key in BACKUP_STRINGS || key.startsWith("eqAparelho:") -> value is String
            else -> false
        }
        if (ok) key to value!! else null
    }.toMap()
