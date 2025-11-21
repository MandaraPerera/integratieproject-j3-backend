package be.kdg.ip.platform_service_backend.games.api.dto;


import be.kdg.ip.platform_service_backend.games.domain.Game;

import java.util.UUID;

public record GameDto(UUID uuid, String name, String description, String image, String url) {
    public static GameDto from(final Game game) {
        return new GameDto(game.getGameId().uuid(), game.getName(), game.getDescription(), game.getImage(), game.getUrl());
    }
}
