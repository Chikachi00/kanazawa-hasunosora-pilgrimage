# Hasutabi Android R8 / ProGuard Rules

# Preserve readable stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep all @Serializable classes and generated serializers in our app
-keep,includedescriptorclasses class com.chikachi.hasunosora.pilgrimage.model.** { *; }
-keep,includedescriptorclasses @kotlinx.serialization.Serializable class com.chikachi.hasunosora.pilgrimage.** { *; }
-keepclassmembers class com.chikachi.hasunosora.pilgrimage.** {
    *** Companion;
}
-keepclasseswithmembers class com.chikachi.hasunosora.pilgrimage.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class com.chikachi.hasunosora.pilgrimage.**$$serializer { *; }

# MapLibre Native Android SDK (JNI bindings)
-keep class org.maplibre.android.** { *; }
-keep class org.maplibre.geojson.** { *; }
-dontwarn org.maplibre.**
-dontwarn com.mapbox.**

# Coroutines & DataStore
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-dontwarn kotlinx.coroutines.**
