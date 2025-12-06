package be.kdg.ip.platform_service_backend.game.infrastructure.lobby.jpa;

import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyPlayer;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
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
    private boolean isHost;

    @Column(nullable = false)
    private LocalDateTime joinedAt;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lobby_id", nullable = false)
    private JpaLobbyEntity lobby;

    public JpaLobbyPlayerEntity(UUID id, UUID playerId, boolean isHost, LocalDateTime joinedAt, JpaLobbyEntity lobby) {
        this.id = id;
        this.playerId = playerId;
        this.isHost = isHost;
        this.joinedAt = joinedAt;
        this.lobby = lobby;
    }

    public static JpaLobbyPlayerEntity fromDomain(LobbyPlayer lobbyPlayer, JpaLobbyEntity lobby) {
        return new JpaLobbyPlayerEntity(
                lobbyPlayer.getId().id(),
                lobbyPlayer.getPlayerId().id(),
                lobbyPlayer.isHost(),
                lobbyPlayer.getJoinedAt(),
                lobby
        );
    }
}
