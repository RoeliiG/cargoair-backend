package be.kdg.cargoair;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.modulith.core.ApplicationModules;

@SpringBootApplication
public class CargoAirApplication {

    private static final Logger logger = LoggerFactory.getLogger(CargoAirApplication.class);

    static void main(String[] args) {
        ApplicationModules modules = ApplicationModules.of(CargoAirApplication.class);
        modules.forEach(module ->
                logger.info("Discovered module: " + module.getIdentifier()));

        SpringApplication.run(CargoAirApplication.class, args);
    }

}
