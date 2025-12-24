package be.kdg.ip.platform_service_backend.user.infrastructure.persistence.friendship.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaFriendshipRepository extends JpaRepository<JpaFriendshipEntity, UUID> {
    boolean existsBySender_IdAndReceiver_IdOrSender_IdAndReceiver_Id(
            UUID senderId, UUID receiverId,
            UUID senderId2, UUID receiverId2
    );
}
