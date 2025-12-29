package be.kdg.ip.platform_service_backend.user.infrastructure.persistence.friendship.jpa;

import be.kdg.ip.platform_service_backend.user.domain.friendship.FriendshipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface JpaFriendshipRepository extends JpaRepository<JpaFriendshipEntity, UUID> {
    boolean existsBySender_IdAndReceiver_IdOrSender_IdAndReceiver_Id(
            UUID senderId, UUID receiverId,
            UUID senderId2, UUID receiverId2
    );

    List<JpaFriendshipEntity> findAllByReceiver_IdAndStatus(UUID receiverId, FriendshipStatus status);

    List<JpaFriendshipEntity> findAllBySender_IdAndStatus(UUID senderId, FriendshipStatus status);

    @Query("""
                select f from JpaFriendshipEntity f
                join fetch f.sender
                join fetch f.receiver
                where f.status = be.kdg.ip.platform_service_backend.user.domain.friendship.FriendshipStatus.ACCEPTED
                  and (f.sender.id = :playerId or f.receiver.id = :playerId)
            """)
    List<JpaFriendshipEntity> findAllAcceptedForPlayer(@Param("playerId") UUID playerId);
}
