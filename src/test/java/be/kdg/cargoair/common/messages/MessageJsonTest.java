package be.kdg.cargoair.common.messages;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MessageJsonTest {

    private static final UUID FLIGHT_ID = UUID.randomUUID();
    private static final LocalDate DATE = LocalDate.of(2026, 1, 9);
    private static final Instant TIME = Instant.parse("2026-01-09T06:45:00Z");

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Test
    void scheduleMessageSurvivesJson() {
        ScheduleMessage message = new ScheduleMessage(DATE, DATE.plusDays(30),
                List.of(DayOfWeek.MONDAY, DayOfWeek.FRIDAY), LocalTime.of(6, 45), LocalTime.of(9, 10),
                "HJ221", "BRU", "JFK", "SXBAA");

        assertSurvivesJson(message);
    }

    @Test
    void uldMessageSurvivesJson() {
        UldMessage message = new UldMessage("HJ221", 9, "BRU", "AKE16689R7",
                new BigDecimal("1250.50"), "KG", "JFK");

        assertSurvivesJson(message);
    }

    @Test
    void flightCreatedEventSurvivesJson() {
        FlightCreatedEvent event = new FlightCreatedEvent(FLIGHT_ID, 1, "HJ221", DATE, "BRU", "JFK", "SXBAA",
                TIME, TIME.plusSeconds(8 * 3600));

        assertSurvivesJson(event);
    }

    @Test
    void estimatedDepartureChangedEventSurvivesJson() {
        EstimatedDepartureChangedEvent event = new EstimatedDepartureChangedEvent(FLIGHT_ID, 2, "HJ221", DATE,
                "BRU", "SXBAA", TIME);

        assertSurvivesJson(event);
    }

    @Test
    void estimatedArrivalChangedEventSurvivesJson() {
        EstimatedArrivalChangedEvent event = new EstimatedArrivalChangedEvent(FLIGHT_ID, 3, "HJ221", DATE,
                "JFK", "SXBAA", TIME);

        assertSurvivesJson(event);
    }

    @Test
    void flightDepartedEventSurvivesJson() {
        FlightDepartedEvent event = new FlightDepartedEvent(FLIGHT_ID, 4, "HJ221", DATE, "BRU", "SXBAA", TIME);

        assertSurvivesJson(event);
    }

    @Test
    void flightLandedEventSurvivesJson() {
        FlightLandedEvent event = new FlightLandedEvent(FLIGHT_ID, 5, "HJ221", DATE, "JFK", "SXBAA", TIME);

        assertSurvivesJson(event);
    }

    @Test
    void flightRemovedEventSurvivesJson() {
        FlightRemovedEvent event = new FlightRemovedEvent(FLIGHT_ID, 6, "HJ221", DATE, "BRU");

        assertSurvivesJson(event);
    }

    @Test
    void loadDeclaredFinalEventSurvivesJson() {
        List<PlacedUld> ulds = List.of(
                new PlacedUld("AKE16689R7", "CL", new BigDecimal("1250.50"), "KG", "JFK"),
                new PlacedUld("PMC12345AB", "RR", new BigDecimal("3000.00"), "LB", "JFK"));
        LoadDeclaredFinalEvent event = new LoadDeclaredFinalEvent(FLIGHT_ID, "HJ221", DATE, "BRU", ulds);

        assertSurvivesJson(event);
    }

    @Test
    void shortConstructorFillsIdMomentAndVersion() {
        FlightRemovedEvent first = new FlightRemovedEvent(FLIGHT_ID, 6, "HJ221", DATE, "BRU");
        FlightRemovedEvent second = new FlightRemovedEvent(FLIGHT_ID, 6, "HJ221", DATE, "BRU");

        assertNotEquals(first.messageId(), second.messageId());
        assertNotNull(first.producedAt());
        assertEquals(1, first.formatVersion());
    }

    @Test
    void timesAreWrittenAsUtcText() {
        FlightCreatedEvent event = new FlightCreatedEvent(FLIGHT_ID, 1, "HJ221", DATE, "BRU", "JFK", "SXBAA",
                TIME, TIME.plusSeconds(8 * 3600));

        String json = jsonMapper.writeValueAsString(event);

        assertTrue(json.contains("\"scheduledDepartureDate\":\"2026-01-09\""), json);
        assertTrue(json.contains("\"std\":\"2026-01-09T06:45:00Z\""), json);
        assertTrue(json.contains("\"formatVersion\":1"), json);
    }

    // delay codes are only shown to the planners, never sent
    private void assertSurvivesJson(IntegrationMessage message) {
        String json = jsonMapper.writeValueAsString(message);

        assertEquals(message, jsonMapper.readValue(json, message.getClass()));
        assertFalse(json.toLowerCase().contains("delay"), "message contains a delay: " + json);
    }
}
