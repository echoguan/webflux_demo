# Spring WebFlux Demo (Mono/Flux Examples)

This project demonstrates beginner-friendly Spring WebFlux patterns with Mono/Flux:

- Pagination with `skip`/`take`
- Batch import with `buffer` + `concatMap`
- Composition with `zip` (User + Score -> ProfileView)
- Streaming endpoints (SSE and NDJSON)

## Prerequisites

- JDK 17+
- Gradle (wrapper included)

## Run

```bash
./gradlew bootRun
```

The app starts on `http://localhost:8080`.

## REST Endpoints

Annotated controller (`/users`):

- `GET /users` — list all users
- `GET /users/{id}` — get one
- `POST /users` — create one
- `PUT /users/{id}` — update
- `DELETE /users/{id}` — delete
- `GET /users/page?page=0&size=10` — pagination demo
- `POST /users/import` — batch import (JSON array or NDJSON stream of `User`)
- `GET /users/profiles/{id}` — zip composition: `User` + `Score`
- `GET /users/events` — Server-Sent Events (text/event-stream)
- `GET /users/logs` — NDJSON streaming

Functional routes (same behaviors) are available under `/api/users/...`.

## Models

- `User { id, name, email }`
- `Score { userId, value }`
- `ProfileView { id, name, email, score }`
- `Event { type, data, time }`
- `LogEntry { time, message }`

## Notes

- No blocking calls in handlers; everything composes with Mono/Flux.
- SSE endpoint uses `onBackpressureLatest` for safety.
- Lombok is enabled (`@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`).

## Test

```bash
./gradlew test
```


