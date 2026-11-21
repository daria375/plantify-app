
# from domain.interfaces import AIProvider
# from domain.models import DiagnosisResult


# class DiagnosisService:

#     def __init__(self, provider: AIProvider):
#         self.provider = provider

#     def diagnose(
#         self,
#         plant_name: str,
#         symptoms: str
#     ) -> DiagnosisResult:

#         return self.provider.diagnose(
#             plant_name=plant_name,
#             symptoms=symptoms
#         )



from domain.interfaces import AIProvider
from domain.models import DiagnosisResult


class DiagnosisService:

    def __init__(self, provider: AIProvider):
        self.provider = provider

    def diagnose(
        self,
        plant_name: str,
        symptoms: str
    ) -> DiagnosisResult:

        return self.provider.diagnose(
            plant_name=plant_name,
            symptoms=symptoms
        )

    def diagnose_image(self, image_bytes: bytes, mime_type: str, plant_name: str = "") -> DiagnosisResult:
        method = getattr(self.provider, "diagnose_image", None)
        if method is None:
            raise NotImplementedError("This provider does not support image diagnosis.")
        return method(image_bytes=image_bytes, mime_type=mime_type, plant_name=plant_name)
