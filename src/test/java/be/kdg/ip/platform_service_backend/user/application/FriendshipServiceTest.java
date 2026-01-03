package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.friendship.Friendship;
import be.kdg.ip.platform_service_backend.user.domain.friendship.FriendshipId;
import be.kdg.ip.platform_service_backend.user.domain.friendship.FriendshipRepository;
import be.kdg.ip.platform_service_backend.user.domain.friendship.FriendshipStatus;
import be.kdg.ip.platform_service_backend.user.domain.friendship.exception.FriendshipExistsException;
import be.kdg.ip.platform_service_backend.user.domain.friendship.exception.PlayerIsNotInFriendshipException;
import be.kdg.ip.platform_service_backend.user.domain.friendship.exception.ReceiverIsSenderException;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class FriendshipServiceTest {

    private FriendshipRepository friendshipRepository;
    private PlayerService playerService;
    private FriendshipService friendshipService;
    private NotificationService notificationService;

    @BeforeEach
    void setUp() {
        friendshipRepository = mock(FriendshipRepository.class);
        playerService = mock(PlayerService.class);
        notificationService = mock(NotificationService.class);
        friendshipService = new FriendshipService(friendshipRepository, playerService, notificationService);
    }

    @Test
    void findById_returnsFriendship_whenPlayerIsInFriendship() {
        UUID senderUuid = UUID.randomUUID();
        UUID receiverUuid = UUID.randomUUID();
        Player sender = mockPlayer(senderUuid, "sender");
        Player receiver = mockPlayer(receiverUuid, "receiver");

        FriendshipId friendshipId = new FriendshipId(UUID.randomUUID());
        Friendship friendship = new Friendship(friendshipId, sender, receiver, FriendshipStatus.PENDING,
                Instant.parse("2025-01-01T00:00:00Z"), null);

        when(friendshipRepository.findById(friendshipId)).thenReturn(Optional.of(friendship));

        Friendship found = friendshipService.findById(friendshipId, new PlayerId(senderUuid));

        assertThat(found).isSameAs(friendship);
        verify(friendshipRepository).findById(friendshipId);
        verifyNoMoreInteractions(friendshipRepository, playerService);
    }

    @Test
    void findById_throws_whenPlayerNotInFriendship() {
        UUID senderUuid = UUID.randomUUID();
        UUID receiverUuid = UUID.randomUUID();
        UUID otherUuid = UUID.randomUUID();

        Player sender = mockPlayer(senderUuid, "sender");
        Player receiver = mockPlayer(receiverUuid, "receiver");

        FriendshipId friendshipId = new FriendshipId(UUID.randomUUID());
        Friendship friendship = new Friendship(friendshipId, sender, receiver, FriendshipStatus.PENDING,
                Instant.parse("2025-01-01T00:00:00Z"), null);

        when(friendshipRepository.findById(friendshipId)).thenReturn(Optional.of(friendship));

        assertThatThrownBy(() -> friendshipService.findById(friendshipId, new PlayerId(otherUuid)))
                .isInstanceOf(PlayerIsNotInFriendshipException.class);

        verify(friendshipRepository).findById(friendshipId);
        verifyNoMoreInteractions(friendshipRepository, playerService);
    }

    @Test
    void sendRequest_throws_whenReceiverIsSender() {
        UUID senderUuid = UUID.randomUUID();
        PlayerId senderId = new PlayerId(senderUuid);

        Player receiver = mockPlayer(senderUuid, "same-user");
        when(playerService.findByUsername("same-user")).thenReturn(receiver);

        assertThatThrownBy(() -> friendshipService.sendRequest(senderId, "same-user"))
                .isInstanceOf(ReceiverIsSenderException.class);

        verify(playerService).findByUsername("same-user");
        verifyNoMoreInteractions(playerService);
        verifyNoInteractions(friendshipRepository);
    }

    @Test
    void sendRequest_throws_whenFriendshipAlreadyExists() {
        UUID senderUuid = UUID.randomUUID();
        UUID receiverUuid = UUID.randomUUID();
        PlayerId senderId = new PlayerId(senderUuid);

        Player receiver = mockPlayer(receiverUuid, "receiver");
        when(playerService.findByUsername("receiver")).thenReturn(receiver);
        when(friendshipRepository.existsBetween(senderId, new PlayerId(receiverUuid))).thenReturn(true);

        assertThatThrownBy(() -> friendshipService.sendRequest(senderId, "receiver"))
                .isInstanceOf(FriendshipExistsException.class);

        verify(playerService).findByUsername("receiver");
        verify(friendshipRepository).existsBetween(senderId, new PlayerId(receiverUuid));
        verifyNoMoreInteractions(playerService, friendshipRepository);
    }

    @Test
    void sendRequest_createsAndSavesFriendship_andReturnsIt() {
        UUID senderUuid = UUID.randomUUID();
        UUID receiverUuid = UUID.randomUUID();
        PlayerId senderId = new PlayerId(senderUuid);

        Player receiver = mockPlayer(receiverUuid, "receiver");
        Player sender = mockPlayer(senderUuid, "sender");

        when(playerService.findByUsername("receiver")).thenReturn(receiver);
        when(friendshipRepository.existsBetween(senderId, new PlayerId(receiverUuid))).thenReturn(false);
        when(playerService.findById(senderId)).thenReturn(sender);

        Friendship result = friendshipService.sendRequest(senderId, "receiver");

        ArgumentCaptor<Friendship> captor = ArgumentCaptor.forClass(Friendship.class);
        verify(friendshipRepository).save(captor.capture());

        Friendship saved = captor.getValue();
        assertThat(saved.getSender()).isSameAs(sender);
        assertThat(saved.getReceiver()).isSameAs(receiver);
        assertThat(saved.getStatus()).isEqualTo(FriendshipStatus.PENDING);

        assertThat(result).isSameAs(saved);

        verify(playerService).findByUsername("receiver");
        verify(friendshipRepository).existsBetween(senderId, new PlayerId(receiverUuid));
        verify(playerService).findById(senderId);
        verifyNoMoreInteractions(playerService, friendshipRepository);
    }

    @Test
    void acceptRequest_acceptsAndSaves_andReturnsFriendship() {
        UUID senderUuid = UUID.randomUUID();
        UUID receiverUuid = UUID.randomUUID();

        Player sender = mockPlayer(senderUuid, "sender");
        Player receiver = mockPlayer(receiverUuid, "receiver");

        FriendshipId friendshipId = new FriendshipId(UUID.randomUUID());
        Friendship friendship = new Friendship(friendshipId, sender, receiver, FriendshipStatus.PENDING,
                Instant.parse("2025-01-01T00:00:00Z"), null);

        when(friendshipRepository.findById(friendshipId)).thenReturn(Optional.of(friendship));

        Friendship accepted = friendshipService.acceptRequest(friendshipId, new PlayerId(receiverUuid));

        assertThat(accepted.getStatus()).isEqualTo(FriendshipStatus.ACCEPTED);
        assertThat(accepted.getConnectedAt()).isNotNull();

        verify(friendshipRepository).findById(friendshipId);
        verify(friendshipRepository).save(friendship);
        verifyNoMoreInteractions(friendshipRepository, playerService);
    }

    @Test
    void deleteFriendship_deletesById_afterOwnershipCheck() {
        UUID senderUuid = UUID.randomUUID();
        UUID receiverUuid = UUID.randomUUID();

        Player sender = mockPlayer(senderUuid, "sender");
        Player receiver = mockPlayer(receiverUuid, "receiver");

        FriendshipId friendshipId = new FriendshipId(UUID.randomUUID());
        Friendship friendship = new Friendship(friendshipId, sender, receiver, FriendshipStatus.PENDING,
                Instant.parse("2025-01-01T00:00:00Z"), null);

        when(friendshipRepository.findById(friendshipId)).thenReturn(Optional.of(friendship));

        friendshipService.deleteFriendship(friendshipId, new PlayerId(senderUuid));

        verify(friendshipRepository).findById(friendshipId);
        verify(friendshipRepository).deleteById(friendship.getId());
        verifyNoMoreInteractions(friendshipRepository, playerService);
    }

    @Test
    void getReceivedRequests_delegatesToRepository() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        List<Friendship> list = List.of(mock(Friendship.class));

        when(friendshipRepository.findAllReceivedForPlayer(playerId)).thenReturn(list);

        assertThat(friendshipService.getReceivedRequests(playerId)).isSameAs(list);

        verify(friendshipRepository).findAllReceivedForPlayer(playerId);
        verifyNoMoreInteractions(friendshipRepository, playerService);
    }

    @Test
    void getSentRequests_delegatesToRepository() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        List<Friendship> list = List.of(mock(Friendship.class));

        when(friendshipRepository.findAllSentForPlayer(playerId)).thenReturn(list);

        assertThat(friendshipService.getSentRequests(playerId)).isSameAs(list);

        verify(friendshipRepository).findAllSentForPlayer(playerId);
        verifyNoMoreInteractions(friendshipRepository, playerService);
    }

    @Test
    void getFriends_delegatesToRepository() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        List<Friendship> list = List.of(mock(Friendship.class));

        when(friendshipRepository.findAllAcceptedForPlayer(playerId)).thenReturn(list);

        assertThat(friendshipService.getFriends(playerId)).isSameAs(list);

        verify(friendshipRepository).findAllAcceptedForPlayer(playerId);
        verifyNoMoreInteractions(friendshipRepository, playerService);
    }

    static Player mockPlayer(UUID playerUuid, String username) {
        Player p = mock(Player.class);
        when(p.getId()).thenReturn(new PlayerId(playerUuid));
        when(p.getUsername()).thenReturn(username);
        return p;
    }
}
