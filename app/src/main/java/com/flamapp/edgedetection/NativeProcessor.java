package com.flamapp.edgedetection;

public class NativeProcessor {
    static {
        System.loadLibrary("edgedetection");
    }
    
    public native int nativeInit();
    public native int nativeProcessFrame(byte[] inputBuffer, int width, int height, int textureId);
    public native void nativeRender(int width, int height);
    public native void nativeRelease();
}

