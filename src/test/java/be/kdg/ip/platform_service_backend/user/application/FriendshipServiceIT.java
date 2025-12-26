package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.friendship.Friendship;
import be.kdg.ip.platform_service_backend.user.domain.friendship.FriendshipId;
import be.kdg.ip.platform_service_backend.user.domain.friendship.FriendshipRepository;
import be.kdg.ip.platform_service_backend.user.domain.friendship.FriendshipStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
@Transactional
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class FriendshipServiceIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17.6-alpine");

    @Autowired
    FriendshipService friendshipService;

    @Autowired
    PlayerService playerService;

    @Autowired
    FriendshipRepository friendshipRepository;

    @Test
    void sendRequest_persistsPending_andAppearsInSentAndReceived() {
        PlayerId senderId = new PlayerId(UUID.randomUUID());
        PlayerId receiverId = new PlayerId(UUID.randomUUID());

        playerService.registerPlayerFromKeycloak(senderId, "alice", "alice@test.com", "Alice", "A");
        playerService.registerPlayerFromKeycloak(receiverId, "bob", "bob@test.com", "Bob", "B");

        Friendship created = friendshipService.sendRequest(senderId, "bob");

        assertThat(created.getId()).isNotNull();
        assertThat(created.getStatus()).isEqualTo(FriendshipStatus.PENDING);

        // verify persisted
        assertThat(friendshipRepository.findById(created.getId())).isPresent();

        // verify lists
        List<Friendship> sent = friendshipService.getSentRequests(senderId);
        List<Friendship> received = friendshipService.getReceivedRequests(receiverId);

        assertThat(sent).anyMatch(f -> f.getId().equals(created.getId()));
        assertThat(received).anyMatch(f -> f.getId().equals(created.getId()));
    }

    @Test
    void acceptRequest_marksAccepted_andAppearsInFriends() {
        PlayerId senderId = new PlayerId(UUID.randomUUID());
        PlayerId receiverId = new PlayerId(UUID.randomUUID());

        playerService.registerPlayerFromKeycloak(senderId, "alice2", "alice2@test.com", "Alice", "A");
        playerService.registerPlayerFromKeycloak(receiverId, "bob2", "bob2@test.com", "Bob", "B");

        Friendship created = friendshipService.sendRequest(senderId, "bob2");

        Friendship accepted = friendshipService.acceptRequest(created.getId(), receiverId);

        assertThat(accepted.getStatus()).isEqualTo(FriendshipStatus.ACCEPTED);
        assertThat(accepted.getConnectedAt()).isNotNull();

        List<Friendship> friendsOfAlice = friendshipService.getFriends(senderId);
        List<Friendship> friendsOfBob = friendshipService.getFriends(receiverId);

        assertThat(friendsOfAlice).anyMatch(f -> f.getId().equals(created.getId()));
        assertThat(friendsOfBob).anyMatch(f -> f.getId().equals(created.getId()));
    }

    @Test
    void deleteFriendship_removesIt() {
        PlayerId senderId = new PlayerId(UUID.randomUUID());
        PlayerId receiverId = new PlayerId(UUID.randomUUID());

        playerService.registerPlayerFromKeycloak(senderId, "alice3", "alice3@test.com", "Alice", "A");
        playerService.registerPlayerFromKeycloak(receiverId, "bob3", "bob3@test.com", "Bob", "B");

        Friendship created = friendshipService.sendRequest(senderId, "bob3");
        FriendshipId id = created.getId();

        friendshipService.deleteFriendship(id, senderId);

        assertThat(friendshipRepository.findById(id)).isEmpty();
    }
}
