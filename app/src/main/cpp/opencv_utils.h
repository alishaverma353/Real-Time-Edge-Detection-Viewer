#ifndef OPENCV_UTILS_H
#define OPENCV_UTILS_H

#include <opencv2/opencv.hpp>
#include <opencv2/imgproc.hpp>
#include <opencv2/core.hpp>

class OpenCVProcessor {
public:
    OpenCVProcessor();
    ~OpenCVProcessor();
    
    void processFrame(const cv::Mat& input, cv::Mat& output, bool applyEdgeDetection);
    long getLastProcessingTime() const;
    
private:
    long lastProcessingTime;
    cv::Mat grayMat;
    cv::Mat edgeMat;
    
    void applyCannyEdgeDetection(const cv::Mat& input, cv::Mat& output);
    void convertToGrayscale(const cv::Mat& input, cv::Mat& output);
};

#endif // OPENCV_UTILS_H

