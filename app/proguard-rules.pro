# Add projectFragment specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in /home/bpn/Android/Sdk/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Keep Attributes for Reflection, Annotations, and Generic Signatures
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# ==============================================================================
# Google Play Billing Library v8 Rules
# ==============================================================================
-keep class com.android.billingclient.api.** { *; }
-keep interface com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.**

# ==============================================================================
# Gson Rules
# ==============================================================================
-keep class com.google.gson.** { *; }
-keep class com.google.gson.reflect.TypeToken { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
    @com.google.gson.annotations.Expose <fields>;
}
-keepclassmembers enum com.google.gson.stream.JsonToken { *; }

# Preserve App Model Classes for Gson & Firebase Serialization
-keep class com.mobotechnology.cvmaker.user_data.model.** { *; }
-keep class com.mobotechnology.cvmaker.module.**.model.** { *; }
-keep class com.mobotechnology.cvmaker.app_utils.FileModel { *; }

# ==============================================================================
# iTextPDF Rules
# ==============================================================================
-keep class com.itextpdf.** { *; }
-keep interface com.itextpdf.** { *; }
-dontwarn com.itextpdf.**

# ==============================================================================
# ButterKnife Rules
# ==============================================================================
-keep class com.jakewharton.butterknife.** { *; }
-dontwarn com.jakewharton.butterknife.internal.**
-keep class **_ViewBinding { *; }
-keepclasseswithmembernames class * {
    @com.jakewharton.butterknife.* <fields>;
}
-keepclasseswithmembernames class * {
    @com.jakewharton.butterknife.* <methods>;
}

# ==============================================================================
# Firebase Rules
# ==============================================================================
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.android.gms.internal.firebase-auth-api.** { *; }

# ==============================================================================
# Google Play Services Auth
# ==============================================================================
-keep class com.google.android.gms.auth.** { *; }
-keep class com.google.android.gms.common.api.** { *; }
-keep class com.google.android.gms.auth.api.signin.** { *; }
-keep class com.google.android.gms.auth.api.signin.internal.** { *; }
-keep class com.google.android.gms.auth.api.signin.GoogleSignInClient { *; }
-keep class com.google.android.gms.auth.api.signin.GoogleSignInAccount { *; }
-keep class com.google.android.gms.auth.api.signin.GoogleSignInOptions { *; }

# ==============================================================================
# Google Ads / AdMob
# ==============================================================================
-keep class com.google.android.gms.internal.ads.** { *; }
-keep class com.google.ads.** { *; }
-keep public class com.google.android.gms.ads.** {
   public *;
}
-keep public class com.google.ads.** {
   public *;
}

# ==============================================================================
# Squareup / OkHttp / Retrofit
# ==============================================================================
-dontwarn com.squareup.okhttp.**
-dontwarn okhttp3.**
-keep class com.squareup.okhttp3.** { *; }
-keep class retrofit2.** { *; }

# ==============================================================================
# PDF Rendered Library
# ==============================================================================
-keep class com.shockwave.** { *; }

# ==============================================================================
# Crashlytics
# ==============================================================================
-keep public class * extends java.lang.Exception
-renamesourcefileattribute SourceFile
-keep class com.crashlytics.** { *; }
-dontwarn com.crashlytics.**

# ==============================================================================
# Image Cropper (uCrop)
# ==============================================================================
-dontwarn com.yalantis.ucrop**
-keep class com.yalantis.ucrop** { *; }
-keep interface com.yalantis.ucrop** { *; }

# ==============================================================================
# Material & AndroidX
# ==============================================================================
-keep class com.google.android.material.** { *; }
-dontwarn com.google.android.material.**
-dontnote com.google.android.material.**

-dontwarn androidx.**
-keep class androidx.** { *; }
-keep interface androidx.** { *; }

# ==============================================================================
# Parcelable Preservation
# ==============================================================================
-keep class * implements android.os.Parcelable { *; }

# Print mapping seed files for debug
-printseeds app/build/outputs/mapping/release/seeds.txt

-ignorewarnings

-dontwarn javax.lang.model.**
-dontwarn javax.tools.**
# Ad network SDKs used through AdMob mediation (Meta, Unity): keep their classes and AdMob's
# mediation interfaces intact, or the adapters fail to initialize in release builds.
-keep class com.google.android.gms.ads.mediation.** { *; }
-keep class com.unity3d.ads.** { *; }
-keep class com.unity3d.services.** { *; }
-dontwarn com.unity3d.**
