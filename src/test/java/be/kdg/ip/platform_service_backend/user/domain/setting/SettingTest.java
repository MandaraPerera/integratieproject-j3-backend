package be.kdg.ip.platform_service_backend.user.domain.setting;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SettingTest {

    @Test
    void changeTurnNotificationInGame_updatesValue() {
        Setting setting = new Setting(true, true, true);

        setting.changeTurnNotificationInGame(false);

        assertThat(setting.isTurnNotificationInGame()).isFalse();
        assertThat(setting.isFriendRequestNotificationInGame()).isTrue();
        assertThat(setting.isFriendRequestNotificationEmail()).isTrue();
    }

    @Test
    void changeFriendRequestNotificationInGame_updatesValue() {
        Setting setting = new Setting(true, true, true);

        setting.changeFriendRequestNotificationInGame(false);

        assertThat(setting.isFriendRequestNotificationInGame()).isFalse();
        assertThat(setting.isTurnNotificationInGame()).isTrue();
        assertThat(setting.isFriendRequestNotificationEmail()).isTrue();
    }

    @Test
    void changeFriendRequestNotificationEmail_updatesValue() {
        Setting setting = new Setting(true, true, true);

        setting.changeFriendRequestNotificationEmail(false);

        assertThat(setting.isFriendRequestNotificationEmail()).isFalse();
        assertThat(setting.isTurnNotificationInGame()).isTrue();
        assertThat(setting.isFriendRequestNotificationInGame()).isTrue();
    }
}
