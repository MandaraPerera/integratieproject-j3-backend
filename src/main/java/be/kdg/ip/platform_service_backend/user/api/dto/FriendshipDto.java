package be.kdg.ip.platform_service_backend.user.api.dto;

import be.kdg.ip.platform_service_backend.user.domain.friendship.Friendship;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;

import java.time.Instant;
import java.util.UUID;

public record FriendshipDto(
        UUID id,
        FriendshipPlayerDto sender,
        FriendshipPlayerDto receiver,
        String status,
        Instant invitedAt,
        Instant connectedAt
) {
    public record FriendshipPlayerDto(UUID id, String username) {
        public static FriendshipPlayerDto from(Player player) {
            return new FriendshipPlayerDto(player.getId().id(), player.getUsername());
        }
    }

    public static FriendshipDto from(Friendship friendship) {
        return new FriendshipDto(
                friendship.getId().id(),
                FriendshipPlayerDto.from(friendship.getSender()),
                FriendshipPlayerDto.from(friendship.getReceiver()),
                friendship.getStatus().name(),
                friendship.getInvitedAt(),
                friendship.getConnectedAt()
        );
    }
}
