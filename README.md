# Dogs API

A small Micronaut + Java 21 RESTful service for a police-force dog registry.

## Stack

- Micronaut 4 (Netty), Java 21+ (built/tested on 25)
- Micronaut Data JDBC + H2 in-memory + Flyway
- MapStruct for entity → DTO mapping
- Jakarta Bean Validation (custom class-level constraint for state-dependent fields)
- JUnit 5 + `@MicronautTest` integration tests

## Run

Requires a JDK 21+ on `JAVA_HOME`.

```sh
./gradlew run        # starts on http://localhost:8080
./gradlew test       # run integration tests
```

## Endpoints

All under `/api/dogs`. Soft-deleted dogs are excluded from list and single-get.

| Method | Path                        | Notes                                             |
|--------|-----------------------------|---------------------------------------------------|
| POST   | `/api/dogs/`                | Create. 201 + `Location` header.                  |
| GET    | `/api/dogs/dogs`            | List, paginated, filterable.                      |
| GET    | `/api/dogs/{id}`            | Get one. 404 if missing/deleted.                  |
| PUT    | `/api/dogs/{id}`            | Full replace. Same validation as create.          |
| DELETE | `/api/dogs/{id}`            | Soft-delete. 204. Row remains in DB for audit.    |

### Pagination

Standard Micronaut `Pageable`:

```
GET /api/dogs/dogs?page=0&size=20&sort=name,asc
```

### Filter

`filter=` accepts a URL-encoded JSON object. Supported keys: `name`, `breed`, `supplier`. Each is case-insensitive substring.

```
GET /api/dogs/dogs?filter=%7B%22breed%22%3A%22shepherd%22%7D
```

Invalid JSON → 400.

### Request body

```json
{
  "name": "Rex",
  "breed": "German Shepherd",
  "supplier": "Acme K9",
  "badgeId": "K9-001",
  "gender": "MALE",
  "birthDate": "2022-03-01",
  "dateAcquired": "2023-01-15",
  "statusCode": "IN_TRAINING",
  "leavingDate": null,
  "leavingReasonCode": null,
  "kennellingCharacteristic": null
}
```

- `gender`: `MALE` | `FEMALE`.
- `statusCode`: `IN_TRAINING` | `IN_SERVICE` | `RETIRED` | `LEFT`.
- `leavingReasonCode`: `TRANSFERRED` | `RETIRED_PUT_DOWN` | `KIA` | `REJECTED` | `RETIRED_REHOUSED` | `DIED`.
- `leavingDate` and `leavingReasonCode` are required when `statusCode` is `LEFT` or `RETIRED`, and rejected otherwise.
- `supplier` is matched against the `supplier` table by name (case-insensitive); a new row is created on first use and reused thereafter.

## Design notes

- **Soft delete** via `deleted_at` on `dog` and `supplier`. The list query joins on supplier and filters out rows where `deleted_at IS NULL` to keep audit history while hiding deleted rows from API consumers.
- **Reference data** (`dog_status`, `leaving_reason`) seeded in `V2__seed_reference_data.sql`. No HTTP surface — clients use codes; unknown codes return 400.
- **MapStruct** handles `Dog → DogResponse`. Inverse direction (request → entity) is done manually in `DogService` because it requires DB lookups for status, leaving reason, and supplier.
- **Validation** is split: field-level (`@NotBlank`, `@PastOrPresent`, etc.) and class-level (`@ConsistentDogState`) for cross-field rules.
