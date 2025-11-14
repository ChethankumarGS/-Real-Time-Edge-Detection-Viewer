# Edge Detection Android App

A real-time Canny Edge Detection viewer for Android using native C++ code with OpenCV, rendered via OpenGL ES, and a TypeScript web debug tool.

## Project Structure

```
flamapp/
├── app/                          # Android application module
│   ├── build.gradle             # Module-level build configuration
│   └── src/main/
│       ├── AndroidManifest.xml  # Android manifest
│       ├── cpp/                  # Native C++ code
│       │   ├── CMakeLists.txt   # CMake build configuration
│       │   ├── jni/              # JNI bridge and OpenCV processing
│       │   │   ├── native-lib.cpp
│       │   │   ├── native-lib.h
│       │   │   ├── opencv-processor.cpp
│       │   │   └── opencv-processor.h
│       │   └── gl/               # OpenGL ES renderer
│       │       ├── gl-renderer.cpp
│       │       └── gl-renderer.h
│       ├── java/com/flamapp/edgedetection/
│       │   ├── MainActivity.java
│       │   ├── NativeProcessor.java
│       │   └── EdgeDetectionRenderer.java
│       └── res/                  # Android resources
├── web/                          # TypeScript web viewer
│   ├── src/
│   │   └── viewer.ts            # Main TypeScript viewer
│   ├── index.html               # Web viewer HTML
│   ├── tsconfig.json            # TypeScript configuration
│   └── package.json             # Node.js dependencies
├── build.gradle                  # Root-level build configuration
└── settings.gradle              # Gradle settings

```

## Architecture

### Data Flow
```
Camera Frame → Java/JNI → C++ (OpenCV) → JNI/C++ → OpenGL ES
```

1. **Camera Integration**: Uses CameraX API to capture frames
2. **JNI Bridge**: NativeProcessor.java bridges Java and C++
3. **OpenCV Processing**: C++ code performs Canny edge detection
4. **OpenGL ES Rendering**: Processed frames rendered to screen

## Setup Instructions

### Prerequisites

1. **Android Studio** with:
   - Android SDK (API 24+)
   - Android NDK (r21+)
   - CMake (3.22.1+)

2. **OpenCV Android SDK**:
   - Download from [OpenCV Releases](https://opencv.org/releases/)
   - Extract to a known location
   - Set environment variable `OPENCV_ANDROID_SDK` to the SDK path
   - Or update `app/src/main/cpp/CMakeLists.txt` with the path

3. **Node.js** (for web viewer):
   - Node.js 16+ and npm

### Android Setup

1. **Configure OpenCV Path**:
   - Set `OPENCV_ANDROID_SDK` environment variable, OR
   - Edit `app/src/main/cpp/CMakeLists.txt` and update the `OPENCV_ANDROID_SDK` path

2. **Build the Project**:
   ```bash
   ./gradlew build
   ```

3. **Run on Device**:
   - Connect Android device (API 24+)
   - Enable USB debugging
   - Run from Android Studio or `./gradlew installDebug`

### Web Viewer Setup

1. **Install Dependencies**:
   ```bash
   cd web
   npm install
   ```

2. **Build TypeScript**:
   ```bash
   npm run build
   ```

3. **Serve the Viewer**:
   ```bash
   npm run serve
   ```
   - Open browser to `http://localhost:8080`

## Key Components

### Native Code (`/jni`)

- **native-lib.cpp**: JNI interface functions
  - `nativeInit()`: Initialize OpenCV and OpenGL resources
  - `nativeProcessFrame()`: Process camera frames with OpenCV
  - `nativeRelease()`: Cleanup resources

- **opencv-processor.cpp**: OpenCV processing logic
  - Converts input buffer to `cv::Mat`
  - Applies Canny edge detection
  - Returns processed frame

### OpenGL ES (`/gl`)

- **gl-renderer.cpp**: OpenGL ES 2.0 renderer
  - Manages textures for processed frames
  - Renders full-screen quad with processed texture
  - Handles shader compilation and rendering pipeline

### Android Code (`/app`)

- **MainActivity.java**: Main activity
  - CameraX integration
  - Frame capture and conversion
  - GLSurfaceView management

- **EdgeDetectionRenderer.java**: OpenGL renderer wrapper
  - Bridges Android GLSurfaceView with native renderer
  - Manages frame data updates

- **NativeProcessor.java**: JNI interface
  - Java-side native method declarations

### Web Viewer (`/web`)

- **viewer.ts**: TypeScript viewer
  - Displays processed frames (static sample for demo)
  - Updates DOM with FPS and resolution stats
  - Demonstrates TypeScript setup and DOM manipulation

## Performance Considerations

- **Target FPS**: 10-15 FPS minimum
- **JNI Overhead**: Minimized by processing entire frames in native code
- **Memory Management**: Proper cleanup of native resources
- **Frame Processing**: Optimized OpenCV operations (Gaussian blur + Canny)

## Notes

- The web viewer currently displays a static sample image. In production, implement WebSocket or HTTP streaming to receive frames from the Android app.
- YUV to RGBA conversion in `MainActivity.java` is simplified. For production, implement proper color space conversion.
- OpenCV Android SDK must be properly configured for the project to build.

## License

MIT

