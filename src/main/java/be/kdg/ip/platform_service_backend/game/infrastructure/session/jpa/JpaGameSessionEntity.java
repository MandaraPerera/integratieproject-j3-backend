package be.kdg.ip.platform_service_backend.game.infrastructure.session.jpa;

import be.kdg.ip.platform_service_backend.game.domain.session.GameSession;
import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionId;
import be.kdg.ip.platform_service_backend.game.infrastructure.lobby.jpa.JpaLobbyEntity;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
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

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lobby_id", nullable = false)
    private JpaLobbyEntity lobby;

    public JpaGameSessionEntity(UUID id, Instant startedAt, Instant endedAt, JpaLobbyEntity lobby) {
        this.id = id;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.lobby = lobby;
    }

    public static JpaGameSessionEntity fromDomain(GameSession gameSession, JpaLobbyEntity lobby) {
        return new JpaGameSessionEntity(
                gameSession.getId().id(),
                gameSession.getStartedAt(),
                gameSession.getEndedAt(),
                lobby
        );
    }

    public GameSession toDomain() {
        return new GameSession(
                new GameSessionId(id),
                startedAt,
                endedAt
        );
    }
}
