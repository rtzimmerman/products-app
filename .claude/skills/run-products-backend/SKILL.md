---
name: run-products-backend
description: Start the products-api Spring Boot backend locally on a free port, smoke-test GET and POST /api/products, report pass/fail, then stop only the processes it started. Use when asked to run, start, try or smoke-test the backend or API in this repo, or to confirm a backend change works in the running app rather than only in unit tests.
---

# Run and smoke-test the backend

Starts `backend/products-api` with `./gradlew bootRun`, checks the API answers as expected, and shuts it down again. For unit tests use `./gradlew test` instead (see CLAUDE.md); this skill does not fix failures, it reports them.

## Hard rules

- **Check the port before starting.** Port 8080 is often held by an instance launched from the user's IDE. If you skip the check, your requests hit that stale server: empty bodies or a 401 mean another server is answering, not yours.
- **Never stop a process you did not start.** If a port is taken, pick another port. Do not kill the IDE's instance or anything found by a name pattern.

## Procedure

Run steps 1–5 in **one** Bash call: shell variables and `$!` do not survive between calls. Work from `backend/products-api` (not `backend/`).

1. **Pick a free port**, starting at 8081:
   ```bash
   PORT=8081; while lsof -nP -iTCP:$PORT -sTCP:LISTEN >/dev/null; do PORT=$((PORT+1)); done
   ```
   If the user asks why 8080 was skipped, identify its owner with `ps -o pid,lstart,command -p $(lsof -tiTCP:8080 -sTCP:LISTEN)` and report it; do not stop it.

2. **Start in the background**, logging to a file in the scratchpad (not the repo):
   ```bash
   ./gradlew bootRun -q --args="--server.port=$PORT" > "$LOG" 2>&1 & GRADLE_PID=$!
   ```

3. **Wait until it answers**, up to ~60 s, without `sleep` (foreground sleep may be blocked):
   ```bash
   curl -sf --retry 60 --retry-delay 1 --retry-connrefused "localhost:$PORT/api/products"
   ```
   If this fails, print the end of `$LOG`, stop the processes (step 5), and report the startup error.

4. **Smoke-test.** Read `MOCK_PRODUCT_NAMES` in `src/main/java/com/example/productsapi/repository/ProductRepository.java` to get the seed count `N`; data resets on every start.
   | Check | Request | Expect |
   |---|---|---|
   | List | `GET /api/products` | 200, `N` products, ids 1..N |
   | Create | `POST /api/products` `{"name":"Smoke test"}` with `Content-Type: application/json` | 201, `id` = N+1, same name |
   | Validation | `POST /api/products` `{"name":""}` | 400 |
   | No database | `grep -ci 'datasource\|hikari\|postgres' "$LOG"` | 0 |

   Use `curl -s -o /dev/null -w '%{http_code}'` for status codes.

5. **Stop what you started** (skip if the user wants it left running):
   ```bash
   APP_PID=$(lsof -tiTCP:$PORT -sTCP:LISTEN); kill $APP_PID $GRADLE_PID; wait $GRADLE_PID 2>/dev/null
   ```
   `bootRun` forks a separate JVM, so killing only the Gradle PID can leave the server running; the PID listening on the port is the app. Never use `pkill -f` patterns.

6. **Confirm it stopped.** The JVM takes a moment to shut down after `kill`, and `wait` cannot wait for it (it is not a direct child), so poll for up to ~10 s:
   ```bash
   for i in $(seq 1 20); do lsof -nP -iTCP:$PORT -sTCP:LISTEN >/dev/null || break; perl -e 'select(undef,undef,undef,0.5)'; done
   lsof -nP -iTCP:$PORT -sTCP:LISTEN >/dev/null && echo "still running: $APP_PID" || echo "port $PORT free"
   ```
   A single `lsof` check right after `kill` usually still shows the port in use; that is not a failure.

## Leaving it running

When the user wants to use the server (for example with the frontend), start it with the Bash tool's `run_in_background` option instead of `&`, run steps 3–4 in a later call, and report the port and the PIDs to stop later. Remind them the frontend defaults to port 8080: set `NEXT_PUBLIC_API_URL=http://localhost:$PORT` when starting it.

## Report

One line per check with pass/fail and the actual value when it failed, then the port used and the PIDs stopped (or left running). If 8080 was skipped, say what holds it.
