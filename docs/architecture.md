# Plantify Architecture

Plantify is an Android Kotlin/Jetpack Compose application connected to a FastAPI backend and Google Gemini. The personal plant catalog and diagnosis history are local.

## Diagnostics
The text scenario remains `POST /api/v1/diagnose`: plant name and symptom text -> validation -> Gemini -> structured response.

The new photo scenario:
1. Android uses the system photo picker and copies the selected photo to app-private storage.
2. The client checks the 5 MB limit and sends multipart data to `POST /api/v1/diagnose/image`.
3. FastAPI validates declared MIME type, size, image decoding and actual image format.
4. DiagnosisService delegates to the provider's image method.
5. Gemini receives the prompt and image bytes, and returns structured JSON.
6. Backend validates the response and returns the shared response shape with `needs_better_image`.
7. Android shows the result or error; failed photo requests can be retried from local history.

## Layers
- Android UI and API client: image selection, preview, request, display and retry.
- API routes: transport validation and HTTP errors.
- DiagnosisService: use-case delegation.
- GeminiProvider: prompt, model call, response validation.
- Domain result: category, severity, recommendations, and insufficient-image flag.
- Local history: SharedPreferences/Gson metadata and app-private photo files.

The catalog remains independent and offline-capable.

## Limits
The photo assessment is an AI-generated estimate, not a guaranteed diagnosis. A single image can omit relevant context. No confidence score is fabricated.
