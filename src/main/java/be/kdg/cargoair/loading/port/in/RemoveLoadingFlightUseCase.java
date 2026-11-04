package be.kdg.cargoair.loading.port.in;

public interface RemoveLoadingFlightUseCase {

    void removeFlight(FlightMessageCommand command);
}
