package com.edgedetection.viewer.gl;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.util.AttributeSet;

/**
 * Custom GLSurfaceView for rendering processed camera frames
 */
public class GLSurfaceView extends android.opengl.GLSurfaceView {
    private GLRenderer renderer;
    
    public GLSurfaceView(Context context) {
        super(context);
        init();
    }
    
    public GLSurfaceView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }
    
    private void init() {
        setEGLContextClientVersion(2);
        setPreserveEGLContextOnPause(true);
    }
    
    public void setRenderer(GLRenderer renderer) {
        this.renderer = renderer;
        super.setRenderer(renderer);
        setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
    }
    
    public GLRenderer getCustomRenderer() {
        return renderer;
    }
}

