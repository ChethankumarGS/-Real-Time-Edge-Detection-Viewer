package com.flamapp.edgedetection;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.util.Log;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class EdgeDetectionRenderer implements GLSurfaceView.Renderer {
    private static final String TAG = "EdgeDetectionRenderer";
    
    private NativeProcessor mNativeProcessor;
    private int mTextureId = 0;
    private int mWidth = 0;
    private int mHeight = 0;
    private boolean mNativeInitialized = false;
    
    // Frame data from camera
    private byte[] mFrameData = null;
    private int mFrameWidth = 0;
    private int mFrameHeight = 0;
    private final Object mFrameLock = new Object();
    
    public EdgeDetectionRenderer(NativeProcessor nativeProcessor) {
        mNativeProcessor = nativeProcessor;
    }
    
    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        Log.d(TAG, "Surface created");
        
        // Initialize native resources
        if (mNativeProcessor != null) {
            int result = mNativeProcessor.nativeInit();
            if (result == 0) {
                mNativeInitialized = true;
                Log.d(TAG, "Native initialization successful");
            } else {
                Log.e(TAG, "Native initialization failed");
            }
        }
        
        // Create OpenGL texture
        int[] textures = new int[1];
        GLES20.glGenTextures(1, textures, 0);
        mTextureId = textures[0];
        
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, mTextureId);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
    }
    
    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        Log.d(TAG, "Surface changed: " + width + "x" + height);
        mWidth = width;
        mHeight = height;
        GLES20.glViewport(0, 0, width, height);
    }
    
    @Override
    public void onDrawFrame(GL10 gl) {
        if (!mNativeInitialized || mTextureId == 0) {
            return;
        }
        
        // Get latest frame data
        byte[] frameData = null;
        int frameWidth = 0;
        int frameHeight = 0;
        
        synchronized (mFrameLock) {
            if (mFrameData != null) {
                frameData = mFrameData.clone();
                frameWidth = mFrameWidth;
                frameHeight = mFrameHeight;
            }
        }
        
        // Process frame if available
        if (frameData != null && frameWidth > 0 && frameHeight > 0) {
            int result = mNativeProcessor.nativeProcessFrame(
                frameData, frameWidth, frameHeight, mTextureId);
            
            if (result != 0) {
                Log.e(TAG, "Frame processing failed");
            }
        }
        
        // Clear screen
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
        
        // Render using native renderer
        if (mNativeProcessor != null && mWidth > 0 && mHeight > 0) {
            mNativeProcessor.nativeRender(mWidth, mHeight);
        }
    }
    
    public void updateFrame(byte[] frameData, int width, int height) {
        synchronized (mFrameLock) {
            mFrameData = frameData;
            mFrameWidth = width;
            mFrameHeight = height;
        }
    }
    
    public void release() {
        if (mNativeProcessor != null && mNativeInitialized) {
            mNativeProcessor.nativeRelease();
            mNativeInitialized = false;
        }
        
        if (mTextureId != 0) {
            int[] textures = new int[]{mTextureId};
            GLES20.glDeleteTextures(1, textures, 0);
            mTextureId = 0;
        }
    }
}

