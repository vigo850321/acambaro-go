# ============================================================================
# Acámbaro Go — R8 / ProGuard Rules for Production Release Builds
# Covers: supabase-kt, Ktor, OkHttp, kotlinx.serialization, Moshi, Coil,
#         Credential Manager, Google Maps, Firebase Cloud Messaging, Payments
# ============================================================================

-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# ----------------------------------------------------------------------------
# kotlinx.serialization (used by supabase-kt Postgrest, Auth, Realtime, Edge)
# ----------------------------------------------------------------------------
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.example.data.supabase.**$$serializer { *; }
-keepclassmembers class com.example.data.supabase.** {
    *** Companion;
}
-keepclasseswithmembers class com.example.data.supabase.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class com.example.data.supabase.** { *; }
-keep class com.example.model.** { *; }

# ----------------------------------------------------------------------------
# supabase-kt (Auth, Postgrest, Realtime, Storage)
# ----------------------------------------------------------------------------
-keep class io.github.jan.supabase.** { *; }
-dontwarn io.github.jan.supabase.**
-keep class io.ktor.** { *; }
-dontwarn io.ktor.**
-dontwarn org.slf4j.**
-dontwarn java.lang.management.**

# ----------------------------------------------------------------------------
# OkHttp / Okio / Retrofit / Moshi
# ----------------------------------------------------------------------------
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-keepattributes Exceptions,Signature
-keep class retrofit2.** { *; }
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-keep class com.squareup.moshi.** { *; }
-keep @com.squareup.moshi.JsonClass class * { *; }

# ----------------------------------------------------------------------------
# Kotlin Coroutines
# ----------------------------------------------------------------------------
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-dontwarn kotlinx.coroutines.debug.**

# ----------------------------------------------------------------------------
# Google Credential Manager & Google Sign-In
# ----------------------------------------------------------------------------
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**

# ----------------------------------------------------------------------------
# Google Maps & FusedLocationProvider
# ----------------------------------------------------------------------------
-keep class com.google.android.gms.maps.** { *; }
-keep class com.google.android.gms.location.** { *; }
-keep class com.google.maps.android.** { *; }
-dontwarn com.google.android.gms.**

# ----------------------------------------------------------------------------
# Firebase Cloud Messaging
# ----------------------------------------------------------------------------
-keep class com.google.firebase.messaging.** { *; }
-keep class com.example.notifications.AcambaroFirebaseMessagingService { *; }
-dontwarn com.google.firebase.**
