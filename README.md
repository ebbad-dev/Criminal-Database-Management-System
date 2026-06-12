# Criminal Database Management System with Face Recognition

An enterprise-style Java OOP desktop project built with JavaFX, SQLite, repositories/DAO classes, BCrypt authentication, reports, audit logs, seeded fake records, and educational image similarity matching.

> Academic disclaimer: all records and images are fake demo data. The face feature reports only possible image similarity and must not be treated as confirmed legal or biometric identification.

## Features

- Secure login with BCrypt password hashing.
- Role-based access for Admin, Officer, and Guest.
- Dashboard with live SQLite counts, charts, recent records, and activity logs.
- Criminal CRUD with search, filters, profile view, photo upload, and soft archive.
- Crime, case, evidence, user, report, and audit modules.
- Evidence file upload into `uploads/evidence`.
- PDF and Excel generation into `reports/pdf` and `reports/excel`.
- Educational top-3 image matching with confidence percentages.
- Fake seed data on first launch for meaningful demos.

## Tech Stack

- Java 17
- JavaFX
- Maven
- SQLite
- BCrypt
- Apache POI for Excel
- OpenPDF for PDF
- Optional native OpenCV-ready detection hook with reliable fallback image similarity

## Default Logins

| Role | Username | Password |
| --- | --- | --- |
| Admin | `admin` | `Admin@123` |
| Officer | `officer` | `Officer@123` |
| Guest | `guest` | `Guest@123` |

Passwords are stored as BCrypt hashes in SQLite, never as plain text.

## Run From Terminal

```bash
mvn clean javafx:run
```

On this machine, a portable JDK and Maven were installed under `C:\tmp\cdms-tools`. You can run without changing global Windows PATH:

```powershell
.\run.ps1
```

To package/compile:

```bash
mvn clean package
```

Portable build command:

```powershell
.\build.ps1
```

## VS Code Setup

1. Install JDK 17.
2. Install Maven.
3. Install the VS Code Extension Pack for Java.
4. Open this folder.
5. Run `mvn clean javafx:run` in the integrated terminal.

## IntelliJ IDEA Setup

1. Open the folder as a Maven project.
2. Use Project SDK 17.
3. Let IntelliJ import Maven dependencies.
4. Run the Maven goal `javafx:run`, or create a Maven run configuration with `clean javafx:run`.

## Folder Structure

```text
src/main/java/com/crimedb
  controllers/   JavaFX UI event handling
  database/      SQLite connection, schema, seed data
  models/        Encapsulated OOP domain classes
  repositories/  DAO layer using prepared statements
  services/      Business logic and validation
  security/      BCrypt, session, permissions
  reports/       PDF and Excel generators
  vision/        Educational image similarity matching
  utils/         File, alert, and validation helpers
uploads/         Runtime evidence, criminal, and suspect files
reports/         Generated PDF and Excel files
docs/            Viva and testing notes
```

## Database / ERD Explanation

- `users` owns login accounts and roles.
- `criminals` stores criminal profile data and uses `archived` for soft delete.
- `crimes` references `criminals` and the investigating `users` officer.
- `case_files` references assigned officer, criminal, and crime.
- `evidence` references `case_files` and the user who collected it.
- `arrest_records` and `release_records` reference criminals and responsible users.
- `audit_logs` references users and stores important system actions.
- `face_records` can connect stored image features to criminals.
- `report_history` can store generated report metadata.

Relationship summary:

```text
User 1..* CaseFile
User 1..* AuditLog
Criminal 1..* Crime
Criminal 1..* CaseFile
CaseFile 1..* Evidence
Criminal 1..* ArrestRecord
Criminal 1..* ReleaseRecord
Criminal 1..* FaceRecord
```

## OOP Concepts Used

- Encapsulation: model fields are private and accessed with getters/setters.
- Inheritance: `Admin`, `Officer`, and `Guest` extend `User`.
- Polymorphism: each user subtype can override permission behavior.
- Abstraction: repositories expose persistence operations behind interfaces.
- Composition: services compose repositories and audit services.
- Aggregation: a `Criminal` can aggregate many `Crime` objects.
- Exception handling: UI catches service/database/report/image errors and shows alerts.
- File handling: uploaded evidence/photos and generated reports are stored locally.

## Face Matching Explanation

The app uses an educational image-similarity pipeline:

1. Upload a suspect image.
2. Copy it into `uploads/suspect_photos`.
3. Convert the image to a normalized grayscale feature vector.
4. Compare it with stored criminal demo photos.
5. Show top 3 possible matches with confidence percentages.

If native OpenCV classes are available, the service detects that environment and reports it. The fallback matcher remains active so the project stays runnable on evaluator machines without OpenCV setup.

## Troubleshooting

- JavaFX not found: run through Maven using `mvn javafx:run` so JavaFX dependencies and module path are configured.
- Maven cannot download dependencies: check internet access, proxy settings, or Maven local repository.
- SQLite database issues: delete the `data/` folder and restart to recreate schema and seed data.
- Login does not work: delete `data/` and restart so default BCrypt-hashed demo accounts are reseeded.
- OpenCV native setup fails: the app still runs with fallback educational image similarity.
- Reports not visible: check `reports/pdf` and `reports/excel`; the app creates folders automatically.

## Future Improvements

- Add full FXML separation.
- Add database backup import/export.
- Add richer case timeline visualization.
- Add native OpenCV Haar cascade face detection when the environment is configured.
