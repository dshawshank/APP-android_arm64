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

# =====================================================================
# Low-end phone optimizations: keep JNI entry points and Blender native
# classes so R8 doesn't strip native method bindings.
# =====================================================================

# Keep all native methods in the app package
-keep class com.epai.oblender.** {
    native <methods>;
}

# Keep OBLNativeActivity and its native methods
-keep class com.epai.oblender.OBLNativeActivity {
    native <methods>;
    public <methods>;
    protected <methods>;
}

# Keep StartupActivity
-keep class com.epai.oblender.StartupActivity {
    public <methods>;
}

# Keep MainActivity
-keep class com.epai.oblender.MainActivity {
    public <methods>;
}

# Keep WindowGLSurfaceView and its listener interface
-keep class com.epai.oblender.WindowGLSurfaceView {
    public <methods>;
}
-keep interface com.epai.oblender.WindowGLSurfaceView$WindowGLSurfaceViewListener {
    public <methods>;
}

# Keep WindowWindow
-keep class com.epai.oblender.WindowWindow {
    public <methods>;
}

# Keep OblSettingFragment
-keep class com.epai.oblender.OblSettingFragment {
    public <methods>;
}

# Keep input classes (post-Godot removal, Blender native input only)
-keep class com.epai.oblender.SoftKeyBoardListener {
    public <methods>;
}
-keep class com.epai.oblender.ScreenUtils {
    public <methods>;
}
-keep class com.epai.oblender.PwdKeyboardView {
    public <methods>;
}
-keep class com.epai.oblender.OBLButtonID {
    public <fields>;
    public <methods>;
}

# Keep SDL support classes
-keep class org.libsdl.app.** {
    public <methods>;
    protected <methods>;
}

# Keep AndroidX support
-keep class androidx.appcompat.app.** { *; }
-keep class androidx.core.app.** { *; }
-keep class androidx.core.content.** { *; }

# Keep file install utilities from OBLFiles library
-keep class com.epai.oblfiles.** {
    public <methods>;
}

# Keep native library class names (JNI registration)
-keepnames class com.epai.oblender.OBLNativeActivity
-keepnames class com.epai.oblender.MainActivity
-keepnames class com.epai.oblender.StartupActivity

# Don't obfuscate native method names (JNI looks up by name)
-keepclasseswithmembers class * {
    native <methods>;
}

# Preserve annotations for native methods
-keepattributes *Annotation*,RuntimeVisibleAnnotations,RuntimeInvisibleAnnotations

# Optimization: remove unused code aggressively for low-end devices
-assumenosideeffects class android.util.Log {
    public static int d(...);
    public static int v(...);
    public static int i(...);
}

# =====================================================================
# End of ProGuard rules
# =====================================================================
