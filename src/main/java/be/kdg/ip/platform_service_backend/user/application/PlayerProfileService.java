// java
package be.kdg.ip.platform_service_backend.user.application;

import be.kdg.ip.platform_service_backend.user.api.dto.PlayerProfileDto;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.player.PlayerRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PlayerProfileService {
    private final PlayerRepository playerRepository;

    public PlayerProfileService(@Qualifier("dbPlayerRepository") PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    @Transactional
    public void updateProfileForAuthenticatedPlayer(Jwt jwt, PlayerProfileDto dto) {
        String sub = jwt.getSubject();
        PlayerId playerId = new PlayerId(UUID.fromString(sub));

        String email = jwt.getClaimAsString("email");
        String preferredUsername = jwt.getClaimAsString("preferred_username");
        String fullName = jwt.getClaimAsString("name");

        String name = (fullName != null && !fullName.isBlank())
                ? fullName
                : preferredUsername;

        Player player = playerRepository.findById(playerId)
                .orElseGet(() -> playerRepository.save(new Player(playerId, email, name)));

        player.updateProfile(
                dto.birthDate(),
                dto.country(),
                dto.gender()
        );

        playerRepository.save(player);
    }

    @Transactional
    public PlayerProfileDto getProfileForAuthenticatedPlayer(Jwt jwt) {
        String sub = jwt.getSubject();
        PlayerId playerId = new PlayerId(UUID.fromString(sub));

        String email = jwt.getClaimAsString("email");
        String preferredUsername = jwt.getClaimAsString("preferred_username");
        String fullName = jwt.getClaimAsString("name");

        String name = (fullName != null && !fullName.isBlank())
                ? fullName
                : preferredUsername;

        Player player = playerRepository.findById(playerId)
                .orElseGet(() -> playerRepository.save(new Player(playerId, email, name)));

        return new PlayerProfileDto(
                player.getName(),
                player.getEmail(),
                player.getBirthDate(),
                player.getCountry(),
                player.getGender()
        );
    }
}
