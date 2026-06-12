package com.crimedb.vision;

import com.crimedb.models.Criminal;
import com.crimedb.models.FaceMatchResult;
import com.crimedb.repositories.CriminalRepository;
import com.crimedb.services.AuditService;
import com.crimedb.utils.FileUtil;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FaceRecognitionService {
    private final CriminalRepository criminalRepository = new CriminalRepository();
    private final ImagePreprocessor preprocessor = new ImagePreprocessor();
    private final FaceDetectionUtil detectionUtil = new FaceDetectionUtil();
    private final AuditService auditService = new AuditService();

    public List<FaceMatchResult> match(Path suspectImage) throws Exception {
        String copiedPath = FileUtil.copyToFolder(suspectImage, FileUtil.SUSPECT_PHOTOS);
        double[] suspectVector = preprocessor.toFeatureVector(Path.of(copiedPath));
        List<FaceMatchResult> results = new ArrayList<>();
        for (Criminal criminal : criminalRepository.findAll()) {
            if (criminal.getPhotoPath() == null || criminal.getPhotoPath().isBlank()) {
                continue;
            }
            try {
                double[] candidateVector = preprocessor.toFeatureVector(Path.of(criminal.getPhotoPath()));
                double score = similarity(suspectVector, candidateVector);
                results.add(new FaceMatchResult(criminal, score, copiedPath, criminal.getPhotoPath()));
            } catch (Exception ignored) {
                // Missing demo photos should not prevent matching against other records.
            }
        }
        results.sort(Comparator.comparingDouble(FaceMatchResult::getConfidence).reversed());
        List<FaceMatchResult> top = results.stream().limit(3).toList();
        auditService.log("FACE_MATCH", "FACE_RECORD", "N/A", detectionUtil.modeLabel());
        return top;
    }

    public String modeLabel() {
        return detectionUtil.modeLabel();
    }

    private double similarity(double[] a, double[] b) {
        double mse = 0.0;
        for (int i = 0; i < a.length; i++) {
            double diff = a[i] - b[i];
            mse += diff * diff;
        }
        mse /= a.length;
        return Math.max(0.0, Math.min(100.0, (1.0 - Math.sqrt(mse)) * 100.0));
    }
}
