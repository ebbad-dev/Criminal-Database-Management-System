package com.crimedb.models;

public class FaceMatchResult {
    private final Criminal criminal;
    private final double confidence;
    private final String uploadedImagePath;
    private final String matchedImagePath;

    public FaceMatchResult(Criminal criminal, double confidence, String uploadedImagePath, String matchedImagePath) {
        this.criminal = criminal;
        this.confidence = confidence;
        this.uploadedImagePath = uploadedImagePath;
        this.matchedImagePath = matchedImagePath;
    }

    public Criminal getCriminal() { return criminal; }
    public double getConfidence() { return confidence; }
    public String getUploadedImagePath() { return uploadedImagePath; }
    public String getMatchedImagePath() { return matchedImagePath; }
    public String getStatus() { return confidence >= 75 ? "Possible Match Found" : "No Strong Match Found"; }
}
