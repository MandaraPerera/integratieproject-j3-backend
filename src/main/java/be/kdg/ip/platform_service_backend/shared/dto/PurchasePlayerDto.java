package be.kdg.ip.platform_service_backend.shared.dto;

import java.time.LocalDate;

public record PurchasePlayerDto(
        String country,
        LocalDate birthdate
) {

}
