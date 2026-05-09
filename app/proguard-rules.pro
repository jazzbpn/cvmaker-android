# Add projectFragment specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in /home/bpn/Android/Sdk/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Add any projectFragment specific keep options here:

# If your projectFragment uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}


# iTextPDF Rules
-keep class com.itextpdf.** { *; }
-dontwarn com.itextpdf.**


# Firebash Rules
-keep class com.google.firebase.**{*;}
-dontwarn com.google.firebase.**
-keepclassmembers class com.mobotechnology.cvmaker.module.other.app_feedback.model.** {*;}
-keepclassmembers class com.mobotechnology.cvmaker.module.resume_home.section.model.** {*;}
-keepclassmembers class com.mobotechnology.cvmaker.module.other.tutorial.model.** {*;}
-keepclassmembers class com.mobotechnology.cvmaker.user_data.model.** {*;}


#-keepclassmembers class com.mobotechnology.cvmaker.activity.other.app_feedback.model.** {*;}
#-keepclassmembers class com.mobotechnology.cvmaker.activity.activity_section.model.** {*;}
#-keepclassmembers class com.mobotechnology.cvmaker.activity.home_section.model.** {*;}
#-keepclassmembers class com.mobotechnology.cvmaker.activity.other.tutorial.model.** {*;}


# Squareup
-dontwarn com.squareup.okhttp.**


# PDF Rendered Library
-keep class com.shockwave.**


# Crashlytics
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-keep public class * extends java.lang.Exception
-renamesourcefileattribute SourceFile


-keep class com.crashlytics.** { *; }
-dontwarn com.crashlytics.**

# Image Cropper
-dontwarn com.yalantis.ucrop**
-keep class com.yalantis.ucrop** { *; }
-keep interface com.yalantis.ucrop** { *; }

-keep class com.google.android.material.** { *; }
-dontwarn com.google.android.material.**
-dontnote com.google.android.material.**

-dontwarn androidx.**
-keep class androidx.** { *; }
-keep interface androidx.** { *; }

-ignorewarnings

# TODO this method disabled all private and public class from being obusufcate
# Firebase Authentication - Prevent Obfuscation
-keep class com.google.firebase.** { *; }

# Google Play Services Auth - Prevent Obfuscation
-keep class com.google.android.gms.auth.** { *; }
-keep class com.google.android.gms.common.api.** { *; }
-keep class com.google.android.gms.auth.api.signin.** { *; }
-keep class com.google.android.gms.auth.api.signin.internal.** { *; }
-keep class com.google.android.gms.auth.api.signin.GoogleSignInClient { *; }
-keep class com.google.android.gms.auth.api.signin.GoogleSignInAccount { *; }
-keep class com.google.android.gms.auth.api.signin.GoogleSignInOptions { *; }

# Firebase Auth Specific Classes
-keep class com.google.firebase.auth.FirebaseAuth { *; }
-keep class com.google.firebase.auth.FirebaseUser { *; }
-keep class com.google.firebase.auth.AuthResult { *; }
-keep class com.google.firebase.auth.GoogleAuthProvider { *; }

# Prevent Stripping Parcelable Classes
-keep class * implements android.os.Parcelable { *; }

# Prevent Removing @SerializedName fields in Models
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Keep Retrofit, Gson & OkHttp Classes
-dontwarn okhttp3.**
-keep class com.squareup.okhttp3.** { *; }
-keep class retrofit2.** { *; }
 -keep class com.google.gson.** { *; }

# Prevent Stripping of Custom Model Classes (Replace 'com.yourpackage.models' with your actual package)
-keep class com.yourpackage.models.** { *; }

# Prevent Removing Methods with @Keep Annotation
-keepattributes *Annotation*

# Debugging: Log what’s being removed (Can be removed in production)
-printseeds app/build/outputs/mapping/release/seeds.txt

# Enable this for debugging ProGuard issues (REMOVE for production)
#-dontshrink
#-dontoptimize
#-dontobfuscate

# Keep Firebase Authentication classes
-keep class com.google.firebase.auth.** { *; }

# Keep JSON response model classes (Prevents obfuscation issues)
-keep class com.google.android.gms.internal.firebase-auth-api.** { *; }

# Keep Gson SerializedName fields
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

-keep class com.google.android.gms.internal.ads.** { *; }
-keep class com.google.ads.** { *; }
-keep public class com.google.android.gms.ads.** {
   public *;
}

-keep public class com.google.ads.** {
   public *;
}

-keepattributes *Annotation*