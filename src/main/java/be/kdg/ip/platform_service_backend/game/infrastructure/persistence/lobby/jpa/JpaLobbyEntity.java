package be.kdg.ip.platform_service_backend.game.infrastructure.persistence.lobby.jpa;

import be.kdg.ip.platform_service_backend.game.domain.lobby.Lobby;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyId;
import be.kdg.ip.platform_service_backend.game.domain.lobby.LobbyStatus;
import be.kdg.ip.platform_service_backend.game.infrastructure.persistence.game.jpa.JpaGameEntity;
import be.kdg.ip.platform_service_backend.game.infrastructure.persistence.session.jpa.JpaGameSessionEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "lobbies")
@NoArgsConstructor
public class JpaLobbyEntity {

    @Id
    @Getter
    private UUID id;

    @Column(nullable = false)
    private Instant startedAt;

    @Column
    private Instant endedAt;

    @Enumerated(value = EnumType.STRING)
    @Column(nullable = false)
    private LobbyStatus status;

    @Column(nullable = false)
    private boolean isMatchmakingOpen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "game_id", nullable = false)
    private JpaGameEntity game;

    @OneToMany(mappedBy = "lobby", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<JpaLobbyPlayerEntity> lobbyPlayers = new ArrayList<>();

    @OneToMany(mappedBy = "lobby", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<JpaGameSessionEntity> gameSessions = new ArrayList<>();

    public JpaLobbyEntity(
            UUID id,
            Instant startedAt,
            Instant endedAt,
            LobbyStatus status,
            boolean isMatchmakingOpen,
            JpaGameEntity game
    ) {
        this.id = id;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.status = status;
        this.isMatchmakingOpen = isMatchmakingOpen;
        this.game = game;
    }

    public static JpaLobbyEntity fromDomain(Lobby lobby, JpaGameEntity gameEntity) {
        JpaLobbyEntity jpaLobbyEntity = new JpaLobbyEntity(
                lobby.getId().id(),
                lobby.getStartedAt(),
                lobby.getEndedAt(),
                lobby.getStatus(),
                lobby.isMatchmakingOpen(),
                gameEntity);

        List<JpaLobbyPlayerEntity> jpaLobbyPlayerEntities = lobby.getLobbyPlayers().stream()
                .map(lobbyPlayer -> JpaLobbyPlayerEntity.fromDomain(lobbyPlayer, jpaLobbyEntity))
                .toList();

        List<JpaGameSessionEntity> jpaGameSessionEntities = lobby.getGameSessions().stream()
                .map(session -> JpaGameSessionEntity.fromDomain(session, jpaLobbyEntity))
                .toList();

        jpaLobbyEntity.setPlayers(jpaLobbyPlayerEntities);
        jpaLobbyEntity.setGameSessions(jpaGameSessionEntities);

        return jpaLobbyEntity;
    }

    private void setPlayers(List<JpaLobbyPlayerEntity> lobbyPlayers) {
        this.lobbyPlayers = lobbyPlayers;
        this.lobbyPlayers.forEach(lobbyPlayer -> lobbyPlayer.setLobby(this));
    }

    private void setGameSessions(List<JpaGameSessionEntity> gameSessions) {
        this.gameSessions = gameSessions;
        this.gameSessions.forEach(gameSession -> gameSession.setLobby(this));
    }

    public Lobby toDomain() {
        return new Lobby(
                new LobbyId(id),
                startedAt,
                endedAt,
                status,
                isMatchmakingOpen,
                game.toDomain(),
                lobbyPlayers.stream().map(JpaLobbyPlayerEntity::toDomain).toList(),
                gameSessions.stream().map(JpaGameSessionEntity::toDomain).toList()
        );
    }
}
