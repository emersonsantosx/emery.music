pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "emery-music-kotlin"
include(":app")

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
