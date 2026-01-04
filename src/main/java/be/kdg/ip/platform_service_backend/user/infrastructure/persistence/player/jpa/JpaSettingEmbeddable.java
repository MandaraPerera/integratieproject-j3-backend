package be.kdg.ip.platform_service_backend.user.infrastructure.persistence.player.jpa;

import be.kdg.ip.platform_service_backend.user.domain.setting.Setting;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class JpaSettingEmbeddable {
    @Column()
    private boolean turnNotificationInGame;
    @Column
    private boolean friendRequestNotificationInGame;
    @Column
    private boolean friendRequestNotificationEmail;

    protected JpaSettingEmbeddable() {}

    public JpaSettingEmbeddable(
            boolean turnNotificationInGame,
            boolean friendRequestNotificationInGame,
            boolean friendRequestNotificationEmail
    ) {
        this.turnNotificationInGame = turnNotificationInGame;
        this.friendRequestNotificationInGame = friendRequestNotificationInGame;
        this.friendRequestNotificationEmail = friendRequestNotificationEmail;
    }

    public static JpaSettingEmbeddable fromDomain(Setting setting) {
        return new JpaSettingEmbeddable(
                setting.isTurnNotificationInGame(),
                setting.isFriendRequestNotificationInGame(),
                setting.isFriendRequestNotificationEmail()
        );
    }

    public Setting toDomain() {
        return new Setting(turnNotificationInGame, friendRequestNotificationInGame, friendRequestNotificationEmail);
    }
}
