# API request checklist
1. POST /api/profiles — sample organizer payload in README (expect 201).
2. GET /api/profiles (expect 200 array).
3. GET /api/profiles/1 (expect 200).
4. GET /api/profiles/search?tag=ENVIRONMENT (expect 200 array).
5. PUT /api/profiles/1 — send all editable fields (expect 200).
6. PATCH /api/profiles/1 — send only `mission` (expect other fields preserved).
7. POST /api/listings — sample shift payload in README (expect 201).
8. GET /api/listings and GET /api/listings/1 (expect 200).
9. GET /api/listings/search?tag=CLEANUP (expect 200 array).
10. GET /api/listings/by-owner/1 (expect 200 array).
11. PUT /api/listings/1 — send all editable fields (expect 200).
12. PATCH /api/listings/1 — send only `description` (expect other fields preserved).
13. Test empty result arrays, invalid input (400), missing IDs/owner (404), duplicate email (409).
14. Restart the app and repeat GET requests to verify persistence.
