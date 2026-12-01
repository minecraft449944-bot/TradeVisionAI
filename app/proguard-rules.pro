# TradeVision AI release rules.
# kotlinx.serialization keeps generated serializers via the plugin, but keep
# annotation metadata so reflective decoding of DTOs remains stable.
-keepattributes *Annotation*, InnerClasses, Signature

# API models are decoded from Gemini JSON responses.
-keep class com.tradevision.ai.data.remote.** { *; }
-keep class com.tradevision.ai.data.model.** { *; }
-keep class com.tradevision.ai.data.local.** { *; }

# Room generated implementations.
-keep class * extends androidx.room.RoomDatabase { *; }
-dontwarn androidx.room.paging.**

# OkHttp / Kotlin coroutines ship their own consumer rules; silence noisy warnings.
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn kotlinx.coroutines.**
