
# CertiVerify Global — starter microservices project

Windows-ready educational starter project using Java 17, Spring Boot 3.3.x, Spring Cloud 2023.0.x, Maven, and Docker Compose.

## Included services
- `eureka-server` — service registry
- `api-gateway` — Gateway routes and load-balanced service discovery
- `auth-service` — issues signed JWTs for demo institutional users
- `application-service` — application CRUD API backed by MySQL
- `certificate-service` — issues certificates after an application is approved
- `verification-service` — checks certificate IDs and cryptographic signatures

## Important
This is a runnable **starter implementation**, not a production certification authority. Demo credentials and JWT secret are for local development only. Replace them before any real deployment. The project uses HMAC signatures for integrity demonstration; certificate issuance must be tightly authorized and signing keys must be securely managed in production.

## Requirements
1. Install JDK 17.
2. Install Docker Desktop for Windows and start it.
3. Install Maven 3.9+ (or use the included Maven wrapper if you add one).
4. From this folder run `docker compose up -d mysql`.
5. In separate PowerShell terminals, from the project root run each service:
   - `mvn -pl eureka-server spring-boot:run`
   - `mvn -pl auth-service spring-boot:run`
   - `mvn -pl application-service spring-boot:run`
   - `mvn -pl certificate-service spring-boot:run`
   - `mvn -pl verification-service spring-boot:run`
   - `mvn -pl api-gateway spring-boot:run`

   First, run `mvn clean install` from the root to compile all modules.
6. Eureka dashboard: http://localhost:8761
7. Gateway: http://localhost:8080
8. Demo auth: `POST http://localhost:8080/auth/token` with JSON:
   `{"username":"institution","password":"demo123"}`
9. Use returned `token` as `Authorization: Bearer <token>` for protected application and certificate endpoints. Public verification is unauthenticated.

## APIs (through gateway)
- `POST /api/applications` — create application
- `GET /api/applications` — list applications
- `GET /api/applications/{id}` — get application
- `PUT /api/applications/{id}` — update application
- `DELETE /api/applications/{id}` — delete application
- `POST /api/certificates/issue/{applicationId}` — issue certificate for an approved application
- `GET /api/certificates/{certificateId}` — retrieve certificate (authenticated)
- `GET /api/verify/{certificateId}` — public verification
- `POST /auth/token` — demo JWT login

## Example flow
1. Obtain JWT.
2. Create application:
   `{"userId":101,"courseName":"Java Programming","status":"PENDING"}`
3. Update it to `APPROVED` using `PUT /api/applications/{id}`.
4. Issue certificate for that application.
5. Verify returned certificate ID using `GET /api/verify/{certificateId}`.

## Database
MySQL database `certiverify`, user `certi`, password `certi123` (local development only). Tables are created by JPA.

## Notes / limitations
- Service-to-service calls use Spring Cloud LoadBalancer via `lb://...` gateway routes / discovery.
- Start multiple instances of `application-service` on different ports only after configuring a second instance with a distinct server port; run e.g. `mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8084` while default is 8083. Register both with Eureka.
- The certificate signature is HMAC-SHA256 with a demo secret. In production use a protected signing key, audit logging, key rotation, stronger issuer controls, and persistent certificate records.
- Tests included are basic context/unit tests. Run `mvn test`.
