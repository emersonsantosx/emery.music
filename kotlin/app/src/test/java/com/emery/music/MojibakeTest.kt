package com.emery.music

import org.junit.Assert.assertEquals
import org.junit.Test

class MojibakeTest {

    @Test
    fun apostrofoTipograficoDoPrint() {
        // Arquivo "STAYC - I’LL BE THERE.mp3", player mostrava quebrado.
        assertEquals("I’LL BE THERE", repairMojibake("Iâ€™LL BE THERE"))
        assertEquals("I’LL BE THERE", cleanTitle("Iâ€™LL BE THERE", "STAYC"))
    }

    @Test
    fun pontuacaoEAcentosQuebrados() {
        assertEquals("“Amor”", repairMojibake("â€œAmorâ€\u009D"))
        assertEquals("Amor — parte 2…", repairMojibake("Amor â€” parte 2â€¦"))
        assertEquals("Canção", repairMojibake("CanÃ§Ã£o"))
        assertEquals("São Paulo", repairMojibake("SÃ£o Paulo"))
        assertEquals("Açaí", repairMojibake("AÃ§aÃ­"))
        assertEquals("© 2026 ®", repairMojibake("Â© 2026 Â®"))
        // Quebrado duas vezes.
        assertEquals("I’LL", repairMojibake("IÃ¢â‚¬â„¢LL"))
    }

    @Test
    fun tituloLegitimoIntacto() {
        val legitimos = listOf(
            "I’LL BE THERE",
            "Canção do Amanhã",
            "São Paulo, Ângela e João",
            "“Amor” — parte 2…",
            "사랑해요",
            "アイスクリーム",
            "STAYC - STEREOTYPE",
            "100% Amor ©",
            "Æsop Rock",
            "Naïve Melody",
            "El Niño",
            "Manhã de Carnaval",
        )
        for (titulo in legitimos) {
            assertEquals(titulo, repairMojibake(titulo))
        }
    }

    @Test
    fun mistoCoreanoEQuebrado() {
        assertEquals("사랑 I’LL", repairMojibake("사랑 Iâ€™LL"))
    }

    @Test
    fun buscaCasaComTituloReparado() {
        assertEquals(normalize("I’LL BE THERE"), normalize("Iâ€™LL BE THERE"))
        assertEquals(normalize("Canção"), normalize("CanÃ§Ã£o"))
    }

    @Test
    fun migracaoDaFilaNaoSobrescreve() {
        val todas = listOf(
            "retomar-fila", "retomar-fila-chaves",
            "retomar-fila-origem", "retomar-fila-origem-chaves"
        )
        // Arquivo novo vazio: migra tudo.
        assertEquals(todas, queueMigrationKeys(todas.toSet(), emptySet()))
        // Arquivo novo ja tem a fila nova: nada sobrescreve.
        assertEquals(emptyList<String>(), queueMigrationKeys(todas.toSet(), todas.toSet()))
        // Parcial: so o que falta.
        assertEquals(
            listOf("retomar-fila-chaves"),
            queueMigrationKeys(todas.toSet(), (todas - "retomar-fila-chaves").toSet())
        )
    }
}
