package com.edgedetection.viewer.jni;

/**
 * JNI wrapper for OpenCV processing
 * This class provides Java interface to native C++ OpenCV functions
 */
public class OpenCVProcessor {
    static {
        System.loadLibrary("opencv_processor");
    }
    
    private long nativePtr = 0;
    
    /**
     * Initialize OpenCV processor
     * @return true if initialization successful
     */
    public native boolean initialize();
    
    /**
     * Process a frame using OpenCV
     * @param imageData RGB byte array (width * height * 3)
     * @param width Image width
     * @param height Image height
     * @param applyEdgeDetection true for edge detection, false for raw
     * @return Processed image data (RGB byte array)
     */
    public native byte[] processFrame(byte[] imageData, int width, int height, boolean applyEdgeDetection);
    
    /**
     * Release native resources
     */
    public native void release();
    
    /**
     * Get processing statistics
     * @return Processing time in milliseconds
     */
    public native long getLastProcessingTime();
}

