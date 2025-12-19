package be.kdg.ip.platform_service_backend.user.domain.player;

import be.kdg.ip.platform_service_backend.game.domain.game.GameId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import lombok.Getter;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.time.Instant;
import java.time.LocalDate;

@AggregateRoot
public class Player {

    @Identity
    @Getter
    private PlayerId id;

    @Getter
    private String email;

    @Getter
    private String name;
    
    @Getter
    private Library library;
    @Getter
    private Instant birthDate;
    @Getter
    private String country;
    @Getter
    private Gender gender;

    public Player() {
    }
    public Player(PlayerId id, String email, String name){
        this(id, email, name, new Library());
    }

    public Player(PlayerId id, String email, String name, Library library) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.library = library;
    }



    public void addGameToLibrary(GameId gameId) {
        ensureLibrary();
        library.addGame(gameId);
    }

    public void ensureLibrary() {
        if (this.library == null) {
            this.library = new Library();
        }
    }

    public void updateProfile(Instant birthDate, String country, Gender gender) {
        if (birthDate != null) {
            this.birthDate = birthDate;
        }
        if (country != null && !country.isBlank()) {
            this.country = country;
        }
        if (gender != null) {
            this.gender = gender;
        }
    }

}
