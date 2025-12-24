package be.kdg.ip.platform_service_backend.user.api.request;

import java.util.UUID;

public record SendFriendRequestRequest(
        UUID targetPlayerId
) {
}
