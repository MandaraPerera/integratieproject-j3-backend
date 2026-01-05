package be.kdg.ip.platform_service_backend.user.infrastructure.persistence.player.jpa;

import be.kdg.ip.platform_service_backend.shared.domain.LibraryId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.player.Country;
import be.kdg.ip.platform_service_backend.user.domain.player.Gender;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import be.kdg.ip.platform_service_backend.user.domain.setting.Setting;
import jakarta.persistence.*;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "players")
@NoArgsConstructor
public class JpaPlayerEntity {
    @Id
    private UUID id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column
    private LocalDate birthDate;

    @Column
    @Enumerated(EnumType.STRING)
    private Country country;

    @Column
    @Enumerated(EnumType.STRING)
    private Gender gender;

    @Column(nullable = false)
    private UUID libraryId;

    @Embedded
    private JpaSettingEmbeddable setting;

    public JpaPlayerEntity(
            UUID id, String username, String email, String firstName,
            String lastName, LocalDate birthDate, Country country,
            Gender gender, UUID libraryId, Setting setting
    ) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.country = country;
        this.gender = gender;
        this.libraryId = libraryId;
        this.setting = JpaSettingEmbeddable.fromDomain(setting);
    }

    public static JpaPlayerEntity fromDomain(Player player) {
        return new JpaPlayerEntity(
                player.getId().id(),
                player.getUsername(),
                player.getEmail(),
                player.getFirstName(),
                player.getLastName(),
                player.getBirthDate(),
                player.getCountry(),
                player.getGender(),
                player.getLibraryId().id(),
                player.getSetting()
        );
    }

    public Player toDomain() {
        Player player = new Player(
                new PlayerId(id),
                username,
                email,
                firstName,
                lastName,
                birthDate,
                country,
                gender,
                new LibraryId(libraryId)
        );

        if (this.setting != null) {
            Setting domainSetting = this.setting.toDomain();
            player.updateNotifications(
                    domainSetting.isTurnNotificationInGame(),
                    domainSetting.isFriendRequestNotificationInGame(),
                    domainSetting.isFriendRequestNotificationEmail()
            );
        }

        return player;
    }

}
