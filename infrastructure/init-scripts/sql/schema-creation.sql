CREATE USER kdg WITH PASSWORD 'kdg';
CREATE DATABASE kdg;
GRANT ALL PRIVILEGES ON DATABASE kdg TO kdg;

\c kdg kdg;
CREATE SCHEMA kdg_flights;
CREATE SCHEMA kdg_loading;


CREATE TABLE kdg_flights.flight (
                           uuid                     UUID                     PRIMARY KEY,
                           flight_number            VARCHAR(10)              NOT NULL,
                           scheduled_departure_date DATE                     NOT NULL,
                           departure_airport        VARCHAR(3)               NOT NULL,
                           arrival_airport          VARCHAR(3)               NOT NULL,
                           aircraft_registration    VARCHAR(20)              NOT NULL,
                           scheduled_departure      TIMESTAMP WITH TIME ZONE NOT NULL,
                           scheduled_arrival        TIMESTAMP WITH TIME ZONE NOT NULL,
                           actual_departure         TIMESTAMP WITH TIME ZONE,
                           actual_arrival           TIMESTAMP WITH TIME ZONE,
                           final_load_received      BOOLEAN                  NOT NULL,
                           sequence                 BIGINT                   NOT NULL,
                           version                  BIGINT                   NOT NULL,
                           UNIQUE (flight_number, scheduled_departure_date, departure_airport)
);

CREATE TABLE kdg_flights.delay (
                           flight_uuid UUID         NOT NULL REFERENCES kdg_flights.flight (uuid),
                           delay_id    UUID         NOT NULL,
                           kind        VARCHAR(20)  NOT NULL,
                           minutes     INT          NOT NULL,
                           code        VARCHAR(10)  NOT NULL,
                           description VARCHAR(255) NOT NULL
);

-- only one row (id 1), the defaults can be changed through the policy endpoint
CREATE TABLE kdg_flights.flight_policy (
                           id                            INT PRIMARY KEY,
                           actual_time_tolerance_minutes INT NOT NULL,
                           retention_days                INT NOT NULL
);

INSERT INTO kdg_flights.flight_policy (id, actual_time_tolerance_minutes, retention_days)
VALUES (1, 5, 7);



CREATE TABLE kdg_loading.flight (
                           uuid                     UUID                     PRIMARY KEY,
                           flight_number            VARCHAR(10)              NOT NULL,
                           scheduled_departure_date DATE                     NOT NULL,
                           departure_airport        VARCHAR(3)               NOT NULL,
                           destination              VARCHAR(3)               NOT NULL,
                           scheduled_departure      TIMESTAMP WITH TIME ZONE NOT NULL,
                           estimated_departure      TIMESTAMP WITH TIME ZONE NOT NULL,
                           last_applied_sequence    BIGINT                   NOT NULL,
                           departed                 BOOLEAN                  NOT NULL,
                           load_final               BOOLEAN                  NOT NULL,
                           version                  BIGINT                   NOT NULL,
                           UNIQUE (flight_number, scheduled_departure_date, departure_airport)
);

CREATE TABLE kdg_loading.uld (
                           flight_uuid UUID           NOT NULL REFERENCES kdg_loading.flight (uuid),
                           code        VARCHAR(20)    NOT NULL,
                           weight      NUMERIC        NOT NULL,
                           weight_unit VARCHAR(2)     NOT NULL,
                           destination VARCHAR(3)     NOT NULL,
                           position    VARCHAR(5),
                           UNIQUE (flight_uuid, code),
                           UNIQUE (flight_uuid, position)
);

-- only one row (id 1), the defaults can be changed through the policy endpoint
CREATE TABLE kdg_loading.load_policy (
                           id                             INT           PRIMARY KEY,
                           window_opening_minutes         INT           NOT NULL,
                           window_closing_minutes         INT           NOT NULL,
                           max_lateral_difference_percent NUMERIC(5, 2) NOT NULL,
                           offloading_kind                VARCHAR(10)   NOT NULL
);

INSERT INTO kdg_loading.load_policy (id, window_opening_minutes, window_closing_minutes,
                                          max_lateral_difference_percent, offloading_kind)
VALUES (1, 720, 20, 10, 'HARD');


-- The Event Publication Registry of Spring Modulith 2.x: one row per event and listener, written in the
-- publishing transaction. Schema from the Spring Modulith reference, appendix, PostgreSQL. It gets a schema
-- of its own: since PostgreSQL 15 the kdg user may not create tables in public, and application.properties
-- points Hibernate's default schema, used only by this table, at kdg_events.
CREATE SCHEMA kdg_events;

CREATE TABLE kdg_events.event_publication
(
  id                     UUID NOT NULL,
  listener_id            TEXT NOT NULL,
  event_type             TEXT NOT NULL,
  serialized_event       TEXT NOT NULL,
  publication_date       TIMESTAMP WITH TIME ZONE NOT NULL,
  completion_date        TIMESTAMP WITH TIME ZONE,
  status                 TEXT,
  completion_attempts    INT,
  last_resubmission_date TIMESTAMP WITH TIME ZONE,
  PRIMARY KEY (id)
);
CREATE INDEX event_publication_serialized_event_hash_idx ON kdg_events.event_publication USING hash(serialized_event);
CREATE INDEX event_publication_by_completion_date_idx ON kdg_events.event_publication (completion_date);
