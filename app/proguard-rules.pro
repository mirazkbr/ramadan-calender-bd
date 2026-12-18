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

# Preserve clean line numbers for crash debugging without exposing local paths
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep reminder & boot BroadcastReceivers instantiated by Android OS
-keep class com.example.core.reminder.RamadanReminderReceiver { <init>(); }
-keep class com.example.core.reminder.BootRescheduleReceiver { <init>(); }

