# Lab 6 — Control Examples and Results Template

## Initial text scenario (regression set)
Reuse the five examples from Lab 4. The project does not contain the recorded actual Lab 4 outputs in this ZIP, so fill them in after running the baseline/updated build; do not invent them.

| ID | Plant | Symptoms/input | Baseline result (Lab 4) | Updated text result | Match / difference |
|---|---|---|---|---|---|
| T1 | Rose | Yellow spots on leaves | Fill from Lab 4 | Fill after retest | |
| T2 | Monstera | Brown leaf edges | Fill from Lab 4 | Fill after retest | |
| T3 | Fill | Fill | Fill | Fill | |
| T4 | Fill | Fill | Fill | Fill | |
| T5 | Fill | Fill | Fill | Fill | |

## Photo tests
| ID | Image scenario | Expected behavior | Actual result | Pass/fail |
|---|---|---|---|---|
| P1 | Clear photo showing visible leaf symptoms | Plausible visual analysis and 3 recommendations | Fill after real Gemini run | |
| P2 | Blurry/dark photo | `needs_better_image=true` or clear explanation | Fill | |
| P3 | Non-plant photo | Insufficient visual information, not fabricated plant disease | Fill | |
| P4 | Unsupported/corrupt image | API rejects with 415/400 | Automated test | Pass/fail |
| P5 | Backend unavailable | Mobile shows error and retains history retry | Fill after manual test | |

## Quality criterion
Acceptance criteria: photo request reaches the new endpoint; API validates image type/content/size; response contains three non-empty recommendations and a severity; when image evidence is insufficient, the response indicates it without a confidence percentage; failed requests remain retryable; original text scenario remains operational. Record actual manual outcomes and model/version.
