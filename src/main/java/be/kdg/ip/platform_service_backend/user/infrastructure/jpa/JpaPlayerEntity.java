package be.kdg.ip.platform_service_backend.user.infrastructure.jpa;

import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.library.LibraryItem;
import be.kdg.ip.platform_service_backend.user.domain.player.Gender;
import be.kdg.ip.platform_service_backend.user.domain.player.Player;
import jakarta.persistence.*;
import org.springframework.lang.Nullable;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table(name = "players")
public class JpaPlayerEntity {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String name;

    @OneToMany(mappedBy = "player", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<JpaLibraryItemEntity> libraryItems = new HashSet<>();

    @Column
    @Nullable
    private Instant birthDate;
    @Column
    @Nullable
    private String country;
    @Column
    @Enumerated(EnumType.STRING)
    @Nullable
    private Gender gender;

    protected JpaPlayerEntity() {
    } // for JPA

    public JpaPlayerEntity(UUID id, String email, String name) {
        this.id = id;
        this.email = email;
        this.name = name;
    }

    public static JpaPlayerEntity fromDomain(Player player) {
        JpaPlayerEntity entity = new JpaPlayerEntity(
                player.getId().id(),
                player.getEmail(),
                player.getName()
        );
        entity.birthDate = player.getBirthDate();
        entity.country = player.getCountry();
        entity.gender = player.getGender();
        // library items mappen
        if (player.getLibrary() != null) {
            for (LibraryItem item : player.getLibrary().getItems()) {
                JpaLibraryItemEntity jpaItem = JpaLibraryItemEntity.fromDomain(item, entity);
                entity.libraryItems.add(jpaItem);
            }
        }

        return entity;
    }

    public Player toDomain() {
        Set<LibraryItem> items = libraryItems.stream()
                .map(JpaLibraryItemEntity::toDomain)
                .collect(Collectors.toSet());

        Library library = Library.fromItems(items);

        Player player = new Player(
                new PlayerId(id),
                email,
                name,
                library
        );

        player.updateProfile(birthDate, country, gender);

        return player;


    }

}
