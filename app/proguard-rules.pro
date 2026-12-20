# Keep Kotlinx Serialization generated serializers
-keepattributes *Annotation*, InnerClasses, SourceFile, LineNumberTable
-renamesourcefileattribute SourceFile
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.toanbb.bankqrwidget.**$$serializer { *; }
-keepclassmembers class com.toanbb.bankqrwidget.** {
    *** Companion;
}

# Google Play Core / In-App Updates
-keep class com.google.android.play.core.** { *; }
-dontwarn com.google.android.play.core.**

# ZXing & CameraX safety
-keep class com.google.zxing.** { *; }
-dontwarn com.google.zxing.**
