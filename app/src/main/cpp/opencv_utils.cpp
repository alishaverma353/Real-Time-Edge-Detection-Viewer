#include "opencv_utils.h"
#include <android/log.h>
#include <chrono>

#define LOG_TAG "OpenCVUtils"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

OpenCVProcessor::OpenCVProcessor() : lastProcessingTime(0) {
    LOGI("OpenCVProcessor constructor");
}

OpenCVProcessor::~OpenCVProcessor() {
    LOGI("OpenCVProcessor destructor");
}

void OpenCVProcessor::processFrame(const cv::Mat& input, cv::Mat& output, bool applyEdgeDetection) {
    auto start = std::chrono::high_resolution_clock::now();
    
    if (input.empty()) {
        LOGE("Input Mat is empty");
        output = input.clone();
        return;
    }
    
    if (applyEdgeDetection) {
        // Apply Canny edge detection
        applyCannyEdgeDetection(input, output);
    } else {
        // Return raw frame (convert to RGB if needed)
        if (input.channels() == 3) {
            output = input.clone();
        } else {
            cv::cvtColor(input, output, cv::COLOR_GRAY2RGB);
        }
    }
    
    auto end = std::chrono::high_resolution_clock::now();
    auto duration = std::chrono::duration_cast<std::chrono::milliseconds>(end - start);
    lastProcessingTime = duration.count();
}

void OpenCVProcessor::applyCannyEdgeDetection(const cv::Mat& input, cv::Mat& output) {
    // Convert to grayscale if needed
    if (input.channels() == 3) {
        cv::cvtColor(input, grayMat, cv::COLOR_RGB2GRAY);
    } else {
        grayMat = input.clone();
    }
    
    // Apply Gaussian blur to reduce noise
    cv::GaussianBlur(grayMat, grayMat, cv::Size(5, 5), 1.5);
    
    // Apply Canny edge detection
    cv::Canny(grayMat, edgeMat, 50, 150);
    
    // Convert back to RGB for display
    cv::cvtColor(edgeMat, output, cv::COLOR_GRAY2RGB);
}

void OpenCVProcessor::convertToGrayscale(const cv::Mat& input, cv::Mat& output) {
    if (input.channels() == 3) {
        cv::cvtColor(input, output, cv::COLOR_RGB2GRAY);
        cv::cvtColor(output, output, cv::COLOR_GRAY2RGB);
    } else {
        cv::cvtColor(input, output, cv::COLOR_GRAY2RGB);
    }
}

long OpenCVProcessor::getLastProcessingTime() const {
    return lastProcessingTime;
}

