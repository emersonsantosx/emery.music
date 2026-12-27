plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}


// Diagnostico temporario 0.3.12: expoe a causa da falha nas anotacoes.
gradle.buildFinished { result ->
    result.failure?.let { error ->
        var current: Throwable? = error
        while (current != null) {
            println("::error::DIAG " + current.toString().replace("\n", " | ").take(2500))
            current = current.cause
        }
    }
}
