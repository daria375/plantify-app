# API Contract

## GET /health
Basic backend status.

## POST /api/v1/diagnose
JSON body: `plant_name` (required, min 2 characters), `symptoms` (required, min 3 characters). Returns `status`, `category`, `severity`, `recommendations`, `request_id`, and `needs_better_image` (false for text diagnosis).

## POST /api/v1/diagnose/image
Multipart form:
- `image`: required file, JPEG, PNG, or WEBP; maximum 5 MB.
- `plant_name`: optional text.

Successful JSON response: `status`, `category`, `severity`, `recommendations` (exactly three), `request_id`, and `needs_better_image`.

Error codes:
- `400`: empty/corrupt image.
- `413`: image exceeds 5 MB.
- `415`: unsupported media type or content-type mismatch.
- `422`: missing required multipart field / validation error.
- `502`: AI provider error.
- `503`: AI service temporarily unavailable.
- `501`: provider has no image-diagnosis support.
- Network errors are handled in Android.

The photo endpoint verifies both declared MIME type and actual image format; it does not trust the filename alone.

## Local history
Android persists text and image requests, results, and states (`pending`, `sending`, `ready`, `error`). Photo requests store an app-private image-file path so a failed request can be retried while that photo remains available.
