package com.crimedb.controllers;

import com.crimedb.models.*;
import com.crimedb.repositories.AuditRepository;
import com.crimedb.repositories.CrimeRepository;
import com.crimedb.repositories.CriminalRepository;
import com.crimedb.security.RolePermissionManager;
import com.crimedb.security.SessionManager;
import com.crimedb.services.*;
import com.crimedb.utils.AlertUtil;
import com.crimedb.utils.FileUtil;
import com.crimedb.vision.FaceRecognitionService;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.awt.Desktop;
import java.io.File;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

public class AppController {
    private final Stage stage;
    private final AuthService authService;
    private final User user;
    private final BorderPane view = new BorderPane();
    private final DashboardService dashboardService = new DashboardService();
    private final CriminalService criminalService = new CriminalService();
    private final CrimeService crimeService = new CrimeService();
    private final CaseService caseService = new CaseService();
    private final EvidenceService evidenceService = new EvidenceService();
    private final UserService userService = new UserService();
    private final ReportService reportService = new ReportService();
    private final FaceRecognitionService faceRecognitionService = new FaceRecognitionService();

    public AppController(Stage stage, AuthService authService, User user) {
        this.stage = stage;
        this.authService = authService;
        this.user = user;
        buildShell();
        showDashboard();
    }

    public Parent getView() {
        return view;
    }

    private void buildShell() {
        VBox sidebar = new VBox(10);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(240);
        Label title = new Label("CDMS");
        title.getStyleClass().add("sidebar-title");
        Label identity = new Label(user.getFullName() + "\n" + user.getRole());
        identity.getStyleClass().add("subtle");
        sidebar.getChildren().addAll(title, identity, spacer(8));
        nav(sidebar, "Dashboard", event -> showDashboard());
        nav(sidebar, "Criminal Records", event -> showCriminals());
        nav(sidebar, "Crime Records", event -> showCrimes());
        nav(sidebar, "Case Files", event -> showCases());
        nav(sidebar, "Evidence", event -> showEvidence());
        nav(sidebar, "Face Matching", event -> showFaceMatching());
        nav(sidebar, "Reports", event -> showReports());
        if ("Admin".equalsIgnoreCase(user.getRole())) {
            nav(sidebar, "User Management", event -> showUsers());
            nav(sidebar, "Audit Logs", event -> showAuditLogs());
        }
        nav(sidebar, "About", event -> showAbout());
        Region grow = new Region();
        VBox.setVgrow(grow, Priority.ALWAYS);
        Button logout = navButton("Logout");
        logout.setOnAction(event -> {
            authService.logout();
            LoginController login = new LoginController(stage);
            Scene scene = new Scene(login.getView(), 1180, 760);
            scene.getStylesheets().add(getClass().getResource("/css/app.css").toExternalForm());
            stage.setScene(scene);
        });
        sidebar.getChildren().addAll(grow, logout);
        view.setLeft(sidebar);
    }

    private void nav(VBox sidebar, String text, javafx.event.EventHandler<javafx.event.ActionEvent> action) {
        Button button = navButton(text);
        button.setOnAction(action);
        sidebar.getChildren().add(button);
    }

    private Button navButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("nav-button");
        button.setMaxWidth(Double.MAX_VALUE);
        return button;
    }

    private void showDashboard() {
        try {
            VBox page = page("Dashboard");
            HBox cards = new HBox(12);
            for (Map.Entry<String, Integer> entry : dashboardService.metrics().entrySet()) {
                cards.getChildren().add(metric(entry.getKey(), entry.getValue()));
            }
            HBox charts = new HBox(16);
            charts.getChildren().addAll(crimeBarChart(), statusPieChart());
            page.getChildren().addAll(cards, charts, recentRecords());
            view.setCenter(scroll(page));
        } catch (Exception ex) {
            AlertUtil.error("Dashboard error", ex.getMessage());
        }
    }

    private VBox metric(String label, int value) {
        VBox card = new VBox(6);
        card.getStyleClass().add("metric-card");
        card.setPrefWidth(145);
        Label val = new Label(String.valueOf(value));
        val.getStyleClass().add("metric-value");
        Label lab = new Label(label);
        lab.getStyleClass().add("metric-label");
        card.getChildren().addAll(val, lab);
        return card;
    }

    private BarChart<String, Number> crimeBarChart() throws SQLException {
        CategoryAxis x = new CategoryAxis();
        NumberAxis y = new NumberAxis();
        BarChart<String, Number> chart = new BarChart<>(x, y);
        chart.setTitle("Most Common Crime Types");
        chart.setLegendVisible(false);
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (String[] row : new CrimeRepository().crimeTypeCounts()) {
            series.getData().add(new XYChart.Data<>(row[0], Integer.parseInt(row[1])));
        }
        chart.getData().add(series);
        chart.setPrefHeight(300);
        chart.setPrefWidth(560);
        return chart;
    }

    private PieChart statusPieChart() throws SQLException {
        PieChart chart = new PieChart();
        chart.setTitle("Criminal Status");
        for (String[] row : new CriminalRepository().statusCounts()) {
            chart.getData().add(new PieChart.Data(row[0], Integer.parseInt(row[1])));
        }
        chart.setPrefHeight(300);
        chart.setPrefWidth(430);
        return chart;
    }

    private HBox recentRecords() throws SQLException {
        HBox box = new HBox(16);
        TableView<Criminal> criminals = criminalTable();
        criminals.setItems(FXCollections.observableArrayList(criminalService.search("", "", "", false).stream().limit(6).toList()));
        criminals.setPrefHeight(230);
        TableView<AuditLog> logs = auditTable();
        logs.setItems(FXCollections.observableArrayList(new AuditRepository().findRecent(8)));
        logs.setPrefHeight(230);
        box.getChildren().addAll(panel("Recently Added Criminals", criminals), panel("Recent Activity", logs));
        return box;
    }

    private void showCriminals() {
        TableView<Criminal> table = criminalTable();
        TextField search = new TextField();
        search.setPromptText("Search name, alias, city, ID");
        ComboBox<String> status = combo("", "Wanted", "Arrested", "Under Investigation", "Convicted", "Released", "Deceased", "Unknown");
        ComboBox<String> risk = combo("", "Low", "Medium", "High", "Critical");
        CheckBox archived = new CheckBox("Include archived");
        Button refresh = primary("Search");
        Button add = primary("Add");
        Button edit = secondary("Edit");
        Button archive = danger("Archive");
        Button profile = secondary("Profile");
        Button export = secondary("Export PDF");
        Runnable load = () -> {
            try {
                table.setItems(FXCollections.observableArrayList(criminalService.search(search.getText(), status.getValue(), risk.getValue(), archived.isSelected())));
            } catch (SQLException ex) {
                AlertUtil.error("Load failed", ex.getMessage());
            }
        };
        refresh.setOnAction(e -> load.run());
        add.setOnAction(e -> { ifWrite("CRIMINAL_WRITE", () -> { criminalDialog(null); load.run(); }); });
        edit.setOnAction(e -> { ifWrite("CRIMINAL_WRITE", () -> { selected(table).ifPresent(c -> { criminalDialog(c); load.run(); }); }); });
        archive.setOnAction(e -> { ifWrite("CRIMINAL_WRITE", () -> selected(table).ifPresent(c -> {
            try { criminalService.archive(c); load.run(); } catch (Exception ex) { AlertUtil.error("Archive failed", ex.getMessage()); }
        })); });
        profile.setOnAction(e -> selected(table).ifPresent(this::showCriminalProfile));
        export.setOnAction(e -> {
            try { AlertUtil.info("Report generated", "Saved to " + reportService.generatePdf("Criminal Report")); }
            catch (Exception ex) { AlertUtil.error("Report failed", ex.getMessage()); }
        });
        HBox tools = new HBox(8, search, status, risk, archived, refresh, add, edit, archive, profile, export);
        VBox page = page("Criminal Records");
        page.getChildren().addAll(tools, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        view.setCenter(page);
        load.run();
    }

    private TableView<Criminal> criminalTable() {
        TableView<Criminal> table = new TableView<>();
        table.getColumns().addAll(
            col("ID", c -> "CR-" + ((Criminal) c).getCriminalId()),
            col("Name", c -> ((Criminal) c).getFullName()),
            col("Alias", c -> ((Criminal) c).getAliasName()),
            col("City", c -> ((Criminal) c).getCity()),
            col("Status", c -> ((Criminal) c).getStatus()),
            col("Risk", c -> ((Criminal) c).getRiskLevel())
        );
        return table;
    }

    private void criminalDialog(Criminal existing) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add Criminal" : "Edit Criminal");
        GridPane grid = formGrid();
        TextField name = field(existing == null ? "" : existing.getFullName());
        TextField alias = field(existing == null ? "" : existing.getAliasName());
        TextField city = field(existing == null ? "" : existing.getCity());
        TextField identity = field(existing == null ? "" : existing.getIdentityNumber());
        DatePicker dob = new DatePicker(existing == null ? LocalDate.now().minusYears(30) : existing.getDateOfBirth());
        ComboBox<String> status = combo("Wanted", "Wanted", "Arrested", "Under Investigation", "Convicted", "Released", "Deceased", "Unknown");
        ComboBox<String> risk = combo("Medium", "Low", "Medium", "High", "Critical");
        TextField photo = field(existing == null ? "" : existing.getPhotoPath());
        Button choose = secondary("Choose Photo");
        choose.setOnAction(e -> {
            File file = chooser("Image files", "*.png", "*.jpg", "*.jpeg").showOpenDialog(stage);
            if (file != null) photo.setText(file.getAbsolutePath());
        });
        addRow(grid, 0, "Full name", name);
        addRow(grid, 1, "Alias", alias);
        addRow(grid, 2, "Date of birth", dob);
        addRow(grid, 3, "City", city);
        addRow(grid, 4, "Identity no.", identity);
        addRow(grid, 5, "Status", status);
        addRow(grid, 6, "Risk", risk);
        addRow(grid, 7, "Photo", new HBox(8, photo, choose));
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.showAndWait().filter(ButtonType.OK::equals).ifPresent(bt -> {
            try {
                Criminal c = existing == null ? new Criminal() : existing;
                c.setFullName(name.getText());
                c.setAliasName(alias.getText());
                c.setDateOfBirth(dob.getValue());
                c.setCity(city.getText());
                c.setIdentityNumber(identity.getText());
                c.setStatus(status.getValue());
                c.setRiskLevel(risk.getValue());
                c.setGender(c.getGender() == null ? "Unknown" : c.getGender());
                c.setNationality(c.getNationality() == null ? "Pakistani" : c.getNationality());
                c.setProvinceState(c.getProvinceState() == null ? "N/A" : c.getProvinceState());
                c.setAddress(c.getAddress() == null ? "N/A" : c.getAddress());
                c.setEyeColor(c.getEyeColor() == null ? "Brown" : c.getEyeColor());
                c.setHairColor(c.getHairColor() == null ? "Black" : c.getHairColor());
                c.setArrestStatus(c.getArrestStatus() == null ? "N/A" : c.getArrestStatus());
                c.setReleaseStatus(c.getReleaseStatus() == null ? "N/A" : c.getReleaseStatus());
                if (!photo.getText().isBlank() && !photo.getText().startsWith("uploads")) {
                    c.setPhotoPath(FileUtil.copyToFolder(Path.of(photo.getText()), FileUtil.CRIMINAL_PHOTOS));
                }
                criminalService.save(c);
            } catch (Exception ex) {
                AlertUtil.error("Save failed", ex.getMessage());
            }
        });
    }

    private void showCriminalProfile(Criminal criminal) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Criminal Profile");
        VBox box = new VBox(12);
        box.getStyleClass().add("panel");
        ImageView image = imageView(criminal.getPhotoPath(), 160, 160);
        Label title = new Label(criminal.getCriminalProfileSummary());
        title.getStyleClass().add("heading");
        TextArea details = new TextArea("ID: CR-" + criminal.getCriminalId() + "\nCity: " + criminal.getCity()
            + "\nIdentity: " + criminal.getIdentityNumber() + "\nAge: " + criminal.getAge()
            + "\nEducational fake record only.");
        details.setEditable(false);
        TableView<Crime> crimes = crimeTable();
        try {
            crimes.setItems(FXCollections.observableArrayList(crimeService.getRepository().findByCriminalId(criminal.getCriminalId())));
        } catch (SQLException ex) {
            AlertUtil.error("Profile load failed", ex.getMessage());
        }
        box.getChildren().addAll(image, title, details, new Label("Crime History"), crimes);
        dialog.getDialogPane().setContent(box);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private void showCrimes() {
        TableView<Crime> table = crimeTable();
        TextField search = new TextField();
        search.setPromptText("Search type, city, ID");
        ComboBox<String> status = combo("", "Open", "Under Investigation", "Arrest Made", "Sent to Court", "Convicted", "Closed");
        ComboBox<String> severity = combo("", "Low", "Medium", "High", "Critical");
        Button refresh = primary("Search");
        Button add = primary("Add");
        Button edit = secondary("Edit");
        Runnable load = () -> {
            try { table.setItems(FXCollections.observableArrayList(crimeService.search(search.getText(), status.getValue(), severity.getValue()))); }
            catch (Exception ex) { AlertUtil.error("Load failed", ex.getMessage()); }
        };
        refresh.setOnAction(e -> load.run());
        add.setOnAction(e -> ifWrite("CRIME_WRITE", () -> { crimeDialog(null); load.run(); }));
        edit.setOnAction(e -> ifWrite("CRIME_WRITE", () -> selected(table).ifPresent(c -> { crimeDialog(c); load.run(); })));
        VBox page = page("Crime Records");
        page.getChildren().addAll(new HBox(8, search, status, severity, refresh, add, edit), table);
        view.setCenter(page);
        load.run();
    }

    private TableView<Crime> crimeTable() {
        TableView<Crime> table = new TableView<>();
        table.getColumns().addAll(
            col("ID", c -> ((Crime) c).getCrimeId()),
            col("Criminal", c -> ((Crime) c).getCriminalId()),
            col("Type", c -> ((Crime) c).getCrimeType()),
            col("City", c -> ((Crime) c).getCity()),
            col("Severity", c -> ((Crime) c).getSeverityLevel()),
            col("Status", c -> ((Crime) c).getCaseStatus())
        );
        return table;
    }

    private void crimeDialog(Crime existing) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add Crime" : "Edit Crime");
        GridPane grid = formGrid();
        TextField criminalId = field(existing == null ? "1" : String.valueOf(existing.getCriminalId()));
        ComboBox<String> type = combo(existing == null ? "Theft" : existing.getCrimeType(), "Theft", "Burglary", "Robbery", "Assault", "Homicide", "Fraud", "Cybercrime", "Drug Trafficking", "Extortion", "Forgery", "Illegal Weapons Possession");
        TextField city = field(existing == null ? "" : existing.getCity());
        ComboBox<String> severity = combo(existing == null ? "Medium" : existing.getSeverityLevel(), "Low", "Medium", "High", "Critical");
        ComboBox<String> status = combo(existing == null ? "Under Investigation" : existing.getCaseStatus(), "Open", "Under Investigation", "Evidence Collection", "Arrest Made", "Sent to Court", "Convicted", "Closed");
        TextArea description = new TextArea(existing == null ? "" : existing.getDescription());
        addRow(grid, 0, "Criminal ID", criminalId);
        addRow(grid, 1, "Type", type);
        addRow(grid, 2, "City", city);
        addRow(grid, 3, "Severity", severity);
        addRow(grid, 4, "Case status", status);
        addRow(grid, 5, "Description", description);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.showAndWait().filter(ButtonType.OK::equals).ifPresent(bt -> {
            try {
                Crime c = existing == null ? new Crime() : existing;
                c.setCriminalId(Integer.parseInt(criminalId.getText()));
                c.setCrimeType(type.getValue());
                c.setCrimeCategory("General");
                c.setCity(city.getText());
                c.setLocation(city.getText());
                c.setSeverityLevel(severity.getValue());
                c.setCaseStatus(status.getValue());
                c.setDescription(description.getText());
                c.setDateCommitted(c.getDateCommitted() == null ? LocalDate.now() : c.getDateCommitted());
                c.setDateReported(c.getDateReported() == null ? LocalDate.now() : c.getDateReported());
                c.setInvestigatingOfficerId(user.getUserId());
                c.setLegalSection("Demo Section");
                c.setEvidenceSummary("Pending");
                crimeService.save(c);
            } catch (Exception ex) {
                AlertUtil.error("Save failed", ex.getMessage());
            }
        });
    }

    private void showCases() {
        TableView<CaseFile> table = new TableView<>();
        table.getColumns().addAll(col("ID", c -> ((CaseFile) c).getCaseId()), col("Number", c -> ((CaseFile) c).getCaseNumber()),
            col("Title", c -> ((CaseFile) c).getTitle()), col("Priority", c -> ((CaseFile) c).getPriority()), col("Status", c -> ((CaseFile) c).getStatus()));
        Runnable load = () -> { try { table.setItems(FXCollections.observableArrayList(caseService.findAll())); } catch (Exception ex) { AlertUtil.error("Load failed", ex.getMessage()); } };
        Button add = primary("Add Case");
        Button edit = secondary("Edit");
        add.setOnAction(e -> ifWrite("CASE_WRITE", () -> { caseDialog(null); load.run(); }));
        edit.setOnAction(e -> ifWrite("CASE_WRITE", () -> selected(table).ifPresent(c -> { caseDialog(c); load.run(); })));
        VBox page = page("Case Files");
        page.getChildren().addAll(new HBox(8, add, edit), table);
        view.setCenter(page);
        load.run();
    }

    private void caseDialog(CaseFile existing) {
        Dialog<ButtonType> dialog = new Dialog<>();
        GridPane grid = formGrid();
        TextField number = field(existing == null ? "CASE-2026-" + System.currentTimeMillis() % 10000 : existing.getCaseNumber());
        TextField title = field(existing == null ? "" : existing.getTitle());
        TextField criminalId = field(existing == null ? "1" : String.valueOf(existing.getCriminalId()));
        TextField crimeId = field(existing == null ? "1" : String.valueOf(existing.getCrimeId()));
        ComboBox<String> priority = combo(existing == null ? "Medium" : existing.getPriority(), "Low", "Medium", "High", "Critical");
        ComboBox<String> status = combo(existing == null ? "Open" : existing.getStatus(), "Open", "Under Investigation", "Sent to Court", "Closed", "Reopened");
        addRow(grid, 0, "Case number", number);
        addRow(grid, 1, "Title", title);
        addRow(grid, 2, "Criminal ID", criminalId);
        addRow(grid, 3, "Crime ID", crimeId);
        addRow(grid, 4, "Priority", priority);
        addRow(grid, 5, "Status", status);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.showAndWait().filter(ButtonType.OK::equals).ifPresent(bt -> {
            try {
                CaseFile c = existing == null ? new CaseFile() : existing;
                c.setCaseNumber(number.getText());
                c.setTitle(title.getText());
                c.setCriminalId(Integer.parseInt(criminalId.getText()));
                c.setCrimeId(Integer.parseInt(crimeId.getText()));
                c.setAssignedOfficerId(user.getUserId());
                c.setPriority(priority.getValue());
                c.setStatus(status.getValue());
                c.setOpenedDate(c.getOpenedDate() == null ? LocalDate.now() : c.getOpenedDate());
                c.setDescription("Managed through JavaFX case module.");
                c.setRemarks("Timeline updated.");
                caseService.save(c);
            } catch (Exception ex) {
                AlertUtil.error("Save failed", ex.getMessage());
            }
        });
    }

    private void showEvidence() {
        TableView<Evidence> table = new TableView<>();
        table.getColumns().addAll(col("ID", e -> ((Evidence) e).getEvidenceId()), col("Case", e -> ((Evidence) e).getCaseId()),
            col("Type", e -> ((Evidence) e).getEvidenceType()), col("Description", e -> ((Evidence) e).getDescription()), col("File", e -> ((Evidence) e).getFilePath()));
        Runnable load = () -> { try { table.setItems(FXCollections.observableArrayList(evidenceService.findAll())); } catch (Exception ex) { AlertUtil.error("Load failed", ex.getMessage()); } };
        Button add = primary("Upload Evidence");
        Button open = secondary("Open File");
        add.setOnAction(e -> ifWrite("EVIDENCE_WRITE", () -> { evidenceDialog(); load.run(); }));
        open.setOnAction(e -> selected(table).ifPresent(ev -> openPath(ev.getFilePath())));
        VBox page = page("Evidence Management");
        page.getChildren().addAll(new HBox(8, add, open), table);
        view.setCenter(page);
        load.run();
    }

    private void evidenceDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        GridPane grid = formGrid();
        TextField caseId = field("1");
        ComboBox<String> type = combo("Document", "Image", "Video", "Document", "Weapon", "Fingerprint", "Digital Evidence", "Witness Statement", "Medical Report", "Other");
        TextField desc = field("");
        TextField file = field("");
        Button choose = secondary("Choose");
        choose.setOnAction(e -> {
            File selected = chooser("All files", "*.*").showOpenDialog(stage);
            if (selected != null) file.setText(selected.getAbsolutePath());
        });
        addRow(grid, 0, "Case ID", caseId);
        addRow(grid, 1, "Type", type);
        addRow(grid, 2, "Description", desc);
        addRow(grid, 3, "File", new HBox(8, file, choose));
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.showAndWait().filter(ButtonType.OK::equals).ifPresent(bt -> {
            try {
                Evidence ev = new Evidence();
                ev.setCaseId(Integer.parseInt(caseId.getText()));
                ev.setEvidenceType(type.getValue());
                ev.setDescription(desc.getText());
                ev.setCollectedBy(user.getUserId());
                ev.setCollectedDate(LocalDate.now());
                ev.setChainOfCustodyNotes("Uploaded through evidence module.");
                evidenceService.save(ev, file.getText().isBlank() ? null : Path.of(file.getText()));
            } catch (Exception ex) {
                AlertUtil.error("Evidence upload failed", ex.getMessage());
            }
        });
    }

    private void showFaceMatching() {
        VBox page = page("Face Recognition / Educational Image Similarity");
        Label note = new Label(faceRecognitionService.modeLabel() + "\nThis screen shows possible similarity only, not confirmed legal identification.");
        note.getStyleClass().add("subtle");
        ImageView suspect = imageView(null, 220, 220);
        ImageView match = imageView(null, 220, 220);
        TableView<FaceMatchResult> table = new TableView<>();
        table.getColumns().addAll(col("Status", r -> ((FaceMatchResult) r).getStatus()),
            col("Criminal", r -> ((FaceMatchResult) r).getCriminal().getFullName()),
            col("Confidence", r -> String.format("%.1f%%", ((FaceMatchResult) r).getConfidence())));
        final Path[] selectedImage = new Path[1];
        Button upload = primary("Upload Suspect Image");
        Button run = secondary("Run Matching");
        upload.setOnAction(e -> {
            File file = chooser("Image files", "*.png", "*.jpg", "*.jpeg").showOpenDialog(stage);
            if (file != null) {
                selectedImage[0] = file.toPath();
                suspect.setImage(new Image(file.toURI().toString()));
            }
        });
        run.setOnAction(e -> ifWrite("FACE_MATCH", () -> {
            if (selectedImage[0] == null) {
                AlertUtil.error("Missing image", "Upload a suspect image first.");
                return;
            }
            try {
                List<FaceMatchResult> results = faceRecognitionService.match(selectedImage[0]);
                table.setItems(FXCollections.observableArrayList(results));
                if (!results.isEmpty()) {
                    match.setImage(new Image(Path.of(results.get(0).getMatchedImagePath()).toUri().toString()));
                    AlertUtil.info("Match complete", results.get(0).getStatus() + " - highest similarity " + String.format("%.1f%%", results.get(0).getConfidence()));
                }
            } catch (Exception ex) {
                AlertUtil.error("Matching failed", ex.getMessage());
            }
        }));
        page.getChildren().addAll(note, new HBox(18, panel("Uploaded Image", suspect), panel("Best Database Match", match)), new HBox(8, upload, run), table);
        view.setCenter(page);
    }

    private void showReports() {
        VBox page = page("Reports");
        ComboBox<String> type = combo("Criminal Report", "Criminal Report", "Crime Report", "Active Criminals Report", "Released Criminals Report", "Officer Activity Report", "System Audit Report");
        Button pdf = primary("Generate PDF");
        Button excel = secondary("Generate Excel");
        Button openPdf = secondary("Open PDF Folder");
        Button openExcel = secondary("Open Excel Folder");
        pdf.setOnAction(e -> {
            try { AlertUtil.info("PDF generated", reportService.generatePdf(type.getValue()).toString()); }
            catch (Exception ex) { AlertUtil.error("PDF failed", ex.getMessage()); }
        });
        excel.setOnAction(e -> {
            try { AlertUtil.info("Excel generated", reportService.generateExcel(type.getValue()).toString()); }
            catch (Exception ex) { AlertUtil.error("Excel failed", ex.getMessage()); }
        });
        openPdf.setOnAction(e -> openPath(FileUtil.PDF_REPORTS.toString()));
        openExcel.setOnAction(e -> openPath(FileUtil.EXCEL_REPORTS.toString()));
        page.getChildren().addAll(new HBox(8, type, pdf, excel, openPdf, openExcel), new Label("Reports are generated into the local reports folder with educational dummy data."));
        view.setCenter(page);
    }

    private void showUsers() {
        TableView<User> table = new TableView<>();
        table.getColumns().addAll(col("ID", u -> ((User) u).getUserId()), col("Name", u -> ((User) u).getFullName()),
            col("Username", u -> ((User) u).getUsername()), col("Role", u -> ((User) u).getRole()), col("Status", u -> ((User) u).getStatus()));
        Runnable load = () -> { try { table.setItems(FXCollections.observableArrayList(userService.findAll())); } catch (Exception ex) { AlertUtil.error("Load failed", ex.getMessage()); } };
        Button add = primary("Add User");
        Button disable = danger("Disable");
        Button enable = secondary("Enable");
        add.setOnAction(e -> { userDialog(); load.run(); });
        disable.setOnAction(e -> selected(table).ifPresent(u -> { try { userService.setStatus(u, "Disabled"); load.run(); } catch (Exception ex) { AlertUtil.error("Update failed", ex.getMessage()); } }));
        enable.setOnAction(e -> selected(table).ifPresent(u -> { try { userService.setStatus(u, "Active"); load.run(); } catch (Exception ex) { AlertUtil.error("Update failed", ex.getMessage()); } }));
        VBox page = page("User Management");
        page.getChildren().addAll(new HBox(8, add, disable, enable), table);
        view.setCenter(page);
        load.run();
    }

    private void userDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        GridPane grid = formGrid();
        TextField name = field("");
        TextField username = field("");
        PasswordField password = new PasswordField();
        ComboBox<String> role = combo("Officer", "Admin", "Officer", "Guest");
        TextField email = field("");
        addRow(grid, 0, "Full name", name);
        addRow(grid, 1, "Username", username);
        addRow(grid, 2, "Password", password);
        addRow(grid, 3, "Role", role);
        addRow(grid, 4, "Email", email);
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.showAndWait().filter(ButtonType.OK::equals).ifPresent(bt -> {
            try { userService.createUser(name.getText(), username.getText(), password.getText(), role.getValue(), email.getText()); }
            catch (Exception ex) { AlertUtil.error("User creation failed", ex.getMessage()); }
        });
    }

    private void showAuditLogs() {
        TableView<AuditLog> table = auditTable();
        try { table.setItems(FXCollections.observableArrayList(new AuditRepository().findRecent(200))); }
        catch (Exception ex) { AlertUtil.error("Audit load failed", ex.getMessage()); }
        VBox page = page("Audit Logs");
        page.getChildren().add(table);
        view.setCenter(page);
    }

    private TableView<AuditLog> auditTable() {
        TableView<AuditLog> table = new TableView<>();
        table.getColumns().addAll(col("Time", a -> ((AuditLog) a).getTimestamp()), col("User", a -> ((AuditLog) a).getUserId()),
            col("Action", a -> ((AuditLog) a).getAction()), col("Entity", a -> ((AuditLog) a).getEntityType()), col("Details", a -> ((AuditLog) a).getDetails()));
        return table;
    }

    private void showAbout() {
        VBox page = page("About");
        TextArea text = new TextArea("""
            Criminal Database Management System with Face Recognition

            This is an academic Java OOP project using fake/sample data only.
            Image matching is educational possible image similarity and must not be treated as confirmed identification.

            Architecture: JavaFX UI -> Controllers -> Services -> Repositories -> SQLite Database.
            """);
        text.setEditable(false);
        page.getChildren().add(text);
        view.setCenter(page);
    }

    private VBox page(String title) {
        VBox page = new VBox(14);
        page.setPadding(new Insets(18));
        Label heading = new Label(title);
        heading.getStyleClass().add("heading");
        page.getChildren().add(heading);
        return page;
    }

    private ScrollPane scroll(Parent content) {
        ScrollPane pane = new ScrollPane(content);
        pane.setFitToWidth(true);
        pane.setStyle("-fx-background: #0e1525; -fx-background-color: #0e1525;");
        return pane;
    }

    private VBox panel(String title, Node content) {
        VBox box = new VBox(8);
        box.getStyleClass().add("panel");
        Label label = new Label(title);
        label.getStyleClass().add("subtle");
        box.getChildren().addAll(label, content);
        return box;
    }

    private <T> Optional<T> selected(TableView<T> table) {
        T value = table.getSelectionModel().getSelectedItem();
        if (value == null) {
            AlertUtil.error("No selection", "Select a row first.");
            return Optional.empty();
        }
        return Optional.of(value);
    }

    private <T> TableColumn<T, String> col(String title, Function<T, Object> mapper) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setCellValueFactory(data -> new ReadOnlyStringWrapper(String.valueOf(mapper.apply(data.getValue()))));
        column.setPrefWidth(135);
        return column;
    }

    private ComboBox<String> combo(String selected, String... values) {
        ComboBox<String> combo = new ComboBox<>(FXCollections.observableArrayList(values));
        combo.setValue(selected);
        return combo;
    }

    private TextField field(String value) {
        TextField field = new TextField(value == null ? "" : value);
        field.setPrefWidth(240);
        return field;
    }

    private GridPane formGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(12));
        return grid;
    }

    private void addRow(GridPane grid, int row, String label, javafx.scene.Node input) {
        Label l = new Label(label);
        l.getStyleClass().add("subtle");
        grid.add(l, 0, row);
        grid.add(input, 1, row);
    }

    private Region spacer(double height) {
        Region region = new Region();
        region.setPrefHeight(height);
        return region;
    }

    private Button primary(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("primary-button");
        return button;
    }

    private Button secondary(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("secondary-button");
        return button;
    }

    private Button danger(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("danger-button");
        return button;
    }

    private void ifWrite(String permission, Runnable action) {
        if (!RolePermissionManager.canAccess(SessionManager.getCurrentUser(), permission)) {
            AlertUtil.error("Permission denied", "Your role cannot perform this action.");
            return;
        }
        action.run();
    }

    private FileChooser chooser(String description, String... patterns) {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(description, patterns));
        return chooser;
    }

    private ImageView imageView(String path, double width, double height) {
        ImageView view = new ImageView();
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setPreserveRatio(true);
        if (path != null && !path.isBlank() && Path.of(path).toFile().exists()) {
            view.setImage(new Image(Path.of(path).toUri().toString()));
        }
        return view;
    }

    private void openPath(String path) {
        try {
            Desktop.getDesktop().open(Path.of(path).toFile());
        } catch (Exception ex) {
            AlertUtil.error("Open failed", ex.getMessage());
        }
    }
}
