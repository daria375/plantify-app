# Control Examples and Results

## 1. Text Diagnosis Tests

The following examples are used to verify that the original text-based diagnosis functionality continues to work after introducing photo diagnosis and additional local features.

| ID | Plant | Symptoms/input | Expected behavior |
|---|---|---|---|
| T1 | Rose | Yellow spots on leaves | The AI analyzes the symptoms and returns a problem category, severity, and 3 recommendations. |
| T2 | Monstera | Brown leaf edges | The AI provides a plausible explanation and relevant care recommendations. |
| T3 | Orchid | Yellowing leaves and wilting | The AI analyzes the symptoms and suggests possible causes and appropriate care actions. |
| T4 | Tomato | Brown spots on leaves | The AI identifies a possible plant problem and provides recommendations. |
| T5 | Aloe Vera | Soft leaves and unusual discoloration | The AI analyzes the symptoms and returns structured diagnostic information. |

**Expected result:** The text diagnosis endpoint remains operational, and the mobile application correctly displays the returned diagnostic information.

## 2. Photo Diagnosis Tests

These scenarios verify image upload, validation, AI analysis, and error handling.

| ID | Image scenario | Expected behavior |
|---|---|---|
| P1 | Clear photo showing visible leaf symptoms | The AI analyzes the visible symptoms and returns a diagnostic category, severity, and 3 recommendations. |
| P2 | Blurry or dark photo | The response indicates insufficient visual information using `needs_better_image=true` or an appropriate explanation. |
| P3 | Non-plant photo | The system does not invent a plant disease and indicates insufficient visual information. |
| P4 | Unsupported or corrupted image | The API rejects the invalid image and returns an appropriate error response. |
| P5 | Image exceeding the 5 MB limit | The API rejects the oversized image. |
| P6 | Backend unavailable during photo diagnosis | The mobile application displays an error and preserves the failed request in diagnosis history for retry. |
| P7 | Photo diagnosis without a plant name | The application sends the image without a plant name, and the backend processes the request. |
| P8 | Retry of a failed photo diagnosis | The application reuses the locally saved image while the file remains available and submits the request again. |

**Expected result:** Photo diagnosis supports JPEG, PNG, and WEBP images up to 5 MB. Successful responses contain structured diagnostic information, including severity and 3 recommendations. Insufficient visual evidence is handled without inventing a diagnosis.

## 3. Plant Catalog Tests

These scenarios verify local plant catalog management.

| ID | Action/scenario | Expected behavior |
|---|---|---|
| C1 | Add a plant with a name only | The plant is saved and displayed in My Catalog. |
| C2 | Add a plant with a name and note | Both the plant name and note are displayed correctly. |
| C3 | Add a plant with a name, note, and photo | The plant information and selected photo are saved and displayed. |
| C4 | Edit an existing plant's name | The updated name is displayed in the catalog. |
| C5 | Edit an existing plant's note | The updated note is saved and displayed. |
| C6 | Add a photo to an existing plant | The selected photo is associated with the correct plant entry. |
| C7 | Replace an existing plant photo | The new photo is displayed instead of the previous one. |
| C8 | Remove a plant photo | The photo is removed while the plant entry remains in the catalog. |
| C9 | Delete a plant | The selected plant entry is removed from the catalog. |
| C10 | Add multiple plants | Newer entries appear above older entries. |
| C11 | Restart the application | Saved plant entries, notes, and photos remain available. |
| C12 | Open the catalog without an internet connection | Previously saved catalog entries remain accessible because catalog operations are local. |

**Expected result:** Users can add, view, edit, and delete plant entries, manage optional photos, and access saved catalog data after restarting the application.

## 4. Diagnosis History Tests

These scenarios verify that diagnosis requests and results are stored and managed locally.

| ID | Action/scenario | Expected behavior |
|---|---|---|
| H1 | Complete a text diagnosis | The request and diagnostic result appear in history. |
| H2 | Complete a photo diagnosis | The photo diagnosis request and result appear in history. |
| H3 | Open a history entry | The application displays the stored diagnosis details. |
| H4 | Delete a history entry | The selected entry is removed from history. |
| H5 | Clear diagnosis history | All history entries are removed. |
| H6 | Submit a diagnosis while the backend is unavailable | The request is retained with an error status. |
| H7 | Retry a failed diagnosis | The application submits the request again and updates its status. |
| H8 | Restart the application | Previously saved history entries remain available. |

**Expected result:** Diagnosis history preserves requests, results, and statuses locally and supports viewing, deleting, clearing, and retrying failed requests.

## 5. Quality and Acceptance Criteria

The implementation is considered functionally complete when the following requirements are satisfied:

### Text Diagnosis
- The original text diagnosis endpoint remains operational.
- The application validates required text input.
- The backend returns structured diagnostic information.
- The application handles loading, success, and error states.

### Photo Diagnosis
- The mobile application can select and upload plant images.
- JPEG, PNG, and WEBP formats are supported.
- The maximum image size is 5 MB.
- The backend validates image data before processing.
- The response contains a diagnostic status, category, severity, and 3 non-empty recommendations.
- Insufficient visual information is handled appropriately.
- Failed photo requests can be retried while the saved image file remains available.

### Plant Catalog
- Users can add, view, edit, and delete plants.
- Plant entries support a name, optional note, and optional photo.
- Users can add, replace, and remove plant photos.
- Catalog information and photos are stored locally.
- Newer plant entries appear before older entries.
- Saved catalog information remains available after application restart.

### Diagnosis History
- Text and photo diagnosis requests are stored locally.
- History entries preserve their statuses and results.
- Users can view, delete, and clear history entries.
- Failed requests can be retried.

### Architecture and Reliability
- Catalog and history operations do not require backend communication.
- Catalog photos and diagnosis photos are stored separately.
- API keys remain on the backend.
- Existing functionality remains operational after introducing new features.

## 6. Test Execution Notes

The tables above define test scenarios and expected behavior. They do not represent recorded execution results.

Actual AI responses may vary between requests because Gemini generates diagnostic information dynamically. Automated and manual test outcomes should be reported separately from expected behavior.

The AI model used for diagnosis is configured on the backend. Its actual model identifier can be checked in the backend configuration.