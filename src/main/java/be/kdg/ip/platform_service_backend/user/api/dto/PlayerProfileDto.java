package be.kdg.ip.platform_service_backend.user.api.dto;

import be.kdg.ip.platform_service_backend.user.domain.player.Gender;

import java.time.LocalDate;

public record PlayerProfileDto(LocalDate birthDate,
                               String country,
                               Gender gender) {
}
