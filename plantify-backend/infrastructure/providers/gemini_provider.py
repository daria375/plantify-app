
# import json

# from google import genai
# from google.genai import types
# from pydantic import BaseModel

# from core.config import settings
# from domain.models import DiagnosisResult
# from domain.errors import (
#     InvalidPlantInputError,
#     AIProviderUnavailableError,
#     AIProviderError,
#     InvalidAIResponseError
# )


# class GeminiDiagnosisData(BaseModel):
#     category: str
#     severity: str
#     recommendations: list[str]


# class GeminiProvider:
#     def __init__(self):
#         if not settings.GEMINI_API_KEY:
#             raise RuntimeError(
#                 "GEMINI_API_KEY is not configured"
#             )

#         self.client = genai.Client(
#             api_key=settings.GEMINI_API_KEY,
#             http_options=types.HttpOptions(
#                 timeout=settings.GEMINI_TIMEOUT_MS
#             )
#         )

#     def diagnose(
#         self,
#         plant_name: str,
#         symptoms: str
#     ) -> DiagnosisResult:

#         prompt = f"""
#         You are a strict expert agronomist and botanist.

#         Plant name: {plant_name}
#         Symptoms: {symptoms}

#         If the plant name or symptoms are meaningless,
#         random characters, or unrelated to plants,
#         return:
#         - category: Incorrect data
#         - severity: High
#         - recommendations: ["Please enter the actual name of the plant and a meaningful description of the symptoms."]

#         Otherwise, provide a professional diagnosis in English:
#         - category: name of the problem or disease
#         - severity: Low, Medium, or High
#         - recommendations: exactly 3 practical tips
#         """

#         try:
#             response = self.client.models.generate_content(
#                 model=settings.GEMINI_MODEL,
#                 contents=prompt,
#                 config=types.GenerateContentConfig(
#                     response_mime_type="application/json",
#                     response_schema=GeminiDiagnosisData,
#                     temperature=0.1
#                 )
#             )

#             if not response.text:
#                 raise InvalidAIResponseError(
#                     "Empty AI response"
#                 )

#             ai_data = json.loads(response.text)
#             result = GeminiDiagnosisData.model_validate(ai_data)

#             if result.category == "Incorrect data":
#                 raise InvalidPlantInputError(
#                     "Incorrect data or a random sequence of characters has been entered."
#                 )

#             if (
#                 not result.category.strip()
#                 or result.severity not in ["Low", "Medium", "High"]
#                 or len(result.recommendations) != 3
#                 or any(not item.strip() for item in result.recommendations)
#             ):
#                 raise InvalidAIResponseError(
#                     "The AI response does not meet the requirements."
#                 )

#             return DiagnosisResult(
#                 category=result.category,
#                 severity=result.severity,
#                 recommendations=result.recommendations
#             )

#         except (
#             InvalidPlantInputError,
#             InvalidAIResponseError
#         ):
#             raise

#         except Exception as error:
#             error_text = str(error).upper()

#             if (
#                 "503" in error_text
#                 or "UNAVAILABLE" in error_text
#                 or "RESOURCE_EXHAUSTED" in error_text
#             ):
#                 raise AIProviderUnavailableError(
#                     "The AI service is temporarily unavailable."
#                 ) from error

#             raise AIProviderError(
#                 "Failed to receive a response from the AI service."
#             ) from error



import json

from google import genai
from google.genai import types
from pydantic import BaseModel

from core.config import settings
from domain.models import DiagnosisResult
from domain.errors import (
    InvalidPlantInputError,
    AIProviderUnavailableError,
    AIProviderError,
    InvalidAIResponseError
)


class GeminiDiagnosisData(BaseModel):
    category: str
    severity: str
    recommendations: list[str]


class GeminiProvider:
    def __init__(self):
        if not settings.GEMINI_API_KEY:
            raise RuntimeError(
                "GEMINI_API_KEY is not configured"
            )

        self.client = genai.Client(
            api_key=settings.GEMINI_API_KEY,
            http_options=types.HttpOptions(
                timeout=settings.GEMINI_TIMEOUT_MS
            )
        )

    def diagnose(
        self,
        plant_name: str,
        symptoms: str
    ) -> DiagnosisResult:

        prompt = f"""
        You are a strict expert agronomist and botanist.

        Plant name: {plant_name}
        Symptoms: {symptoms}

        If the plant name or symptoms are meaningless,
        random characters, or unrelated to plants,
        return:
        - category: Incorrect data
        - severity: High
        - recommendations: ["Please enter the actual name of the plant and a meaningful description of the symptoms."]

        Otherwise, provide a professional diagnosis in English:
        - category: name of the problem or disease
        - severity: Low, Medium, or High
        - recommendations: exactly 3 practical tips
        """

        try:
            response = self.client.models.generate_content(
                model=settings.GEMINI_MODEL,
                contents=prompt,
                config=types.GenerateContentConfig(
                    response_mime_type="application/json",
                    response_schema=GeminiDiagnosisData,
                    temperature=0.1
                )
            )

            if not response.text:
                raise InvalidAIResponseError(
                    "Empty AI response"
                )

            ai_data = json.loads(response.text)
            result = GeminiDiagnosisData.model_validate(ai_data)

            if result.category == "Incorrect data":
                raise InvalidPlantInputError(
                    "Incorrect data or a random sequence of characters has been entered."
                )

            if (
                not result.category.strip()
                or result.severity not in ["Low", "Medium", "High"]
                or len(result.recommendations) != 3
                or any(not item.strip() for item in result.recommendations)
            ):
                raise InvalidAIResponseError(
                    "The AI response does not meet the requirements."
                )

            return DiagnosisResult(
                category=result.category,
                severity=result.severity,
                recommendations=result.recommendations
            )

        except (
            InvalidPlantInputError,
            InvalidAIResponseError
        ):
            raise

        except Exception as error:
            error_text = str(error).upper()

            if (
                "503" in error_text
                or "UNAVAILABLE" in error_text
                or "RESOURCE_EXHAUSTED" in error_text
            ):
                raise AIProviderUnavailableError(
                    "The AI service is temporarily unavailable."
                ) from error

            raise AIProviderError(
                "Failed to receive a response from the AI service."
            ) from error


    def diagnose_image(
        self,
        image_bytes: bytes,
        mime_type: str,
        plant_name: str = ""
    ) -> DiagnosisResult:
        prompt = f"""
        You are a cautious plant-health assistant. Analyze the attached photograph.
        Optional plant name: {plant_name or "not provided"}.
        Identify visible signs only. Do not claim certainty or invent unseen symptoms.
        If the image is not a plant, is too blurry, too dark, too distant, or does not
        show enough detail to make a useful assessment, set needs_better_image=true,
        category="Insufficient visual information", severity="Unknown", and provide
        exactly 3 recommendations explaining how to take a clearer relevant photo
        or what information is needed.
        Otherwise set needs_better_image=false, describe the most plausible issue
        (or "No obvious issue visible"), severity Low/Medium/High/Unknown, and give
        exactly 3 cautious practical recommendations. This is not a definitive diagnosis.
        Return the required JSON fields.
        """
        try:
            image_part = types.Part.from_bytes(data=image_bytes, mime_type=mime_type)
            response = self.client.models.generate_content(
                model=settings.GEMINI_MODEL,
                contents=[prompt, image_part],
                config=types.GenerateContentConfig(
                    response_mime_type="application/json",
                    response_schema=GeminiDiagnosisData,
                    temperature=0.1
                )
            )
            if not response.text:
                raise InvalidAIResponseError("Empty AI response")
            result = GeminiDiagnosisData.model_validate(json.loads(response.text))
            if (
                not result.category.strip()
                or result.severity not in ["Low", "Medium", "High", "Unknown"]
                or len(result.recommendations) != 3
                or any(not item.strip() for item in result.recommendations)
            ):
                raise InvalidAIResponseError("The AI response does not meet the requirements.")
            return DiagnosisResult(
                category=result.category,
                severity=result.severity,
                recommendations=result.recommendations,
                needs_better_image=getattr(result, "needs_better_image", False)
            )
        except InvalidAIResponseError:
            raise
        except Exception as error:
            error_text = str(error).upper()
            if any(token in error_text for token in ("503", "UNAVAILABLE", "RESOURCE_EXHAUSTED")):
                raise AIProviderUnavailableError("The AI service is temporarily unavailable.") from error
            raise AIProviderError("Failed to analyze the image with the AI service.") from error
