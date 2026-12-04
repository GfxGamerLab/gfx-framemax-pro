-keep class com.gfxgamerlab.framemaxpro.shizuku.** { *; }
-keep interface com.gfxgamerlab.framemaxpro.shizuku.** { *; }
-keep class com.gfxgamerlab.framemaxpro.update.** { *; }
-keep class org.json.** { *; }
-keep class rikka.shizuku.** { *; }
-keep class moe.shizuku.** { *; }

-dontwarn rikka.shizuku.**
-dontwarn moe.shizuku.**

# Strip verbose, debug, and info logs from release builds
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
}
