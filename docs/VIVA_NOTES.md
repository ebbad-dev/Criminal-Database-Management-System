# Viva Notes

## Project Goal

This project is a JavaFX desktop system for managing fake criminal records, crimes, cases, evidence, users, audit logs, reports, and educational image similarity matching.

## Architecture

Data flow:

```text
JavaFX UI -> Controller -> Service -> Repository/DAO -> SQLite Database
```

- Controller: handles button clicks and form values only.
- Service: validates input, applies business rules, logs audit actions.
- Repository: performs SQL operations with prepared statements.
- Database: stores persistent data in SQLite.

## Important Modules

- Authentication: `AuthService` verifies BCrypt hashes and starts a session.
- RBAC: `RolePermissionManager` checks whether Admin, Officer, or Guest can perform an action.
- Criminal management: `CriminalService` validates data and soft-archives records.
- Crime/case/evidence management: services save real database rows and upload files where needed.
- Reports: `ReportService` calls PDF and Excel generators and stores generated files.
- Audit: `AuditService` records important actions without crashing the user workflow if logging fails.
- Vision: `FaceRecognitionService` performs demo-grade possible image similarity matching.

## UML-Style Class Relationships

```text
User
  ^-- Admin
  ^-- Officer
  ^-- Guest

Criminal aggregates many Crime records.
CaseFile links one User officer, one Criminal, and one Crime.
Evidence belongs to one CaseFile.
AuditLog belongs to one User.

Controller composes Service.
Service composes Repository.
Repository depends on DatabaseConnection.
ReportService composes PdfReportGenerator and ExcelReportGenerator.
FaceRecognitionService composes CriminalRepository and ImagePreprocessor.
```

## OOP Concepts To Explain

- Encapsulation: private fields in models with getters and setters.
- Inheritance: Admin, Officer, Guest extend User.
- Polymorphism: subclasses can answer `hasPermission` differently.
- Abstraction: `CrudRepository<T>` defines common repository behavior.
- Composition: services own repositories to perform business operations.
- Aggregation: Criminal keeps a list of associated Crime objects.
- Exception handling: database/report/image failures are caught and shown as alerts.
- File handling: photos, suspect images, evidence, and reports are stored in folders.

## Demo Flow

1. Login as `admin / Admin@123`.
2. Show dashboard counts and charts.
3. Add a criminal, search it, edit it, and archive it.
4. Add a crime and link it to a criminal ID.
5. Add a case and evidence file.
6. Generate PDF and Excel reports.
7. Upload a demo face image and run possible image similarity matching.
8. Open audit logs to show actions were tracked.

## Ethical Explanation

The project intentionally uses fake records and generated demo images. The matching screen says “Possible Match” and confidence score only. It does not make real legal claims.
