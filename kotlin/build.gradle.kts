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
gradle.beforeProject {
    logging.addStandardOutputListener(org.gradle.api.logging.StandardOutputListener { msg ->
        val text = msg.toString()
        if (text.contains("e: ") || text.contains("error:")) {
            println("::error::KOTLIN " + text.replace("\n", " | ").take(900))
        }
    })
    logging.addStandardErrorListener(org.gradle.api.logging.StandardOutputListener { msg ->
        val text = msg.toString()
        if (text.contains("e: ") || text.contains("error:")) {
            println("::error::KOTLIN " + text.replace("\n", " | ").take(900))
        }
    })
}
subprojects {
    tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
        logging.captureStandardOutput(org.gradle.api.logging.LogLevel.LIFECYCLE)
        logging.captureStandardError(org.gradle.api.logging.LogLevel.LIFECYCLE)
    }
}
gradle.beforeProject {
    logging.addStandardOutputListener(org.gradle.api.logging.StandardOutputListener { msg ->
        val text = msg.toString()
        if (text.contains(".kt")) println("::error::LINHA " + text.replace("\n", " | ").take(900))
    })
}
