package be.kdg.cargoair.flights.domain;

import lombok.Getter;

// the standard IATA delay codes, planners pick them by number (00-05 are airline specific, we don't use them)
@Getter
public enum DelayCode {
    NO_GATE_OWN_AIRLINE(6, "No gate or stand available due to own airline activity"),
    AIRCRAFT_CONNECTION_MAINTENANCE(7, "Aircraft connection due to maintenance"),
    AIRCRAFT_CONNECTION_OTHER(8, "Aircraft connection due to traffic, marketing or ground handling"),
    GROUND_TIME_TOO_SHORT(9, "Scheduled ground time below the declared minimum"),

    LATE_CHECK_IN(11, "Late check-in, passengers accepted after the deadline"),
    CHECK_IN_CONGESTION(12, "Late check-in due to congestion in the check-in area"),
    CHECK_IN_ERROR(13, "Check-in error"),
    PASSENGER_OVERSALES(14, "Overselling or booking errors"),
    BOARDING(15, "Boarding discrepancies or missing checked-in passenger"),
    PASSENGER_CONVENIENCE(16, "Commercial publicity, passenger convenience or VIP"),
    CATERING_ORDER(17, "Late or incorrect catering order"),
    BAGGAGE_PROCESSING(18, "Baggage processing and sorting"),
    REDUCED_MOBILITY(19, "Boarding or deboarding of passengers with reduced mobility"),

    CARGO_DOCUMENTATION(21, "Cargo documentation errors"),
    LATE_CARGO_POSITIONING(22, "Late positioning of cargo"),
    LATE_CARGO_ACCEPTANCE(23, "Late acceptance of cargo"),
    CARGO_PACKING(24, "Inadequate packing of cargo"),
    CARGO_OVERSALES(25, "Cargo oversales or booking errors"),
    LATE_WAREHOUSE_PREPARATION(26, "Late preparation of cargo in the warehouse"),
    MAIL_OVERSALES(27, "Mail oversales or packing"),
    LATE_MAIL_POSITIONING(28, "Late positioning of mail"),
    LATE_MAIL_ACCEPTANCE(29, "Late acceptance of mail"),

    AIRCRAFT_DOCUMENTATION(31, "Aircraft documentation late or inaccurate"),
    LOADING(32, "Loading or unloading, bulky or special load, lack of loading staff"),
    LOADING_EQUIPMENT(33, "Loading equipment lacking or broken down"),
    SERVICING_EQUIPMENT(34, "Servicing equipment lacking or broken down"),
    AIRCRAFT_CLEANING(35, "Aircraft cleaning"),
    FUELLING(36, "Fuelling or defuelling"),
    CATERING(37, "Late catering delivery or loading"),
    ULD(38, "ULDs, containers or pallets lacking or broken down"),
    TECHNICAL_EQUIPMENT(39, "Technical equipment such as pushback lacking or broken down"),

    AIRCRAFT_DEFECT(41, "Aircraft defects"),
    SCHEDULED_MAINTENANCE(42, "Late release from scheduled maintenance"),
    NON_SCHEDULED_MAINTENANCE(43, "Non-scheduled maintenance or additional work"),
    SPARES(44, "Spares and maintenance equipment lacking or broken down"),
    AOG_SPARES(45, "AOG spares to be carried to another station"),
    AIRCRAFT_CHANGE_TECHNICAL(46, "Aircraft change for technical reasons"),
    NO_STANDBY_AIRCRAFT(47, "No planned standby aircraft for technical reasons"),
    CABIN_CONFIGURATION(48, "Scheduled cabin configuration or version adjustment"),

    DAMAGE_IN_FLIGHT(51, "Damage during flight operations"),
    DAMAGE_ON_GROUND(52, "Damage during ground operations"),
    DEPARTURE_CONTROL_SYSTEM(55, "Departure control, check-in or load control system"),
    CARGO_SYSTEM(56, "Cargo preparation or documentation system"),
    FLIGHT_PLAN_SYSTEM(57, "Flight plan system"),
    OTHER_SYSTEM(58, "Other automated systems"),

    LATE_FLIGHT_PLAN(61, "Late or changed flight plan or flight documentation"),
    OPERATIONAL_REQUIREMENTS(62, "Operational requirements, fuel or load alteration"),
    LATE_CREW_BOARDING(63, "Late crew boarding or departure procedures"),
    FLIGHT_DECK_CREW_SHORTAGE(64, "Flight deck crew shortage"),
    FLIGHT_DECK_CREW_REQUEST(65, "Flight deck crew special request or error"),
    LATE_CABIN_CREW_BOARDING(66, "Late cabin crew boarding or departure procedures"),
    CABIN_CREW_SHORTAGE(67, "Cabin crew shortage"),
    CABIN_CREW_REQUEST(68, "Cabin crew error or special request"),
    CAPTAIN_SECURITY_CHECK(69, "Captain's request for an extraordinary security check"),

    WEATHER_DEPARTURE(71, "Weather at the departure station"),
    WEATHER_DESTINATION(72, "Weather at the destination station"),
    WEATHER_EN_ROUTE(73, "Weather en route or at the alternate"),
    DE_ICING(75, "De-icing of the aircraft"),
    RUNWAY_CLEARING(76, "Removal of snow, ice, water or sand from the airport"),
    WEATHER_GROUND_HANDLING(77, "Ground handling impaired by adverse weather"),

    ATC_EN_ROUTE(81, "ATC restriction en route or capacity"),
    ATC_STAFF_OR_EQUIPMENT(82, "ATC restriction due to staff shortage or equipment failure"),
    ATC_DESTINATION(83, "ATC restriction at the destination"),
    ATC_WEATHER_DESTINATION(84, "ATC restriction due to weather at the destination"),
    SECURITY(85, "Mandatory security"),
    IMMIGRATION_CUSTOMS_HEALTH(86, "Immigration, customs or health"),
    AIRPORT_FACILITIES(87, "Airport facilities, stands, ramp congestion or gates"),
    DESTINATION_AIRPORT_RESTRICTION(88, "Restrictions at the destination airport"),
    DEPARTURE_AIRPORT_RESTRICTION(89, "Restrictions at the departure airport"),

    LOAD_CONNECTION(91, "Load connection, awaiting load from another flight"),
    THROUGH_CHECK_IN_ERROR(92, "Through check-in error"),
    AIRCRAFT_ROTATION(93, "Late arrival of the aircraft from another flight"),
    CABIN_CREW_ROTATION(94, "Cabin crew rotation"),
    CREW_ROTATION(95, "Crew rotation, awaiting crew from another flight"),
    OPERATIONS_CONTROL(96, "Operations control, rerouting, diversion or aircraft change"),
    INDUSTRIAL_ACTION_OWN_AIRLINE(97, "Industrial action within the own airline"),
    INDUSTRIAL_ACTION_OUTSIDE(98, "Industrial action outside the own airline"),
    OTHER(99, "Other reason, not matching any code above");

    private final int number;
    private final String description;

    DelayCode(int number, String description) {
        this.number = number;
        this.description = description;
    }

    public static DelayCode of(int number) {
        for (DelayCode code : values()) {
            if (code.number == number) {
                return code;
            }
        }
        throw new IllegalArgumentException("Unknown IATA delay code: " + number);
    }
}
