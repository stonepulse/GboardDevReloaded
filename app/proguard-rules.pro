# Kotlinx Serialization R8 rules
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.gboarddev.**$$serializer { *; }
-keepclassmembers class com.gboarddev.** {
    *** Companion;
}
-keepclasseswithmembers class com.gboarddev.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep Shizuku API (used via reflection: Shizuku.newProcess)
-keep class rikka.shizuku.** { *; }
-keep class moe.shizuku.** { *; }
-dontwarn rikka.shizuku.**
-dontwarn moe.shizuku.**
