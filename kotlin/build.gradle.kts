plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}







// Diagnostico temporario: imprime os erros de compilacao como anotacoes.
gradle.projectsEvaluated {
    tasks.getByPath(":app:compileDebugKotlin").doFirst {
        if (System.getenv("EMERY_DIAG") == "1") return@doFirst
        val proc = ProcessBuilder(
            "gradle", ":app:compileDebugKotlin", "--console=plain", "--no-daemon"
        ).directory(rootDir).redirectErrorStream(true).apply { environment()["EMERY_DIAG"] = "1" }.start()
        proc.inputStream.bufferedReader().forEachLine { line ->
            if (line.startsWith("e:") || line.contains("error") || line.contains("FAILED") || line.contains("Unresolved") || line.contains("exception")) {
                println("::error::$line")
            }
        }
        proc.waitFor()
    }
}
