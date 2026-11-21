
# from domain.models import DiagnosisResult


# class MockProvider:

#     def diagnose(
#         self,
#         plant_name: str,
#         symptoms: str
#     ) -> DiagnosisResult:

#         return DiagnosisResult(
#             category="Leaf spot",
#             severity="Medium",
#             recommendations=[
#                 "Remove affected leaves.",
#                 "Avoid watering the leaves.",
#                 "Monitor the plant for further symptoms."
#             ]
#         )



from domain.models import DiagnosisResult


class MockProvider:

    def diagnose(
        self,
        plant_name: str,
        symptoms: str
    ) -> DiagnosisResult:

        return DiagnosisResult(
            category="Leaf spot",
            severity="Medium",
            recommendations=[
                "Remove affected leaves.",
                "Avoid watering the leaves.",
                "Monitor the plant for further symptoms."
            ]
        )

    def diagnose_image(self, image_bytes: bytes, mime_type: str, plant_name: str = "") -> DiagnosisResult:
        return DiagnosisResult(
            category="Possible leaf spot (mock result)",
            severity="Medium",
            recommendations=[
                "Check the affected leaves closely.",
                "Avoid wetting foliage while watering.",
                "Compare new growth over the next few days."
            ],
            needs_better_image=False
        )
