package be.kdg.ip.platform_service_backend.user.domain.player;

import be.kdg.ip.platform_service_backend.shared.domain.LibraryId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.notification.NotificationType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlayerTest {

    @Test
    void constructor_setsFields_whenValid() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        LibraryId libraryId = new LibraryId(UUID.randomUUID());

        LocalDate birthDate = LocalDate.of(2000, 1, 1);
        Country country = Country.BELGIUM;
        Gender gender = Gender.MALE;

        Player player = new Player(
                playerId,
                "alice",
                "alice@test.com",
                "Alice",
                "A",
                birthDate,
                country,
                gender,
                libraryId
        );

        assertThat(player.getId()).isEqualTo(playerId);
        assertThat(player.getUsername()).isEqualTo("alice");
        assertThat(player.getEmail()).isEqualTo("alice@test.com");
        assertThat(player.getFirstName()).isEqualTo("Alice");
        assertThat(player.getLastName()).isEqualTo("A");
        assertThat(player.getBirthDate()).isEqualTo(birthDate);
        assertThat(player.getCountry()).isEqualTo(country);
        assertThat(player.getGender()).isEqualTo(gender);
        assertThat(player.getLibraryId()).isEqualTo(libraryId);
    }

    @Test
    void constructor_throws_whenIdNull() {
        assertThatThrownBy(() -> new Player(
                null,
                "alice",
                "alice@test.com",
                "Alice",
                "A",
                null,
                null,
                null,
                new LibraryId(UUID.randomUUID())
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("PlayerId cannot be null");
    }

    @Test
    void constructor_throws_whenUsernameBlank() {
        assertThatThrownBy(() -> new Player(
                new PlayerId(UUID.randomUUID()),
                "   ",
                "alice@test.com",
                "Alice",
                "A",
                null,
                null,
                null,
                new LibraryId(UUID.randomUUID())
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Username cannot be empty");
    }

    @Test
    void constructor_throws_whenEmailBlank() {
        assertThatThrownBy(() -> new Player(
                new PlayerId(UUID.randomUUID()),
                "alice",
                "   ",
                "Alice",
                "A",
                null,
                null,
                null,
                new LibraryId(UUID.randomUUID())
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("Email cannot be empty");
    }

    @Test
    void constructor_throws_whenFirstNameBlank() {
        assertThatThrownBy(() -> new Player(
                new PlayerId(UUID.randomUUID()),
                "alice",
                "alice@test.com",
                "",
                "A",
                null,
                null,
                null,
                new LibraryId(UUID.randomUUID())
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("FirstName cannot be empty");
    }

    @Test
    void constructor_throws_whenLastNameBlank() {
        assertThatThrownBy(() -> new Player(
                new PlayerId(UUID.randomUUID()),
                "alice",
                "alice@test.com",
                "Alice",
                " ",
                null,
                null,
                null,
                new LibraryId(UUID.randomUUID())
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("LastName cannot be empty");
    }

    @Test
    void constructor_throws_whenLibraryIdNull() {
        assertThatThrownBy(() -> new Player(
                new PlayerId(UUID.randomUUID()),
                "alice",
                "alice@test.com",
                "Alice",
                "A",
                null,
                null,
                null,
                null
        )).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("LibraryId cannot be null");
    }

    @Test
    void create_createsPlayer_withRequiredFields_andNullOptionalFields() {
        PlayerId playerId = new PlayerId(UUID.randomUUID());
        LibraryId libraryId = new LibraryId(UUID.randomUUID());

        Player player = Player.create(playerId, "alice", "alice@test.com", "Alice", "A", libraryId);

        assertThat(player.getId()).isEqualTo(playerId);
        assertThat(player.getUsername()).isEqualTo("alice");
        assertThat(player.getEmail()).isEqualTo("alice@test.com");
        assertThat(player.getFirstName()).isEqualTo("Alice");
        assertThat(player.getLastName()).isEqualTo("A");
        assertThat(player.getLibraryId()).isEqualTo(libraryId);

        assertThat(player.getBirthDate()).isNull();
        assertThat(player.getCountry()).isNull();
        assertThat(player.getGender()).isNull();
    }

    @Test
    void updateProfile_updatesBirthDateCountryGender() {
        Player player = Player.create(
                new PlayerId(UUID.randomUUID()),
                "alice",
                "alice@test.com",
                "Alice",
                "A",
                new LibraryId(UUID.randomUUID())
        );

        LocalDate birthDate = LocalDate.of(1999, 12, 31);
        Country country = Country.BELGIUM;
        Gender gender = Gender.FEMALE;

        player.updateProfile(birthDate, country, gender);

        assertThat(player.getBirthDate()).isEqualTo(birthDate);
        assertThat(player.getCountry()).isEqualTo(country);
        assertThat(player.getGender()).isEqualTo(gender);
    }

    @Test
    void updateKeycloakManagedData_updatesOnlyNonNullValues() {
        Player player = new Player(
                new PlayerId(UUID.randomUUID()),
                "alice",
                "old@test.com",
                "OldFirst",
                "OldLast",
                null,
                null,
                null,
                new LibraryId(UUID.randomUUID())
        );

        player.updateKeycloakManagedData(null, "NewFirst", null);

        assertThat(player.getEmail()).isEqualTo("old@test.com");
        assertThat(player.getFirstName()).isEqualTo("NewFirst");
        assertThat(player.getLastName()).isEqualTo("OldLast");
    }

    @Test
    void updateKeycloakManagedData_updatesAllWhenProvided() {
        Player player = new Player(
                new PlayerId(UUID.randomUUID()),
                "alice",
                "old@test.com",
                "OldFirst",
                "OldLast",
                null,
                null,
                null,
                new LibraryId(UUID.randomUUID())
        );

        player.updateKeycloakManagedData("new@test.com", "NewFirst", "NewLast");

        assertThat(player.getEmail()).isEqualTo("new@test.com");
        assertThat(player.getFirstName()).isEqualTo("NewFirst");
        assertThat(player.getLastName()).isEqualTo("NewLast");
    }

    @Test
    void updateNotifications() {
        Player player = Player.create(
                new PlayerId(UUID.randomUUID()),
                "alice",
                "alice@test.com",
                "Alice",
                "A",
                new LibraryId(UUID.randomUUID())
        );

        player.updateNotifications(false, true, false);

        assertThat(player.getSetting().isTurnNotificationInGame()).isFalse();
        assertThat(player.getSetting().isFriendRequestNotificationInGame()).isTrue();
        assertThat(player.getSetting().isFriendRequestNotificationEmail()).isFalse();
    }


    @Test
    void allowsNotification() {
        Player player = Player.create(
                new PlayerId(UUID.randomUUID()),
                "alice",
                "alice@test.com",
                "Alice",
                "A",
                new LibraryId(UUID.randomUUID())
        );

        assertThat(player.allowsNotification(NotificationType.FRIEND_REQUEST_IN_GAME)).isTrue();
    }

}
