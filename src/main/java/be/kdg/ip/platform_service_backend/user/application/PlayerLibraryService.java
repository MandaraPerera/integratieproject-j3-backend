// java
package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.game.domain.GameId;
import be.kdg.ip.platform_service_backend.user.api.dto.LibraryDto;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PlayerLibraryService {

    private final PlayerRepository playerRepository;

    public PlayerLibraryService(@Qualifier("dbPlayerRepository") final PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @Transactional
    public LibraryDto getLibraryForAuthenticatedPlayer(Jwt jwt) {
        String sub = jwt.getSubject();
        PlayerId playerId = new PlayerId(UUID.fromString(sub));

        String email = jwt.getClaimAsString("email");
        String preferredUsername = jwt.getClaimAsString("preferred_username");
        String fullName = jwt.getClaimAsString("name");

        String name = (fullName != null && !fullName.isBlank())
                ? fullName
                : preferredUsername;

        Player player = playerRepository.findById(playerId)
                .orElseGet(() -> {
                    Player newPlayer = new Player(playerId, email, name);
                    return playerRepository.save(newPlayer);
                });

        player.ensureLibrary();
        playerRepository.save(player);

        return LibraryDto.from(player.getLibrary());
    }

    @Transactional
    public void addGameToLibraryForAuthenticatedPlayer(Jwt jwt, UUID gameId) {
        Player player = getOrCreatePlayerFromToken(jwt);
        player.addGameToLibrary(new GameId(gameId));
        playerRepository.save(player);
    }

    private Player getOrCreatePlayerFromToken(Jwt jwt) {
        String sub = jwt.getSubject();
        PlayerId playerId = new PlayerId(UUID.fromString(sub));

        String email = jwt.getClaimAsString("email");
        String preferredUsername = jwt.getClaimAsString("preferred_username");
        String fullName = jwt.getClaimAsString("name");

        String name = (fullName != null && !fullName.isBlank())
                ? fullName
                : preferredUsername;

        return playerRepository.findById(playerId)
                .orElseGet(() -> playerRepository.save(new Player(playerId, email, name)));
    }
}
