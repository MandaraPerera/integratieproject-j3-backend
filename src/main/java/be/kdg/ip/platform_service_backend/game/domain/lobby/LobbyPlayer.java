package be.kdg.ip.platform_service_backend.game.domain.lobby;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;
import org.springframework.util.Assert;

import java.time.Instant;

@Getter
@Entity
public class LobbyPlayer {

    @Identity
    private final LobbyPlayerId id;
    private final PlayerId playerId;
    private final String username;
    private boolean isHost;
    private final Instant joinedAt;

    public LobbyPlayer(LobbyPlayerId id, PlayerId playerId, String username, boolean isHost, Instant joinedAt) {
        Assert.notNull(id, "LobbyPlayerId cannot be null");
        Assert.notNull(playerId, "PlayerId cannot be null");
        Assert.hasText(username, "Username cannot be empty");
        Assert.notNull(isHost, "Host cannot be null");

        this.id = id;
        this.playerId = playerId;
        this.username = username;
        this.isHost = isHost;
        this.joinedAt = joinedAt;
    }

    public static LobbyPlayer create(PlayerId playerId, String username, boolean isHost) {
        return new LobbyPlayer(LobbyPlayerId.create(), playerId, username, isHost, Instant.now());
    }

    public void promoteToHost() {
        this.isHost = true;
    }
}
