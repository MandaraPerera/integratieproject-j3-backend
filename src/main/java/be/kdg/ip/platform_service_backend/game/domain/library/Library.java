package be.kdg.ip.platform_service_backend.game.domain.library;

import be.kdg.ip.platform_service_backend.game.domain.game.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.LibraryId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;
import org.springframework.util.Assert;

import java.util.HashSet;
import java.util.Set;

@Getter
@Entity
public class Library {

    @Identity
    private final LibraryId id;
    private final PlayerId playerId;
    private final Set<GameId> purchasedGames = new HashSet<>();
    private final Set<GameId> favouriteGames = new HashSet<>();

    public Library(LibraryId id, PlayerId playerId) {
        Assert.notNull(id, "LibraryId cannot be null");
        Assert.notNull(playerId, "PlayerId cannot be null");

        this.id = id;
        this.playerId = playerId;
    }
}
