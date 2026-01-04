package be.kdg.ip.platform_service_backend.user.infrastructure.persistence.friendship;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.friendship.Friendship;
import be.kdg.ip.platform_service_backend.user.domain.friendship.FriendshipId;
import be.kdg.ip.platform_service_backend.user.domain.friendship.FriendshipRepository;
import be.kdg.ip.platform_service_backend.user.domain.friendship.FriendshipStatus;
import be.kdg.ip.platform_service_backend.user.infrastructure.persistence.friendship.jpa.JpaFriendshipEntity;
import be.kdg.ip.platform_service_backend.user.infrastructure.persistence.friendship.jpa.JpaFriendshipRepository;
import be.kdg.ip.platform_service_backend.user.infrastructure.persistence.player.jpa.JpaPlayerEntity;
import be.kdg.ip.platform_service_backend.user.infrastructure.persistence.player.jpa.JpaPlayerRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbFriendshipRepository implements FriendshipRepository {

    private final JpaFriendshipRepository jpaFriendshipRepository;
    private final JpaPlayerRepository jpaPlayerRepository;

    public DbFriendshipRepository(
            JpaFriendshipRepository jpaFriendshipRepository,
            JpaPlayerRepository jpaPlayerRepository
    ) {
        this.jpaFriendshipRepository = jpaFriendshipRepository;
        this.jpaPlayerRepository = jpaPlayerRepository;
    }

    @Override
    public Optional<Friendship> findById(FriendshipId friendshipId) {
        return jpaFriendshipRepository.findById(friendshipId.id())
                .map(JpaFriendshipEntity::toDomain);
    }

    @Override
    public void save(Friendship friendship) {
        PlayerId senderId = friendship.getSender().getId();
        PlayerId receiverId = friendship.getReceiver().getId();

        JpaPlayerEntity sender = jpaPlayerRepository.findById(senderId.id()).orElseThrow(senderId::notFound);
        JpaPlayerEntity receiver = jpaPlayerRepository.findById(receiverId.id()).orElseThrow(receiverId::notFound);

        JpaFriendshipEntity jpaFriendshipEntity = JpaFriendshipEntity.fromDomain(friendship, sender, receiver);
        jpaFriendshipRepository.save(jpaFriendshipEntity);
    }

    @Override
    public boolean existsBetween(PlayerId playerA, PlayerId playerB) {
        return jpaFriendshipRepository.existsBySender_IdAndReceiver_IdOrSender_IdAndReceiver_Id(
                playerA.id(), playerB.id(),
                playerB.id(), playerA.id()
        );
    }

    @Override
    public void deleteById(FriendshipId friendshipId) {
        jpaFriendshipRepository.deleteById(friendshipId.id());
    }

    @Override
    public List<Friendship> findAllReceivedForPlayer(PlayerId playerId) {
        return jpaFriendshipRepository.findAllByReceiver_IdAndStatus(playerId.id(), FriendshipStatus.PENDING)
                .stream().map(JpaFriendshipEntity::toDomain).toList();
    }

    @Override
    public List<Friendship> findAllSentForPlayer(PlayerId playerId) {
        return jpaFriendshipRepository.findAllBySender_IdAndStatus(playerId.id(), FriendshipStatus.PENDING)
                .stream().map(JpaFriendshipEntity::toDomain).toList();
    }

    @Override
    public List<Friendship> findAllAcceptedForPlayer(PlayerId playerId) {
        return jpaFriendshipRepository.findAllAcceptedForPlayer(playerId.id())
                .stream().map(JpaFriendshipEntity::toDomain).toList();
    }
}
