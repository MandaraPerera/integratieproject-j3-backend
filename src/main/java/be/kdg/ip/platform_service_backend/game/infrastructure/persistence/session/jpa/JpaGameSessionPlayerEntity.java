package be.kdg.ip.platform_service_backend.game.infrastructure.persistence.session.jpa;

import be.kdg.ip.platform_service_backend.game.domain.session.GameSessionPlayer;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class JpaGameSessionPlayerEntity {

    @Column(nullable = false)
    private UUID playerId;

    @Column(nullable = false)
    private String username;

    public JpaGameSessionPlayerEntity(UUID playerId, String username) {
        this.playerId = playerId;
        this.username = username;
    }

    public static JpaGameSessionPlayerEntity fromDomain(GameSessionPlayer gameSessionPlayer) {
        return new JpaGameSessionPlayerEntity(
                gameSessionPlayer.playerId().id(),
                gameSessionPlayer.username()
        );
    }

    public GameSessionPlayer toDomain() {
        return new GameSessionPlayer(
                new PlayerId(playerId),
                username
        );
    }
}
