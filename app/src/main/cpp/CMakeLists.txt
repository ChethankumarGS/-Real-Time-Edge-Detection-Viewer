cmake_minimum_required(VERSION 3.22.1)
project("edgedetection")

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# OpenCV configuration
# Note: Update OPENCV_ANDROID_SDK to point to your OpenCV Android SDK path
# For example: set(OPENCV_ANDROID_SDK "C:/OpenCV-android-sdk")
# Or use environment variable
if(DEFINED ENV{OPENCV_ANDROID_SDK})
    set(OPENCV_ANDROID_SDK $ENV{OPENCV_ANDROID_SDK})
else()
    set(OPENCV_ANDROID_SDK "${CMAKE_CURRENT_SOURCE_DIR}/../../../../OpenCV-android-sdk")
endif()

set(OpenCV_DIR "${OPENCV_ANDROID_SDK}/sdk/native/jni")
find_package(OpenCV REQUIRED)

if(OpenCV_FOUND)
    message(STATUS "OpenCV found: ${OpenCV_DIR}")
    include_directories(${OpenCV_INCLUDE_DIRS})
else()
    message(FATAL_ERROR "OpenCV not found. Please set OPENCV_ANDROID_SDK environment variable or update CMakeLists.txt")
endif()

# Include directories
include_directories(
    ${CMAKE_CURRENT_SOURCE_DIR}
    ${CMAKE_CURRENT_SOURCE_DIR}/jni
    ${CMAKE_CURRENT_SOURCE_DIR}/gl
    ${OpenCV_INCLUDE_DIRS}
)

# JNI source files
set(JNI_SOURCES
    jni/native-lib.cpp
    jni/opencv-processor.cpp
)

# OpenGL ES source files
set(GL_SOURCES
    gl/gl-renderer.cpp
)

# Create shared library
add_library(
    edgedetection
    SHARED
    ${JNI_SOURCES}
    ${GL_SOURCES}
)

# Link libraries
target_link_libraries(
    edgedetection
    ${OpenCV_LIBS}
    android
    log
    GLESv2
    EGL
)


