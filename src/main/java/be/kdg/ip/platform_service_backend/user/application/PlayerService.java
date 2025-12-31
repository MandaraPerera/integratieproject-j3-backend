package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import be.kdg.ip.platform_service_backend.user.domain.player.exception.PlayerUsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
@Transactional
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final LibraryService libraryService;

    public PlayerService(PlayerRepository playerRepository, LibraryService libraryService) {
        this.playerRepository = playerRepository;
        this.libraryService = libraryService;
    }

    public Player findById(PlayerId playerId) {
        return playerRepository.findById(playerId).orElseThrow(playerId::notFound);
    }

    public void registerPlayerFromKeycloak(PlayerId playerId, String username, String email, String firstName, String lastName) {
        Library library = libraryService.createForPlayer(playerId);
        Player player = Player.create(playerId, username, email, firstName, lastName, library.getId());
        playerRepository.save(player);
    }

    public Player findByUsername(String username) {
        try {
            return playerRepository.findByUsername(username).orElseThrow();
        } catch (NoSuchElementException e) {
            throw new PlayerUsernameNotFoundException(username);
        }
    }
}