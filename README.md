```
 ____                                   ____                                      
/\  _`\                                /\  _`\                                    
\ \ \/\ \     __    ___ ___     ___    \ \ \/\ \     __   __  __    ____  __  __  
 \ \ \ \ \  /'__`\/' __` __`\  / __`\   \ \ \ \ \  /'__`\/\ \/\ \  /',__\/\ \/\ \ 
  \ \ \_\ \/\  __//\ \/\ \/\ \/\ \L\ \   \ \ \_\ \/\  __/\ \ \_/ |/\__, `\ \ \_\ \
   \ \____/\ \____\ \_\ \_\ \_\ \____/    \ \____/\ \____\\ \___/ \/\____/\ \____/
    \/___/  \/____/\/_/\/_/\/_/\/___/      \/___/  \/____/ \/__/   \/___/  \/___/ 
```

## Run with Docker

Requires Docker to be installed and running. This builds the app and starts it with a PostgreSQL database and Kafka.

Recommended: start with a clean database every time, with only the [demo data](#demo-data):

```sh
docker compose down -v
docker compose up --build
```

To keep the data of the previous run instead, skip `docker compose down -v`:

```sh
docker compose up --build
```

In another terminal, check that it responds:

```sh
curl localhost:8080/api/v1/customers
```

It should return the three [demo customers](#demo-data). Press `Ctrl+C` to stop it. The database is kept in the `db-data` volume until `docker compose down -v` deletes it.

## Run from source

Requires Java 21. Start only the database (on local port 5433) and Kafka (on local port 9094), then the app:

```sh
docker compose up -d db kafka
./gradlew bootRun --args='--spring.profiles.active=local'
```

The `local` profile loads the [demo data](#demo-data); without it the database starts empty.

Run the tests with `./gradlew build`. They start their own temporary database, so Docker must be running.

The build fails if the tests cover less than 95% of the lines, not counting generated code or the Kafka messaging code. The report is in `build/reports/jacoco/test/html/index.html`.

## Demo data

With the `local` profile (set in `compose.yaml`), Flyway also runs [`db/seed/R__demo_data.sql`](src/main/resources/db/seed/R__demo_data.sql), which loads the data of the exercise statement. Without the profile, as in production and in the tests, it is never loaded.

| Customer | `customerId` | Accounts (initial → current balance) |
| --- | --- | --- |
| Jose Lema | `00000000-0000-4000-8000-000000000001` | `478758` savings (2000 → 1425), `585545` checking (1000) |
| Marianela Montalvo | `00000000-0000-4000-8000-000000000002` | `225487` checking (100 → 700), `496825` savings (540 → 0) |
| Juan Osorio | `00000000-0000-4000-8000-000000000003` | `495878` savings (0 → 150) |

- Every customer's password is `password-1`
- The accounts were opened in January 2026, and each balance change is a movement on 2026-01-10: try `GET /api/v1/reports?customerId=00000000-0000-4000-8000-000000000002&from=2026-01-01&to=2026-01-31&detailed=true`
- The script is repeatable: Flyway runs it again when the file changes. It only adds rows that are missing, so a changed row is only seen in a clean database (`docker compose down -v`). If the kept data already has a customer with one of these id numbers, or an account with one of these numbers, that row is skipped

## API collection (Insomnia)

[`insomnia-export.demo-devsu.1797791854752/`](insomnia-export.demo-devsu.1797791854752/) has the requests of the Customer, Account and Report APIs, exported from Insomnia v5. To use them, import the folder's files in Insomnia. We use Insomnia instead of Postman because of Postman's licensing.

The requests point to `localhost:8080`, and some use ids from a database of our own: replace them with the ids of your data, such as the [demo data](#demo-data).

The API flows are also tested end to end with [Karate](https://github.com/karatelabs/karate), in `src/test/resources/karate`: a customer opens an account, moves money and gets the report, and the API rejects what the business does not allow. `KarateFlowTest` starts the app with its own database and runs every `.feature` file. They have their own Gradle task, which `./gradlew build` also runs. To run only them:

```sh
./gradlew karateTest
```

The report, with every request and response, is in `build/karate-reports/karate-summary.html`. In GitHub Actions they run in their own step, `Karate tests`, and the report is attached to every run as the `karate-report` artifact.

## Customer API

The contract is [`api/customers.yaml`](api/customers.yaml) (OpenAPI). The build generates the Spring interface and the request and response classes from it, in `build/generated/openapi`. To change the API, edit the contract and run `./gradlew build`; never edit the generated code.

| Method | Path | Action |
| --- | --- | --- |
| `POST` | `/api/v1/customers` | Create a customer |
| `GET` | `/api/v1/customers?page=0&size=20` | List customers by name |
| `GET` | `/api/v1/customers/{customerId}` | Get one customer |
| `PUT` | `/api/v1/customers/{customerId}` | Replace the details; omit `password` to keep the current one |
| `DELETE` | `/api/v1/customers/{customerId}` | Delete the customer |

```sh
curl -i localhost:8080/api/v1/customers -H 'Content-Type: application/json' -d '{
  "idNumber": "0912345678",
  "name": "Ana Torres",
  "gender": "FEMALE",
  "age": 30,
  "address": "Main St 1",
  "phone": "+573119876543",
  "password": "change-me-please"
}'
```

- `gender`: `MALE`, `FEMALE`, `OTHER`
- `idNumber`: 5 to 20 digits, unique per customer, sent as text to keep leading zeros
- `phone`: international format, such as `+573119876543`, without spaces
- `status`: `ACTIVE`, `INACTIVE`; a new customer is always `ACTIVE`, and only `PUT` can change it

The list returns `page`, `size`, `totalItems` and `items`. `GET` requests are not rejected: a negative `page` is read as 0, a `size` below 1 as 20 and above 100 as 100, and an id that is not a UUID gets a 404, like an id that does not exist. Every error has a stable `code`: `VALIDATION_FAILED` (400), `CUSTOMER_NOT_FOUND` (404), `ID_NUMBER_ALREADY_REGISTERED` (409), `INTERNAL_ERROR` (500) or `REQUEST_TIMEOUT` (504).

## Account API

The contract is [`api/accounts.yaml`](api/accounts.yaml). Each account belongs to one customer.

| Method | Path | Action |
| --- | --- | --- |
| `POST` | `/api/v1/accounts` | Open an account for a customer |
| `GET` | `/api/v1/accounts?customerId=...&page=0&size=20` | List accounts by number; `customerId` is optional |
| `GET` | `/api/v1/accounts/{accountId}` | Get one account |
| `PUT` | `/api/v1/accounts/{accountId}` | Change the `type` or the `status` |

```sh
curl -i localhost:8080/api/v1/accounts -H 'Content-Type: application/json' -d '{
  "customerId": "<the customerId returned when creating the customer>",
  "accountNumber": "478758",
  "type": "SAVINGS",
  "initialBalance": 2000.00
}'
```

- `accountNumber`: 6 to 20 digits, unique, sent as text to keep leading zeros
- `type`: `SAVINGS`, `CHECKING`
- `initialBalance`: not negative, at most 2 decimals; it cannot change after the account is opened
- `status`: `ACTIVE`, `INACTIVE`; a new account is always `ACTIVE`

Accounts cannot be deleted; set them `INACTIVE` instead. As a result, a customer that has accounts cannot be deleted either.

New errors: `ACCOUNT_NOT_FOUND` (404), `CUSTOMER_NOT_FOUND` (404, when opening an account for a customer that does not exist), `ACCOUNT_NUMBER_ALREADY_REGISTERED` (409) and `CUSTOMER_HAS_ACCOUNTS` (409).

## Movements

Also in [`api/accounts.yaml`](api/accounts.yaml). A movement is a deposit or a withdrawal, and it changes the balance of the account at once. Movements cannot be changed or deleted: a mistake is fixed with an opposite movement.

| Method | Path | Action |
| --- | --- | --- |
| `POST` | `/api/v1/movements` | Record a movement |
| `GET` | `/api/v1/movements?accountId=...&page=0&size=20` | List movements, newest first; `accountId` is optional |
| `GET` | `/api/v1/movements/{movementId}` | Get one movement |

```sh
curl -i localhost:8080/api/v1/movements -H 'Content-Type: application/json' -d '{
  "accountId": "<the accountId returned when opening the account>",
  "amount": -575
}'
```

- `amount`: positive for a deposit, negative for a withdrawal; not 0, at most 2 decimals. The response also gives the `type` (`DEPOSIT` or `WITHDRAWAL`) and the `balance` after the movement
- A withdrawal larger than the balance is rejected with `INSUFFICIENT_BALANCE` (409), and an `INACTIVE` account accepts no movements: `ACCOUNT_INACTIVE` (409)
- Two movements on the same account at the same time are applied one after the other, so the balance is never wrong

The accounts now also return their current `balance`.

## Movement report

The contract is [`api/reports.yaml`](api/reports.yaml). The account statement of a customer for a period: the accounts they opened in it, with their balance at the end of it and, when detailed, the movements of each account.

| Method | Path | Action |
| --- | --- | --- |
| `GET` | `/api/v1/reports?customerId=...&from=2026-01-01&to=2026-01-31` | The accounts a customer opened in the period, with their balance at the end of it |
| `GET` | `/api/v1/reports?customerId=...&from=2026-01-01&to=2026-01-31&detailed=true` | The same, and the movements of each account in the period |

```sh
curl "localhost:8080/api/v1/reports?customerId=<the customerId>&from=2026-01-01&to=2026-01-31&detailed=true"
```

- `customerId`, `from` and `to` are required. `from` and `to` are days (`yyyy-MM-dd`), both included, read in UTC. `detailed` is optional, `false` by default
- The response has the `customerId`, `customerName`, the period, `detailed` and the `accounts` opened in the period, by number. Each account has its `accountNumber`, `accountType`, `accountStatus`, `createdAt` (when it was opened), `initialBalance` and `balance` at the end of the period (the initial balance if it had no movements by then)
- With `detailed=true`, each account also has its `movements` in the period, oldest first: `movementId`, `date`, `type`, `amount` and the `balance` after it. An account without movements in the period has an empty list. Without it, `movements` is left out
- A customer that does not exist gets `CUSTOMER_NOT_FOUND` (404), and `from` after `to`, a missing parameter or a value that cannot be read gets `VALIDATION_FAILED` (400)

## Customer deactivation (Kafka)

When a customer goes from `ACTIVE` to `INACTIVE`, every `ACTIVE` account of the customer becomes `INACTIVE` too, asynchronously, through Kafka. The `PUT` does not wait for it: the accounts change a few milliseconds later.

```
PUT /api/v1/customers/{id} (status INACTIVE)
  └─ customer saves it and, after the commit, publishes to the topic customer.deactivated (key: customerId)
       └─ account consumes it and sets the customer's active accounts to INACTIVE
```

- The message is JSON: `{"customerId": "...", "occurredAt": "2026-12-20T17:00:00Z"}`. Each module has its own class for it, since modules do not share classes
- Only the change from `ACTIVE` to `INACTIVE` publishes it. Saving a customer that was already inactive publishes nothing, and making a customer active again does not reactivate the accounts
- Receiving the same message twice changes nothing
- A message that is not valid JSON, or has no valid `customerId`, is logged as an error and skipped without retrying. Other failures, such as the database being down, are retried 10 times first. Extra fields are ignored
- It is a demonstration of asynchronous communication between modules: if Kafka is down when the customer is deactivated, the message is lost and the accounts stay active. A transactional outbox would prevent that
- The topic is `messaging.topics.customer-deactivated` in `application.yml`, and Kafka is `spring.kafka.bootstrap-servers` (`SPRING_KAFKA_BOOTSTRAP_SERVERS`)

The integration tests start PostgreSQL and Kafka with Testcontainers, so Docker must be running.

## Dependencies

The versions in use. The Spring Boot plugin sets the version of most libraries (its BOM); the others are set in `build.gradle`.

**Tools**

| Tool | Version | Where it is set |
| --- | --- | --- |
| Java | 21 | `build.gradle` (toolchain) |
| JDK: Amazon Corretto | 21 (21.0.13.1 in the current image) | `Dockerfile`, CI (`distribution: corretto`) |
| Gradle | 9.5.0 | `gradle/wrapper/gradle-wrapper.properties` |
| Docker images | `amazoncorretto:21-al2023` (build), `amazoncorretto:21-al2023-headless` (run), on Amazon Linux 2023 | `Dockerfile` |
| PostgreSQL | 17 (`postgres:17-alpine`) | `compose.yaml`, tests |
| Kafka | 4.4.0 (`apache/kafka:4.4.0`, KRaft) | `compose.yaml`, tests |
| Insomnia | v5 (collection format) | [API collection](#api-collection-insomnia) |

**Application**

| Library | Version |
| --- | --- |
| Spring Boot | 4.2.0 |
| Spring Framework | 7.1.0 |
| Spring Data JPA | 4.2.0 |
| Spring for Apache Kafka (`kafka-clients`) | 4.2.0 (4.4.0) |
| Spring Security Crypto (BCrypt) | 7.2.0 |
| Hibernate ORM | 7.4.15.Final |
| Hibernate Validator | 9.1.6.Final |
| Jackson | 3.1.8 |
| Tomcat (embedded) | 11.0.27 |
| Flyway | 12.11.0 |
| PostgreSQL JDBC driver | 42.7.14 |
| Resilience4j | 2.4.0 |
| Micrometer (Prometheus registry) | 1.18.0 |
| OpenAPI Generator (Gradle plugin) | 7.17.0 |

**Tests**

| Library | Version |
| --- | --- |
| JUnit Jupiter | 6.1.3 |
| AssertJ | 3.27.7 |
| Mockito | 5.24.0 |
| Testcontainers | 2.0.5 |
| ArchUnit | 1.4.1 |
| JaCoCo | 0.8.14 |

To see the full tree with exact versions, run `./gradlew dependencies --configuration runtimeClasspath`.

## Project structure

Each business area is a module with the same four layers. Modules do not use each other's classes, and `ArchitectureTest` checks it. To open an account, `account` calls `GET /api/v1/customers/{id}` over HTTP, as it would if customers were a separate service. The URL is `clients.customer.base-url`, by default this same app, and can be changed with `CLIENTS_CUSTOMER_BASE_URL`. If customers do not answer within 5 seconds, opening an account fails with `CUSTOMER_SERVICE_UNAVAILABLE` (503).

These calls go through a Resilience4j circuit breaker named `customer`. When at least half of the last 10 lookups fail (counting only after 5 calls), it opens. For the next 30 seconds, opening an account fails at once with `CUSTOMER_SERVICE_UNAVAILABLE`, without calling customers. After that, it lets 3 trial calls through to check whether customers have recovered. A customer that does not exist (404) is not a failure. The settings are under `resilience4j.circuitbreaker.instances.customer` in `application.yml`, and its metrics are in `/actuator/prometheus` as `resilience4j_circuitbreaker_*`.

```
com.devsu.demo
├── customer/   domain, application, infrastructure, presentation
├── account/    the same layers; asks the customer API over HTTP whether a customer exists
├── report/     the same layers; read-only reports, which read the customer and account tables with plain SQL
└── shared/     what every module uses, such as the error handler and the error codes
```

## Health and metrics

| Path | Use |
| --- | --- |
| `/actuator/health` | Overall status: `UP` or `DOWN`, without details |
| `/actuator/health/liveness` | Whether the app is running; restart it when this fails |
| `/actuator/health/readiness` | Whether it can serve requests, database included; stop sending traffic when this fails |
| `/actuator/prometheus` | Metrics for Prometheus: requests, JVM, database connections; all tagged `application="demo"` |

Docker Compose uses the readiness check, so `docker compose ps` shows the app as `healthy` once it can serve requests.

The API has no authentication yet, so do not expose it publicly. The same applies to `/actuator/prometheus`.
