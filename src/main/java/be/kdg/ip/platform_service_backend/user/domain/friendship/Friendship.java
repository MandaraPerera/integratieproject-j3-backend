package be.kdg.ip.platform_service_backend.user.domain.friendship;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.friendship.exception.FriendshipAlreadyAcceptedException;
import be.kdg.ip.platform_service_backend.user.domain.friendship.exception.PlayerIsNotReceiverException;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;
import org.springframework.util.Assert;

import java.time.Instant;

@Getter
@Entity
public class Friendship {

    @Identity
    private final FriendshipId id;
    private final Player sender;
    private final Player receiver;
    private FriendshipStatus status;
    private final Instant invitedAt;
    private Instant connectedAt;

    public Friendship(FriendshipId id, Player sender, Player receiver, FriendshipStatus status, Instant invitedAt, Instant connectedAt) {
        Assert.notNull(id, "FriendshipId cannot be null");
        Assert.notNull(sender, "PlayerOne cannot be null");
        Assert.notNull(receiver, "PlayerTwo cannot be null");
        Assert.notNull(status, "Status cannot be null");
        Assert.notNull(invitedAt, "InvitedAt cannot be null");
        Assert.notNull(connectedAt, "ConnectedAt cannot be null");

        this.id = id;
        this.sender = sender;
        this.receiver = receiver;
        this.status = status;
        this.invitedAt = invitedAt;
        this.connectedAt = connectedAt;
    }

    public static Friendship create(Player sender, Player receiver) {
        return new Friendship(
                FriendshipId.create(),
                sender,
                receiver,
                FriendshipStatus.PENDING,
                Instant.now(),
                null
        );
    }

    public void accept(PlayerId playerId) {
        if (playerId != receiver.getId()) throw new PlayerIsNotReceiverException();
        if (status == FriendshipStatus.ACCEPTED) throw new FriendshipAlreadyAcceptedException();
        status = FriendshipStatus.ACCEPTED;
        connectedAt = Instant.now();
    }

    public void reject(PlayerId playerId) {
        if (playerId != receiver.getId()) throw new PlayerIsNotReceiverException();
        if (status == FriendshipStatus.ACCEPTED) throw new FriendshipAlreadyAcceptedException();
    }

    public boolean isPlayerInFriendship(PlayerId playerId) {
        return sender.getId().equals(playerId) || receiver.getId().equals(playerId);
    }
}
