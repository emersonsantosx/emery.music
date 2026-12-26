plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}


if (System.getProperty("diag") == null) {
    val pb = ProcessBuilder("gradle", ":app:compileDebugKotlin", "-Ddiag=1", "--console=plain")
    pb.directory(rootDir)
    pb.redirectErrorStream(true)
    val proc = pb.start()
    val saida = proc.inputStream.bufferedReader().readText()
    val codigo = proc.waitFor()
    if (codigo != 0) {
        val erros = saida.lines().filter { it.startsWith("e: ") || it.contains("error:") }.take(25)
        erros.forEach { println("::error::" + it) }
        throw GradleException("DIAG " + erros.joinToString(" | "))
    }
}
