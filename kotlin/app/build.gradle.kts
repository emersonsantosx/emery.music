plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.emery.music"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.emery.music"
        minSdk = 26
        targetSdk = 35
        versionCode = 395
        versionName = "0.3.95"
    }

    buildTypes {
        // O workflow compila com assembleDebug: sem isto o APK saia em modo
        // debug, sem otimizacao e com checagens do Compose, travando na tela.
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        debug {
            // O workflow compila assembleDebug e o APK sai daqui:
            // sem minify ele carregava biblioteca morta inteira.
            // As regras do R8 ja guardam app, Media3 e Coil.
            isMinifyEnabled = true
            isShrinkResources = true
            isDebuggable = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        // Versao nas Configuracoes vem daqui, uma fonte so.
        buildConfig = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.documentfile:documentfile:1.0.1")

    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui-text-google-fonts")

    implementation("androidx.media3:media3-exoplayer:1.5.1")
    implementation("androidx.media3:media3-session:1.5.1")

    implementation("io.coil-kt:coil-compose:2.7.0")

    testImplementation("junit:junit:4.13.2")

    // ML Kit, deteccao de rostos no aparelho com modelo do Google
    // Play Services: enquadra a foto do artista nos rostos sem
    // inflar o APK. O modelo embutido somava cerca de 18 MB ao
    // artefato universal; este soma menos de 1 MB e o modelo baixa
    // uma vez pelo Play Services, declarado no AndroidManifest.
}



