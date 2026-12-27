# emery. music: regras do R8.
-keep class com.emery.music.** { *; }
-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*
-dontwarn org.jetbrains.annotations.**
# Bibliotecas com referencias opcionais ausentes no Android: sem isto o R8
# (ligado no debug na 0.3.2) trata missing class como erro e o build cai.
-dontwarn java.awt.**
-dontwarn javax.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn com.google.errorprone.**
-dontwarn com.google.j2objc.**
-dontwarn org.checkerframework.**
-dontwarn sun.misc.**
-dontwarn kotlin.**
-dontwarn kotlinx.**
-dontwarn androidx.media3.**
-dontwarn coil.**
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class androidx.media3.** { *; }
-keep interface androidx.media3.** { *; }
-keep class coil.** { *; }
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**
