#include <jni.h>
#include <android/log.h>
#include <android/bitmap.h>
#include <opencv2/opencv.hpp>
#include <opencv2/imgproc.hpp>
#include <opencv2/core.hpp>
#include "opencv_utils.h"

#define LOG_TAG "OpenCVProcessor"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

// Global OpenCV processor instance
static OpenCVProcessor* g_processor = nullptr;

extern "C" {

JNIEXPORT jboolean JNICALL
Java_com_edgedetection_viewer_jni_OpenCVProcessor_initialize(JNIEnv *env, jobject thiz) {
    LOGI("Initializing OpenCV processor");
    
    if (g_processor != nullptr) {
        delete g_processor;
    }
    
    g_processor = new OpenCVProcessor();
    if (g_processor == nullptr) {
        LOGE("Failed to create OpenCV processor");
        return JNI_FALSE;
    }
    
    LOGI("OpenCV processor initialized successfully");
    return JNI_TRUE;
}

JNIEXPORT jbyteArray JNICALL
Java_com_edgedetection_viewer_jni_OpenCVProcessor_processFrame(
    JNIEnv *env, 
    jobject thiz,
    jbyteArray imageData,
    jint width,
    jint height,
    jboolean applyEdgeDetection) {
    
    if (g_processor == nullptr) {
        LOGE("Processor not initialized");
        return nullptr;
    }
    
    // Get image data
    jbyte* data = env->GetByteArrayElements(imageData, nullptr);
    if (data == nullptr) {
        LOGE("Failed to get byte array elements");
        return nullptr;
    }
    
    // Convert to OpenCV Mat
    cv::Mat inputMat(height, width, CV_8UC3, (void*)data);
    
    // Process frame
    cv::Mat outputMat;
    g_processor->processFrame(inputMat, outputMat, applyEdgeDetection);
    
    // Convert back to byte array
    int outputSize = outputMat.rows * outputMat.cols * outputMat.channels();
    jbyteArray result = env->NewByteArray(outputSize);
    if (result != nullptr) {
        env->SetByteArrayRegion(result, 0, outputSize, (jbyte*)outputMat.data);
    }
    
    // Release resources
    env->ReleaseByteArrayElements(imageData, data, JNI_ABORT);
    
    return result;
}

JNIEXPORT void JNICALL
Java_com_edgedetection_viewer_jni_OpenCVProcessor_release(JNIEnv *env, jobject thiz) {
    LOGI("Releasing OpenCV processor");
    
    if (g_processor != nullptr) {
        delete g_processor;
        g_processor = nullptr;
    }
}

JNIEXPORT jlong JNICALL
Java_com_edgedetection_viewer_jni_OpenCVProcessor_getLastProcessingTime(JNIEnv *env, jobject thiz) {
    if (g_processor == nullptr) {
        return 0;
    }
    return g_processor->getLastProcessingTime();
}

} // extern "C"

