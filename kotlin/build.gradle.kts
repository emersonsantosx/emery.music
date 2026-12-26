plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}

// Diagnostico temporario: expoe a causa da falha nas anotacoes.
gradle.taskGraph.whenReady {
    allTasks.forEach { task ->
        task.doLast { }
    }
}
gradle.buildFinished {
    var cause: Throwable? = failure
    while (cause != null) {
        println("::error::DIAG " + cause.javaClass.name + ": " + cause.message?.replace("\n", " | "))
        cause = cause.cause
    }
}
