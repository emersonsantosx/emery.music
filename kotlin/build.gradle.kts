plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}

// Diagnostico temporario: erro exato como anotacao do Actions.
val linhasErro = java.util.Collections.synchronizedList(mutableListOf<String>())
logging.addStandardOutputListener(object : org.gradle.api.logging.StandardOutputListener {
    override fun onOutput(output: CharSequence) {
        output.toString().lines().forEach { linha ->
            if (linha.contains("e: ") || linha.contains("error:") || linha.contains("FAILED")) {
                linhasErro.add(linha.take(900))
            }
        }
    }
})
gradle.addBuildListener(object : org.gradle.BuildListener {
    override fun buildFinished(resultado: org.gradle.BuildResult) {
    fun esc(s: String) = s.replace("%", "%25").replace("\r", "%0D").replace("\n", "%0A")
    linhasErro.distinct().take(30).forEach { println("::error::" + esc(it)) }
    resultado.failure?.let {
        var causa: Throwable? = it
        var nivel = 0
        while (causa != null && nivel < 8) {
            println("::error::CAUSA" + nivel + " " + esc(causa.toString().take(900)))
            causa = causa.cause
            nivel++
        }
    }
}
    }
})
