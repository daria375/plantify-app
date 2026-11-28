# Plantify — Project Overview

## Purpose

Plantify is an Android application that provides AI-generated information about possible plant problems based on a plant name and a text description of symptoms or an uploaded plant photo.

The application also includes a personal plant catalog and a diagnosis history, both stored locally on the Android device.

## Target users

People who grow houseplants or other plants and want initial guidance about plant care and possible problems, as well as a convenient way to maintain a personal list of plants and review previous diagnoses.

## Existing diagnosis scenario

The application supports two diagnosis methods: text-based and image-based diagnosis.

### Text-based diagnosis

1. The user enters a plant name and describes its symptoms.
2. The Android application sends a request to the backend.
3. The backend validates the request and calls Google Gemini.
4. The backend returns a problem category, severity, and recommendations.
5. The Android application displays the result or an error message.

### Image-based diagnosis

1. The user selects or takes a photo of a plant.
2. The Android application validates the image and sends it to the backend.
3. The backend processes the image and calls Google Gemini.
4. The backend returns a problem category, severity, recommendations, and information about whether a better image is needed.
5. The Android application displays the result or an error message.

Image-based diagnosis supports JPEG, PNG, and WEBP formats, with a maximum image size of 5 MB. A plant name can also be provided optionally.

## Diagnosis history

The application maintains a local history of diagnosis requests and their results.

Users can:

- Save a diagnosis request for later.
- View saved diagnosis entries and their details.
- See whether a request is pending, being processed, completed, or has failed.
- Retry a failed request without creating a duplicate history entry.
- Delete an individual entry.
- Clear the entire history after confirmation.

History entries are stored locally using `SharedPreferences` and Gson JSON serialization. Diagnosis photos are stored separately in the application's private file storage. Requests and completed results remain available between application launches, subject to the limitations of local application storage and the availability of saved photo files.

Browsing and managing saved entries does not require a backend connection. Submitting or retrying a diagnosis does.

## Personal plant catalog

The Android application provides a local catalog for managing plant entries.

The catalog supports:
- Adding a plant with a required name.
- Viewing saved plants.
- Editing an existing plant entry.
- Removing a plant.
- Saving an optional note.
- Attaching an optional photo to a plant.
- Replacing or removing a plant photo.
- Displaying the newest entries before older ones.
- Persisting catalog data locally between application launches.

Catalog information is stored using `SharedPreferences` and Gson JSON serialization. Plant photos are saved separately in the application's private file storage.

Catalog operations do not require the FastAPI backend or Gemini. The catalog is stored on the Android device and does not provide cloud synchronization.

## Technology stack

- Android: Kotlin and Jetpack Compose.
- Networking: Retrofit and OkHttp.
- JSON serialization: Gson.
- Backend: Python, FastAPI, and Pydantic.
- AI: Google Gemini through the Google Gen AI SDK.
- Local data storage: SharedPreferences and Gson.
- Image storage: Application-private file storage for catalog and diagnosis photos.

## MVP boundaries

The application does not currently provide user authentication, cloud synchronization, or remote backup of diagnosis history and catalog data.

The personal plant catalog is intended for use on a single device. Plant information, diagnosis history, and locally stored photos are not synchronized with other devices or cloud services.

The application provides initial AI-generated guidance rather than a guaranteed professional plant diagnosis.