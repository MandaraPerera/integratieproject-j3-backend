package be.kdg.ip.platform_service_backend.user.api.dto;

import be.kdg.ip.platform_service_backend.user.domain.player.Player;

import java.time.LocalDate;
import java.util.UUID;

public record PlayerDto(
        UUID id,
        String username,
        String email,
        String firstName,
        String lastName,
        LocalDate birthDate,
        String country,
        String gender,
        UUID libraryId
) {
    public static PlayerDto from(Player player) {
        return new PlayerDto(
                player.getId().id(),
                player.getUsername(),
                player.getEmail(),
                player.getFirstName(),
                player.getLastName(),
                player.getBirthDate() == null ? null : player.getBirthDate(),
                player.getCountry() == null ? null : player.getCountry().name(),
                player.getGender() == null ? null : player.getGender().name(),
                player.getLibraryId().id()
        );
    }
}
