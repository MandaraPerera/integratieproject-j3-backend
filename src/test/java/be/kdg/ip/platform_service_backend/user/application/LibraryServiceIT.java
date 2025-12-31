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
    PlayerService playerService;

    @Autowired
    LibraryRepository libraryRepository;

    @Test
    void addFavourite_andIsFavourite_andDeleteRemovesIt() {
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
    void getForPlayer_throws_whenLibraryMissing() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());

        assertThatThrownBy(() -> libraryService.getForPlayer(playerId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Library not found for player");
    }

    @Test
    void createForPlayer_createsNewLibrary_eachCall() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());

        Library first = libraryService.createForPlayer(playerId);
        Library second = libraryService.createForPlayer(playerId);

        assertThat(first).isNotNull();
        assertThat(second).isNotNull();
        assertThat(first.getId()).isNotEqualTo(second.getId());
        assertThat(first.getPlayerId()).isEqualTo(playerId);
        assertThat(second.getPlayerId()).isEqualTo(playerId);
    }

    @Test
    void deleteFavourite_returnsFalse_whenLibraryDoesNotExist() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        GameId gameId = new GameId(UUID.randomUUID());

        boolean removed = libraryService.deleteFavouriteForCurrentPlayer(gameId, playerId);

        assertThat(removed).isFalse();
    }

    @Test
    void addFavourite_returnsFalse_whenAlreadyFavourite_andStillFavouriteAfterwards() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        playerService.registerPlayerFromKeycloak(playerId, "dupAlice", "dup@it.test", "Dup", "A");

        GameId gameId = new GameId(UUID.randomUUID());

        boolean first = libraryService.addFavouriteForCurrentPlayer(gameId, playerId);
        boolean second = libraryService.addFavouriteForCurrentPlayer(gameId, playerId);

        assertThat(first).isTrue();
        assertThat(second).isFalse();

        Library lib = libraryRepository.findByPlayerId(playerId).orElseThrow();
        assertThat(lib.isFavourite(gameId)).isTrue();
        assertThat(libraryService.isFavouriteForCurrentPlayer(gameId, playerId)).isTrue();
    }

    @Test
    void getFavouriteGamesForPlayer_returnsSet() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        playerService.registerPlayerFromKeycloak(playerId, "setAlice", "set@it.test", "Set", "A");

        GameId g1 = new GameId(UUID.randomUUID());
        GameId g2 = new GameId(UUID.randomUUID());

        libraryService.addFavouriteForCurrentPlayer(g1, playerId);
        libraryService.addFavouriteForCurrentPlayer(g2, playerId);

        Set<GameId> favs = libraryService.getFavouriteGamesForPlayer(playerId);

        assertThat(favs).contains(g1, g2);
    }
}
