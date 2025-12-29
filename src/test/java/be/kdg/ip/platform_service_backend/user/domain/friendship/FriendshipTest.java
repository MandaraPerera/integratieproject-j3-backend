package be.kdg.ip.platform_service_backend.user.domain.friendship;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.friendship.exception.FriendshipAlreadyAcceptedException;
import be.kdg.ip.platform_service_backend.user.domain.friendship.exception.PlayerIsNotReceiverException;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FriendshipTest {

    @Test
    void create_initialisesPending_andSetsInvitedAt_andNullConnectedAt() {
        Player sender = mockPlayer(UUID.randomUUID(), "sender");
        Player receiver = mockPlayer(UUID.randomUUID(), "receiver");

        Friendship friendship = Friendship.create(sender, receiver);

        assertThat(friendship.getId()).isNotNull();
        assertThat(friendship.getSender()).isSameAs(sender);
        assertThat(friendship.getReceiver()).isSameAs(receiver);
        assertThat(friendship.getStatus()).isEqualTo(FriendshipStatus.PENDING);
        assertThat(friendship.getInvitedAt()).isNotNull();
        assertThat(friendship.getConnectedAt()).isNull();
        assertThat(friendship.isAccepted()).isFalse();
    }

    @Test
    void accept_setsAccepted_andSetsConnectedAt_whenReceiverAccepts() {
        UUID senderUuid = UUID.randomUUID();
        UUID receiverUuid = UUID.randomUUID();

        Player sender = mockPlayer(senderUuid, "sender");
        Player receiver = mockPlayer(receiverUuid, "receiver");

        Friendship friendship = new Friendship(
                new FriendshipId(UUID.randomUUID()),
                sender,
                receiver,
                FriendshipStatus.PENDING,
                Instant.parse("2025-01-01T00:00:00Z"),
                null
        );

        friendship.accept(new PlayerId(receiverUuid));

        assertThat(friendship.getStatus()).isEqualTo(FriendshipStatus.ACCEPTED);
        assertThat(friendship.isAccepted()).isTrue();
        assertThat(friendship.getConnectedAt()).isNotNull();
    }

    @Test
    void accept_throws_whenNonReceiverAccepts() {
        UUID senderUuid = UUID.randomUUID();
        UUID receiverUuid = UUID.randomUUID();
        UUID otherUuid = UUID.randomUUID();

        Player sender = mockPlayer(senderUuid, "sender");
        Player receiver = mockPlayer(receiverUuid, "receiver");

        Friendship friendship = new Friendship(
                new FriendshipId(UUID.randomUUID()),
                sender,
                receiver,
                FriendshipStatus.PENDING,
                Instant.parse("2025-01-01T00:00:00Z"),
                null
        );

        assertThatThrownBy(() -> friendship.accept(new PlayerId(otherUuid)))
                .isInstanceOf(PlayerIsNotReceiverException.class);
    }

    @Test
    void accept_throws_whenAlreadyAccepted() {
        UUID senderUuid = UUID.randomUUID();
        UUID receiverUuid = UUID.randomUUID();

        Player sender = mockPlayer(senderUuid, "sender");
        Player receiver = mockPlayer(receiverUuid, "receiver");

        Friendship friendship = new Friendship(
                new FriendshipId(UUID.randomUUID()),
                sender,
                receiver,
                FriendshipStatus.ACCEPTED,
                Instant.parse("2025-01-01T00:00:00Z"),
                Instant.parse("2025-01-02T00:00:00Z")
        );

        assertThatThrownBy(() -> friendship.accept(new PlayerId(receiverUuid)))
                .isInstanceOf(FriendshipAlreadyAcceptedException.class);
    }

    @Test
    void isPlayerNotInFriendship_true_onlyForThirdParty() {
        UUID senderUuid = UUID.randomUUID();
        UUID receiverUuid = UUID.randomUUID();
        UUID otherUuid = UUID.randomUUID();

        Player sender = mockPlayer(senderUuid, "sender");
        Player receiver = mockPlayer(receiverUuid, "receiver");

        Friendship friendship = new Friendship(
                new FriendshipId(UUID.randomUUID()),
                sender,
                receiver,
                FriendshipStatus.PENDING,
                Instant.parse("2025-01-01T00:00:00Z"),
                null
        );

        assertThat(friendship.isPlayerNotInFriendship(new PlayerId(senderUuid))).isFalse();
        assertThat(friendship.isPlayerNotInFriendship(new PlayerId(receiverUuid))).isFalse();
        assertThat(friendship.isPlayerNotInFriendship(new PlayerId(otherUuid))).isTrue();
    }

    private static Player mockPlayer(UUID playerUuid, String username) {
        Player p = mock(Player.class);
        when(p.getId()).thenReturn(new PlayerId(playerUuid));
        when(p.getUsername()).thenReturn(username);
        return p;
    }
}
