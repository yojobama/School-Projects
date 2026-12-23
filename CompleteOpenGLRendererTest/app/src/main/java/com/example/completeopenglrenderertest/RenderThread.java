package com.example.completeopenglrenderertest;

import android.content.Context;
import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLExt;
import android.opengl.EGLSurface;
import android.opengl.GLES32;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

public class RenderThread extends Thread {
    private final Surface m_Surface;
    private final Object m_Lock = new Object();
    private volatile boolean m_IsRunningFlag = true;
    private int m_Width = 0, m_Height = 0;
    private boolean m_SizeChangedFlag = false;

    private EGLDisplay m_EglDisplay;
    private EGLContext m_EglContext;
    private EGLSurface m_EglSurface;

    private RenderThread(Surface surface) {
        m_Surface = surface;
    }

    void onSurfaceChanged(int width, int height) {
        synchronized (m_Lock) {
            m_Width = width;
            m_Height = height;
            m_SizeChangedFlag = true;
        }
    }

    void shutdownAndWait() {
        m_IsRunningFlag = false;
        try {
            join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void run() {
        initEGL();
    }

    private void initEGL() {
        m_EglDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY);
        int[] version = new int[2];
        EGL14.eglInitialize(m_EglDisplay, version, 0, version, 1);

        int[] attributeList = {
                EGL14.EGL_RED_SIZE, 8,
                EGL14.EGL_GREEN_SIZE, 8,
                EGL14.EGL_BLUE_SIZE, 8,
                EGL14.EGL_ALPHA_SIZE, 8,
                EGL14.EGL_DEPTH_SIZE, 16,
                EGL14.EGL_RENDERABLE_TYPE, EGLExt.EGL_OPENGL_ES3_BIT_KHR,
                EGL14.EGL_NONE
        };

        EGLConfig[] configs = new EGLConfig[1];
        int[] numConfigs = new int[1];
        EGL14.eglChooseConfig(m_EglDisplay, attributeList, 0, configs, 0, configs.length, numConfigs, 0);

        int[] contextAttributes = {
                EGL14.EGL_CONTEXT_CLIENT_VERSION, 3,
                EGLExt.EGL_CONTEXT_MINOR_VERSION_KHR, 2,
                EGL14.EGL_NONE
        };

        m_EglContext = EGL14.eglCreateContext(m_EglDisplay, configs[0], EGL14.EGL_NO_CONTEXT, contextAttributes, 0);

        int[] surfaceAttributes = { EGL14.EGL_NONE };
        m_EglSurface = EGL14.eglCreateWindowSurface(m_EglDisplay, configs[0], m_Surface, surfaceAttributes, 0);

        EGL14.eglMakeCurrent(m_EglDisplay, m_EglSurface, m_EglSurface, m_EglContext);
    }

    private void releaseEGL() {
        if (m_EglDisplay != EGL14.EGL_NO_DISPLAY) {
            EGL14.eglMakeCurrent(m_EglDisplay, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT);
            if (m_EglSurface != EGL14.EGL_NO_SURFACE) {
                EGL14.eglDestroySurface(m_EglDisplay, m_EglSurface);
            }
            if (m_EglContext != EGL14.EGL_NO_CONTEXT) {
                EGL14.eglDestroyContext(m_EglDisplay, m_EglContext);
            }
            EGL14.eglTerminate(m_EglDisplay);
        }

        m_EglDisplay = EGL14.EGL_NO_DISPLAY;
        m_EglContext = EGL14.EGL_NO_CONTEXT;
        m_EglSurface = EGL14.EGL_NO_SURFACE;
    }
}
