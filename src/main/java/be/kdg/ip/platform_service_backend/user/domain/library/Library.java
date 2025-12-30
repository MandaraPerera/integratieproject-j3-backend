package be.kdg.ip.platform_service_backend.user.domain.library;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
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

    public static Library create(PlayerId playerId) {
        return new Library(LibraryId.create(), playerId);
    }

    public void addPurchasedGame(GameId gameId) {
        Assert.notNull(gameId, "GameId cannot be null");
        this.purchasedGames.add(gameId);
    }

    public boolean addFavourite(GameId gameId) {
        Assert.notNull(gameId, "GameId cannot be null");
        return favouriteGames.add(gameId);
    }

    public boolean removeFavourite(GameId gameId) {
        Assert.notNull(gameId, "GameId cannot be null");
        return favouriteGames.remove(gameId);
    }

    public boolean isFavourite(GameId gameId) {
        return favouriteGames.contains(gameId);
    }

    public boolean isPurchased(GameId gameId) {
        return purchasedGames.contains(gameId);
    }
}
