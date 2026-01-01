package be.kdg.ip.platform_service_backend.user.api.request;

import be.kdg.ip.platform_service_backend.user.domain.player.Country;
import be.kdg.ip.platform_service_backend.user.domain.player.Gender;

import java.time.LocalDate;

public record UpdatePlayerProfileRequest(
        LocalDate birthDate,
        Country country,
        Gender gender
) {
}
