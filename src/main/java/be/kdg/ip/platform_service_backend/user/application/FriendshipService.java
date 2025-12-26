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

import java.util.List;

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
        if (friendship.isPlayerNotInFriendship(playerId)) throw new PlayerIsNotInFriendshipException();
        return friendship;
    }

    // send new request
    public Friendship sendRequest(PlayerId senderId, String username) {
        Player receiver = playerService.findByUsername(username);
        if (senderId.equals(receiver.getId())) throw new ReceiverIsSenderException();
        if (friendshipRepository.existsBetween(senderId, receiver.getId())) throw new FriendshipExistsException();

        Player sender = playerService.findById(senderId);

        Friendship requestedFriendship = Friendship.create(sender, receiver);
        friendshipRepository.save(requestedFriendship);
        return requestedFriendship;
    }

    // accept incoming request
    public Friendship acceptRequest(FriendshipId friendshipId, PlayerId playerId) {
        Friendship friendship = findById(friendshipId, playerId);
        friendship.accept(playerId);
        friendshipRepository.save(friendship);
        return friendship;
    }

    // decline or cancel request
    public void deleteFriendship(FriendshipId friendshipId, PlayerId playerId) {
        Friendship friendship = findById(friendshipId, playerId);
        friendshipRepository.deleteById(friendship.getId());
    }

    // get list of received requests
    public List<Friendship> getReceivedRequests(PlayerId playerId) {
        return friendshipRepository.findAllReceivedForPlayer(playerId);
    }

    // get list of sent requests
    public List<Friendship> getSentRequests(PlayerId playerId) {
        return friendshipRepository.findAllSentForPlayer(playerId);
    }

    // get list of friends
    public List<Friendship> getFriends(PlayerId playerId) {
        return friendshipRepository.findAllAcceptedForPlayer(playerId);
    }
}
