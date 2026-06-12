package com.crimedb.services;

import com.crimedb.reports.ExcelReportGenerator;
import com.crimedb.reports.PdfReportGenerator;
import com.crimedb.models.AuditLog;
import com.crimedb.models.Crime;
import com.crimedb.models.Criminal;
import com.crimedb.models.User;
import com.crimedb.repositories.AuditRepository;
import com.crimedb.repositories.CrimeRepository;
import com.crimedb.repositories.CriminalRepository;
import com.crimedb.repositories.UserRepository;
import com.crimedb.security.SessionManager;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ReportService {
    private final CriminalRepository criminalRepository = new CriminalRepository();
    private final CrimeRepository crimeRepository = new CrimeRepository();
    private final UserRepository userRepository = new UserRepository();
    private final AuditRepository auditRepository = new AuditRepository();
    private final PdfReportGenerator pdf = new PdfReportGenerator();
    private final ExcelReportGenerator excel = new ExcelReportGenerator();
    private final AuditService auditService = new AuditService();

    public Path generatePdf(String type) throws Exception {
        String by = SessionManager.getCurrentUser() == null ? "System" : SessionManager.getCurrentUser().getUsername();
        Path path;
        if ("Crime Report".equals(type)) {
            path = pdf.crimeReport(crimeRepository.findAll(), by);
        } else if ("Criminal Report".equals(type)) {
            path = pdf.criminalReport(criminalRepository.findAll(), by);
        } else {
            TableData data = tableData(type);
            path = pdf.tableReport(type, data.headers, data.rows, by);
        }
        auditService.log("GENERATE_REPORT", "REPORT", type, path.toString());
        return path;
    }

    public Path generateExcel(String type) throws Exception {
        Path path;
        if ("Crime Report".equals(type)) {
            path = excel.crimeReport(crimeRepository.findAll());
        } else if ("Criminal Report".equals(type)) {
            path = excel.criminalReport(criminalRepository.findAll());
        } else {
            TableData data = tableData(type);
            path = excel.tableReport(type, data.headers, data.rows);
        }
        auditService.log("GENERATE_REPORT", "REPORT", type, path.toString());
        return path;
    }

    private TableData tableData(String type) throws Exception {
        if ("Active Criminals Report".equals(type)) {
            List<String[]> rows = new ArrayList<>();
            for (Criminal c : criminalRepository.findAll()) {
                if (List.of("Wanted", "Arrested", "Under Investigation").contains(c.getStatus())
                    || List.of("High", "Critical").contains(c.getRiskLevel())) {
                    rows.add(new String[]{String.valueOf(c.getCriminalId()), c.getFullName(), c.getStatus(), c.getRiskLevel(), c.getCity()});
                }
            }
            return new TableData(new String[]{"ID", "Name", "Status", "Risk", "City"}, rows);
        }
        if ("Released Criminals Report".equals(type)) {
            List<String[]> rows = new ArrayList<>();
            for (Criminal c : criminalRepository.findAll()) {
                if ("Released".equalsIgnoreCase(c.getStatus())) {
                    rows.add(new String[]{String.valueOf(c.getCriminalId()), c.getFullName(), c.getReleaseStatus(), c.getCity()});
                }
            }
            return new TableData(new String[]{"ID", "Name", "Release Status", "City"}, rows);
        }
        if ("Officer Activity Report".equals(type)) {
            List<String[]> rows = new ArrayList<>();
            for (User u : userRepository.findAll()) {
                if ("Officer".equalsIgnoreCase(u.getRole())) {
                    int assigned = 0;
                    for (Crime c : crimeRepository.findAll()) {
                        if (c.getInvestigatingOfficerId() == u.getUserId()) assigned++;
                    }
                    rows.add(new String[]{String.valueOf(u.getUserId()), u.getFullName(), u.getUsername(), String.valueOf(assigned)});
                }
            }
            return new TableData(new String[]{"Officer ID", "Name", "Username", "Assigned Crimes"}, rows);
        }
        List<String[]> rows = new ArrayList<>();
        for (AuditLog log : auditRepository.findRecent(200)) {
            rows.add(new String[]{String.valueOf(log.getLogId()), String.valueOf(log.getUserId()), log.getAction(), log.getEntityType(), String.valueOf(log.getTimestamp()), log.getDetails()});
        }
        return new TableData(new String[]{"Log ID", "User", "Action", "Entity", "Time", "Details"}, rows);
    }

    private record TableData(String[] headers, List<String[]> rows) {}
}
