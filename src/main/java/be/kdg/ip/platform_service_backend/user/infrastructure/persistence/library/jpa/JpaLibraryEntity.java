package be.kdg.ip.platform_service_backend.user.infrastructure.persistence.library.jpa;

import be.kdg.ip.platform_service_backend.game.domain.game.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.LibraryId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table(name = "libraries")
@NoArgsConstructor
public class JpaLibraryEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID playerId;

    @ElementCollection
    @CollectionTable(name = "library_purchased_games", joinColumns = @JoinColumn(name = "library_id"))
    @Column(name = "game_id", nullable = false)
    private Set<UUID> purchasedGames = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "library_favourite_games", joinColumns = @JoinColumn(name = "library_id"))
    @Column(name = "game_id", nullable = false)
    private Set<UUID> favouriteGames = new HashSet<>();

    public JpaLibraryEntity(UUID id, UUID playerId, Set<UUID> purchasedGames, Set<UUID> favouriteGames) {
        this.id = id;
        this.playerId = playerId;
        this.purchasedGames = purchasedGames;
        this.favouriteGames = favouriteGames;
    }

    public static JpaLibraryEntity fromDomain(Library library) {
        return new JpaLibraryEntity(
                library.getId().id(),
                library.getPlayerId().id(),
                library.getPurchasedGames().stream().map(GameId::id).collect(Collectors.toSet()),
                library.getFavouriteGames().stream().map(GameId::id).collect(Collectors.toSet()));
    }

    public void updateFromDomain(Library library) {
        this.purchasedGames.clear();
        this.purchasedGames.addAll(library.getPurchasedGames().stream()
                .map(GameId::id)
                .collect(Collectors.toSet()));

        this.favouriteGames.clear();
        this.favouriteGames.addAll(library.getFavouriteGames().stream()
                .map(GameId::id)
                .collect(Collectors.toSet()));
    }

    public Library toDomain() {
        Library library = new Library(
                new LibraryId(id),
                new PlayerId(playerId)
        );
        purchasedGames.forEach(gameId -> library.addPurchasedGame(new GameId(gameId)));
        favouriteGames.forEach(gameId -> library.addFavourite(new GameId(gameId)));
        return library;
    }
}
