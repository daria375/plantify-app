# AI Instructions

## General Rules

1. Always read the project knowledge base in the `docs` folder and the relevant source files before making changes.
2. Explain the current implementation before suggesting modifications.
3. Prefer minimal, targeted changes over large rewrites.
4. Provide a clear implementation plan before modifying code.
5. Define acceptance criteria for every new feature or change.
6. Work step by step. Make one logical change at a time and wait for confirmation before proceeding.
7. Do not modify unrelated files or features.
8. Preserve existing functionality unless a change is explicitly requested.
9. Do not change API contracts without explicit approval.
10. Do not introduce unnecessary dependencies.
11. Never expose API keys, secrets, or credentials.
12. Use appropriate error handling and loading states.
13. Verify changes using the available build, tests, or manual checks.
14. Do not claim that tests passed unless they were actually executed.
15. Update the documentation when implementation changes affect project behavior.
16. Do not create commits or push changes unless explicitly requested.

## Plantify-Specific Instructions

17. The plant catalog is a local feature. Do not introduce backend synchronization unless explicitly requested.
18. Preserve the existing catalog functionality: adding, editing, deleting plants, optional notes, optional photos, photo preview, and local persistence.
19. Preserve the existing photo storage mechanism and references unless changing them is explicitly required.
20. New catalog entries should remain displayed before older entries.
21. Preserve the diagnosis history functionality, including request statuses, deletion, retry, and local persistence.
22. Photo diagnosis must continue supporting the existing validation, image upload, result handling, and retry functionality.
23. Keep the UI consistent with the existing minimal botanical design and color palette.
24. When modifying photo-related functionality, consider both diagnosis photos and catalog photos. They are stored and used for different purposes.
25. Avoid unnecessary architectural complexity. Prefer the existing repositories, models, and implementation patterns.