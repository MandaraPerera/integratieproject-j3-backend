package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.library.LibraryRepository;
import be.kdg.ip.platform_service_backend.user.domain.library.exception.GameAlreadyInFavouritesException;
import be.kdg.ip.platform_service_backend.user.domain.library.exception.GameNotInFavouritesException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
@SpringBootTest
@Transactional
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class LibraryServiceIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17.6-alpine");

    @Autowired
    LibraryService libraryService;

    @Autowired
    LibraryRepository libraryRepository;

    @Test
    void createForPlayer_persistsLibrary() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());

        Library created = libraryService.createForPlayer(playerId);

        Library reloaded = libraryRepository.findByPlayerId(playerId).orElseThrow();
        assertThat(reloaded.getId()).isEqualTo(created.getId());
        assertThat(reloaded.getPlayerId()).isEqualTo(playerId);
    }

    @Test
    void getForPlayer_returnsLibrary_whenExists() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        libraryService.createForPlayer(playerId);

        Library found = libraryService.getForPlayer(playerId);

        assertThat(found).isNotNull();
        assertThat(found.getPlayerId()).isEqualTo(playerId);
    }

    @Test
    void getForPlayer_throws_whenMissing() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());

        assertThatThrownBy(() -> libraryService.getForPlayer(playerId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Library not found for player");
    }

    @Test
    void addFavouriteForCurrentPlayer_addsFavourite_andPersists() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        libraryService.createForPlayer(playerId);

        GameId gameId = new GameId(UUID.randomUUID());

        boolean added = libraryService.addFavouriteForCurrentPlayer(gameId, playerId);
        assertThat(added).isTrue();

        Library reloaded = libraryRepository.findByPlayerId(playerId).orElseThrow();
        assertThat(reloaded.isFavourite(gameId)).isTrue();
        assertThat(libraryService.isFavouriteForCurrentPlayer(gameId, playerId)).isTrue();
    }

    @Test
    void addFavouriteForCurrentPlayer_throws_whenAlreadyFavourite_andStillFavouriteAfterwards() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        libraryService.createForPlayer(playerId);

        GameId gameId = new GameId(UUID.randomUUID());

        boolean first = libraryService.addFavouriteForCurrentPlayer(gameId, playerId);
        assertThat(first).isTrue();

        assertThatThrownBy(() -> libraryService.addFavouriteForCurrentPlayer(gameId, playerId))
                .isInstanceOf(GameAlreadyInFavouritesException.class);

        Library reloaded = libraryRepository.findByPlayerId(playerId).orElseThrow();
        assertThat(reloaded.isFavourite(gameId)).isTrue();
    }

    @Test
    void deleteFavouriteForCurrentPlayer_removesFavourite_andPersists() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        libraryService.createForPlayer(playerId);

        GameId gameId = new GameId(UUID.randomUUID());
        libraryService.addFavouriteForCurrentPlayer(gameId, playerId);

        boolean removed = libraryService.deleteFavouriteForCurrentPlayer(gameId, playerId);
        assertThat(removed).isTrue();

        Library reloaded = libraryRepository.findByPlayerId(playerId).orElseThrow();
        assertThat(reloaded.isFavourite(gameId)).isFalse();
        assertThat(libraryService.isFavouriteForCurrentPlayer(gameId, playerId)).isFalse();
    }

    @Test
    void deleteFavouriteForCurrentPlayer_throws_whenNotInFavourites() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        libraryService.createForPlayer(playerId);

        GameId gameId = new GameId(UUID.randomUUID());

        assertThatThrownBy(() -> libraryService.deleteFavouriteForCurrentPlayer(gameId, playerId))
                .isInstanceOf(GameNotInFavouritesException.class);
    }

    @Test
    void isPurchasedForCurrentPlayer_returnsTrue_whenGameWasAddedToPurchased() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        libraryService.createForPlayer(playerId);

        GameId gameId = new GameId(UUID.randomUUID());

        // add purchase directly via aggregate, since LibraryService has no "add purchase" method
        Library lib = libraryRepository.findByPlayerId(playerId).orElseThrow();
        lib.addPurchasedGame(gameId);
        libraryRepository.save(lib);

        assertThat(libraryService.isPurchasedForCurrentPlayer(gameId, playerId)).isTrue();
    }

    @Test
    void getFavouriteGamesForPlayer_returnsEmptySet_whenNoLibrary() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());

        Set<GameId> favs = libraryService.getFavouriteGamesForPlayer(playerId);

        assertThat(favs).isNotNull().isEmpty();
    }

    @Test
    void getFavouriteGamesForPlayer_returnsSet_whenLibraryExists() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        libraryService.createForPlayer(playerId);

        GameId g1 = new GameId(UUID.randomUUID());
        GameId g2 = new GameId(UUID.randomUUID());

        libraryService.addFavouriteForCurrentPlayer(g1, playerId);
        libraryService.addFavouriteForCurrentPlayer(g2, playerId);

        Set<GameId> favs = libraryService.getFavouriteGamesForPlayer(playerId);

        assertThat(favs).contains(g1, g2);
    }

    @Test
    void getPurchasedGamesForPlayer_returnsEmptySet_whenNoLibrary() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());

        Set<GameId> purchased = libraryService.getPurchasedGamesForPlayer(playerId);

        assertThat(purchased).isNotNull().isEmpty();
    }

    @Test
    void getPurchasedGamesForPlayer_returnsSet_whenLibraryExists() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        libraryService.createForPlayer(playerId);

        GameId g1 = new GameId(UUID.randomUUID());
        GameId g2 = new GameId(UUID.randomUUID());

        Library lib = libraryRepository.findByPlayerId(playerId).orElseThrow();
        lib.addPurchasedGame(g1);
        lib.addPurchasedGame(g2);
        libraryRepository.save(lib);

        Set<GameId> purchased = libraryService.getPurchasedGamesForPlayer(playerId);

        assertThat(purchased).containsExactlyInAnyOrder(g1, g2);
    }
}