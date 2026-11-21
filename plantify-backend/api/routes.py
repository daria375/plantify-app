
# import logging
# from uuid import uuid4

# from fastapi import APIRouter, Depends, HTTPException

# from schemas.diagnosis import (
#     PlantDiagnosisRequest,
#     PlantDiagnosisResponse
# )
# from services.diagnosis_service import DiagnosisService
# from api.dependencies import get_diagnosis_service

# from domain.errors import (
#     InvalidPlantInputError,
#     AIProviderUnavailableError,
#     AIProviderError
# )


# logger = logging.getLogger(__name__)

# router = APIRouter()


# @router.get("/health", tags=["System"])
# def health_check():
#     return {
#         "status": "ok",
#         "service": "plantify-backend",
#         "message": "AI Service is up and running"
#     }


# @router.post(
#     "/api/v1/diagnose",
#     response_model=PlantDiagnosisResponse,
#     tags=["Diagnostics"]
# )
# def diagnose_plant(
#     request: PlantDiagnosisRequest,
#     service: DiagnosisService = Depends(get_diagnosis_service)
# ):
#     request_id = str(uuid4())

#     try:
#         result = service.diagnose(
#             plant_name=request.plant_name,
#             symptoms=request.symptoms
#         )

#         logger.info("Diagnosis completed: request_id=%s", request_id)

#         return PlantDiagnosisResponse(
#             status="success",
#             category=result.category,
#             severity=result.severity,
#             recommendations=result.recommendations,
#             request_id=request_id
#         )

#     except InvalidPlantInputError as error:
#         raise HTTPException(
#             status_code=400,
#             detail=str(error)
#         )

#     except AIProviderUnavailableError:
#         logger.warning("AI unavailable: request_id=%s", request_id)

#         raise HTTPException(
#             status_code=503,
#             detail="The AI service is temporarily overloaded. Please try again later."
#         )

#     except AIProviderError:
#         logger.exception("AI provider error: request_id=%s", request_id)

#         raise HTTPException(
#             status_code=502,
#             detail="Failed to receive a response from the AI service."
#         )


import logging
from uuid import uuid4
from io import BytesIO
from PIL import Image, UnidentifiedImageError

from fastapi import APIRouter, Depends, HTTPException, UploadFile, File, Form

from schemas.diagnosis import (
    PlantDiagnosisRequest,
    PlantDiagnosisResponse
)
from services.diagnosis_service import DiagnosisService
from api.dependencies import get_diagnosis_service

from domain.errors import (
    InvalidPlantInputError,
    AIProviderUnavailableError,
    AIProviderError
)


logger = logging.getLogger(__name__)

router = APIRouter()


@router.get("/health", tags=["System"])
def health_check():
    return {
        "status": "ok",
        "service": "plantify-backend",
        "message": "AI Service is up and running"
    }


@router.post(
    "/api/v1/diagnose",
    response_model=PlantDiagnosisResponse,
    tags=["Diagnostics"]
)
def diagnose_plant(
    request: PlantDiagnosisRequest,
    service: DiagnosisService = Depends(get_diagnosis_service)
):
    request_id = str(uuid4())

    try:
        result = service.diagnose(
            plant_name=request.plant_name,
            symptoms=request.symptoms
        )

        logger.info("Diagnosis completed: request_id=%s", request_id)

        return PlantDiagnosisResponse(
            status="success",
            category=result.category,
            severity=result.severity,
            recommendations=result.recommendations,
            request_id=request_id
        )

    except InvalidPlantInputError as error:
        raise HTTPException(
            status_code=400,
            detail=str(error)
        )

    except AIProviderUnavailableError:
        logger.warning("AI unavailable: request_id=%s", request_id)

        raise HTTPException(
            status_code=503,
            detail="The AI service is temporarily overloaded. Please try again later."
        )

    except AIProviderError:
        logger.exception("AI provider error: request_id=%s", request_id)

        raise HTTPException(
            status_code=502,
            detail="Failed to receive a response from the AI service."
        )


MAX_IMAGE_BYTES = 5 * 1024 * 1024
ALLOWED_IMAGE_FORMATS = {
    "JPEG": "image/jpeg",
    "PNG": "image/png",
    "WEBP": "image/webp"
}


@router.post(
    "/api/v1/diagnose/image",
    response_model=PlantDiagnosisResponse,
    tags=["Diagnostics"]
)
async def diagnose_plant_image(
    image: UploadFile = File(...),
    plant_name: str = Form(default=""),
    service: DiagnosisService = Depends(get_diagnosis_service)
):
    request_id = str(uuid4())
    if image.content_type not in {"image/jpeg", "image/png", "image/webp"}:
        raise HTTPException(status_code=415, detail="Use a JPEG, PNG, or WEBP image.")

    # Read at most one byte beyond the limit to avoid unbounded uploads.
    image_bytes = await image.read(MAX_IMAGE_BYTES + 1)
    await image.close()
    if not image_bytes:
        raise HTTPException(status_code=400, detail="The uploaded image is empty.")
    if len(image_bytes) > MAX_IMAGE_BYTES:
        raise HTTPException(status_code=413, detail="Image must be 5 MB or smaller.")

    try:
        with Image.open(BytesIO(image_bytes)) as image_check:
            image_check.verify()
        with Image.open(BytesIO(image_bytes)) as image_check:
            detected_mime = ALLOWED_IMAGE_FORMATS.get(image_check.format or "")
            image_check.load()
    except (UnidentifiedImageError, OSError, ValueError):
        raise HTTPException(status_code=400, detail="The uploaded file is not a valid image.")

    if detected_mime != image.content_type:
        raise HTTPException(status_code=415, detail="Image content does not match the selected file type.")

    try:
        result = service.diagnose_image(
            image_bytes=image_bytes,
            mime_type=detected_mime,
            plant_name=plant_name.strip()
        )
        return PlantDiagnosisResponse(
            status="success",
            category=result.category,
            severity=result.severity,
            recommendations=result.recommendations,
            request_id=request_id,
            needs_better_image=result.needs_better_image
        )
    except AIProviderUnavailableError:
        logger.warning("AI unavailable for image diagnosis: request_id=%s", request_id)
        raise HTTPException(status_code=503, detail="The AI service is temporarily unavailable. Please try again later.")
    except AIProviderError:
        logger.exception("Image diagnosis provider error: request_id=%s", request_id)
        raise HTTPException(status_code=502, detail="Failed to analyze the image with the AI service.")
    except NotImplementedError:
        raise HTTPException(status_code=501, detail="Image diagnosis is not supported by the configured AI provider.")
