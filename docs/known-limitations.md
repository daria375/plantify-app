# Plantify — Known Limitations

## Purpose

This document describes the known limitations of the current Plantify MVP.

These limitations are documented and acknowledged but are not addressed in the current implementation scope. They may be reconsidered in future development iterations.

## 1. AI Diagnostic Accuracy

AI-generated plant diagnoses may be inaccurate, incomplete, or based on insufficient symptom information.

The application does not independently verify diagnoses against laboratory results or expert assessments.

Photo diagnosis may also be affected by image quality, lighting, camera angle, and visibility of plant symptoms. The AI may not always identify the correct plant problem from an image.

**Current decision:** AI results are provided as generated recommendations, not guaranteed conclusions. Improving diagnostic accuracy and adding independent verification are outside the current scope.

## 2. Image-Based Diagnosis Limitations

The application supports both text-based and photo-based plant diagnosis.

However, photo diagnosis has some limitations:

- Diagnosis quality depends on the clarity and quality of the uploaded image.
- Blurry, dark, or incomplete images may provide insufficient visual information.
- The AI may not correctly identify all visible plant symptoms.
- The application does not guarantee accurate plant species or disease identification from photographs.

**Current decision:** Photo diagnosis is implemented, but improving image recognition accuracy and adding more advanced visual analysis are outside the current scope.

## 3. Dependence on External AI Services

AI diagnostics require a working backend, internet connectivity, a valid Gemini API key, and availability of the external AI service.

If the backend or AI service is unavailable, the diagnostic feature may not return a result.

Failed diagnosis requests can be retained in local history and retried. However, retrying still requires backend connectivity and an available AI service.

**Current decision:** The application uses the existing backend and Gemini integration. Offline AI diagnosis and alternative AI providers are not currently implemented.

## 4. Basic Backend Health Check

The `/health` endpoint checks whether the backend responds to a health-check request. It does not necessarily verify that the Gemini API is reachable or that AI diagnostics can be completed successfully.

**Current decision:** A more comprehensive dependency health check is not included in the current implementation.

## 5. Local-Only Plant Catalog

Plant catalog data is stored on the user's device using local storage.

The catalog supports plant names, optional notes, and optional photographs. However, it is not synchronized with a remote server and is not automatically shared across devices.

**Current decision:** The catalog remains local. Cloud synchronization, user accounts, and multi-device access are outside the current MVP scope.

## 6. Catalog Data Recovery

Catalog information and photographs depend on the application's local storage.

Clearing application data or uninstalling the application may result in the loss of saved catalog entries and locally stored photographs.

The application does not currently provide cloud backup or a dedicated catalog export and import mechanism.

**Current decision:** Backup, recovery, and cross-device data transfer are not currently implemented.

## 7. Limited Plant Care Management

The catalog is intended for basic plant organization. It is not a complete plant care management system.

Although users can save photographs of their plants, the application does not currently provide:

- Watering reminders.
- Automatic care schedules.
- Plant growth history.
- Multiple-photo galleries for tracking plant development.
- Advanced plant care recommendations linked to individual catalog entries.

**Current decision:** The current implementation focuses on basic catalog operations and storing optional plant photographs. Additional care management features are outside the current scope.

## 8. Network Configuration

The Android application must be configured with a backend URL reachable from the selected emulator or physical device.

A URL that works on the development computer may not work on a physical device if it uses `localhost` or an inaccessible network address.

**Current decision:** Backend connectivity is configured for the development environment. Automatic environment detection and production deployment configuration are not currently implemented.

## 9. Limited Automated Test Coverage

Some application scenarios may require manual verification, particularly UI interactions, local catalog persistence, photo handling, and behavior when external services are unavailable.

The actual level of automated test coverage depends on the tests implemented in the repository.

**Current decision:** The project focuses on validating the current MVP functionality. Expanding automated test coverage is not part of the current implementation scope.

## Summary

The limitations listed above are known and documented. They define the current boundaries of the Plantify MVP and are intentionally left unresolved in this development iteration.

The application currently supports text-based and photo-based plant diagnosis, local diagnosis history, and a personal plant catalog with optional photographs.

Future development may focus on improving AI diagnostic accuracy, adding cloud synchronization, implementing advanced plant care management, and expanding automated test coverage.