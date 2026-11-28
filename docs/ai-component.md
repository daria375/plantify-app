# AI Component — Text and Photo Plant Diagnosis

## Existing text feature
The user supplies a plant name and symptoms. Gemini returns JSON with a problem category, severity, and three recommendations.

## Lab 6 extension: image diagnosis
The photo flow accepts JPEG, PNG, or WEBP (maximum 5 MB), plus an optional plant name. The backend verifies image bytes and their format before forwarding the image to Gemini. The response uses the existing diagnosis structure and adds `needs_better_image` (boolean).

If the image is blurry, dark, unrelated, or does not show enough detail, the model is instructed to return `needs_better_image=true`, an “Insufficient visual information” category, severity “Unknown”, and guidance for a better photo. The flag is not a confidence score.

## Separation of responsibilities
- Mobile: pick an image, persist a local copy, validate size, send multipart request, display results/errors and allow retry through history. The saved image remains available for retry while its local file exists.
- API: validate media type, upload size, actual image format and decodability.
- Service: delegates image diagnosis to the provider.
- Gemini provider: builds the image+prompt request, validates structured output and maps it to the domain result.
- UI: formats and displays the result, including the insufficient-image message.

## Configuration
- SDK: `google-genai`
- Model: `GEMINI_MODEL` (defaults to `gemini-3.5-flash-lite`)
- API key: `GEMINI_API_KEY`
- Timeout: `GEMINI_TIMEOUT_MS`

## Limitations
AI visual diagnoses are estimates, not professional plant pathology determinations. One photo may not show the root, pests, substrate, watering history or environmental conditions. The user should provide a close, well-lit image and compare advice with observed conditions. The model does not return an arbitrary confidence value.