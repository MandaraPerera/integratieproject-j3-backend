package be.kdg.ip.platform_service_backend.shop.api.request;

import java.util.UUID;

public record PlacePurchaseRequest(
        UUID gameId
) {
}
