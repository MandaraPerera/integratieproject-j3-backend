package be.kdg.ip.platform_service_backend.user.domain.setting;

import be.kdg.ip.platform_service_backend.shared.domain.SettingId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

@Getter
@Entity
public class Setting {
    @Identity
    private SettingId id;
    private boolean turnNotificationInGame;
    private boolean friendRequestNotificationInGame;
    private boolean friendRequestNotificationEmail;

    public Setting() {
    }

    public Setting(
            boolean turnNotificationInGame,
            boolean friendRequestNotificationInGame,
            boolean friendRequestNotificationEmail
    ) {
        this.turnNotificationInGame = turnNotificationInGame;
        this.friendRequestNotificationInGame = friendRequestNotificationInGame;
        this.friendRequestNotificationEmail = friendRequestNotificationEmail;
    }

    public void changeTurnNotificationInGame(boolean turnNotificationInGame) {
        this.turnNotificationInGame = turnNotificationInGame;
    }

    public void changeFriendRequestNotificationInGame(boolean friendRequestNotificationInGame) {
        this.friendRequestNotificationInGame = friendRequestNotificationInGame;
    }

    public void changeFriendRequestNotificationEmail(boolean friendRequestNotificationEmail) {
        this.friendRequestNotificationEmail = friendRequestNotificationEmail;
    }
}
