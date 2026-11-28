# Testing

## Text regression

Run `pytest -q` in `plantify-backend`. Existing text endpoint tests remain and should be rerun after the photo feature.

## Photo endpoint checks

Automated tests cover a valid PNG with a mock provider, unsupported media type, corrupt image data, and MIME/content mismatch.

Manual Android scenario:
1. Start backend and app.
2. Run text diagnosis with one of the Lab 4 examples and record result.
3. Select a plant photo, optionally enter its name, preview, and submit.
4. Verify diagnosis is saved in History.
5. Disable backend/network and submit another photo; verify an error and retry control.
6. Restore backend and retry.
7. Select an unsupported or oversized image if available; verify the app rejects it.
8. Test a blurry/non-plant photo and confirm the model can return an insufficient-image response.
9. Confirm the original text diagnosis and catalog still work.

## Personal plant catalog checks

Manual Android scenarios:
1. Open My Catalog and verify the empty state when no plants have been saved.
2. Add a plant with a name and verify that it appears in the catalog.
3. Try adding a plant with an empty or whitespace-only name.
4. Add a plant with an optional note.
5. Add a plant with a photo and verify its preview is displayed.
6. Edit an existing plant's name and note; verify that the entry is updated rather than duplicated.
7. Replace or remove a plant photo.
8. Delete a selected plant and verify that other entries remain unchanged.
9. Add several plants and verify that the newest entries appear first.
10. Restart the application and verify that catalog entries, notes, and photos remain available.
11. Disable the backend/network and verify that catalog operations still work.

## Diagnosis history checks

Manual Android scenarios:
1. Submit a text diagnosis and verify that its request appears in History.
2. Submit a photo diagnosis and verify that its history entry is saved.
3. Open a history entry and verify that its details and result are displayed.
4. Disable the backend/network and submit another diagnosis; verify that the failed request remains in History.
5. Restore the backend and retry the failed request.
6. Verify that retrying updates the existing entry instead of creating a duplicate.
7. Delete an individual history entry and verify that other entries remain.
8. Clear the entire history and verify that the operation requires confirmation.
9. Restart the application and verify that history entries persist.
10. Verify that requests left in the `sending` state are restored with the `error` status.
11. Verify that a saved photo request can be retried while its local image file remains available.

## General regression checks

After implementing or modifying features:
1. Build the Android project successfully.
2. Verify that text-based diagnosis still works.
3. Verify that photo-based diagnosis still works.
4. Verify that My Catalog and Diagnosis History remain accessible.
5. Check that catalog operations do not require a backend connection.
6. Check that history browsing and management do not require a backend connection.
7. Confirm that catalog photos and diagnosis photos are stored separately.

Model results are non-deterministic; keep the actual observed results and date/model in the lab report. Do not claim these manual checks passed until performed.