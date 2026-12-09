# Build Guide — OBlender (Blender on Android)

## Overview

OBlender is a port of Blender (v3.6-release branch) to Android. The app embeds the full Blender native
library compiled for `arm64-v8a` via the Android NDK, bundled with Python 3.11, USD, OpenEXR, FFmpeg,
Boost, Cycles, and other dependencies as prebuilt shared libraries.

**Package:** `com.epai.oblender`
**Version:** 0.0.3 (versionCode 2)
**minSdk:** 28 / **compileSdk:** 30 (Android 11)
**Target ABI:** `arm64-v8a` only
**License:** GPL v2

---

## Prerequisites

| Tool | Version | Notes |
|------|---------|-------|
| JDK | 17 | Required by Gradle 6.5 + AGP 4.1.1 |
| Android SDK | API 30 | Build tools 30.0.3 |
| Android NDK | r21 (21.4.7075529) | Matches `ndkVersion` in build.gradle |
| CMake | 3.10.2+ | Matches `externalNativeBuild` version |
| Gradle Wrapper | Included | `gradlew` in `OBlender/` |

Set the `ANDROID_SDK_ROOT` (or `ANDROID_HOME`) environment variable to your Android SDK location.

---

## Path Configuration (no hardcoded paths)

The CMake build no longer contains absolute Windows paths. All paths are resolved through CMake
`option()` variables with environment-variable overrides:

| CMake Variable | Environment Override | Default (relative) |
|----------------|---------------------|-------------------|
| `BLENDER_ROOT_DIR` | `$BLENDER_ROOT_DIR` | `D:/FreeProjects/Blender/Blender` |
| `BLENDER_LIB_DIR` | `$BLENDER_LIB_DIR` | `${BLENDER_ROOT_DIR}/lib-android_arm64` |
| `BLENDER_UTILITIES_DIR` | `$BLENDER_UTILITIES_DIR` | `${BLENDER_ROOT_DIR}/Utilities-android_arm64` |
| `BLENDER_BUILD_DIR` | `$BLENDER_BUILD_DIR` | `${BLENDER_UTILITIES_DIR}/MakeBlender/app/.cxx/cmake` |

The defaults retain the original Windows paths for backwards compatibility on the original build
machine, but can be fully overridden for any machine:

```bash
# Linux/macOS example
export BLENDER_ROOT_DIR=/opt/blender-android/Blender-android_arm64
export BLENDER_LIB_DIR=/opt/blender-android/lib-android_arm64
export BLENDER_UTILITIES_DIR=/opt/blender-android/Utilities-android_arm64
export BLENDER_BUILD_DIR=/opt/blender-android/Utilities-android_arm64/MakeBlender/app/.cxx/cmake
```

Or pass directly to CMake via `-D`:

```bash
./gradlew :app:assembleDebug \
  -DBLENDER_ROOT_DIR=/path/to/blender \
  -DBLENDER_LIB_DIR=/path/to/libs \
  -DBLENDER_BUILD_DIR=/path/to/build
```

CI secrets (`BLENDER_ROOT_DIR`, `BLENDER_LIB_DIR`, `BLENDER_UTILITIES_DIR`, `BLENDER_BUILD_DIR`)
can be set in GitHub repository settings for automated builds.

---

## Build

From the `OBlender/` directory:

```bash
# Debug APK
./gradlew :app:assembleDebug

# Release APK (requires signing config)
./gradlew :app:assembleRelease

# Clean
./gradlew clean
```

The output APK is named `blender on Android v0.0.3.apk` and placed in:
`OBlender/app/build/outputs/apk/debug/`

---

## Project Structure

```
OBlender/
├── app/                          # Main application module
│   ├── build.gradle
│   ├── src/main/
│   │   ├── AndroidManifest.xml
│   │   ├── cpp/
│   │   │   ├── CMakeLists.txt        # CMake build (path-variable driven)
│   │   │   ├── creator/              # Blender creator subsystem
│   │   │   ├── native-lib.cpp        # JNI entry point (safe string ops)
│   │   │   └── android_native_app_glue.cc
│   │   ├── java/
│   │   │   ├── com/epai/oblender/    # App activities, UI, input
│   │   │   └── org/libsdl/app/       # Vendored SDL Android support
│   │   ├── jniLibs/arm64-v8a/        # Prebuilt .so libraries (~100)
│   │   └── res/
│   └── proguard-rules.pro
├── OBLFiles/                     # Library module — assets bundle
│   ├── build.gradle
│   └── src/main/
│       ├── assets/
│       │   ├── 4.0/                # Blender 4.0 data files
│       │   ├── python/             # CPython 3.11 + site-packages
│       │   ├── scripts/            # Blender Python scripts + addons
│       │   └── usd/
│       └── java/com/epai/oblfiles/ # File install utilities
├── build.gradle
├── settings.gradle
├── gradle.properties
└── gradlew
```

---

## Removed Components

The following Godot Engine code was removed (no third-party engine remains):

- `app/src/main/cpp/java_godot_lib_jni.cpp` / `.h`
- `app/src/main/java/com/epai/oblender/GodotLib.java`
- `app/src/main/java/com/epai/oblender/GodotRenderView.java`
- `app/src/main/java/com/epai/oblender/input/GodotEditText.java`
- `app/src/main/java/com/epai/oblender/input/GodotInputHandler.java`
- `app/src/main/java/com/epai/oblender/input/GodotTextInputWrapper.java`
- `app/src/main/java/com/epai/oblender/input/Joystick.java`

`OBLNativeActivity` now extends `AppCompatActivity` (was `NativeActivity`) and implements only
`WindowGLSurfaceViewListener`.

---

## Security Changes

- Removed `MANAGE_EXTERNAL_STORAGE` permission (all-files access, Play Store restricted)
- Removed `SYSTEM_ALERT_WINDOW` permission (overlay/draw-on-top)
- Removed `android:requestLegacyExternalStorage="true"` (deprecated scoped-storage opt-out)
- Kept `WRITE_EXTERNAL_STORAGE` / `READ_EXTERNAL_STORAGE` for minSdk 28 legacy compatibility
- File installation uses scoped storage via `getExternalFilesDir()` — no special permission needed on Android 10+

---

## Safety Fixes

- All unbounded `strcat()` calls in `native-lib.cpp` replaced with bounded `snprintf()`
- Removed silent `stderr` → file redirect in `engine_init_display()`
- Removed duplicate `ndkVersion` and duplicate `pickFirst` entries in `build.gradle`
- Hardcoded `D:/FreeProjects/...` Windows paths replaced with CMake option variables

---

## CI

GitHub Actions workflow at `.github/workflows/build.yml` validates:
- No hardcoded `D:/FreeProjects` paths in CMake
- No Godot engine references in source
- No unbounded `strcat` in `native-lib.cpp`
- Debug APK assembles successfully

---

## Low-End Phone Optimization

OBlender now supports three build tiers for different device classes:

| Tier | Flavor | `BLENDER_LOW_MEMORY` | Target Device | APK Size | Features |
|------|--------|---------------------|---------------|----------|----------|
| Low | `lowEnd` | `true` | 2-3 GB RAM, ARMv7/ARMv8 | ~40-60 MB | No Cycles, No USD, No OpenVDB, No OpenImageDenoise, -Os size opt |
| Mid | `midEnd` | `false` | 4-6 GB RAM, ARMv8 | ~80-100 MB | Full feature set, -O2 speed opt |
| High | `highEnd` | `false` | 8+ GB RAM, ARMv8 | ~100-150 MB | Full feature set, -O2 speed opt |

### Building for Low-End

```bash
# Low-end, arm64-v8a (64-bit low-end phones)
./gradlew :app:assembleLowEndDebug

# Low-end, armeabi-v7a (32-bit low-end phones)
./gradlew :app:assembleLowEndDebug -PabiFilter=armeabi-v7a

# Low-end release (minified, shrunk)
./gradlew :app:assembleLowEndRelease
```

### Runtime Low-End Detection

Java/Kotlin code can check `BuildConfig.BLENDER_LOW_MEMORY` at runtime:

```java
if (BuildConfig.BLENDER_LOW_MEMORY) {
    // Use lower render quality, smaller textures, fewer undo levels
}
```

The native C++ side checks `BLENDER_LOW_MEMORY` macro for compile-time optimization.

### Low-End Device Recommendations

| Component | Low-End Target |
|-----------|----------------|
| RAM | 2-3 GB |
| CPU | ARMv7-A NEON or ARMv8-A |
| GPU | OpenGL ES 3.0 capable |
| Storage | 100 MB free for APK + assets |
| Android | API 28+ (Android 9+) |

### What's Disabled in Low-End Build

**Static libraries excluded:**
- Cycles (all `cycles_*` and `bf_intern_cycles`)
- USD (`bf_usd`)
- OpenVDB (`bf_intern_openvdb`)
- OpenColorIO (`bf_intern_opencolorio`)
- Mantaflow/Quadriflow/Ceres simulation
- Audaspace audio

**Shared libraries excluded:**
- `libOpenImageDenoise.so` + variants
- All `libusd_*.so` (20+ USD libraries)
- `libAlembic.so`
- `libopenvdb.so`
- `libdnnl.so`
- `libembree4.so`

### APK Splits

The build produces separate APKs per ABI (`arm64-v8a`, `armeabi-v7a`) instead of a universal APK. Low-end 32-bit devices get a smaller APK without 64-bit libraries.

---

## License

GPL v2. See `LICENSE` for full text. Bundled Godot Engine code was MIT-licensed and has been removed.
Blender is GPL-licensed. SDL is zlib/libpng licensed. Python is PSF licensed.

