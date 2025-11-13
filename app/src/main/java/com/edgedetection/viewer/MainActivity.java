package com.edgedetection.viewer;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.Camera;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.edgedetection.viewer.gl.GLSurfaceView;
import com.edgedetection.viewer.gl.GLRenderer;
import com.edgedetection.viewer.jni.OpenCVProcessor;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.common.util.concurrent.ListenableFuture;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 100;
    
    private GLSurfaceView glSurfaceView;
    private GLRenderer glRenderer;
    private FloatingActionButton toggleButton;
    private TextView fpsTextView;
    private TextView processingTimeTextView;
    
    private ProcessCameraProvider cameraProvider;
    private Camera camera;
    private ExecutorService cameraExecutor;
    private OpenCVProcessor openCVProcessor;
    
    private boolean isProcessingMode = true; // true = edge detection, false = raw
    private long lastFrameTime = 0;
    private int frameCount = 0;
    private long fpsStartTime = System.currentTimeMillis();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        glSurfaceView = findViewById(R.id.glSurfaceView);
        toggleButton = findViewById(R.id.toggleButton);
        fpsTextView = findViewById(R.id.fpsTextView);
        processingTimeTextView = findViewById(R.id.processingTimeTextView);
        
        // Initialize OpenCV processor
        openCVProcessor = new OpenCVProcessor();
        if (!openCVProcessor.initialize()) {
            Toast.makeText(this, "Failed to initialize OpenCV", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        
        // Initialize OpenGL renderer
        glRenderer = new GLRenderer(openCVProcessor);
        glSurfaceView.setRenderer(glRenderer);
        
        cameraExecutor = Executors.newSingleThreadExecutor();
        
        toggleButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                isProcessingMode = !isProcessingMode;
                glRenderer.setProcessingMode(isProcessingMode);
                Toast.makeText(MainActivity.this, 
                    isProcessingMode ? "Edge Detection Mode" : "Raw Camera Mode", 
                    Toast.LENGTH_SHORT).show();
            }
        });
        
        if (checkCameraPermission()) {
            startCamera();
        } else {
            requestCameraPermission();
        }
        
        // Start FPS counter update
        startFpsCounter();
    }
    
    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
            == PackageManager.PERMISSION_GRANTED;
    }
    
    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(this, 
            new String[]{Manifest.permission.CAMERA}, 
            CAMERA_PERMISSION_REQUEST_CODE);
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                          @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            } else {
                Toast.makeText(this, "Camera permission is required", Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }
    
    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = 
            ProcessCameraProvider.getInstance(this);
        
        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();
                bindCameraUseCases();
            } catch (ExecutionException | InterruptedException e) {
                Toast.makeText(this, "Failed to initialize camera", Toast.LENGTH_LONG).show();
                e.printStackTrace();
            }
        }, ContextCompat.getMainExecutor(this));
    }
    
    private void bindCameraUseCases() {
        ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build();
        
        imageAnalysis.setAnalyzer(cameraExecutor, new ImageAnalysis.Analyzer() {
            @Override
            public void analyze(@NonNull ImageProxy image) {
                long startTime = System.currentTimeMillis();
                
                // Convert ImageProxy to byte array
                byte[] imageData = imageProxyToByteArray(image);
                
                if (imageData != null) {
                    int width = image.getWidth();
                    int height = image.getHeight();
                    
                    // Process frame through OpenCV
                    byte[] processedData = openCVProcessor.processFrame(
                        imageData, width, height, isProcessingMode);
                    
                    if (processedData != null) {
                        // Update OpenGL texture
                        glRenderer.updateTexture(processedData, width, height);
                    }
                    
                    long processingTime = System.currentTimeMillis() - startTime;
                    updateProcessingStats(processingTime);
                }
                
                image.close();
            }
        });
        
        CameraSelector cameraSelector = new CameraSelector.Builder()
            .requireLensFacing(CameraSelector.LENS_FACING_BACK)
            .build();
        
        try {
            cameraProvider.unbindAll();
            camera = cameraProvider.bindToLifecycle(
                this, cameraSelector, imageAnalysis);
        } catch (Exception e) {
            Toast.makeText(this, "Failed to bind camera", Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }
    
    private byte[] imageProxyToByteArray(ImageProxy image) {
        // Convert YUV_420_888 to RGB byte array
        // This is a simplified conversion - in production, use proper YUV to RGB conversion
        android.media.Image yuvImage = image.getImage();
        if (yuvImage == null) return null;
        
        android.media.Image.Plane[] planes = yuvImage.getPlanes();
        if (planes.length < 1) return null;
        
        // For simplicity, we'll extract Y plane and convert to grayscale RGB
        // In production, implement proper YUV to RGB conversion
        java.nio.ByteBuffer yBuffer = planes[0].getBuffer();
        int ySize = yBuffer.remaining();
        byte[] yData = new byte[ySize];
        yBuffer.get(yData);
        
        // Convert Y to RGB (grayscale)
        int width = image.getWidth();
        int height = image.getHeight();
        byte[] rgbData = new byte[width * height * 3];
        
        for (int i = 0; i < ySize; i++) {
            int y = yData[i] & 0xFF;
            int idx = i * 3;
            rgbData[idx] = (byte) y;     // R
            rgbData[idx + 1] = (byte) y; // G
            rgbData[idx + 2] = (byte) y; // B
        }
        
        return rgbData;
    }
    
    private void updateProcessingStats(long processingTime) {
        frameCount++;
        long currentTime = System.currentTimeMillis();
        
        if (currentTime - fpsStartTime >= 1000) {
            int fps = frameCount;
            frameCount = 0;
            fpsStartTime = currentTime;
            
            runOnUiThread(() -> {
                fpsTextView.setText(String.format("FPS: %d", fps));
                processingTimeTextView.setText(String.format("Processing: %d ms", processingTime));
            });
        }
    }
    
    private void startFpsCounter() {
        // FPS counter is updated in updateProcessingStats
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cameraExecutor != null) {
            cameraExecutor.shutdown();
        }
        if (openCVProcessor != null) {
            openCVProcessor.release();
        }
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        if (glSurfaceView != null) {
            glSurfaceView.onPause();
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        if (glSurfaceView != null) {
            glSurfaceView.onResume();
        }
    }
}

