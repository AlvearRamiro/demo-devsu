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

Requires Docker to be installed and running. This builds the app and starts it with a PostgreSQL database:

```sh
docker compose up --build
```

In another terminal, check that it responds:

```sh
curl localhost:8080/api/v1/customers
```

It should return an empty page: `{"page":0,"size":20,"totalItems":0,"items":[]}`. Press `Ctrl+C` to stop it. Data is kept between runs; to delete it, run `docker compose down -v`.

## Run from source

Requires Java 21. Start only the database (on local port 5433), then the app:

```sh
docker compose up -d db
./gradlew bootRun
```

Run the tests with `./gradlew build`. They start their own temporary database, so Docker must be running.

The build fails if the tests cover less than 95% of the lines, not counting generated code. The report is in `build/reports/jacoco/test/html/index.html`.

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

The list returns `page`, `size`, `totalItems` and `items`. Every error has a stable `code`: `VALIDATION_FAILED` (400), `CUSTOMER_NOT_FOUND` (404), `ID_NUMBER_ALREADY_REGISTERED` (409), `INTERNAL_ERROR` (500) or `REQUEST_TIMEOUT` (504).

## Health and metrics

| Path | Use |
| --- | --- |
| `/actuator/health` | Overall status: `UP` or `DOWN`, without details |
| `/actuator/health/liveness` | Whether the app is running; restart it when this fails |
| `/actuator/health/readiness` | Whether it can serve requests, database included; stop sending traffic when this fails |
| `/actuator/prometheus` | Metrics for Prometheus: requests, JVM, database connections; all tagged `application="demo"` |

Docker Compose uses the readiness check, so `docker compose ps` shows the app as `healthy` once it can serve requests.

The API has no authentication yet, so do not expose it publicly. The same applies to `/actuator/prometheus`.
