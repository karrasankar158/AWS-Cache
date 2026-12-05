# TCH-style daily settlement Redis demo

Small Spring Boot 3 application demonstrating a **date-keyed cache** for a hypothetical bank clearing/settlement workflow. This is a learning example only; it is not a payment system or a production banking implementation.

## Example use case

At the end of a processing day, a bank keeps a short-lived daily settlement summary: the total credits and total debits for that date. Redis stores the JSON snapshot under `tch:settlement:YYYY-MM-DD`, for example `tch:settlement:2026-12-05`. The entry expires automatically after the configured TTL. `totalCredits` and `totalDebits` are demonstration fields; change them to the two fields your use case actually needs.

## Run locally

Requirements: Java 17+ and Maven 3.9+.

```bash
docker compose up -d
cd redis-test-app-in-springboot
mvn spring-boot:run
```

The Compose file binds Redis to loopback on port 6379 for local development. The Spring app defaults to `localhost:6379` and a 24-hour TTL.

## API

Save or replace a daily snapshot (optional TTL override in seconds):

```bash
curl -X PUT 'http://localhost:8080/api/settlements/2026-12-05?ttlSeconds=3600' \
  -H 'Content-Type: application/json' \
  -d '{"totalCredits":12500.00,"totalDebits":9800.00}'
```

Get it (returns 404 if missing or expired):

```bash
curl 'http://localhost:8080/api/settlements/2026-12-05'
```

Delete it (returns 204 if deleted, 404 if it did not exist):

```bash
curl -i -X DELETE 'http://localhost:8080/api/settlements/2026-12-05'
```

## Redis configuration

`src/main/resources/application.properties` uses environment-backed defaults so connection details can be changed later without editing code:

- `REDIS_HOST` (default `localhost`)
- `REDIS_PORT` (default `6379`)
- `REDIS_PASSWORD` (default empty)
- `REDIS_DATABASE` (default `0`)
- `REDIS_SSL_ENABLED` (default `false`)
- `REDIS_TTL_SECONDS` (default `86400`)

Example for running the app in Docker on the same Compose network as Redis: set `REDIS_HOST=redis` (the Compose service name). For an EC2-hosted Redis, configure the app with its reachable private DNS/IP and credentials through environment variables. Do not commit credentials, expose Redis publicly, or open port 6379 to the internet; restrict security-group access to the application host and enable appropriate authentication/TLS for your deployment.
