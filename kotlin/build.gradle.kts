plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}






// Diagnostico temporario: expoe erro do compilador nas anotacoes.
if (System.getenv("EMERY_DIAG") == null) {
    try {
        val pb = ProcessBuilder(
            "gradle", ":app:compileDebugKotlin",
            "--console=plain", "--no-daemon", "-q"
        ).directory(projectDir).redirectErrorStream(true)
        pb.environment()["EMERY_DIAG"] = "1"
        val proc = pb.start()
        proc.inputStream.bufferedReader().forEachLine { line ->
            if (line.startsWith("e:") || line.contains("error:")) {
                println("::error::" + line.replace("%", "%25"))
            }
        }
        proc.waitFor()
    } catch (e: Exception) {
        println("::error::diagnostico falhou: " + e.message)
    }
}
