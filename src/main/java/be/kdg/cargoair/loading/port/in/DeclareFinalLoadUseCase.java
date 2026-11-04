package be.kdg.cargoair.loading.port.in;

import be.kdg.cargoair.loading.domain.Flight;

public interface DeclareFinalLoadUseCase {

    Flight declareFinalLoad(DeclareFinalLoadCommand command);
}
