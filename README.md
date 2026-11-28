# Plantify 🌿

Plantify is an eco-friendly Android application designed to help users take care of their indoor plants. It combines AI-powered plant diagnostics with a personal plant catalog and local diagnosis history.

The application supports two diagnosis modes: text-based diagnosis using plant symptoms and image-based diagnosis using a selected plant photo.

## Lab 5 — Architecture Refactoring

**Selected variant:** B — FastAPI Backend Architecture.

**Selected scenario:** AI-powered plant diagnosis.

The backend was refactored to separate API handling, application logic, domain models and interfaces, and external AI provider integration.

The refactoring introduces an `AIProvider` interface with `GeminiProvider` and `MockProvider` implementations, dependency injection, centralized configuration, and automated tests.

## Initial Architecture Problems

Before refactoring, the backend had the following architectural issues:

1. **Mixed responsibilities:** `main.py` handled HTTP requests, constructed AI prompts, called the Gemini SDK, processed AI responses, and handled provider errors. This made the endpoint responsible for several different tasks.

2. **Direct dependency on the external AI SDK:** the application logic was tightly coupled to Google Gemini, making it difficult to replace the AI provider or test the scenario without external API calls.

3. **Scattered configuration and limited testability:** AI configuration and provider initialization were located alongside application logic. There was no separate provider interface or interchangeable mock implementation.

The refactoring addressed these issues by introducing separate API, service, domain, infrastructure, and configuration components.

## 🚀 Key Features

- **Text-based AI Plant Diagnostics:** Describe plant symptoms in natural language and receive an AI-generated analysis, including a problem category, severity level, and recommendations.
- **Photo-based AI Plant Diagnostics:** Select a plant photo and receive an AI-generated analysis of visible symptoms. A plant name can also be provided optionally.
- **Image Validation:** Validate supported image formats and file size before processing.
- **Diagnosis History:** Save diagnosis requests for later, review previous results, inspect entry details, retry failed requests, delete individual entries, and clear the history.
- **Diagnosis Status Tracking:** Track requests using `pending`, `sending`, `ready`, and `error` statuses.
- **Personal Plant Catalog:** Add, view, edit, and remove plant entries. Each entry can contain a plant name, an optional note, and an optional photo.
- **Local Data Persistence:** Catalog data and diagnosis history are stored locally on the device and remain available after restarting the application.
- **Photo Storage:** Catalog photos and diagnosis photos are stored separately in the application's private file storage.
- **Newest Entries First:** Newly added plants appear above older catalog entries.
- **Client-Server Architecture:** The mobile application communicates with a FastAPI backend for AI diagnostics.
- **Input Validation and Error Handling:** Validate user input and handle backend and AI service errors.

## 🛠 Tech Stack

### Mobile Client (`plantify-mobile`)

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **Networking:** Retrofit 2, OkHttp
- **JSON Parsing:** Gson
- **Local Data Storage:** SharedPreferences for catalog and diagnosis history
- **Photo Storage:** Android application-private file storage

### Backend Service (`plantify-backend`)

- **Language:** Python 3.10+
- **Framework:** FastAPI
- **Server:** Uvicorn
- **Data Validation:** Pydantic
- **AI Integration:** Google Gemini API using the `google-genai` SDK
- **Configuration:** `python-dotenv`

## 📂 Project Structure

```text
plantify-app/
├── plantify-backend/
│   ├── main.py
│   ├── requirements.txt
│   ├── .env
│   ├── .env.example
│   ├── .gitignore
│   ├── core/
│   │   └── config.py
│   ├── api/
│   │   ├── routes.py
│   │   └── dependencies.py
│   ├── schemas/
│   │   └── diagnosis.py
│   ├── domain/
│   │   ├── models.py
│   │   ├── interfaces.py
│   │   └── errors.py
│   ├── services/
│   │   └── diagnosis_service.py
│   ├── infrastructure/
│   │   └── providers/
│   │       ├── gemini_provider.py
│   │       └── mock_provider.py
│   └── tests/
│       └── test_diagnosis.py
│
└── plantify-mobile/
    ├── gradlew
    ├── gradlew.bat
    └── app/
        └── src/main/java/com/example/plantify/
            ├── MainActivity.kt
            ├── PlantDiagnosisScreen.kt
            ├── PlantApiService.kt
            ├── PlantModels.kt
            ├── PlantDiagnosisHistoryRepository.kt
            └── PlantCatalogRepository.kt
```

*Note: The mobile file list is representative. Adjust it to match the actual files in your project.*

## ⚙️ How to Run Locally

### 1. Backend Setup

Requirements:

- Python 3.10 or later.
- Internet connection for requests to the Google Gemini service.
- A valid Google Gemini API key.

Open a terminal and navigate to the backend directory:

```bash
cd plantify-backend
```

Create and activate a virtual environment (recommended):

```powershell
python -m venv .venv
.venv\Scripts\activate
```

Install the required Python dependencies:

```bash
pip install -r requirements.txt
```

Create a `.env` file in the `plantify-backend` directory and add your Google Gemini API key:

```env
GEMINI_API_KEY=your_gemini_api_key_here
GEMINI_MODEL=gemini-3.5-flash-lite
GEMINI_TIMEOUT_MS=30000
```

Replace the placeholder with your own API key. Do not share or commit the real key.

The backend uses centralized configuration in `core/config.py`.

- `GEMINI_API_KEY` — Google Gemini API key.
- `GEMINI_MODEL` — model used for AI diagnosis.
- `GEMINI_TIMEOUT_MS` — timeout for Gemini API requests in milliseconds.

The `.env` file contains local configuration and must not be committed to version control. Use `.env.example` as a template.

Start the backend server:

```bash
uvicorn main:app --reload --host 0.0.0.0 --port 8000
```

The backend should now be accessible at:

- **API base URL:** `http://localhost:8000`
- **Swagger UI:** `http://localhost:8000/docs`
- **Health check:** `http://localhost:8000/health`

Keep the backend terminal running while using AI diagnostics in the mobile application.

### 2. Mobile App Setup

Requirements:

- Android Studio.
- Android SDK required by the project.
- A compatible Android emulator or physical Android device.
- JDK version compatible with the project's Gradle configuration.

1. Open the `plantify-mobile` project in Android Studio.
2. Wait for Gradle synchronization to finish.
3. Open `PlantApiService.kt` and check the configured `BASE_URL`.
4. Set the URL to an address accessible from your Android device or emulator.
5. Run the application on the selected device.

**Important:** `localhost` refers to the device itself when used by an Android application.

For a physical Android device, use your computer's local network IP address, for example:

```text
http://192.168.0.107:8000/
```

Replace the example address with your computer's actual IP address. The phone and computer generally need to be connected to the same Wi-Fi network, and the firewall must allow the connection.

For the standard Android Emulator, the host computer can usually be accessed through:

```text
http://10.0.2.2:8000/
```

Make sure the backend is running and the configured address matches the selected device.

The plant catalog and diagnosis history are stored locally and do not require the backend to be running. AI diagnostics require the backend and a valid Gemini API configuration.

## 🌱 Plant Catalog

The personal plant catalog allows users to organize information about their plants.

- Add plants with a required name.
- View saved plant profiles.
- Add an optional text note.
- Attach an optional photo to a plant.
- Replace or remove a saved plant photo.
- Edit existing plant information.
- Delete selected plants.
- Display newly added plants above older entries.
- Keep catalog data locally on the device between application restarts.

Catalog data is stored using `SharedPreferences` and Gson JSON serialization. Plant photos are stored separately in the application's private `catalog_photos` directory.

The catalog does not require a separate backend endpoint. Its data is not automatically synchronized between devices or uploaded to a server.

Uninstalling the application or clearing its data may remove the saved catalog and photos.

## 🕘 Diagnosis History

Plantify stores diagnosis requests and their results locally on the Android device.

The diagnosis history supports:

- Saving a request before sending it to the backend.
- Tracking request status: `pending`, `sending`, `ready`, or `error`.
- Viewing previous diagnosis entries and their details.
- Retrying failed requests without creating duplicate history entries.
- Deleting individual entries.
- Clearing all entries after confirmation.
- Recovering requests interrupted during processing.
- Retrying photo diagnosis requests while their saved image files remain available.

History data is stored using `SharedPreferences` and Gson JSON serialization. Diagnosis photos are stored separately in the application's private `diagnosis_photos` directory.

Saved entries persist between application launches, but clearing application data or uninstalling the app may remove them.

Browsing and managing saved entries does not require the backend to be running. Sending or retrying a diagnosis requires the backend and a valid Gemini API configuration.

The history is local and does not require additional backend endpoints or changes to the existing diagnosis API contract.

## 📌 API Endpoints

### 1. System Health Check

**Method:** `GET`

**Endpoint:** `/health`

Example response:

```json
{
  "status": "ok"
}
```

This endpoint checks whether the backend is responding. It does not necessarily verify that the Gemini API is available.

### 2. Text-based AI Plant Diagnostics

**Method:** `POST`

**Endpoint:** `/api/v1/diagnose`

Example request:

```json
{
  "plant_name": "Monstera",
  "symptoms": "yellow leaves and brown spots"
}
```

Example response:

```json
{
  "status": "success",
  "category": "Chlorosis due to overwatering",
  "severity": "Medium",
  "recommendations": [
    "Check soil moisture and reduce watering frequency.",
    "Ensure the pot has proper drainage holes.",
    "Apply a balanced fertilizer for foliage plants."
  ]
}
```

The response above is an example. Actual diagnostic results depend on the submitted information and the AI service.

### 3. Photo-based AI Plant Diagnostics

**Method:** `POST`

**Endpoint:** `/api/v1/diagnose/image`

The endpoint accepts a multipart request containing:

- `image` — required plant image.
- `plant_name` — optional plant name.

Supported image formats:

- JPEG
- PNG
- WEBP

Maximum image size: **5 MB**.

The backend validates the uploaded file and sends the image for AI analysis.

The response includes the diagnostic category, severity, recommendations, and a `needs_better_image` field indicating whether the image provides sufficient visual information for the diagnosis.

### Error Handling

The backend uses HTTP error responses for invalid requests and service failures. Depending on the error, the client may receive responses such as:

- `400 Bad Request` — invalid input or image detected by application logic.
- `422 Unprocessable Entity` — request validation failed.
- `502 Bad Gateway` — an upstream AI request failed.
- `503 Service Unavailable` — the AI service is unavailable.

Refer to the backend implementation and Swagger UI for the exact response details.

## 🧪 Testing and Verification

Testing should cover both the existing functionality and the newly integrated features.

### Functional Testing

Perform 8–10 functional checks on the final application build. The checks should cover the following areas:

- Successful text-based diagnosis.
- Successful photo-based diagnosis.
- Empty or invalid input validation.
- Behavior when the network or backend is unavailable.
- Controlled handling of AI service failures.
- Repeated submission and prevention of unintended duplicate operations.
- Application behavior after moving to the background and returning.
- Handling of an image that does not provide sufficient information.
- Retrying a failed diagnosis without restarting the application.
- APK installation and startup using the instructions in this README.

Also verify that catalog and history operations remain available when the backend is unavailable.

For every executed check, record its ID, preconditions, steps, expected result, actual result, status, and evidence such as a screenshot, video fragment, or log without secrets.

### AI Verification

Use a control set containing at least 10 examples:

- 6 typical examples.
- 2 boundary examples.
- 2 invalid examples.

Repeat at least 5 examples from the previously implemented diagnosis functionality.

For each example, record the input, expected result or acceptance criterion, actual result, processing time, and conclusion. Identify the Gemini model and relevant configuration parameters used during testing.

AI responses may vary between requests. The results should be evaluated against the selected acceptance criteria rather than treated as guaranteed diagnoses.

### Backend Automated Tests

From the `plantify-backend` directory, activate the virtual environment and run:

```powershell
pytest -v
```

The backend tests use mock provider implementations and FastAPI dependency overrides. They verify the implemented endpoint behavior without requiring real Gemini API calls for mocked scenarios.

Record which tests were actually executed and their results. Do not treat mock-provider tests as proof that a real Gemini request works.

### Final Verification

Before submitting the project:

- Run the backend automated tests.
- Build the Android application.
- Verify the main diagnosis scenario using the real Gemini service.
- Verify controlled error handling and recovery.
- Test the final APK installation.
- Record the device or emulator, Android version, and final commit corresponding to the tested build.

See `docs/testing.md` and `docs/control-examples.md` for additional test scenarios and expected behavior. Record actual execution results in the Lab 7 test report.

## 🔒 Security

- Store the Gemini API key in the backend's local `.env` file.
- Exclude `.env` from version control using `.gitignore`.
- Never commit real API keys, passwords, or other secrets.
- Keep error handling appropriate for users; avoid exposing sensitive configuration or unnecessary internal details.
- The Android application requires network access to communicate with the backend.
- Do not embed the Gemini API key in the Android application or APK.
- Catalog and diagnosis photos are stored in separate application-private directories.

**Important:** A `.gitignore` rule does not automatically remove a secret that has already been committed. Check Git tracking status before pushing changes to a remote repository.

## 📦 APK Build and Installation

The project can be built as an Android APK for local installation and demonstration.

### Build a Debug APK

Open a terminal in the `plantify-mobile` directory and run:

```powershell
.\gradlew.bat assembleDebug
```

After a successful build, the APK is normally generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Install the APK

You can transfer the APK to a physical Android device and install it, or use ADB:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" install -r "app/build/outputs/apk/debug/app-debug.apk"
```

The debug APK is intended for educational and demonstration purposes.

Before the final demonstration, verify that the APK installs and starts successfully. Record the Git commit corresponding to the APK so that the submitted build can be associated with the final source code.

## 🎓 Lab 6 — Photo-based Plant Diagnosis (Variant A)

The original text diagnosis remains available. A second input mode lets the user select a plant photo and ask Gemini to analyze visible symptoms.

### New behavior

- Select a photo from the Android system picker; no camera permission is required.
- Optional plant name, image preview, and local copy stored privately in the app.
- JPEG, PNG, and WEBP supported; maximum upload size is 5 MB.
- New backend route: `POST /api/v1/diagnose/image` (multipart).
- The API verifies file size, MIME type, image contents, and actual format.
- The model returns the diagnostic category, severity, recommendations, and a `needs_better_image` flag when visual evidence is insufficient.
- Photo requests are saved in local history and failed requests can be retried as long as the saved photo remains on the device.

### Backend setup

Install dependencies:

```bash
pip install -r requirements.txt
```

Run:

```bash
uvicorn main:app --reload --host 0.0.0.0 --port 8000
```

### Verification

From `plantify-backend`:

```bash
pytest -q
```

Automated checks cover the implemented text and photo endpoint behavior using a mock provider. A real Gemini image request and Android build must be verified locally with a configured API key and Android SDK.

See `docs/testing.md`, `docs/api-contract.md`, and `docs/ai-component.md`.

### Limitations

Photo diagnosis is an AI estimate, not a definitive plant-health diagnosis. Image quality and missing context can limit results. The backend does not expose an invented confidence score.

## 🎓 Lab 7 — Final Integration and Demonstration

Lab 7 focuses on integrating, testing, and preparing the existing Plantify application for installation and demonstration.

No additional major feature is required. The goal is to verify that the existing functionality works together in the final build.

### Final application scenario

1. The user opens Plantify and selects text-based or photo-based diagnosis.
2. The user provides the required input or selects a plant photo.
3. The Android application validates the input and saves the request in local history.
4. The backend processes the request and calls Google Gemini.
5. The application displays the diagnostic result or a controlled error message.
6. The user can inspect the saved result in History and retry a failed request.

The user can also manage personal plant entries in My Catalog, including names, notes, and photos. Catalog operations remain available without a backend connection.

### Final submission

The final project should include:

- The final Android source code and backend source code.
- A working APK for installation.
- Updated README and project documentation.
- An updated architecture description and API contract.
- A functional testing report with actual results and evidence.
- AI evaluation results for the required control examples.
- A list of fixed defects and known limitations.
- Screenshots or a short video demonstrating successful operation and error recovery.

Record the final Git commit or tag (for example, `lab7-final`) and specify which version of the source code corresponds to the submitted APK.

### Demonstration

The final demonstration should take approximately 7–10 minutes and cover:

1. The problem Plantify addresses and its target users.
2. The main diagnosis scenario using the real Gemini service.
3. A controlled failure and subsequent recovery.
4. The application architecture and AI integration.
5. Functional and AI testing results.
6. Known limitations and possible future improvements.

The final application should be reproducible using the instructions in this README. The backend can run locally on the development computer and communicate with an Android emulator or physical device over the local network. Permanent cloud hosting is not required.