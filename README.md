# CargoAir Backend

## Challenges & Accomplishments

### Challenges

- **Not losing messages when RabbitMQ is down.** A change and its messages have to be saved together. We used the Spring Modulith outbox and a job that sends failed messages again.
- **Two bounded contexts that share no tables.** Load planning keeps its own copy of a flight, built from events. An older ETD can arrive after a newer one, so every event has a sequence number.
- **Dates in IATA messages.** A telegram only has the day of the month and a time, so the full date has to be derived. The cases around midnight and the end of a month took the most tests.
- **The offloading check.** We had to work out the routes to the door for every position, including the nose and tail positions that need a clear row.
- **Time zones.** Everything is stored in UTC, but the planners work in Brussels time. Late flights were listed under the wrong day until we searched by the day in Brussels.
- **Keycloak.** Getting the roles and the audience right for both the API and the React app took several tries.

### What we are most proud of

- A delay registered while RabbitMQ is down is saved, and every message goes out once when RabbitMQ is back. We tested this with a real outage (`outage-demo.http`).
- The rules live in the domain. The time calculations are in `Departure` and `Arrival`, and a new load check is one new class.
- A message that cannot be processed is retried, then set aside in a dead letter queue, and it can be replayed (`dlq-demo.http`).

---

## ✅ Finished Features

### Flights

- [x] Creating flights from SSM messages, without duplicates when a message arrives twice
- [x] Sending an FLM for every created flight
- [x] Registering, changing and removing delays, as far as the state of the flight allows
- [x] Calculating ETD and ETA from the delays
- [x] Recording the actual departure and arrival with the tolerance rules
- [x] Refusing the departure until the final load has been received
- [x] Sending MVT-ED, MVT-EA, MVT-AD and MVT-AA telegrams
- [x] Removing flights and their load after the retention period

### Cargo

- [x] Booking ULDs from ULD messages, without duplicates
- [x] Floor plan of the Boeing 747-400 freighter main deck
- [x] Giving a ULD a position, moving it and taking it off the deck inside the loading window
- [x] Load checks: lateral balance, offloading and not all cargo loaded
- [x] Reporting which ULD is blocked by which other ULD
- [x] Declaring the load final after confirming the soft warnings, and sending the CPM

### General

- [x] Messages are sent after an outage, each of them once
- [x] Invalid messages go to a dead letter queue and are logged
- [x] Policy settings stored in the database and changed through the API by the admin
- [x] Simulator for schedules and bookings, only in the `dev` profile
- [x] Login with Keycloak and a role check on every endpoint
- [x] Logging of refused messages, duplicates and connection problems
- [x] Tests for the time and delay rules, SSM processing, IATA dates and the load checks

---

## ❌ Unfinished / Planned Features

- [ ] Publisher confirms, so a message RabbitMQ drops after accepting it is sent again
- [ ] Autoload: proposing positions for the whole load
- [ ] Other aircraft types and floor plans
- [ ] More load checks: longitudinal balance, dangerous goods and floor limits
- [ ] Receiving telegrams from partners
- [ ] Geographic consistency between flights, aircraft and ULDs
