package com.crimedb.vision;

public class FaceDetectionUtil {
    public boolean isNativeOpenCvAvailable() {
        try {
            Class.forName("org.opencv.core.Core");
            return true;
        } catch (ClassNotFoundException ex) {
            return false;
        }
    }

    public String modeLabel() {
        return isNativeOpenCvAvailable()
            ? "OpenCV classes detected; using OpenCV-ready preprocessing path."
            : "Native OpenCV not detected; using reliable educational fallback image similarity.";
    }
}
