# Volunteer Shift Hub - Spring Boot Lab 02

## Project overview

Volunteer Shift Hub is a REST API for organizer profiles and the volunteer shifts they own. It uses DTOs at the API boundary and persists entities through Spring Data JPA.

Base package: `edu.sst.volunteershifthub`  
Application class: `VolunteerShiftHubApplication`

## Technology stack

- Java 17+
- Spring Boot 4
- Spring MVC, Spring Data JPA, and Jakarta Bean Validation
- PostgreSQL for application runtime
- H2 for automated integration tests
- Maven

## Prerequisites

- JDK 17 or newer
- PostgreSQL
- No separately installed Maven is needed when using the included wrapper

## Database setup

Create the PostgreSQL database:

```sql
CREATE DATABASE volunteer_shift_hub;
```

Set the connection values for your local PostgreSQL instance:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/volunteer_shift_hub
export DB_USERNAME=postgres
export DB_PASSWORD=your_local_password
```

The URL and username have local-development defaults; `DB_PASSWORD` must be supplied explicitly. Override all three values to match your local database. Hibernate uses `ddl-auto=update`; use a managed migration strategy rather than this setting for production.

## Build and start

```bash
./mvnw clean test
./mvnw spring-boot:run
```

The API listens on port 8080 by default. The integration tests use an isolated in-memory H2 database and do not need PostgreSQL credentials.

## API endpoints

All successful reads and updates return HTTP 200. Creation returns HTTP 201. List and search results are JSON arrays, including `[]` when there are no matches.

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/api/profiles` | Create an organizer profile |
| GET | `/api/profiles` | Find all organizer profiles |
| GET | `/api/profiles/{id}` | Find an organizer profile by ID |
| PUT | `/api/profiles/{id}` | Replace all editable profile fields |
| PATCH | `/api/profiles/{id}` | Update supplied profile fields |
| GET | `/api/profiles/search?tag=environment` | Find profiles by complete cause tag |
| POST | `/api/listings` | Create a volunteer shift |
| GET | `/api/listings` | Find all volunteer shifts |
| GET | `/api/listings/{id}` | Find a volunteer shift by ID |
| PUT | `/api/listings/{id}` | Replace all editable shift fields |
| PATCH | `/api/listings/{id}` | Update supplied shift fields |
| GET | `/api/listings/search?tag=cleanup` | Find shifts by complete cause tag |
| GET | `/api/listings/by-owner/{ownerId}` | Find shifts belonging to an existing organizer |

### Create an organizer

```bash
curl -X POST http://localhost:8080/api/profiles \
  -H 'Content-Type: application/json' \
  -d '{
    "organizationName": "River Cleanup Collective",
    "contactEmail": "river-team@example.test",
    "mission": "Organizes riverside cleanups",
    "causes": ["environment"]
  }'
```

Example response (HTTP 201):

```json
{
  "id": 1,
  "organizationName": "River Cleanup Collective",
  "contactEmail": "river-team@example.test",
  "mission": "Organizes riverside cleanups",
  "causes": ["environment"]
}
```

### Read, replace, patch, and search organizers

```bash
curl http://localhost:8080/api/profiles
curl http://localhost:8080/api/profiles/1
curl 'http://localhost:8080/api/profiles/search?tag=ENVIRONMENT'
```

PUT requires the complete editable profile:

```bash
curl -X PUT http://localhost:8080/api/profiles/1 \
  -H 'Content-Type: application/json' \
  -d '{
    "organizationName": "River Cleanup Collective",
    "contactEmail": "river-team@example.test",
    "mission": "Coordinates community river cleanups",
    "causes": ["environment", "community"]
  }'
```

PATCH contains only fields to change:

```bash
curl -X PATCH http://localhost:8080/api/profiles/1 \
  -H 'Content-Type: application/json' \
  -d '{"mission":"Coordinates monthly river cleanups"}'
```

### Create a volunteer shift

```bash
curl -X POST http://localhost:8080/api/listings \
  -H 'Content-Type: application/json' \
  -d '{
    "title": "Riverside sorting shift",
    "description": "Saturday 09:00 at the east entrance",
    "causeTags": ["cleanup"],
    "ownerId": 1
  }'
```

Example response (HTTP 201):

```json
{
  "id": 1,
  "title": "Riverside sorting shift",
  "description": "Saturday 09:00 at the east entrance",
  "causeTags": ["cleanup"],
  "ownerId": 1
}
```

### Read, replace, patch, and search shifts

```bash
curl http://localhost:8080/api/listings
curl http://localhost:8080/api/listings/1
curl 'http://localhost:8080/api/listings/search?tag=CLEANUP'
curl http://localhost:8080/api/listings/by-owner/1
```

PUT requires the complete editable shift:

```bash
curl -X PUT http://localhost:8080/api/listings/1 \
  -H 'Content-Type: application/json' \
  -d '{
    "title": "Riverside sorting shift",
    "description": "Saturday 09:30 at the east entrance",
    "causeTags": ["cleanup", "environment"],
    "ownerId": 1
  }'
```

PATCH updates only the supplied fields:

```bash
curl -X PATCH http://localhost:8080/api/listings/1 \
  -H 'Content-Type: application/json' \
  -d '{"description":"Saturday 09:30 at the west entrance"}'
```

## DTO and update behavior

- Create and replace DTOs contain all required editable data; generated IDs are not accepted from requests.
- Response DTOs expose API fields only. Shift responses include `ownerId` rather than a nested JPA entity.
- PUT replaces all editable fields. Required fields and cause/tag collections must be valid.
- PATCH changes only non-null fields supplied in the request. Omitted fields and explicit JSON `null` values are treated identically as "leave unchanged"; PATCH cannot clear a field to null.
- Empty or whitespace-only text values are invalid. Cause and cause-tag collections cannot be empty on create, replace, or when supplied in PATCH, and cannot contain null or blank items.
- Cause-tag matching is case-insensitive and compares complete tag values; for example, `cleanup` does not match `cleanups`.

## Persistence model

- `OrganizerProfile` has a generated ID, unique contact email, mission, and an element collection of causes.
- `OrganizerProfile` has a one-to-many relationship with `VolunteerShift`.
- `VolunteerShift` has a generated ID, title, description, element collection of cause tags, and a mandatory many-to-one organizer reference persisted as `owner_id`.
- The owner must exist when a shift is created, replaced, or reassigned.

## HTTP status codes

| Status | Meaning |
| --- | --- |
| 200 | Successful read, replace, or patch |
| 201 | Successful creation |
| 400 | Invalid request, including blank fields or invalid cause/tag values |
| 404 | Organizer, shift, or requested owner does not exist |
| 409 | Duplicate organizer contact email |

## Verification results

- `./mvnw clean test`: passed; 2 Spring Boot integration tests, 0 failures, 0 errors. Tests use H2 and exercise both resource APIs, validation, PATCH preservation/null behavior, tag matching, missing records/owners, duplicate email handling, and persisted shift ownership.
- Maven wrapper files are present and `./mvnw -version` launches Maven 3.9.9.
- `./mvnw spring-boot:run` started successfully with the isolated H2 test classpath; `GET /api/profiles` returned HTTP 200 and `[]`. The process was stopped after the smoke test.
- PostgreSQL runtime connectivity was not verified: the local server does not have the configured default `postgres` role or `volunteer_shift_hub` database. Configure a local PostgreSQL database before starting the application.

## Request artifacts

See `Volunteer-Shift-Hub.postman_collection.json` and `REQUEST-CHECKLIST.md` for a ready-to-run API collection and manual request checklist.
