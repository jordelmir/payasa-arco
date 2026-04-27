# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in /Users/jordelmirsdevhome/Library/Android/sdk/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.kts.

# Keep Hilt classes
-keep class dagger.hilt.** { *; }
-keep class * extends android.app.Application
-keep class * extends android.app.Service
-keep class * extends android.app.Activity
-keep class * extends android.content.BroadcastReceiver
-keep class * extends android.content.ContentProvider
-keep class * extends android.app.backup.BackupAgentHelper
-keep class * extends android.preference.Preference
-keep class com.google.android.vending.licensing.ILicensingService

# Keep Media3
-keep class androidx.media3.** { *; }
