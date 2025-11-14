#include "opencv-processor.h"
#include <opencv2/opencv.hpp>
#include <opencv2/imgproc.hpp>
#include <android/log.h>

#define LOG_TAG "OpenCVProcessor"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

OpenCVProcessor::OpenCVProcessor() {
    // Initialize OpenCV
    LOGI("OpenCVProcessor constructor");
}

OpenCVProcessor::~OpenCVProcessor() {
    LOGI("OpenCVProcessor destructor");
}

int OpenCVProcessor::processFrame(unsigned char* inputData, int width, int height, cv::Mat& output) {
    try {
        // Convert input buffer to cv::Mat
        // Assuming input is in RGBA format (common for Android camera)
        cv::Mat inputMat(height, width, CV_8UC4, inputData);
        
        // Convert RGBA to Grayscale
        cv::Mat gray;
        cv::cvtColor(inputMat, gray, cv::COLOR_RGBA2GRAY);
        
        // Apply Gaussian blur to reduce noise
        cv::Mat blurred;
        cv::GaussianBlur(gray, blurred, cv::Size(5, 5), 1.5);
        
        // Apply Canny Edge Detection
        cv::Mat edges;
        double lowThreshold = 50.0;
        double highThreshold = 150.0;
        int apertureSize = 3;
        cv::Canny(blurred, edges, lowThreshold, highThreshold, apertureSize);
        
        // Convert back to RGBA for OpenGL rendering
        cv::cvtColor(edges, output, cv::COLOR_GRAY2RGBA);
        
        return 0;
    } catch (const cv::Exception& e) {
        LOGE("OpenCV exception: %s", e.what());
        return -1;
    } catch (...) {
        LOGE("Unknown exception in processFrame");
        return -1;
    }
}

