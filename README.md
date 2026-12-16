# UOL Internship Tracker

Lab Task 04 - Firebase Realtime Database CRUD
Mobile Application Development (CS02310), Fall 2026, Section S

Faseeh ur Rehman - SAP ID 70147860

## What the app does

Each student signs in with their own account and keeps a private list of
internship applications under `users/<uid>/applications` in the Firebase
Realtime Database. The list updates by itself, an application can be edited
when its status changes, and a deleted application can be restored with UNDO.

## Running it

1. Create a Firebase project and add an Android app with the package name
   `com.uol.internshiptracker`.
2. Enable the **Email/Password** provider under Authentication.
3. Create a **Realtime Database**.
4. Publish the rules in `database.rules.json`.
5. Download `google-services.json` into `app/`. It is listed in `.gitignore`
   and is deliberately not in this repository.
6. Open the project in Android Studio and run it.

## Building the APK without Android Studio

`.github/workflows/build-apk.yml` builds a debug APK on every push.

1. In the GitHub repo, open **Settings > Secrets and variables > Actions**
   and add a repository secret named `GOOGLE_SERVICES_JSON` whose value is
   the entire contents of `google-services.json`.
2. Push to the repo. The workflow runs automatically.
3. Open the **Actions** tab, click the run, and download the
   **UOL-InternshipTracker-apk** artifact from the Artifacts section.
4. Unzip it and install `app-debug.apk` on an Android phone.

## Where each requirement lives

| Requirement | File |
|---|---|
| Register, login, validation, remembered email | `LoginActivity.java` |
| Model class | `InternshipApplication.java` |
| Create (`push()` + `setValue()`) and Update (`updateChildren()`) | `AddEditActivity.java` |
| Read (`addValueEventListener()`), Delete (`removeValue()`), UNDO, Logout | `MainActivity.java` |
| Card adapter, click and long-click listeners | `ApplicationAdapter.java` |
| Card layout | `res/layout/item_application.xml` |
| Per-user security rules | `database.rules.json` |
