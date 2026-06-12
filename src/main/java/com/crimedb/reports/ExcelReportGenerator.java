package com.crimedb.reports;

import com.crimedb.models.Crime;
import com.crimedb.models.Criminal;
import com.crimedb.utils.FileUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.nio.file.Path;
import java.util.List;

public class ExcelReportGenerator {
    public Path criminalReport(List<Criminal> criminals) throws Exception {
        Path path = FileUtil.EXCEL_REPORTS.resolve("criminal_report_" + FileUtil.timestamp() + ".xlsx");
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Criminals");
            Row header = sheet.createRow(0);
            String[] columns = {"ID", "Name", "Alias", "City", "Status", "Risk"};
            for (int i = 0; i < columns.length; i++) header.createCell(i).setCellValue(columns[i]);
            int rowIndex = 1;
            for (Criminal c : criminals) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(c.getCriminalId());
                row.createCell(1).setCellValue(c.getFullName());
                row.createCell(2).setCellValue(c.getAliasName());
                row.createCell(3).setCellValue(c.getCity());
                row.createCell(4).setCellValue(c.getStatus());
                row.createCell(5).setCellValue(c.getRiskLevel());
            }
            for (int i = 0; i < columns.length; i++) sheet.autoSizeColumn(i);
            try (FileOutputStream out = new FileOutputStream(path.toFile())) {
                workbook.write(out);
            }
        }
        return path;
    }

    public Path crimeReport(List<Crime> crimes) throws Exception {
        Path path = FileUtil.EXCEL_REPORTS.resolve("crime_report_" + FileUtil.timestamp() + ".xlsx");
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Crimes");
            Row header = sheet.createRow(0);
            String[] columns = {"ID", "Criminal ID", "Type", "City", "Severity", "Status"};
            for (int i = 0; i < columns.length; i++) header.createCell(i).setCellValue(columns[i]);
            int rowIndex = 1;
            for (Crime c : crimes) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(c.getCrimeId());
                row.createCell(1).setCellValue(c.getCriminalId());
                row.createCell(2).setCellValue(c.getCrimeType());
                row.createCell(3).setCellValue(c.getCity());
                row.createCell(4).setCellValue(c.getSeverityLevel());
                row.createCell(5).setCellValue(c.getCaseStatus());
            }
            for (int i = 0; i < columns.length; i++) sheet.autoSizeColumn(i);
            try (FileOutputStream out = new FileOutputStream(path.toFile())) {
                workbook.write(out);
            }
        }
        return path;
    }

    public Path tableReport(String reportTitle, String[] headers, List<String[]> rows) throws Exception {
        String safeTitle = reportTitle.toLowerCase().replaceAll("[^a-z0-9]+", "_");
        Path path = FileUtil.EXCEL_REPORTS.resolve(safeTitle + "_" + FileUtil.timestamp() + ".xlsx");
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(reportTitle.length() > 30 ? reportTitle.substring(0, 30) : reportTitle);
            Row header = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) header.createCell(i).setCellValue(headers[i]);
            int rowIndex = 1;
            for (String[] values : rows) {
                Row row = sheet.createRow(rowIndex++);
                for (int i = 0; i < values.length; i++) row.createCell(i).setCellValue(values[i] == null ? "" : values[i]);
            }
            for (int i = 0; i < headers.length; i++) sheet.autoSizeColumn(i);
            try (FileOutputStream out = new FileOutputStream(path.toFile())) {
                workbook.write(out);
            }
        }
        return path;
    }
}
