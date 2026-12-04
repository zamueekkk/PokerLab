-keep class com.pokerlab.** { *; }
-dontwarn com.pokerlab.**
-keep class androidx.compose.** { *; }
-keep class kotlin.Metadata { *; }
-keepclassmembers class ** {
    @androidx.compose.runtime.Composable <methods>;
}
