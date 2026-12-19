# Products App

A minimal end-to-end app: Next.js (React) frontend → Spring Boot backend with in-memory mock data. Lists products and creates a product.

## Prerequisites

- Node.js 24 LTS or newer (`nvm use` in `frontend/` reads `.nvmrc`)
- JDK 17 (the Gradle toolchain targets Java 17)

## Mock data

The backend does not use a database. Products live in memory in `ProductRepository`, which starts with three mock products:

| id | name |
|----|------|
| 1 | Safety Glasses |
| 2 | Work Gloves |
| 3 | Cordless Drill |

Products you create are kept until the backend restarts, then the list resets to these three.

## Start backend

```bash
cd backend/products-api
./gradlew bootRun
```

Runs on http://localhost:8080.

- `GET  /api/products` returns all products
- `POST /api/products` with body `{"name": "P1"}` creates a product (400 if `name` is blank)

## Start frontend

```bash
cd frontend
npm install
npm run dev
```

Runs on http://localhost:3000 and calls the backend at http://localhost:8080 (override with `NEXT_PUBLIC_API_URL`).

## Verify

1. Open http://localhost:3000
2. Create a product named `P1`
3. Confirm `P1` appears in the list (it stays after a page refresh, but not after a backend restart)

Optional API check:

```bash
curl -X POST localhost:8080/api/products -H 'Content-Type: application/json' -d '{"name":"P1"}'
curl localhost:8080/api/products
```

## Notes

- Frontend uses Next.js (App Router, TypeScript) instead of plain React. It is React-based and runs as a client component calling the Spring Boot API directly.
- Backend allows the frontend origin (`http://localhost:3000`) via `CorsConfig`.

## How you built it

> Edit this section so it reflects what you actually did.

- **Tools:** Built with IntelliJ for Backend and VSCode for Frontend. Docker Desktop was used to run container for DB locally. Claude was also used to create some initial scaffolding and Docker Compose file, as well as template for initial documentation.
- **Approach:** Database table first, then backend endpoints (verified with curl), then the UI, checking each layer before moving on.
- **Decision:** Kept the schema to `id` and `name`. Layered packages pattern (`controller`, `model`, `repository`, `config`) to allow for future codebase growth.
- **Decision:** Docker Compose for Postgres and a pinned Node version (`.nvmrc`) so setup is repeatable for a teammate.
- **Would do differently:** Add automated tests (controller and repository tests, a frontend component test), and a CI workflow.