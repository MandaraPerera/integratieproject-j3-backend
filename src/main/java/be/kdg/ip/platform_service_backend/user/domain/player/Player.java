package be.kdg.ip.platform_service_backend.user.domain.player;

import be.kdg.ip.platform_service_backend.shared.domain.LibraryId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import lombok.Getter;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;
import org.springframework.util.Assert;

import java.time.LocalDate;

@Getter
@Entity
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
                libraryId
        );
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
}
