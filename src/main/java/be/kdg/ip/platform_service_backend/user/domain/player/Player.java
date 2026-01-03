package be.kdg.ip.platform_service_backend.user.domain.player;

import be.kdg.ip.platform_service_backend.shared.domain.LibraryId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.notification.NotificationType;
import be.kdg.ip.platform_service_backend.user.domain.setting.Setting;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;
import org.springframework.util.Assert;

import java.time.LocalDate;

@Getter
@AggregateRoot
public class Player {

    @Identity
    private final PlayerId id;
    private final String username;
    private String email;
    private String firstName;
    private String lastName;
    private LocalDate birthDate;
    private Country country;
    private Gender gender;
    private final LibraryId libraryId;
    private final Setting setting;

    public Player(PlayerId id, String username, String email, String firstName, String lastName, LocalDate birthDate, Country country, Gender gender, LibraryId libraryId) {
        Assert.notNull(id, "PlayerId cannot be null");
        Assert.hasText(username, "Username cannot be empty");
        Assert.hasText(email, "Email cannot be empty");
        Assert.hasText(firstName, "FirstName cannot be empty");
        Assert.hasText(lastName, "LastName cannot be empty");
        Assert.notNull(libraryId, "LibraryId cannot be null");

        this.id = id;
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.country = country;
        this.gender = gender;
        this.libraryId = libraryId;
        this.setting = new Setting(true, true, true);
    }

    public static Player create(PlayerId playerId, String username, String email, String firstName, String lastName, LibraryId libraryId) {
        return new Player(
                playerId,
                username,
                email,
                firstName,
                lastName,
                null,
                null,
                null,
                libraryId);
    }

    public void updateProfile(LocalDate birthDate, Country country, Gender gender) {
        this.birthDate = birthDate;
        this.country = country;
        this.gender = gender;
    }

    public void updateKeycloakManagedData(String email, String firstName, String lastName) {
        if (email != null) this.email = email;
        if (firstName != null) this.firstName = firstName;
        if (lastName != null) this.lastName = lastName;
    }

    public void updateNotifications(Boolean turnNotificationInGame, Boolean friendRequestNotificationInGame, Boolean friendRequestNotificationEmail) {
        if (turnNotificationInGame != null) {
            this.setting.changeTurnNotificationInGame(turnNotificationInGame);
        }
        if (friendRequestNotificationInGame != null) {
            this.setting.changeFriendRequestNotificationInGame(friendRequestNotificationInGame);
        }
        if (friendRequestNotificationEmail != null) {
            this.setting.changeFriendRequestNotificationEmail(friendRequestNotificationEmail);
        }
    }

    public boolean allowsNotification(NotificationType type) {
        return switch (type) {
            case TURN_IN_GAME -> setting.isTurnNotificationInGame();
            case FRIEND_REQUEST_IN_GAME -> setting.isFriendRequestNotificationInGame();
            case FRIEND_REQUEST_EMAIL -> setting.isFriendRequestNotificationEmail();
            case PLATFORM_ANNOUNCEMENT -> true;
        };
    }

}
