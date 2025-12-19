package be.kdg.ip.platform_service_backend.user.api.dto;

import be.kdg.ip.platform_service_backend.user.domain.player.Gender;

import java.time.Instant;
import java.time.LocalDate;

public record PlayerProfileDto(String name,
                               String email,
                               Instant birthDate,
                               String country,
                               Gender gender) {
}
