# NomadicLingo R8 / ProGuard rules (keeps Firebase, Play Services, microG, Credential Manager, and models intact)

# Preserve source file & line numbers for crash diagnostics
-keepattributes SourceFile,LineNumberTable,*Annotation*,Signature,InnerClasses,EnclosingMethod
-renamesourcefileattribute SourceFile

# Keep @Keep annotated classes and members
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}

# Keep Firestore / data model classes and their properties
-keep class com.example.model.** { *; }
-keepclassmembers class com.example.model.** { *; }

# Keep Jetpack Credential Manager & Google Identity play services providers (Play Services & microG)
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**
-dontwarn com.google.android.libraries.identity.googleid.**

# Google Play Services & microG compatibility
-keep class com.google.android.gms.common.GoogleApiAvailability { *; }
-keep class com.google.android.gms.common.ConnectionResult { *; }
-dontwarn com.google.android.gms.**
-dontwarn org.microg.**

# Firebase Auth, Firestore, App Check & Firebase AI
-keepattributes Exceptions
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.recaptcha.**
-dontwarn io.grpc.**
-dontwarn io.perfmark.**
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.**
-dontwarn okio.**

# ML Kit GenAI & Google AI optional runtime classes
-dontwarn com.google.mlkit.**
-dontwarn com.google.ai.**

# Facebook Login SDK
-keep class com.facebook.** { *; }
-dontwarn com.facebook.**

# Kotlin Coroutines
-dontwarn kotlinx.coroutines.debug.**
