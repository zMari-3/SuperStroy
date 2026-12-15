# --- Kotlinx Serialization ---
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**

-keepclassmembers class **$$serializer { *; }
-keepclasseswithmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}

# Замените com.example.superstroy на ваш пакет
-keep @kotlinx.serialization.Serializable class com.example.superstroy.** { *; }
-keep class com.example.superstroy.data.remote.dto.** { *; }

-keepclassmembers class com.example.superstroy.data.remote.dto.**$$serializer { *; }
-keepclasseswithmembers class com.example.superstroy.data.remote.dto.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# --- Retrofit ---
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations, AnnotationDefault
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-dontwarn kotlin.Unit

-keep class * extends androidx.room.RoomDatabase { *; }
-keep class com.example.superstroy.data.local.** { *; }