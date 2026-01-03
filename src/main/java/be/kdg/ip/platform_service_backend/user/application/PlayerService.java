package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.game.GameContext;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.api.response.PlayerStatsResponse;
import be.kdg.ip.platform_service_backend.user.api.dto.NotificationSettingDto;
import be.kdg.ip.platform_service_backend.user.api.dto.UpdateNotificationDto;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.player.Country;
import be.kdg.ip.platform_service_backend.user.domain.player.Gender;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import be.kdg.ip.platform_service_backend.user.domain.player.exception.PlayerUsernameNotFoundException;
import be.kdg.ip.platform_service_backend.user.domain.setting.Setting;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.NoSuchElementException;

@Service
@Transactional
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final LibraryService libraryService;
    private final GameContext gameContext;

    public PlayerService(PlayerRepository playerRepository, LibraryService libraryService, GameContext gameContext) {
        this.playerRepository = playerRepository;
        this.libraryService = libraryService;
        this.gameContext = gameContext;
    }

    public Player findById(PlayerId playerId) {
        return playerRepository.findById(playerId).orElseThrow(playerId::notFound);
    }

    public Player findOtherPlayer(PlayerId playerId) {
        //todo: implement privacy settings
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

    public void updateProfileFromKeycloak(PlayerId playerId, String email, String firstName, String lastName) {
        Player player = findById(playerId);
        player.updateKeycloakManagedData(email, firstName, lastName);
        playerRepository.save(player);
    }

    public Player updatePlayerProfile(PlayerId playerId, LocalDate birthDate, Country country, Gender gender) {
        Player player = findById(playerId);
        if (!player.getId().equals(playerId)) throw new IllegalArgumentException("PlayerId does not match the playerId in the path");
        player.updateProfile(birthDate, country, gender);
        playerRepository.save(player);
        return player;
    }

    public PlayerStatsResponse getStats(PlayerId playerId) {
         long played = gameContext.getGamesPlayedByPlayer(playerId);
         long won = gameContext.getGamesWonByPlayer(playerId);
         long drawn = gameContext.getGamesDrawnByPlayer(playerId);

         return new PlayerStatsResponse(played, won, drawn);
    }

    public Setting getSettingForPlayer(PlayerId playerId) {
        return findById(playerId).getSetting();
    }

    public NotificationSettingDto getNotificationsFromPlayer(PlayerId playerId) {
        Setting setting = getSettingForPlayer(playerId);
        return new NotificationSettingDto(setting.isTurnNotificationInGame(),
                setting.isFriendRequestNotificationInGame(),
                setting.isFriendRequestNotificationEmail());
    }

    public NotificationSettingDto updateNotifications(PlayerId playerId, UpdateNotificationDto request) {
        Player player = findById(playerId);
        player.updateNotifications(
                request.turnNotificationInGame(),
                request.friendRequestNotificationInGame(),
                request.friendRequestNotificationEmail()
        );
        playerRepository.save(player);
        return getNotificationsFromPlayer(playerId);
    }
}