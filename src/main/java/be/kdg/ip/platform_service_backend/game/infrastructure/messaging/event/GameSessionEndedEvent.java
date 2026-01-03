package be.kdg.ip.platform_service_backend.game.infrastructure.messaging.event;

import java.util.UUID;

public record GameSessionEndedEvent(
        UUID sessionId,
        String winner,
        boolean draw
) {
}
