# API request checklist

Use the sample request bodies in README.md and run requests in this order:

1. `POST /api/profiles` (expect 201); record the returned profile ID.
2. `GET /api/profiles` and `GET /api/profiles/{id}` (expect 200).
3. `GET /api/profiles/search?tag=ENVIRONMENT` (expect a case-insensitive full-tag search).
4. `PUT /api/profiles/{id}` with every editable field (expect 200).
5. `PATCH /api/profiles/{id}` with only `mission` (expect other fields unchanged).
6. PATCH with an explicit `null` field (expect that field unchanged), then try blank text and null/blank cause entries (expect 400).
7. `POST /api/listings` with the profile ID as `ownerId` (expect 201); record the returned shift ID.
8. `GET /api/listings` and `GET /api/listings/{id}` (expect 200).
9. `GET /api/listings/search?tag=CLEANUP` and `GET /api/listings/by-owner/{ownerId}` (expect 200 arrays).
10. `PUT /api/listings/{id}` with every editable field (expect 200).
11. `PATCH /api/listings/{id}` with only `description` (expect other fields unchanged).
12. Try an empty collection, blank text, or null/blank tag entry in create/replace/PATCH (expect 400).
13. Search with a mixed-case tag, a prefix/partial tag, and a tag with no matches; verify full-tag matching and `[]` for no results.
14. Request missing profile/shift/owner IDs (expect 404); create a duplicate contact email with different case (expect 409).
15. Restart the app and repeat GET requests to verify PostgreSQL persistence.
