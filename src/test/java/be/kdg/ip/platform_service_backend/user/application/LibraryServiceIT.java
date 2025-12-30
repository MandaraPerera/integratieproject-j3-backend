package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.library.LibraryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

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
    UserContextImpl userContext;

    @Autowired
    PlayerService playerService;

    @Autowired
    LibraryRepository libraryRepository;

    @Test
    void getOrCreateLibraryForPlayer_persistsLibrary_whenMissing() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        playerService.registerPlayerFromKeycloak(playerId, "libAlice", "alice@lib.test", "Alice", "L");

        Library created = libraryService.getOrCreateLibraryForPlayer(playerId);

        assertThat(created.getId()).isNotNull();
        assertThat(libraryRepository.findByPlayerId(playerId)).isPresent();
    }

    @Test
    void addFavourite_createsLibrary_andIsFavourite_andDeleteRemovesIt() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        playerService.registerPlayerFromKeycloak(playerId, "favAlice", "fav@lib.test", "Fav", "A");

        GameId gameId = new GameId(UUID.randomUUID());

        boolean added = libraryService.addFavouriteForCurrentPlayer(gameId, playerId);
        assertThat(added).isTrue();

        Library lib = libraryRepository.findByPlayerId(playerId).orElseThrow();
        assertThat(lib.isFavourite(gameId)).isTrue();
        assertThat(libraryService.isFavouriteForCurrentPlayer(gameId, playerId)).isTrue();

        boolean removed = libraryService.deleteFavouriteForCurrentPlayer(gameId, playerId);
        assertThat(removed).isTrue();

        Library libAfter = libraryRepository.findByPlayerId(playerId).orElseThrow();
        assertThat(libAfter.isFavourite(gameId)).isFalse();
    }

    @Test
    void addGameToPlayer_persistsPurchasedGame_and_throws_whenLibraryMissing() {
        PlayerId playerWithLib = new PlayerId(UUID.randomUUID());
        playerService.registerPlayerFromKeycloak(playerWithLib, "purchasedAlice", "p@lib.test", "P", "A");
        GameId gameId = new GameId(UUID.randomUUID());

        // create library first and then add purchased game
        libraryService.getOrCreateLibraryForPlayer(playerWithLib);
        userContext.addGameToPlayer(playerWithLib, gameId);

        Library lib = libraryRepository.findByPlayerId(playerWithLib).orElseThrow();
        assertThat(lib.getPurchasedGames()).contains(gameId);

        // new player without library: addGameToPlayer should throw
        PlayerId playerNoLib = new PlayerId(UUID.randomUUID());
        playerService.registerPlayerFromKeycloak(playerNoLib, "nolibBob", "n@lib.test", "No", "B");
        GameId anotherGame = new GameId(UUID.randomUUID());

        assertThatThrownBy(() -> userContext.addGameToPlayer(playerNoLib, anotherGame))
                .isInstanceOf(IllegalArgumentException.class);
    }
}