# Quick Setup Guide

## Prerequisites

1. **Android Studio** (latest version)
   - Android SDK API 24+
   - Android NDK (r21+)
   - CMake 3.22.1+

2. **OpenCV Android SDK**
   - Download from: https://opencv.org/releases/
   - Extract to a location (e.g., `C:\OpenCV-android-sdk` or `~/OpenCV-android-sdk`)
   - Set environment variable: `OPENCV_ANDROID_SDK` pointing to the SDK directory
   - OR edit `app/src/main/cpp/CMakeLists.txt` line 12 to set the path directly

3. **Node.js** (for web viewer, optional)
   - Node.js 16+ and npm

## Android App Setup

1. **Open Project**
   - Open Android Studio
   - Select "Open an Existing Project"
   - Navigate to this directory

2. **Configure OpenCV**
   - If you set `OPENCV_ANDROID_SDK` environment variable, you're done
   - Otherwise, edit `app/src/main/cpp/CMakeLists.txt`:
     ```cmake
     set(OPENCV_ANDROID_SDK "C:/path/to/OpenCV-android-sdk")
     ```

3. **Sync Gradle**
   - Click "Sync Now" when prompted
   - Or: File → Sync Project with Gradle Files

4. **Build**
   - Build → Make Project (Ctrl+F9 / Cmd+F9)
   - Or: `./gradlew build` from command line

5. **Run**
   - Connect Android device (API 24+) with USB debugging enabled
   - Click Run (Shift+F10 / Ctrl+R)
   - Or: `./gradlew installDebug`

## Web Viewer Setup

1. **Navigate to web directory**
   ```bash
   cd web
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Build TypeScript**
   ```bash
   npm run build
   ```

4. **Serve**
   ```bash
   npm run serve
   ```

5. **Open browser**
   - Navigate to `http://localhost:8080`

## Troubleshooting

### OpenCV Not Found
- Verify `OPENCV_ANDROID_SDK` environment variable is set
- Check the path in `CMakeLists.txt` is correct
- Ensure OpenCV Android SDK is properly extracted

### Build Errors
- Clean project: Build → Clean Project
- Invalidate caches: File → Invalidate Caches / Restart
- Check NDK version matches requirements

### Camera Permission
- The app requests camera permission on first launch
- If denied, grant permission in Settings → Apps → Edge Detection → Permissions

### Low FPS
- Reduce camera resolution in `MainActivity.java`
- Optimize OpenCV processing parameters in `opencv-processor.cpp`

## Project Structure Summary

```
flamapp/
├── app/                    # Android app
│   ├── src/main/
│   │   ├── cpp/           # C++ native code
│   │   │   ├── jni/       # JNI bridge + OpenCV
│   │   │   └── gl/        # OpenGL ES renderer
│   │   └── java/          # Java/Kotlin code
│   └── build.gradle       # App build config
├── web/                    # TypeScript web viewer
│   ├── src/viewer.ts      # Main viewer code
│   └── index.html         # Web page
└── build.gradle           # Root build config
```

## Next Steps

1. Test on a physical device (emulator may be slow)
2. Adjust Canny edge detection parameters in `opencv-processor.cpp`
3. Implement proper YUV to RGBA conversion for better color accuracy
4. Add WebSocket/HTTP streaming to web viewer for real-time updates

