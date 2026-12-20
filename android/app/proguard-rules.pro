# Keep kotlinx.serialization DTOs and companion serializers
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod
-keep class com.eshopmine.app.data.remote.dto.** { *; }
-keep class com.eshopmine.app.ui.navigation.** { *; }

-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}

# Retrofit / OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**

# Tink optional annotations
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
