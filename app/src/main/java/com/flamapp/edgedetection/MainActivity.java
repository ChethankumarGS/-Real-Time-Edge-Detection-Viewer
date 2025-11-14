package com.flamapp.edgedetection;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.TextureView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.Camera;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleOwner;

import com.google.common.util.concurrent.ListenableFuture;

import android.opengl.GLSurfaceView;
import android.graphics.SurfaceTexture;
import android.graphics.ImageFormat;
import android.media.Image;
import android.media.ImageReader;

import java.nio.ByteBuffer;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 100;
    
    private GLSurfaceView mGLSurfaceView;
    private EdgeDetectionRenderer mRenderer;
    private NativeProcessor mNativeProcessor;
    
    private ProcessCameraProvider mCameraProvider;
    private ImageAnalysis mImageAnalysis;
    private ExecutorService mCameraExecutor;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize native processor
        mNativeProcessor = new NativeProcessor();
        
        // Create GLSurfaceView
        mGLSurfaceView = new GLSurfaceView(this);
        mGLSurfaceView.setEGLContextClientVersion(2);
        mRenderer = new EdgeDetectionRenderer(mNativeProcessor);
        mGLSurfaceView.setRenderer(mRenderer);
        mGLSurfaceView.setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
        
        setContentView(mGLSurfaceView);
        
        // Request camera permission
        if (checkCameraPermission()) {
            initializeCamera();
        } else {
            requestCameraPermission();
        }
        
        mCameraExecutor = Executors.newSingleThreadExecutor();
    }
    
    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED;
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
                initializeCamera();
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    private void initializeCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);
        
        cameraProviderFuture.addListener(() -> {
            try {
                mCameraProvider = cameraProviderFuture.get();
                
                // Create ImageAnalysis use case
                mImageAnalysis = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();
                
                mImageAnalysis.setAnalyzer(mCameraExecutor, imageProxy -> {
                    processImage(imageProxy);
                    imageProxy.close();
                });
                
                // Bind use cases
                CameraSelector cameraSelector = new CameraSelector.Builder()
                        .requireLensFacing(CameraSelector.LENS_FACING_BACK)
                        .build();
                
                try {
                    mCameraProvider.unbindAll();
                    Camera camera = mCameraProvider.bindToLifecycle(
                            this, cameraSelector, mImageAnalysis);
                    Log.d(TAG, "Camera initialized successfully");
                } catch (Exception e) {
                    Log.e(TAG, "Failed to bind camera", e);
                }
                
            } catch (ExecutionException | InterruptedException e) {
                Log.e(TAG, "Failed to get camera provider", e);
            }
        }, ContextCompat.getMainExecutor(this));
    }
    
    private void processImage(androidx.camera.core.ImageProxy imageProxy) {
        Image image = imageProxy.getImage();
        if (image == null) {
            return;
        }
        
        int format = image.getFormat();
        if (format != ImageFormat.YUV_420_888) {
            Log.w(TAG, "Unsupported image format: " + format);
            return;
        }
        
        // Convert YUV to RGBA
        ByteBuffer yBuffer = image.getPlanes()[0].getBuffer();
        ByteBuffer uBuffer = image.getPlanes()[1].getBuffer();
        ByteBuffer vBuffer = image.getPlanes()[2].getBuffer();
        
        int width = image.getWidth();
        int height = image.getHeight();
        
        // Convert YUV to RGBA (simplified - for production, use proper YUV to RGB conversion)
        byte[] rgbaData = convertYUV420ToRGBA(yBuffer, uBuffer, vBuffer, width, height);
        
        // Update renderer with frame data
        if (mRenderer != null) {
            mRenderer.updateFrame(rgbaData, width, height);
        }
    }
    
    private byte[] convertYUV420ToRGBA(ByteBuffer yBuffer, ByteBuffer uBuffer, ByteBuffer vBuffer,
                                       int width, int height) {
        // Simplified conversion - for production, implement proper YUV to RGB conversion
        // This is a placeholder that creates a basic RGBA buffer
        byte[] rgba = new byte[width * height * 4];
        
        // For now, just copy Y channel to all RGBA channels (grayscale)
        // In production, implement proper YUV420 to RGBA conversion
        yBuffer.rewind();
        for (int i = 0; i < width * height; i++) {
            byte y = yBuffer.get();
            rgba[i * 4] = y;     // R
            rgba[i * 4 + 1] = y; // G
            rgba[i * 4 + 2] = y; // B
            rgba[i * 4 + 3] = (byte) 255; // A
        }
        
        return rgba;
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        if (mGLSurfaceView != null) {
            mGLSurfaceView.onPause();
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        if (mGLSurfaceView != null) {
            mGLSurfaceView.onResume();
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mRenderer != null) {
            mRenderer.release();
        }
        if (mCameraProvider != null) {
            mCameraProvider.unbindAll();
        }
        if (mCameraExecutor != null) {
            mCameraExecutor.shutdown();
        }
    }
}

