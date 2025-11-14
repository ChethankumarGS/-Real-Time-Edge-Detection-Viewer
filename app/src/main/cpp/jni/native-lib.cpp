#include <jni.h>
#include <string>
#include <android/log.h>
#include "native-lib.h"
#include "opencv-processor.h"
#include "../gl/gl-renderer.h"

#define LOG_TAG "EdgeDetection"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

// Global processor instance
static OpenCVProcessor* g_processor = nullptr;
static GLRenderer* g_renderer = nullptr;

extern "C" JNIEXPORT jint JNICALL
Java_com_flamapp_edgedetection_NativeProcessor_nativeInit(JNIEnv *env, jobject thiz) {
    LOGI("Initializing native resources");
    
    try {
        if (g_processor == nullptr) {
            g_processor = new OpenCVProcessor();
            LOGI("OpenCV processor initialized");
        }
        
        if (g_renderer == nullptr) {
            g_renderer = new GLRenderer();
            if (g_renderer->initialize() != 0) {
                LOGE("Failed to initialize OpenGL renderer");
                delete g_renderer;
                g_renderer = nullptr;
                return -1;
            }
            LOGI("OpenGL renderer initialized");
        }
        
        return 0;
    } catch (const cv::Exception& e) {
        LOGE("OpenCV exception: %s", e.what());
        return -1;
    }
}

extern "C" JNIEXPORT jint JNICALL
Java_com_flamapp_edgedetection_NativeProcessor_nativeProcessFrame(
        JNIEnv *env, jobject thiz,
        jbyteArray input_buffer,
        jint width,
        jint height,
        jint texture_id) {
    
    if (g_processor == nullptr || g_renderer == nullptr) {
        LOGE("Native resources not initialized");
        return -1;
    }
    
    try {
        // Get input buffer
        jbyte* buffer = env->GetByteArrayElements(input_buffer, nullptr);
        if (buffer == nullptr) {
            LOGE("Failed to get byte array elements");
            return -1;
        }
        
        // Process frame with OpenCV
        cv::Mat processed;
        int result = g_processor->processFrame(
            reinterpret_cast<unsigned char*>(buffer),
            width, height, processed);
        
        env->ReleaseByteArrayElements(input_buffer, buffer, JNI_ABORT);
        
        if (result != 0) {
            LOGE("Frame processing failed");
            return -1;
        }
        
        // Update OpenGL texture
        if (g_renderer->updateTexture(processed, texture_id) != 0) {
            LOGE("Texture update failed");
            return -1;
        }
        
        return 0;
    } catch (const cv::Exception& e) {
        LOGE("OpenCV exception in processFrame: %s", e.what());
        return -1;
    } catch (...) {
        LOGE("Unknown exception in processFrame");
        return -1;
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_flamapp_edgedetection_NativeProcessor_nativeRender(
        JNIEnv *env, jobject thiz,
        jint width,
        jint height) {
    
    if (g_renderer == nullptr) {
        LOGE("Renderer not initialized");
        return;
    }
    
    g_renderer->render(width, height);
}

extern "C" JNIEXPORT void JNICALL
Java_com_flamapp_edgedetection_NativeProcessor_nativeRelease(JNIEnv *env, jobject thiz) {
    LOGI("Releasing native resources");
    
    if (g_processor != nullptr) {
        delete g_processor;
        g_processor = nullptr;
    }
    
    if (g_renderer != nullptr) {
        g_renderer->cleanup();
        delete g_renderer;
        g_renderer = nullptr;
    }
}

