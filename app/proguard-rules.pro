# Keep Kotlin Serialization NavKey routes
-keepattributes *Annotation*, InnerClasses
-keep class dev.biraj.tetherlens.ui.navigation.** { *; }
-keepclassmembers class dev.biraj.tetherlens.ui.navigation.** { *; }

# Keep Shizuku Binder interfaces
-keep class rikka.shizuku.** { *; }
-keep class moe.shizuku.** { *; }
