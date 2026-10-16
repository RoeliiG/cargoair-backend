package be.kdg.cargoair.common.messages;

import java.time.Instant;
import java.util.UUID;

// every message that leaves or enters the application through RabbitMQ
public interface IntegrationMessage {

    UUID messageId();

    Instant producedAt();

    int formatVersion();
}
