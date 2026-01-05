package be.kdg.ip.platform_service_backend.game.api.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CreateLobbyRequest(
        @NotNull UUID gameId
) {
}
