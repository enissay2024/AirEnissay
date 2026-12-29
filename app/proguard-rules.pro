-keep class com.google.mediapipe.** { *; }
-dontwarn com.google.mediapipe.**
-keepclassmembers class * {
    @androidx.room.ColumnInfo <fields>;
}
