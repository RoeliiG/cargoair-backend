# Cargo Air backend

Backend for the air freight operations of Programming 6: flight planning and load planning as a Spring Modulith application.

## Requirements

- JDK 25
- Docker

## Running

Start the infrastructure (PostgreSQL, RabbitMQ, the partner service and Keycloak):

```bash
cd infrastructure
docker compose up -d
cd ..
```

A fresh clone has no Keycloak realm yet. Follow [keycloak_setup.md](keycloak_setup.md) once.

Start the application. The simulator only exists with the `dev` profile:

```bash
./mvnw spring-boot:run "-Dspring-boot.run.profiles=dev"
```

| Service | Address |
|---|---|
| API | http://localhost:8080/api |
| Keycloak | http://localhost:8180 |
| RabbitMQ management | http://localhost:15672 (user / password) |
| Partner service | http://localhost:8000 |
| PostgreSQL | localhost:5443 |

## Users

The password is `password` for all of them.

| User | Role | May change |
|---|---|---|
| `flightplanner` | `flight_planner` | delays, actual departure and arrival |
| `loadplanner` | `load_planner` | ULD positions, load check, final load |
| `admin` | `admin` | policy settings, simulator |

Every role may read everything.

## Tests

The infrastructure must be running:

```bash
./mvnw test
```

## HTTP requests

The requests are in `src/test/http` (IntelliJ HTTP client, environment `dev`). Put the client secret in `http-client.private.env.json`, see the Keycloak guide.

| File | What it is for |
|---|---|
| `simulator.http` | send schedules (SSM) and bookings (ULD) |
| `flights.http` | flights, delays, actual times, flight policy |
| `load.http` | deck, checks, final load, load policy |
| `outage-demo.http` | a delay registered while RabbitMQ is down is sent once it is back |
| `dlq-demo.http` | a message that cannot be processed ends up in the dead letter queue |

The policy settings have no screen: `GET` and `PUT` on `/api/policy/flights` and `/api/policy/loads`.

## Resetting the database

Stop the infrastructure, delete the folder `infrastructure/postgresql` and start it again. Keycloak keeps its own data, so the realm stays.

## Modules

| Package | Responsibility |
|---|---|
| `flights` | flights, delays, actual times, retention |
| `loading` | bookings, deck positions, load checks, final load |
| `simulator` | turns JSON requests into feed messages (`dev` only) |
| `common` | shared value objects and message records |
| `config` | configuration shared by the modules |

## Messages

| Message | Format | Direction |
|---|---|---|
| SSM | JSON | schedule feed to `flights` |
| ULD | JSON | cargo feed to `loading` |
| FLM | JSON | `flights` to `loading` and the partners |
| MVT (ED, EA, AD, AA) | IATA telegram | `flights` to the partners |
| CPM | JSON | `loading` to `flights` and the partners |

Messages are stored in the outbox in the same transaction as the change, and sent again when RabbitMQ was unavailable. A message that cannot be processed goes to a `.dlq` queue.
