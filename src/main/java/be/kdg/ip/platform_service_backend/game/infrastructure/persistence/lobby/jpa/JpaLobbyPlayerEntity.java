package be.kdg.ip.platform_service_backend.game.infrastructure.persistence.lobby.jpa;

import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyPlayer;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyPlayerId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "lobby_players")
@NoArgsConstructor
public class JpaLobbyPlayerEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID playerId;

    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private boolean isHost;

    @Column(nullable = false)
    private Instant joinedAt;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lobby_id", nullable = false)
    private JpaLobbyEntity lobby;

    public JpaLobbyPlayerEntity(
            UUID id,
            UUID playerId,
            String username,
            boolean isHost,
            Instant joinedAt,
            JpaLobbyEntity lobby
    ) {
        this.id = id;
        this.playerId = playerId;
        this.username = username;
        this.isHost = isHost;
        this.joinedAt = joinedAt;
        this.lobby = lobby;
    }

    public static JpaLobbyPlayerEntity fromDomain(LobbyPlayer lobbyPlayer, JpaLobbyEntity lobby) {
        return new JpaLobbyPlayerEntity(
                lobbyPlayer.getId().id(),
                lobbyPlayer.getPlayerId().id(),
                lobbyPlayer.getUsername(),
                lobbyPlayer.isHost(),
                lobbyPlayer.getJoinedAt(),
                lobby
        );
    }

    public LobbyPlayer toDomain() {
        return new LobbyPlayer(
                new LobbyPlayerId(id),
                new PlayerId(playerId),
                username,
                isHost,
                joinedAt
        );
    }
}
