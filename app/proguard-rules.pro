# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile
# Google Play Billing Library 8.3 rules
-keep class com.android.billingclient.** { *; }
-keep class com.batakantonio.moviepedia.utils.BillingManager { *; }

# 1. Keep the Room Internal components
-keep class androidx.room.** { *; }

# 2. Keep your Entity and DAO classes exactly as they are
# This prevents R8 from renaming 'FavoriteMovies' or its fields
-keep class com.batakantonio.moviepedia.data.favorites.data.local.** { *; }

# 3. Keep Kotlin Serialization annotations and logic
-keepattributes *Annotation*, InnerClasses, Signature
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
}

# 4. Specifically protect the constructor Room uses
-keepclassmembers class com.batakantonio.moviepedia.data.favorites.data.local.FavoriteMovies {
    <fields>;
    <init>(...);
}