# Architecture
# Plantify — System Architecture

## Mobile diagnosis component

## 1. Architecture Overview

Plantify is an Android mobile application with a client-server architecture for AI-powered plant diagnostics. It also provides a personal plant catalog and diagnosis history that operate locally on the user's device.

The system consists of three main parts:

1. **Android mobile application** — provides the user interface, collects plant information and photos, displays diagnostic results, manages diagnosis history, and manages the personal plant catalog.
2. **FastAPI backend** — receives diagnostic requests, validates input data, communicates with the AI service, and returns structured responses.
3. **Google Gemini API** — analyzes submitted plant symptoms or images and generates diagnostic information and care recommendations.

`MainActivity.kt` starts the Compose UI and provides the entry point for the mobile application.

`PlantModels.kt` contains Kotlin data models, including diagnosis request and response models and plant catalog models.

`PlantApiService.kt` defines the Retrofit communication with the backend.

The diagnosis flow sends plant information, symptoms, or an image to the FastAPI backend and displays the returned result or an error.

The plant catalog and diagnosis history are independent of the backend and use local device storage. Their local operations do not require an internet connection.

## Backend component

## 2. High-Level Architecture

`main.py` defines the FastAPI application, the `/health` endpoint, the diagnosis endpoints, and the Pydantic request and response models.

```text
                         USER
                           |
                           v
                +----------------------+
                | Android Application  |
                |   Kotlin / Compose   |
                +----------------------+
                           |
              +------------+-------------+
              |            |             |
              v            v             v
     +----------------+ +-------------+ +----------------+
     | Plant          | | Diagnosis   | | Personal Plant |
     | Diagnostics UI | | History     | | Catalog        |
     +----------------+ +-------------+ +----------------+
              |            |             |
              |            v             v
              |     +-----------------------------+
              |     | Local Device Storage        |
              |     | SharedPreferences / Gson    |
              |     | Private Image Files         |
              |     +-----------------------------+
              |
              v
     +----------------------+
     | FastAPI Backend      |
     | Input Validation     |
     | Diagnosis Processing |
     +----------------------+
              |
              v
     +----------------------+
     | Google Gemini API    |
     | AI Analysis          |
     +----------------------+
```

## AI component

The diagnostics flow communicates with the backend and the Gemini API. The catalog and history flows access local device storage independently.

The backend uses the Google Gen AI SDK to request structured JSON diagnoses from Gemini.

## Personal plant catalog

The catalog is implemented within the Android application. It allows users to maintain their own collection of plants without requiring backend communication.

Each catalog entry can contain a plant name, an optional note, and an optional photo.

## 3. Main Components

### 3.1. Android Mobile Application

The mobile application is implemented in Kotlin using Jetpack Compose.

Its responsibilities include:

- Displaying the application interface and navigation.
- Collecting plant names and symptom descriptions.
- Allowing users to select photos for image-based diagnosis.
- Validating input and image data before sending requests.
- Sending diagnostic requests to the backend.
- Displaying diagnostic results and handling loading or error states.
- Managing diagnosis history, including viewing details, deleting entries, and retrying failed requests.
- Allowing users to add, view, edit, and delete personal plant catalog entries.
- Managing optional catalog photos.
- Saving and retrieving history and catalog data locally.

The mobile application communicates with the backend through HTTP requests using Retrofit and OkHttp. Gson is used for JSON serialization and deserialization.

The main UI entry point is `MainActivity.kt`, which contains the relevant Compose screens and navigation.

### 3.2. Plant Diagnostics Flow

The diagnostics flow connects the mobile application to the backend.

Plantify supports two types of diagnosis:

**Text-based diagnosis**

1. The user enters a plant name and describes its symptoms.
2. The mobile application validates the input.
3. The application sends a request to the backend.
4. The backend validates the request data.
5. The backend sends the relevant information to the Gemini API.
6. The AI service generates a structured diagnostic response.
7. The backend returns the response to the mobile application.
8. The application displays the problem category, severity, and recommendations.

The backend exposes `POST /api/v1/diagnose` for text-based diagnosis.

**Photo-based diagnosis**

1. The user selects a plant photo and may optionally provide its name.
2. The mobile application validates the image format and size.
3. The application saves a local copy of the selected image.
4. The image and optional plant name are sent to the backend using a multipart/form-data request.
5. The backend processes the uploaded image and communicates with Gemini.
6. The AI service analyzes the image and generates a structured diagnosis.
7. The backend returns the response to the mobile application.
8. The application displays the result and saves the request in local diagnosis history.

The backend exposes `POST /api/v1/diagnose/image` for photo-based diagnosis.

### 3.3. Backend Service

The backend is implemented in Python using FastAPI.

Its responsibilities include:

- Exposing HTTP API endpoints.
- Validating incoming requests with Pydantic.
- Processing text-based and image-based diagnosis requests.
- Preparing requests for the Gemini API.
- Processing and validating AI-generated results.
- Returning structured JSON responses.
- Handling validation errors and AI service failures.

The backend exposes `GET /health` for a basic health check, `POST /api/v1/diagnose` for text-based diagnosis, and `POST /api/v1/diagnose/image` for photo-based diagnosis.

### 3.4. AI Service

The application uses the Google Gemini API through the `google-genai` SDK.

The AI component receives plant information, symptom descriptions, or uploaded images and generates a response containing:

- Diagnostic status.
- Problem category.
- Severity level.
- Care recommendations.

For photo diagnosis, the response also indicates whether the provided image contains sufficient visual information for analysis.

The backend uses structured output requirements to keep the response compatible with the application's data models.

The Gemini API key is configured through the backend's environment variables.

### 3.5. Personal Plant Catalog

The personal plant catalog is a local feature of the Android application.

Its responsibilities include:

- Adding plant entries.
- Displaying saved plants.
- Editing existing plant entries.
- Deleting plant entries.
- Adding, replacing, and removing optional plant photos.
- Persisting catalog data locally between application restarts.
- Displaying newer entries before older entries.

`PlantCatalogRepository.kt` manages local catalog persistence.

The catalog data model contains the plant information supported by the application, including the plant name, optional note, and optional photo path.

Catalog data is stored using `SharedPreferences` with JSON serialization through Gson.

Catalog photos are stored in the application's private file storage, separately from diagnosis photos. The catalog entries keep references to their locally stored photos.

The catalog does not require a dedicated backend endpoint and does not depend on the Gemini API.

## 4. Data Flows

### 4.1. Plant Diagnostics

```text
User
  |
  v
Android UI
  |
  v
Input Validation
  |
  v
Retrofit HTTP Request
  |
  v
FastAPI Backend
  |
  v
Request Validation
  |
  v
Gemini API
  |
  v
Structured AI Response
  |
  v
FastAPI Response
  |
  v
Android UI Displays Results
  |
  v
Local Diagnosis History
```

For photo-based diagnosis, the application sends the selected image using a multipart/form-data request instead of sending a text-only JSON request.

### 4.2. Plant Catalog

```text
User
  |
  v
Catalog UI
  |
  v
PlantCatalogRepository
  |
  +----------------------+
  |                      |
  v                      v
Catalog Data         Catalog Photo
  |                      |
  v                      v
SharedPreferences    Private File Storage
  |                      |
  +----------+-----------+
             |
             v
      Saved Catalog Entries
```

Catalog operations are handled locally and do not pass through the backend.

### 4.3. Diagnosis History

```text
User
  |
  v
Diagnosis UI
  |
  v
Diagnosis Request
  |
  v
Diagnosis History Repository
  |
  +--------------------------+
  |                          |
  v                          v
History Data             Diagnosis Photo
  |                          |
  v                          v
SharedPreferences        Private File Storage
  |                          |
  +------------+-------------+
               |
               v
        Saved History Entries
```

Diagnosis history stores requests, results, and their statuses. It supports viewing details, deleting entries, clearing history, and retrying failed requests.

For photo-based diagnosis, the locally saved image can be used for retry while its file remains available.

## 5. Communication and Data Contracts

The mobile application and backend communicate through HTTP.

JSON is used for text-based diagnosis requests and responses. Photo-based diagnosis uses multipart/form-data for image uploads.

The main diagnostic endpoints are:

- `POST /api/v1/diagnose` — text-based plant diagnosis.
- `POST /api/v1/diagnose/image` — photo-based plant diagnosis.

The text diagnosis request contains a plant name and a symptom description. The image diagnosis request contains an image and an optional plant name.

The responses contain structured diagnostic information, including status, category, severity, and recommendations. Photo diagnosis also includes the `needs_better_image` field.

The backend validates incoming data before processing diagnostic requests. The mobile application uses corresponding data models to serialize requests and deserialize responses.

The catalog and diagnosis history use local data storage and do not currently have server-side API contracts.

## 6. Configuration and Security Boundaries

The backend requires a Gemini API key configured through the `GEMINI_API_KEY` environment variable.

The mobile application must use a backend URL that is reachable from the selected Android emulator or physical device.

The Gemini API key must remain on the backend and must not be embedded in the Android application or committed to version control.

Catalog and diagnosis photos are stored in the application's private file storage. They are not uploaded to the backend unless the user submits a photo for diagnosis.

## 7. Architectural Boundaries

The current architecture separates three main responsibilities:

- **AI diagnostics:** depends on the mobile-to-backend connection and availability of the AI service.
- **Diagnosis history:** is stored locally on the Android device and manages previous diagnosis requests and results.
- **Personal plant catalog:** operates locally and manages the user's saved plants and optional photos.

The backend is responsible for diagnostics and AI integration. Local history and catalog management remain the responsibility of the Android application.

This separation allows the catalog and history to function independently of the backend and helps preserve the existing diagnostics API when local application features are developed or modified.