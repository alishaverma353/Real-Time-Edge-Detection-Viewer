package com.edgedetection.viewer.gl;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;

import com.edgedetection.viewer.jni.OpenCVProcessor;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * OpenGL ES 2.0 renderer for displaying processed camera frames
 */
public class GLRenderer implements GLSurfaceView.Renderer {
    private static final String VERTEX_SHADER_CODE =
        "attribute vec4 vPosition;\n" +
        "attribute vec2 vTexCoord;\n" +
        "varying vec2 texCoord;\n" +
        "uniform mat4 uMVPMatrix;\n" +
        "void main() {\n" +
        "  gl_Position = uMVPMatrix * vPosition;\n" +
        "  texCoord = vTexCoord;\n" +
        "}\n";
    
    private static final String FRAGMENT_SHADER_CODE =
        "precision mediump float;\n" +
        "uniform sampler2D uTexture;\n" +
        "varying vec2 texCoord;\n" +
        "void main() {\n" +
        "  gl_FragColor = texture2D(uTexture, texCoord);\n" +
        "}\n";
    
    // Quad vertices (x, y) for full screen
    private static final float[] QUAD_VERTICES = {
        -1.0f, -1.0f,  // Bottom left
         1.0f, -1.0f,  // Bottom right
        -1.0f,  1.0f,  // Top left
         1.0f,  1.0f   // Top right
    };
    
    // Texture coordinates
    private static final float[] TEXTURE_COORDS = {
        0.0f, 1.0f,  // Bottom left
        1.0f, 1.0f,  // Bottom right
        0.0f, 0.0f,  // Top left
        1.0f, 0.0f   // Top right
    };
    
    private FloatBuffer vertexBuffer;
    private FloatBuffer textureBuffer;
    
    private int program;
    private int positionHandle;
    private int texCoordHandle;
    private int textureHandle;
    private int mvpMatrixHandle;
    
    private float[] mvpMatrix = new float[16];
    
    private int[] textures = new int[1];
    private int textureWidth = 0;
    private int textureHeight = 0;
    
    private OpenCVProcessor processor;
    private boolean processingMode = true;
    
    private final Object textureLock = new Object();
    private byte[] pendingTextureData = null;
    private int pendingWidth = 0;
    private int pendingHeight = 0;
    
    public GLRenderer(OpenCVProcessor processor) {
        this.processor = processor;
        
        // Initialize vertex buffer
        ByteBuffer bb = ByteBuffer.allocateDirect(QUAD_VERTICES.length * 4);
        bb.order(ByteOrder.nativeOrder());
        vertexBuffer = bb.asFloatBuffer();
        vertexBuffer.put(QUAD_VERTICES);
        vertexBuffer.position(0);
        
        // Initialize texture coordinate buffer
        ByteBuffer tb = ByteBuffer.allocateDirect(TEXTURE_COORDS.length * 4);
        tb.order(ByteOrder.nativeOrder());
        textureBuffer = tb.asFloatBuffer();
        textureBuffer.put(TEXTURE_COORDS);
        textureBuffer.position(0);
    }
    
    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        
        // Create and compile shaders
        int vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER_CODE);
        int fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER_CODE);
        
        // Create program
        program = GLES20.glCreateProgram();
        GLES20.glAttachShader(program, vertexShader);
        GLES20.glAttachShader(program, fragmentShader);
        GLES20.glLinkProgram(program);
        
        // Get attribute and uniform locations
        positionHandle = GLES20.glGetAttribLocation(program, "vPosition");
        texCoordHandle = GLES20.glGetAttribLocation(program, "vTexCoord");
        textureHandle = GLES20.glGetUniformLocation(program, "uTexture");
        mvpMatrixHandle = GLES20.glGetUniformLocation(program, "uMVPMatrix");
        
        // Generate texture
        GLES20.glGenTextures(1, textures, 0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textures[0]);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
    }
    
    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        GLES20.glViewport(0, 0, width, height);
        
        // Set up orthographic projection
        Matrix.orthoM(mvpMatrix, 0, -1, 1, -1, 1, -1, 1);
    }
    
    @Override
    public void onDrawFrame(GL10 gl) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
        
        // Update texture if new data is available
        synchronized (textureLock) {
            if (pendingTextureData != null) {
                updateTextureInternal(pendingTextureData, pendingWidth, pendingHeight);
                pendingTextureData = null;
            }
        }
        
        // Use shader program
        GLES20.glUseProgram(program);
        
        // Set MVP matrix
        GLES20.glUniformMatrix4fv(mvpMatrixHandle, 1, false, mvpMatrix, 0);
        
        // Bind texture
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textures[0]);
        GLES20.glUniform1i(textureHandle, 0);
        
        // Enable vertex arrays
        GLES20.glEnableVertexAttribArray(positionHandle);
        GLES20.glVertexAttribPointer(positionHandle, 2, GLES20.GL_FLOAT, false, 0, vertexBuffer);
        
        GLES20.glEnableVertexAttribArray(texCoordHandle);
        GLES20.glVertexAttribPointer(texCoordHandle, 2, GLES20.GL_FLOAT, false, 0, textureBuffer);
        
        // Draw quad
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
        
        // Disable vertex arrays
        GLES20.glDisableVertexAttribArray(positionHandle);
        GLES20.glDisableVertexAttribArray(texCoordHandle);
    }
    
    public void updateTexture(byte[] imageData, int width, int height) {
        // Create a copy of the data to avoid issues with array being modified
        byte[] dataCopy = new byte[imageData.length];
        System.arraycopy(imageData, 0, dataCopy, 0, imageData.length);
        
        synchronized (textureLock) {
            pendingTextureData = dataCopy;
            pendingWidth = width;
            pendingHeight = height;
        }
    }
    
    private void updateTextureInternal(byte[] imageData, int width, int height) {
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textures[0]);
        
        if (textureWidth != width || textureHeight != height) {
            // Reallocate texture
            GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGB, 
                width, height, 0, GLES20.GL_RGB, GLES20.GL_UNSIGNED_BYTE, 
                ByteBuffer.wrap(imageData));
            textureWidth = width;
            textureHeight = height;
        } else {
            // Update existing texture
            GLES20.glTexSubImage2D(GLES20.GL_TEXTURE_2D, 0, 0, 0, 
                width, height, GLES20.GL_RGB, GLES20.GL_UNSIGNED_BYTE, 
                ByteBuffer.wrap(imageData));
        }
    }
    
    private int loadShader(int type, String shaderCode) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, shaderCode);
        GLES20.glCompileShader(shader);
        
        int[] compiled = new int[1];
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0);
        if (compiled[0] == 0) {
            String error = GLES20.glGetShaderInfoLog(shader);
            GLES20.glDeleteShader(shader);
            throw new RuntimeException("Shader compilation failed: " + error);
        }
        
        return shader;
    }
    
    public void setProcessingMode(boolean processingMode) {
        this.processingMode = processingMode;
    }
    
    public boolean getProcessingMode() {
        return processingMode;
    }
}

