package com.crimedb.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class FileUtil {
    public static final Path DATA = Path.of("data");
    public static final Path CRIMINAL_PHOTOS = Path.of("uploads", "criminal_photos");
    public static final Path SUSPECT_PHOTOS = Path.of("uploads", "suspect_photos");
    public static final Path EVIDENCE = Path.of("uploads", "evidence");
    public static final Path PDF_REPORTS = Path.of("reports", "pdf");
    public static final Path EXCEL_REPORTS = Path.of("reports", "excel");

    private FileUtil() {
    }

    public static void ensureApplicationFolders() throws IOException {
        for (Path path : new Path[]{DATA, CRIMINAL_PHOTOS, SUSPECT_PHOTOS, EVIDENCE, PDF_REPORTS, EXCEL_REPORTS, Path.of("docs"), Path.of("screenshots", "placeholder")}) {
            Files.createDirectories(path);
        }
    }

    public static String copyToFolder(Path source, Path destinationFolder) throws IOException {
        Files.createDirectories(destinationFolder);
        String safeName = timestamp() + "_" + source.getFileName().toString().replaceAll("[^a-zA-Z0-9._-]", "_");
        Path destination = destinationFolder.resolve(safeName);
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
        return destination.toString();
    }

    public static String timestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
    }
}
