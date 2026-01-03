package be.kdg.ip.platform_service_backend.user.api.response;

public record PlayerStatsResponse(
        long gamesPlayed,
        long gamesWon,
        long gamesDrawn
) {
}
