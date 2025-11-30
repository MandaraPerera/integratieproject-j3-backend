package be.kdg.ip.platform_service_backend.user.api.dto;

import be.kdg.ip.platform_service_backend.user.domain.player.Gender;

import java.time.LocalDate;

public record PlayerProfileDto(String name, String email,LocalDate birthDate,
                               String country,
                               Gender gender) {
}
