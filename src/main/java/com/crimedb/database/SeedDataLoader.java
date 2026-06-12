package com.crimedb.database;

import com.crimedb.models.*;
import com.crimedb.repositories.*;
import com.crimedb.security.PasswordHasher;
import com.crimedb.utils.FileUtil;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class SeedDataLoader {
    private SeedDataLoader() {
    }

    public static void seedIfEmpty() throws SQLException, IOException {
        UserRepository userRepository = new UserRepository();
        if (userRepository.count() > 0) {
            return;
        }
        int admin = seedUser(userRepository, "System Administrator", "admin", "Admin@123", "Admin");
        int admin2 = seedUser(userRepository, "Records Supervisor", "supervisor", "Admin@123", "Admin");
        int officer = seedUser(userRepository, "Officer Sara Malik", "officer", "Officer@123", "Officer");
        int officer2 = seedUser(userRepository, "Officer Hamza Tariq", "officer2", "Officer@123", "Officer");
        seedUser(userRepository, "Guest Viewer", "guest", "Guest@123", "Guest");
        seedUser(userRepository, "Officer Ayesha Noor", "officer3", "Officer@123", "Officer");
        seedUser(userRepository, "Officer Bilal Khan", "officer4", "Officer@123", "Officer");
        seedUser(userRepository, "Officer Nadia Shah", "officer5", "Officer@123", "Officer");

        CriminalRepository criminalRepository = new CriminalRepository();
        String[] names = {"Ali Khan", "Bilal Raza", "Danish Iqbal", "Farhan Qureshi", "Imran Shah", "Kamran Javed", "Noman Aziz", "Omar Siddiqui", "Sana Mir", "Zara Hussain"};
        String[] crimes = {"Robbery", "Fraud", "Cybercrime", "Burglary", "Assault", "Drug Trafficking", "Forgery", "Vandalism", "Extortion", "Illegal Weapons Possession"};
        String[] statuses = {"Wanted", "Arrested", "Under Investigation", "Convicted", "Released"};
        String[] risks = {"Critical", "High", "Medium", "High", "Low"};
        int[] criminalIds = new int[names.length];
        for (int i = 0; i < names.length; i++) {
            Criminal c = new Criminal();
            c.setFullName(names[i]);
            c.setAliasName("Subject-" + (100 + i));
            c.setGender(i >= 8 ? "Female" : "Male");
            c.setDateOfBirth(LocalDate.now().minusYears(24 + i * 2L));
            c.setNationality("Pakistani");
            c.setIdentityNumber("DEMO-" + (90000 + i));
            c.setHeight(165 + i);
            c.setWeight(62 + i * 3);
            c.setEyeColor(i % 2 == 0 ? "Brown" : "Black");
            c.setHairColor("Black");
            c.setIdentifyingMarks("Demo record only");
            c.setAddress("Block " + (i + 1) + ", Sample Town");
            c.setCity(i % 2 == 0 ? "Lahore" : "Karachi");
            c.setProvinceState(i % 2 == 0 ? "Punjab" : "Sindh");
            c.setStatus(statuses[i % statuses.length]);
            c.setRiskLevel(risks[i % risks.length]);
            c.setArrestStatus("Arrested".equals(c.getStatus()) ? "In Custody" : "Not in Custody");
            c.setReleaseStatus("Released".equals(c.getStatus()) ? "Released on bail" : "N/A");
            c.setPhotoPath(createDemoPortrait(names[i], i));
            c.setCreatedAt(LocalDateTime.now().minusDays(30 - i));
            c.setUpdatedAt(LocalDateTime.now().minusDays(i));
            criminalIds[i] = criminalRepository.save(c);
        }

        CrimeRepository crimeRepository = new CrimeRepository();
        for (int i = 0; i < 20; i++) {
            Crime crime = new Crime();
            crime.setCriminalId(criminalIds[i % criminalIds.length]);
            crime.setCrimeType(crimes[i % crimes.length]);
            crime.setCrimeCategory(i % 3 == 0 ? "Violent" : i % 3 == 1 ? "Financial" : "Property");
            crime.setDescription("Fake university demo case for " + crime.getCrimeType());
            crime.setLocation("Sector " + (10 + i));
            crime.setCity(i % 2 == 0 ? "Lahore" : "Karachi");
            crime.setDateCommitted(LocalDate.now().minusDays(90 - i));
            crime.setDateReported(LocalDate.now().minusDays(88 - i));
            crime.setSeverityLevel(i % 4 == 0 ? "Critical" : i % 4 == 1 ? "High" : i % 4 == 2 ? "Medium" : "Low");
            crime.setLegalSection("PPC Demo-" + (300 + i));
            crime.setCaseStatus(i % 5 == 0 ? "Closed" : i % 4 == 0 ? "Arrest Made" : "Under Investigation");
            crime.setInvestigatingOfficerId(i % 2 == 0 ? officer : officer2);
            crime.setEvidenceSummary("Demo documents and witness notes");
            crime.setCreatedAt(LocalDateTime.now().minusDays(80 - i));
            crime.setUpdatedAt(LocalDateTime.now().minusDays(i));
            crimeRepository.save(crime);
        }

        CaseRepository caseRepository = new CaseRepository();
        for (int i = 0; i < 10; i++) {
            CaseFile caseFile = new CaseFile();
            caseFile.setCaseNumber("CASE-2026-" + (1000 + i));
            caseFile.setTitle("Demo Investigation " + (i + 1));
            caseFile.setDescription("Seeded case file for viva and UI demonstration.");
            caseFile.setAssignedOfficerId(i % 2 == 0 ? officer : officer2);
            caseFile.setCriminalId(criminalIds[i]);
            caseFile.setCrimeId(i + 1);
            caseFile.setPriority(i % 4 == 0 ? "Critical" : i % 3 == 0 ? "High" : "Medium");
            caseFile.setStatus(i % 4 == 0 ? "Open" : i % 3 == 0 ? "Sent to Court" : "Under Investigation");
            caseFile.setOpenedDate(LocalDate.now().minusDays(40 - i));
            caseFile.setClosedDate(i % 4 == 0 ? null : LocalDate.now().minusDays(i));
            caseFile.setRemarks("Dummy case timeline ready for demo.");
            caseRepository.save(caseFile);
        }

        EvidenceRepository evidenceRepository = new EvidenceRepository();
        for (int i = 0; i < 15; i++) {
            Path demoEvidence = FileUtil.EVIDENCE.resolve("demo-evidence-" + (i + 1) + ".txt");
            Files.writeString(demoEvidence, "Fake educational evidence file " + (i + 1) + ". No real case data.");
            Evidence e = new Evidence();
            e.setCaseId((i % 10) + 1);
            e.setEvidenceType(i % 3 == 0 ? "Image" : i % 3 == 1 ? "Document" : "Digital Evidence");
            e.setDescription("Demo evidence record " + (i + 1));
            e.setFilePath(demoEvidence.toString());
            e.setCollectedBy(i % 2 == 0 ? officer : admin2);
            e.setCollectedDate(LocalDate.now().minusDays(20 - i));
            e.setChainOfCustodyNotes("Collected, sealed, and logged for educational demo.");
            evidenceRepository.save(e);
        }

        AuditRepository auditRepository = new AuditRepository();
        auditRepository.log(admin, "SEED_DATA", "SYSTEM", "0", "Initial fake demo data loaded.");
        auditRepository.log(officer, "ADD_CRIMINAL", "CRIMINAL", "1", "Seeded demonstration criminal records.");
    }

    private static int seedUser(UserRepository userRepository, String fullName, String username, String password, String role) throws SQLException {
        User user = new User();
        user.setFullName(fullName);
        user.setUsername(username);
        user.setPasswordHash(PasswordHasher.hash(password));
        user.setRole(role);
        user.setEmail(username + "@demo.local");
        user.setPhone("+92-300-0000000");
        user.setStatus("Active");
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    private static String createDemoPortrait(String name, int index) throws IOException {
        Path file = FileUtil.CRIMINAL_PHOTOS.resolve("demo_face_" + index + ".png");
        if (java.nio.file.Files.exists(file)) {
            return file.toString();
        }
        BufferedImage image = new BufferedImage(360, 360, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        Color bg = new Color(20 + index * 18 % 160, 50 + index * 25 % 120, 80 + index * 31 % 110);
        g.setColor(bg);
        g.fillRect(0, 0, 360, 360);
        g.setColor(new Color(230, 235, 245));
        g.fillOval(112, 70, 136, 156);
        g.setColor(new Color(40, 48, 64));
        g.fillOval(146, 125, 14, 14);
        g.fillOval(200, 125, 14, 14);
        g.drawArc(154, 150, 52, 36, 200, 140);
        g.setColor(new Color(35, 43, 60));
        g.fillRoundRect(86, 238, 188, 82, 30, 30);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 24));
        g.drawString(name.split(" ")[0], 120, 335);
        g.dispose();
        ImageIO.write(image, "png", file.toFile());
        return file.toString();
    }
}
