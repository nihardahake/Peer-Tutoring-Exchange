# Peer Tutoring Exchange

A Spring Boot REST application for Lab 02. It manages tutor profiles and tutoring offers using a clean controller, service, repository, entity, and DTO structure.

## Technology stack

- Java 17
- Maven
- Spring Boot 4.2.1
- Spring Data JPA
- Bean Validation
- PostgreSQL
- JUnit 5, Mockito, and H2 for tests

## Database setup

Create a PostgreSQL database and role:

```sql
CREATE DATABASE peer_tutoring;
CREATE USER peer_tutoring WITH PASSWORD 'choose-a-local-password';
GRANT ALL PRIVILEGES ON DATABASE peer_tutoring TO peer_tutoring;
```

Set environment variables before running the application:

```bash
export DB_URL='jdbc:postgresql://localhost:5432/peer_tutoring'
export DB_USERNAME='peer_tutoring'
export DB_PASSWORD='choose-a-local-password'
```

The application uses `spring.jpa.hibernate.ddl-auto=update` for local development. This creates and updates tables while retaining data across restarts. Use a real local PostgreSQL instance for restart verification; tests use H2 and do not replace PostgreSQL restart testing.

## Run the application

From the project directory:

```bash
./mvnw spring-boot:run
```

In IntelliJ IDEA:

1. Open the project directory as a Maven project.
2. Set Project SDK to JDK 17.
3. Set **Settings > Build Tools > Maven > Runner** to use JDK 17.
4. Add `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` to the Run Configuration environment variables.
5. Run `PeerTutoringExchangeApplication`.

The application starts on `http://localhost:8080`.

## DTO design and update behavior

Separate create, replace, patch, and response DTO records prevent JPA entities from leaking through the API. Tutoring offer responses include `ownerId`, `ownerName`, and `ownerEmail` instead of nested recursive DTOs.

- `PUT` replaces the complete editable state and requires title, description, tags, and owner ID for offers.
- `PATCH` updates only supplied fields.
- A PATCH field whose JSON value is `null` is ignored. Existing values are preserved.
- IDs in request DTOs are never used to replace generated entity IDs.
- Tag strings are stored lower-case and searches compare complete tags with case-insensitive matching.

## API endpoints

### Tutor profiles

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/profiles` | Create profile |
| GET | `/api/profiles` | List profiles |
| GET | `/api/profiles/{id}` | Retrieve profile |
| PUT | `/api/profiles/{id}` | Replace profile |
| PATCH | `/api/profiles/{id}` | Patch profile |
| GET | `/api/profiles/search?tag=java` | Search exact complete tags |

Create example:

```json
POST /api/profiles
Content-Type: application/json

{
  "name": "Asha Rao",
  "email": "asha@example.test",
  "bio": "Teaches Java to beginners",
  "tags": ["java"]
}
```

Response:

```json
{
  "id": 1,
  "name": "Asha Rao",
  "email": "asha@example.test",
  "bio": "Teaches Java to beginners",
  "tags": ["java"]
}
```

Patch example:

```json
PATCH /api/profiles/1
Content-Type: application/json

{"bio":"Updated beginner Java coach","email":null}
```

The response preserves the existing email and all fields not supplied.

### Tutoring offers

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/listings` | Create offer |
| GET | `/api/listings` | List offers |
| GET | `/api/listings/{id}` | Retrieve offer |
| PUT | `/api/listings/{id}` | Replace offer |
| PATCH | `/api/listings/{id}` | Patch offer |
| GET | `/api/listings/search?tag=collections` | Search exact complete tags |
| GET | `/api/listings/by-owner/{ownerId}` | List offers owned by a profile |

Create example:

```json
POST /api/listings
Content-Type: application/json

{
  "title": "Java collections practice",
  "description": "Beginner exercises on lists and maps",
  "tags": ["collections"],
  "ownerId": 1
}
```

Response shape:

```json
{
  "id": 1,
  "title": "Java collections practice",
  "description": "Beginner exercises on lists and maps",
  "tags": ["collections"],
  "ownerId": 1,
  "ownerName": "Asha Rao",
  "ownerEmail": "asha@example.test"
}
```

### Status codes

- `201 Created`: successful create
- `200 OK`: reads and updates
- `400 Bad Request`: invalid or incomplete input
- `404 Not Found`: missing profile, offer, or owner
- `409 Conflict`: duplicate email
- Empty list/search results are returned as `[]`

## Verification

Run:

```bash
./mvnw test
./mvnw clean test-compile
```

Tests cover profile create/list/retrieve, replace/patch, mixed-case tag search, offer CRUD and owner behavior, nonexistent owners, duplicate emails, missing records, empty results, and explicit-null PATCH behavior.

Actual verification completed:

- `./mvnw -q clean test-compile` passed.
- `./mvnw -q test` passed with 12 tests, 0 failures, 0 errors.
- The packaged application started against local PostgreSQL.
- The sample profile and offer were returned after startup.
- The application was stopped and restarted; both records remained in PostgreSQL, confirming persistence across restart.

## Request checklist

Use this as a Postman request checklist:

- [ ] Create Asha Rao; confirm `201`
- [ ] Get `/api/profiles`; confirm Asha appears
- [ ] Search `/api/profiles/search?tag=JAVA`; confirm Asha appears
- [ ] Create a duplicate email; confirm `409`
- [ ] Create the Java collections offer with owner ID 1; confirm `201`
- [ ] Get `/api/listings`; confirm the offer appears
- [ ] Patch an offer title only; confirm description, tags, and owner remain
- [ ] Search `/api/listings/search?tag=COLLECTIONS`; confirm the offer appears
- [ ] Get `/api/listings/by-owner/1`; confirm the offer appears
- [ ] Request a nonexistent owner or record; confirm `404`
- [ ] Search with `no-such-tag`; confirm `200 []`
- [ ] Restart the PostgreSQL-backed application; confirm both records remain

# Final Project extension

The Lab 02 REST API remains available under `/api/profiles` and `/api/listings`. The final-project extension adds account authentication, JWT authorization, time slots, session requests, and notifications.

## Authentication

Register:

```http
POST /api/auth/register
Content-Type: application/json

{
  "fullName": "Asha Rao",
  "email": "asha@example.test",
  "password": "secure123",
  "role": "TUTOR"
}
```

Login:

```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "asha@example.test",
  "password": "secure123"
}
```

Use the returned `token` as:

```http
Authorization: Bearer <token>
```

Passwords are stored using BCrypt. JWT secrets should be supplied through `JWT_SECRET` and `JWT_EXPIRATION_MS` in deployed environments.

## Final-project endpoints

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |
| POST | `/api/slots` | Tutor |
| GET | `/api/slots/me` | Tutor |
| GET | `/api/profiles/{profileId}/slots` | Public |
| PUT | `/api/slots/{slotId}` | Slot-owning tutor |
| DELETE | `/api/slots/{slotId}` | Slot-owning tutor |
| POST | `/api/sessions` | Learner |
| GET | `/api/sessions/me` | Learner |
| GET | `/api/sessions/me/{id}` | Request-owning learner |
| GET | `/api/sessions/pending` | Tutor |
| POST | `/api/sessions/{id}/confirm` | Request-owning tutor |
| POST | `/api/sessions/{id}/decline` | Request-owning tutor |
| POST | `/api/sessions/{id}/cancel` | Learner or tutor owner |
| POST | `/api/sessions/{id}/complete` | Request-owning tutor |
| GET | `/api/notifications` | Authenticated account |
| PATCH | `/api/notifications/{id}/read` | Notification-owning account |

## Session transitions

- `PENDING -> CONFIRMED`
- `PENDING -> DECLINED`
- `PENDING -> CANCELLED`
- `CONFIRMED -> CANCELLED`
- `CONFIRMED -> COMPLETED`

Learners can cancel pending or confirmed future sessions. Tutors can decline pending sessions and complete confirmed sessions after the end time.

## Booking concurrency

The confirmation transaction reloads the `SessionRequest` and `TimeSlot` with JPA pessimistic write locks. It checks the slot status and confirmed overlap state again inside the transaction. It also locks matching learner-confirmed session rows through `findConfirmedOverlaps`. The first transaction reserves the row and state; competing confirmations wait and then observe the reserved state or receive a 409 conflict.

Cancelling a confirmed future booking sets the slot back to `AVAILABLE` in the same transaction. Existing tests do not yet execute real multi-threaded PostgreSQL confirmation calls, so a final claim of concurrency correctness should wait for that dedicated integration test.

## Postman checklist

- [ ] Register tutor and learner accounts.
- [ ] Login and save both JWT values.
- [ ] Create a tutor profile with the Asha account.
- [ ] Create a future Java slot as the tutor.
- [ ] Browse the profile and view available slots as a learner.
- [ ] Create a session request.
- [ ] Confirm the request as the tutor.
- [ ] Verify the learner notification.
- [ ] Test decline and cancel transitions.
- [ ] Test another tutor cannot confirm or view the wrong request.
- [ ] Test cross-account notification access returns 403.

## Final-project status

Implemented:

- Account entity with roles and BCrypt passwords.
- Registration, login, JWT generation/filtering, and global exception handling.
- TimeSlot entity, validation, ownership, overlap prevention, and REST endpoints.
- SessionRequest entity, transitions, notifications, and pessimistic slot/learner locking queries.
- Notification entity and owner-only endpoints.
- Maven CI workflow without Docker.
- Existing Lab 02 code and 12 passing tests remain intact.

Known remaining validation work:

- Real multi-threaded PostgreSQL confirmation integration test.
- Full end-to-end register/profile/slot/session workflow integration test.
- Tutor-owned profile creation endpoint directly tied to authenticated account should be finalized.
