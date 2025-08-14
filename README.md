# microservices-spring-example

Multi-module Spring Boot microservices:
- discovery (Eureka)
- hotel (MongoDB + Redis cache)
- reservation (PostgreSQL + Redis cache)
- apigateway (Spring Cloud Gateway)

Observability: Micrometer Tracing (Brave) + Zipkin.

## Build & test

- Run all tests:
	- Windows PowerShell
		- `./mvnw.cmd -T 1C test`

- Package (skip tests):
	- `./mvnw.cmd -T 1C -DskipTests package`

Artifacts are created under each module's `target/`.

## Run locally (Docker infra + apps on host)

1) Start infra (Postgres, Redis, Mongo, Zipkin):
	 - `docker compose up -d`

2) Start apps (each in its folder):
	 - `./mvnw.cmd spring-boot:run`

Default ports:
- discovery: 8761
- apigateway: 8080
- hotel: 8081
- reservation: 8082

Zipkin UI: http://localhost:9411

## Kubernetes (optional)

Manifests in `k8s/` for: discovery, mongodb+hotel, redis, postgres+reservation, apigateway, zipkin.

Apply to default namespace:
- `kubectl apply -f k8s`

Port-forward Zipkin UI (if needed):
- `kubectl port-forward svc/zipkin 9411:9411`