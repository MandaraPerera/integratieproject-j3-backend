package be.kdg.ip.platform_service_backend.game.infrastructure.persistence.library.jpa;

import jakarta.persistence.*;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "libraries")
@NoArgsConstructor
public class JpaLibraryEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID playerId;

    @ElementCollection
    @CollectionTable(name = "library_purchased_games", joinColumns = @JoinColumn(name = "library_id"))
    @Column(name = "game_id", nullable = false)
    private Set<UUID> purchasedGames = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "library_favourite_games", joinColumns = @JoinColumn(name = "library_id"))
    @Column(name = "game_id", nullable = false)
    private Set<UUID> favouriteGames = new HashSet<>();

    public JpaLibraryEntity(UUID id, UUID playerId, Set<UUID> purchasedGames, Set<UUID> favouriteGames) {
        this.id = id;
        this.playerId = playerId;
        this.purchasedGames = purchasedGames;
        this.favouriteGames = favouriteGames;
    }
}
