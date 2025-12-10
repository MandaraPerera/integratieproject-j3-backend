package be.kdg.ip.platform_service_backend.game.infrastructure.persistence.session.jpa;

import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionId;
import be.kdg.ip.platform_service_backend.game.infrastructure.persistence.lobby.jpa.JpaLobbyEntity;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "game_sessions")
@NoArgsConstructor
public class JpaGameSessionEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private Instant startedAt;

    @Column
    private Instant endedAt;

    @ElementCollection
    @CollectionTable(name = "game_session_players", joinColumns = @JoinColumn(name = "game_session_id"))
    @Column(name = "player_id", nullable = false)
    private List<UUID> players;

    @ElementCollection
    @CollectionTable(name = "game_session_player_usernames", joinColumns = @JoinColumn(name = "game_session_id"))
    @Column(name = "player_username", nullable = false)
    private List<String> playerUsernames;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lobby_id", nullable = false)
    private JpaLobbyEntity lobby;

    public JpaGameSessionEntity(UUID id, Instant startedAt, Instant endedAt, List<UUID> players, List<String> playerUsernames, JpaLobbyEntity lobby) {
        this.id = id;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.players = players;
        this.playerUsernames = new ArrayList<>(playerUsernames);
        this.lobby = lobby;
    }

    public static JpaGameSessionEntity fromDomain(GameSession gameSession, JpaLobbyEntity lobby) {
        return new JpaGameSessionEntity(
                gameSession.getId().id(),
                gameSession.getStartedAt(),
                gameSession.getEndedAt(),
                gameSession.getPlayers().stream().map(PlayerId::id).toList(),
                gameSession.getPlayerUsernames(),
                lobby
        );
    }

    public GameSession toDomain() {
        return new GameSession(
                new GameSessionId(id),
                startedAt,
                endedAt,
                players.stream().map(PlayerId::new).toList(),
                playerUsernames
        );
    }
}
