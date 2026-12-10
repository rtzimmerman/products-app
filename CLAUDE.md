# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

Two independent apps, no shared build:
- `backend/products-api/` – Spring Boot 4 REST API (Gradle, Java)
- `frontend/` – Next.js 16 / React 19 client (npm, TypeScript)

The frontend calls the backend directly from the browser (`frontend/src/app/lib/product-api.ts`, base URL from `NEXT_PUBLIC_API_URL`, default `http://localhost:8080`). The API contract is `GET /api/products` → `[{id, name}]` and `POST /api/products` with `{"name": "..."}` → 201 `{id, name}`; keep both sides in step when it changes.

## Commands

Backend (run from `backend/products-api/`, not `backend/`):
```bash
./gradlew bootRun                                   # http://localhost:8080
./gradlew bootRun --args='--server.port=8081'       # if 8080 is taken (often an IDE-launched instance)
./gradlew test
./gradlew test --tests 'com.example.productsapi.ProductControllerTests'
./gradlew test --tests '*ProductControllerTests.createRejectsBlankName'
```

Frontend (run from `frontend/`):
```bash
npm install
npm run dev     # http://localhost:3000
npm run lint
npm run build
```
The frontend has no test setup.

## Git workflow

Never commit to `main` directly. Make every change on a feature branch named `feature/<short-description>` (e.g. `feature/delete-product`), then open a PR into `main`.

## Backend architecture

- There is **no database**. `ProductRepository` is a plain `@Repository` class holding products in a `ConcurrentSkipListMap` seeded with three mock products (ids 1–3); ids come from an `AtomicLong`. Data resets on restart. No JPA, datasource or `schema.sql`.
- `ProductRepository.save` always assigns a new id and ignores any client-supplied `id`, so POST can never overwrite an existing product. Preserve this.
- `Product` is both the API model and the stored object; validation (`@NotBlank` on `name`) runs via `@Valid` in `ProductController`, returning 400.
- Because the repository is a singleton, controller tests that create products use `@DirtiesContext(AFTER_EACH_TEST_METHOD)` so each test starts from the three seeded products.
- `CorsConfig` allows `http://localhost:3000` and `http://127.0.0.1:3000` on `/api/**`.
- Spring Boot 4 moved test auto-configuration packages, e.g. `org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc`.

`docker-compose.yml` (Postgres on port 6000) is left over from the earlier database version and is unused by the backend.

## Frontend notes

- `frontend/AGENTS.md` is generated and re-added by `next dev`; don't edit or remove it. Its rule applies: this Next.js version differs from older ones, so read the guides in `frontend/node_modules/next/dist/docs/` before writing frontend code.
- `next.config.ts` enables `cacheComponents` and `partialPrefetching`. `src/app/page.tsx` is a client component (`"use client"`).
