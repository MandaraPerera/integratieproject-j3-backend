package be.kdg.ip.platform_service_backend.user.infrastructure.persistence.friendship.jpa;

import be.kdg.ip.platform_service_backend.user.domain.friendship.Friendship;
import be.kdg.ip.platform_service_backend.user.domain.friendship.FriendshipId;
import be.kdg.ip.platform_service_backend.user.domain.friendship.FriendshipStatus;
import be.kdg.ip.platform_service_backend.user.infrastructure.persistence.player.jpa.JpaPlayerEntity;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "friendships")
@NoArgsConstructor
public class JpaFriendshipEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private JpaPlayerEntity sender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", nullable = false)
    private JpaPlayerEntity receiver;

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false)
    private FriendshipStatus status;

    @Column(nullable = false)
    private Instant invitedAt;

    @Column
    private Instant connectedAt;

    public JpaFriendshipEntity(
            UUID id, JpaPlayerEntity sender, JpaPlayerEntity receiver,
            FriendshipStatus status, Instant invitedAt, Instant connectedAt
    ) {
        this.id = id;
        this.sender = sender;
        this.receiver = receiver;
        this.status = status;
        this.invitedAt = invitedAt;
        this.connectedAt = connectedAt;
    }

    public static JpaFriendshipEntity fromDomain(
            Friendship friendship,
            JpaPlayerEntity sender,
            JpaPlayerEntity receiver
    ) {
        return new JpaFriendshipEntity(
                friendship.getId().id(),
                sender,
                receiver,
                friendship.getStatus(),
                friendship.getInvitedAt(),
                friendship.getConnectedAt()
        );
    }

    public Friendship toDomain() {
        return new Friendship(
                new FriendshipId(id),
                sender.toDomain(),
                receiver.toDomain(),
                status,
                invitedAt,
                connectedAt
        );
    }
}
