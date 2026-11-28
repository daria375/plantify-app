# Technical Decisions

## Existing technology stack

The project uses Kotlin and Jetpack Compose for Android, Retrofit and OkHttp for networking, FastAPI and Pydantic for the backend, and Google Gemini for AI-based diagnosis.

These choices reflect the existing implementation.

## Local personal plant catalog

**Decision:** implement catalog management within the Android application.

**Reason:** adding, viewing, editing, and deleting personal plant entries does not require AI diagnosis or remote processing. A backend service, authentication, and cloud database would add complexity beyond the current MVP requirements.

**Decision:** use SharedPreferences with JSON serialization for the catalog, provided this matches the actual repository implementation.

**Reason:** this approach is suitable for a small local catalog and can reuse the existing Gson dependency. It avoids adding a separate persistence library.

**Decision:** keep catalog operations independent of the diagnosis API.

**Reason:** catalog management does not require changes to the existing diagnosis request or response models.

**Decision:** store catalog photos in the application's private file storage and save their file paths in catalog entries.

**Reason:** storing image files separately from catalog metadata avoids placing large image data directly in SharedPreferences. It also allows photos to be added, replaced, and removed independently of the catalog data.

**Decision:** keep catalog photos separate from diagnosis photos.

**Reason:** catalog photos belong to saved plant entries, while diagnosis photos are associated with individual diagnosis requests. Separate storage locations prevent these two features from interfering with each other.

**Decision:** display newer catalog entries before older entries.

**Reason:** recently added plants should be immediately visible without requiring users to scroll through older entries.

## Local diagnosis history

**Decision:** manage diagnosis history within the Android application.

**Reason:** saving and browsing previous diagnosis requests and results does not require a separate backend history service. Local storage keeps the feature independent of additional server-side infrastructure.

**Decision:** use `SharedPreferences` with Gson JSON serialization for diagnosis history, matching the existing repository implementation.

**Reason:** this reuses the existing local persistence approach and avoids introducing another storage dependency.

**Decision:** assign each history entry a persistent identifier and update the existing entry when retrying a failed request.

**Reason:** retries should not create duplicate history entries for the same saved request.

**Decision:** represent the request lifecycle with `pending`, `sending`, `ready`, and `error` statuses.

**Reason:** these statuses allow the application to distinguish saved requests, active processing, successful diagnoses, and failed or interrupted requests.

**Decision:** keep a local copy of diagnosis photos and store its file path with the corresponding history entry.

**Reason:** a failed photo diagnosis can be retried while the locally saved image file remains available, without requiring the user to select the image again.

**Decision:** keep history management separate from the diagnosis API contract.

**Reason:** history operations are local. The existing diagnosis endpoints remain responsible for processing diagnosis requests.

## Backend Architecture

**Decision:** separate the backend into API, application service, domain, infrastructure, and configuration layers.

**Reason:** separating responsibilities makes the backend easier to maintain, test, and extend.

**Decision:** define an `AIProvider` interface and provide separate `GeminiProvider` and `MockProvider` implementations.

**Reason:** the application service should not depend directly on a specific external AI provider. This also allows automated tests to run without real Gemini API calls.

**Decision:** use FastAPI dependency injection to provide the diagnosis service and its AI provider.

**Reason:** dependency injection allows provider implementations to be replaced without modifying the API route or application service.

**Decision:** centralize the Gemini API key, model identifier, and request timeout in `core/config.py`.

**Reason:** configuration should be managed in one place instead of being scattered across the backend.

**Decision:** generate a unique `request_id` for each diagnosis request.

**Reason:** request identifiers make it easier to distinguish requests and correlate them with backend logs.

## Incremental development

Implement changes in small, focused steps. Inspect `git diff`, run relevant checks, and update the Knowledge Base after implementation.

## Testing and security

Use synthetic or anonymized test data. Never commit API keys or other secrets. Do not report a test as successful unless it has actually been executed.