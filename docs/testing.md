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

Model results are non-deterministic; keep the actual observed results and date/model in the lab report. Do not claim these manual checks passed until performed.
