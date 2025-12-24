package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.friendship.Friendship;
import be.kdg.ip.platform_service_backend.user.domain.friendship.FriendshipId;
import be.kdg.ip.platform_service_backend.user.domain.friendship.FriendshipRepository;
import be.kdg.ip.platform_service_backend.user.domain.friendship.exception.FriendshipExistsException;
import be.kdg.ip.platform_service_backend.user.domain.friendship.exception.PlayerIsNotInFriendshipException;
import be.kdg.ip.platform_service_backend.user.domain.friendship.exception.ReceiverIsSenderException;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FriendshipService {

    private final FriendshipRepository friendshipRepository;
    private final PlayerService playerService;

    public FriendshipService(FriendshipRepository friendshipRepository, PlayerService playerService) {
        this.friendshipRepository = friendshipRepository;
        this.playerService = playerService;
    }

    public Friendship findById(FriendshipId friendshipId, PlayerId playerId) {
        Friendship friendship = friendshipRepository.findById(friendshipId).orElseThrow(friendshipId::notFound);
        if (!friendship.isPlayerInFriendship(playerId)) throw new PlayerIsNotInFriendshipException();
        return friendship;
    }

    public Friendship sendRequest(PlayerId senderId, PlayerId receiverId) {
        if (senderId.equals(receiverId)) throw new ReceiverIsSenderException();
        if (friendshipRepository.existsBetween(senderId, receiverId)) throw new FriendshipExistsException();

        Player sender = playerService.findById(senderId);
        Player receiver = playerService.findById(receiverId);

        Friendship requestedFriendship = Friendship.create(sender, receiver);
        friendshipRepository.save(requestedFriendship);
        return requestedFriendship;
    }

    // accept request
    public Friendship acceptRequest(FriendshipId friendshipId, PlayerId playerId) {
        Friendship friendship = findById(friendshipId, playerId);
        friendship.accept(playerId);
        return friendship;
    }

    // decline request
    public void declineRequest(FriendshipId friendshipId, PlayerId playerId) {
        Friendship friendship = findById(friendshipId, playerId);
        friendship.reject(playerId);
        friendshipRepository.deleteById(friendship.getId());
    }

    // get list of pending requests

    // get list of friends
}
