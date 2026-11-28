# API Contract

## GET /health

Returns basic backend status.

## POST /api/v1/diagnose

Accepts:
- `plant_name` (required string, min 2)
- `symptoms` (required string, min 3)

Returns:
- `status`
- `category`
- `severity`
- `recommendations`
- `request_id`

The `request_id` is uniquely generated for each diagnosis request.

## POST /api/v1/diagnose/image

Accepts a multipart/form-data request:
- `image` (required image file)
- `plant_name` (optional string)

Supported image formats:
- JPEG
- PNG
- WEBP

Maximum image size: 5 MB.

Returns:
- `status`
- `category`
- `severity`
- `recommendations`
- `needs_better_image`

The `needs_better_image` field indicates whether the provided photo contains insufficient visual information for a reliable diagnosis.

## Error behavior

- `400` — Invalid request or image data.
- `422` — Request validation error.
- `502` — AI provider or upstream processing error.
- `503` — Backend or AI service temporarily unavailable.

Network errors are handled by the mobile application.

## Catalog

The plant catalog is a local Android feature. It stores plant names, optional notes, and optional photos.

Catalog operations (add, edit, delete, and photo management) do not introduce new HTTP endpoints or modify existing API contracts.

## Diagnosis History

Diagnosis history is also stored locally on Android. It keeps diagnosis requests and results, tracks request statuses (`pending`, `sending`, `ready`, `error`), and supports retrying failed requests, viewing details, deleting individual entries, and clearing the history.

History operations do not introduce new HTTP endpoints or modify existing API contracts.