package be.kdg.ip.platform_service_backend.user.api;

import be.kdg.ip.platform_service_backend.config.SecurityConfig;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.shared.exception.NotFoundException;
import be.kdg.ip.platform_service_backend.user.application.FriendshipService;
import be.kdg.ip.platform_service_backend.user.domain.friendship.Friendship;
import be.kdg.ip.platform_service_backend.user.domain.friendship.FriendshipId;
import be.kdg.ip.platform_service_backend.user.domain.friendship.FriendshipStatus;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FriendshipController.class)
@Import(SecurityConfig.class)
class FriendshipControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    FriendshipService friendshipService;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void getFriendship_returnsDto() throws Exception {
        UUID friendshipUuid = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID();

        Friendship friendship = friendshipPending(friendshipUuid);

        when(friendshipService.findById(
                argThat(fid -> fid.id().equals(friendshipUuid)),
                argThat(pid -> pid.id().equals(playerUuid))
        )).thenReturn(friendship);

        mockMvc.perform(get("/api/friendships/{friendshipId}", friendshipUuid)
                        .with(jwt().jwt(j -> j
                                .subject(playerUuid.toString())
                                .claim("preferred_username", "playerone"))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(friendshipUuid.toString()))
                .andExpect(jsonPath("$.sender.username").value("playerone"))
                .andExpect(jsonPath("$.receiver.username").value("playertwo"))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.invitedAt").value("2025-01-01T00:00:00Z"))
                .andExpect(jsonPath("$.connectedAt").doesNotExist());

        verify(friendshipService).findById(any(FriendshipId.class), any(PlayerId.class));
        verifyNoMoreInteractions(friendshipService);
    }

    @Test
    void getFriendship_returns404_whenNotFound() throws Exception {
        UUID friendshipUuid = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID();

        when(friendshipService.findById(any(FriendshipId.class), any(PlayerId.class)))
                .thenThrow(new NotFoundException("Friendship not found"));

        mockMvc.perform(get("/api/friendships/{friendshipId}", friendshipUuid)
                        .with(jwt().jwt(j -> j
                                .subject(playerUuid.toString())
                                .claim("preferred_username", "playerone"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void sendRequest_returns201_andLocationHeader() throws Exception {
        UUID senderUuid = UUID.randomUUID();
        UUID createdUuid = UUID.randomUUID();

        Friendship created = friendshipPending(createdUuid);

        when(friendshipService.sendRequest(
                argThat(pid -> pid.id().equals(senderUuid)),
                eq("playertwo")
        )).thenReturn(created);

        mockMvc.perform(post("/api/friendships")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + "playertwo" + "\"}")
                        .with(jwt().jwt(j -> j
                                .subject(senderUuid.toString())
                                .claim("preferred_username", "playerone"))))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location",
                        endsWith("/api/friendships/" + createdUuid)))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(createdUuid.toString()))
                .andExpect(jsonPath("$.sender.username").value("playerone"))
                .andExpect(jsonPath("$.receiver.username").value("playertwo"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(friendshipService).sendRequest(any(PlayerId.class), eq("playertwo"));
        verifyNoMoreInteractions(friendshipService);
    }

    @Test
    void acceptRequest_returnsDto() throws Exception {
        UUID friendshipUuid = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID();

        Friendship accepted = friendshipAccepted(friendshipUuid);

        when(friendshipService.acceptRequest(
                argThat(fid -> fid.id().equals(friendshipUuid)),
                argThat(pid -> pid.id().equals(playerUuid))
        )).thenReturn(accepted);

        mockMvc.perform(post("/api/friendships/{friendshipId}/accept", friendshipUuid)
                        .with(jwt().jwt(j -> j
                                .subject(playerUuid.toString())
                                .claim("preferred_username", "playerone"))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(friendshipUuid.toString()))
                .andExpect(jsonPath("$.status").value("ACCEPTED"))
                .andExpect(jsonPath("$.connectedAt").value("2025-01-02T00:00:00Z"));
    }

    @Test
    void deleteFriendship_returns204() throws Exception {
        UUID friendshipUuid = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID();

        doNothing().when(friendshipService).deleteFriendship(any(FriendshipId.class), any(PlayerId.class));

        mockMvc.perform(delete("/api/friendships/{friendshipId}", friendshipUuid)
                        .with(jwt().jwt(j -> j
                                .subject(playerUuid.toString())
                                .claim("preferred_username", "playerone"))))
                .andExpect(status().isNoContent());

        verify(friendshipService).deleteFriendship(
                argThat(fid -> fid.id().equals(friendshipUuid)),
                argThat(pid -> pid.id().equals(playerUuid))
        );
        verifyNoMoreInteractions(friendshipService);
    }

    @Test
    void getReceived_returnsList() throws Exception {
        UUID playerUuid = UUID.randomUUID();

        Friendship received = friendshipPending(UUID.randomUUID());

        when(friendshipService.getReceivedRequests(argThat(pid -> pid.id().equals(playerUuid))))
                .thenReturn(List.of(received));

        mockMvc.perform(get("/api/friendships/received")
                        .with(jwt().jwt(j -> j
                                .subject(playerUuid.toString())
                                .claim("preferred_username", "playerone"))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    void getSent_returnsList() throws Exception {
        UUID playerUuid = UUID.randomUUID();

        Friendship sent = friendshipPending(UUID.randomUUID());

        when(friendshipService.getSentRequests(argThat(pid -> pid.id().equals(playerUuid))))
                .thenReturn(List.of(sent));

        mockMvc.perform(get("/api/friendships/sent")
                        .with(jwt().jwt(j -> j
                                .subject(playerUuid.toString())
                                .claim("preferred_username", "playerone"))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    void getFriends_returnsList() throws Exception {
        UUID playerUuid = UUID.randomUUID();

        Friendship friend = friendshipAccepted(UUID.randomUUID());

        when(friendshipService.getFriends(argThat(pid -> pid.id().equals(playerUuid))))
                .thenReturn(List.of(friend));

        mockMvc.perform(get("/api/friendships/friends")
                        .with(jwt().jwt(j -> j
                                .subject(playerUuid.toString())
                                .claim("preferred_username", "playerone"))))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("ACCEPTED"));
    }

    @Test
    void getFriendship_returns400_whenPathVariableNotUuid() throws Exception {
        mockMvc.perform(get("/api/friendships/{friendshipId}", "not-a-uuid")
                        .with(jwt().jwt(j -> j
                                .subject(UUID.randomUUID().toString())
                                .claim("preferred_username", "playerone"))))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(friendshipService);
    }

    private static Friendship friendshipPending(UUID friendshipUuid) {
        Player sender = mock(Player.class);
        when(sender.getId()).thenReturn(new PlayerId(UUID.randomUUID()));
        when(sender.getUsername()).thenReturn("playerone");

        Player receiver = mock(Player.class);
        when(receiver.getId()).thenReturn(new PlayerId(UUID.randomUUID()));
        when(receiver.getUsername()).thenReturn("playertwo");

        return new Friendship(
                new FriendshipId(friendshipUuid),
                sender,
                receiver,
                FriendshipStatus.PENDING,
                Instant.parse("2025-01-01T00:00:00Z"),
                null
        );
    }

    private static Friendship friendshipAccepted(UUID friendshipUuid) {
        Player sender = mock(Player.class);
        when(sender.getId()).thenReturn(new PlayerId(UUID.randomUUID()));
        when(sender.getUsername()).thenReturn("playerone");

        Player receiver = mock(Player.class);
        when(receiver.getId()).thenReturn(new PlayerId(UUID.randomUUID()));
        when(receiver.getUsername()).thenReturn("playertwo");

        return new Friendship(
                new FriendshipId(friendshipUuid),
                sender,
                receiver,
                FriendshipStatus.ACCEPTED,
                Instant.parse("2025-01-01T00:00:00Z"),
                Instant.parse("2025-01-02T00:00:00Z")
        );
    }
}
