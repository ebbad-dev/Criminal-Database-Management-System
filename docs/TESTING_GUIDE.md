# Testing Guide

## Build Checks

```bash
mvn clean package
```

## First Launch

1. Run `mvn clean javafx:run`.
2. Confirm `data/criminal_database.db` is created.
3. Confirm upload and report folders are created.
4. Login with default accounts.

## Authentication

- Admin can access all sidebar modules.
- Officer can add/update criminals, crimes, cases, evidence, reports, and face matching.
- Guest can view read-only modules and receives permission denied alerts for write actions.
- Wrong passwords must show an error.

## CRUD

- Add a criminal and confirm it appears in the table.
- Edit the criminal and restart the app to confirm persistence.
- Archive the criminal and confirm it disappears unless “Include archived” is checked.
- Add a crime linked to a criminal ID.
- Add a case linked to criminal and crime IDs.
- Upload evidence and confirm the file path is stored.

## Reports

- Generate Criminal Report PDF.
- Generate Criminal Report Excel.
- Generate Crime Report PDF.
- Generate Crime Report Excel.
- Confirm files exist in `reports/pdf` and `reports/excel`.

## Face Matching

- Upload one of the seeded criminal images from `uploads/criminal_photos`.
- Run matching and confirm top 3 results appear.
- Upload a non-image file and confirm an error is shown.
- Confirm the UI uses “Possible Match” language.

## Audit Logs

- Login, add/edit/archive a record, generate a report, run face matching.
- Open Audit Logs as Admin and confirm actions are listed.
