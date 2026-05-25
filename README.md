# Nobel Prize API (Ktor + PostgreSQL)

Backend service with JWT auth, Nobel Prize caching, user favorites, and Swagger UI docs.

## Features

- JWT authorization (`POST /login`)
- Nobel prizes import from public API (`GET /prizes`, DB cache + initial API load)
- PostgreSQL storage (recommended for Neon)
- Favorite prizes per user
- Console request logging (`CallLogging`)
- OpenAPI spec and Swagger UI (`/openapi.yaml`, `/docs`)
- Layered structure close to Clean Architecture:
  - `domain` (entities, repository interfaces, exceptions)
  - `application` (use-cases)
  - `infrastructure` (PostgreSQL/Neon, JWT, Nobel API client)
  - `routing`/`dto` (HTTP API)

## Configure Neon PostgreSQL

Set environment variables before running:

```bash
export DATABASE_JDBC_URL="jdbc:postgresql://<neon-host>/<db>?sslmode=require&channelBinding=require"
export DATABASE_USERNAME="<neon-user>"
export DATABASE_PASSWORD="<neon-password>"
export JWT_SECRET="<very-strong-secret>"
```

Optional:

```bash
export DATABASE_MAX_POOL_SIZE=5
export JWT_DOMAIN="https://prac4.local"
export JWT_AUDIENCE="prac4-users"
export JWT_REALM="prac4-api"
export JWT_TTL_MINUTES=60
export NOBEL_API_BASE_URL="https://api.nobelprize.org"
export NOBEL_LOAD_LIMIT=200
```

## Run

```bash
./gradlew run
```

## API Endpoints

Open:
- `POST /login`
- `GET /prizes`
- `GET /health`

Protected (Bearer JWT):
- `GET /users/me`
- `GET /users/me/prizes`
- `POST /users/me/prizes/{prizeId}`
- `DELETE /users/me/prizes/{prizeId}`

Docs:
- Swagger UI: `http://127.0.0.1:8080/docs`
- OpenAPI: `http://127.0.0.1:8080/openapi.yaml`

## Seed users

On startup, service creates users if missing:
- `admin` / `admin`
- `user` / `user`
