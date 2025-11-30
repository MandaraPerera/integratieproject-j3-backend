package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.game.domain.GameId;
import be.kdg.ip.platform_service_backend.user.api.dto.LibraryDto;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class PlayerLibraryService {

    private final PlayerRepository playerRepository;

    public PlayerLibraryService(@Qualifier("dbPlayerRepository") final PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    public LibraryDto getLibraryForAuthenticatedPlayer(JwtAuthenticationToken authentication) {
        Jwt jwt = authentication.getToken();

        // 1. sub = unieke Keycloak ID -> PlayerId
        String sub = jwt.getSubject(); // bv. "7a2f0eac-...."
        PlayerId playerId = new PlayerId(UUID.fromString(sub));

        // 2. claims ophalen
        String email = jwt.getClaimAsString("email");
        String preferredUsername = jwt.getClaimAsString("preferred_username");
        String fullName = jwt.getClaimAsString("name");

        String name = (fullName != null && !fullName.isBlank())
                ? fullName
                : preferredUsername;

        // 3. Player ophalen of aanmaken
        Player player = playerRepository.findById(playerId)
                .orElseGet(() -> {
                    Player newPlayer = new Player(playerId, email, name);
                    return playerRepository.save(newPlayer);
                });

        // 4. Zeker zijn dat library bestaat
        player.ensureLibrary();
        // Als je library newly created is, kun je eventueel opnieuw saven:
        playerRepository.save(player);

        // 5. Library naar DTO mappen
        return LibraryDto.from(player.getLibrary());
    }

    public void addGameToLibraryForAuthenticatedPlayer(JwtAuthenticationToken authentication, UUID gameId) {
        Player player = getOrCreatePlayerFromToken(authentication);
        player.addGameToLibrary(new GameId(gameId));
        playerRepository.save(player);
    }

    private Player getOrCreatePlayerFromToken(JwtAuthenticationToken authentication) {
        Jwt jwt = authentication.getToken();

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
