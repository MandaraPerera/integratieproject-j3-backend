package be.kdg.ip.platform_service_backend.game.infrastructure.persistence.session.jpa;

import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionId;
import be.kdg.ip.platform_service_backend.game.infrastructure.persistence.lobby.jpa.JpaLobbyEntity;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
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

    @Column(nullable = false)
    private String gameUrl;

    @Column
    private UUID winner;

    @ElementCollection
    @CollectionTable(name = "game_session_players", joinColumns = @JoinColumn(name = "game_session_id"))
    private List<JpaGameSessionPlayerEntity> players;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lobby_id", nullable = false)
    private JpaLobbyEntity lobby;

    public JpaGameSessionEntity(UUID id, Instant startedAt, Instant endedAt, String gameUrl, UUID winner, List<JpaGameSessionPlayerEntity> players, JpaLobbyEntity lobby) {
        this.id = id;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.gameUrl = gameUrl;
        this.winner = winner;
        this.players = players;
        this.lobby = lobby;
    }

    public static JpaGameSessionEntity fromDomain(GameSession gameSession, JpaLobbyEntity lobby) {
        return new JpaGameSessionEntity(
                gameSession.getId().id(),
                gameSession.getStartedAt(),
                gameSession.getEndedAt(),
                gameSession.getGameUrl(),
                gameSession.getWinner() == null ? null : gameSession.getWinner().id(),
                gameSession.getPlayers().stream().map(JpaGameSessionPlayerEntity::fromDomain).toList(),
                lobby
        );
    }

    public GameSession toDomain() {
        return new GameSession(
                new GameSessionId(id),
                startedAt,
                endedAt,
                gameUrl,
                winner == null ? null : new PlayerId(winner),
                players.stream().map(JpaGameSessionPlayerEntity::toDomain).toList()
        );
    }
}
