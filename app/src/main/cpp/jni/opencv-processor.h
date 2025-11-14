#ifndef EDGEDETECTION_OPENCV_PROCESSOR_H
#define EDGEDETECTION_OPENCV_PROCESSOR_H

#include <opencv2/opencv.hpp>

class OpenCVProcessor {
public:
    OpenCVProcessor();
    ~OpenCVProcessor();
    
    // Process a frame: input data -> OpenCV processing -> output Mat
    // Returns 0 on success, non-zero on error
    int processFrame(unsigned char* inputData, int width, int height, cv::Mat& output);
    
private:
    // Add any private members if needed
};

#endif //EDGEDETECTION_OPENCV_PROCESSOR_H

