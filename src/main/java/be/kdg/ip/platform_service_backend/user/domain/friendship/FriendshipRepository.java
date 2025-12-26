package be.kdg.ip.platform_service_backend.user.domain.friendship;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.jmolecules.ddd.annotation.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendshipRepository {
    Optional<Friendship> findById(FriendshipId friendshipId);

    void save(Friendship friendship);

    boolean existsBetween(PlayerId playerA, PlayerId playerB);

    void deleteById(FriendshipId friendshipId);

    List<Friendship> findAllReceivedForPlayer(PlayerId playerId);

    List<Friendship> findAllSentForPlayer(PlayerId playerId);

    List<Friendship> findAllAcceptedForPlayer(PlayerId playerId);
}
