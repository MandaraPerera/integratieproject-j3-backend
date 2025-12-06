package be.kdg.ip.platform_service_backend.user.infrastructure.jpa;

import be.kdg.ip.platform_service_backend.game.domain.game.GameId;
import be.kdg.ip.platform_service_backend.user.domain.library.LibraryItem;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "library_items")
public class JpaLibraryItemEntity {
    @Id
    @GeneratedValue
    @Getter
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "player_id", nullable = false)
    private JpaPlayerEntity player;

    @Column(name = "game_id", nullable = false)
    private UUID gameId;

    @Column(nullable = false)
    private boolean favorite;

    @Column(name = "bought_at", nullable = false)
    private LocalDateTime boughtAt;

    protected JpaLibraryItemEntity() {
    } // for JPA

    public JpaLibraryItemEntity(JpaPlayerEntity player, UUID gameId, boolean favorite, LocalDateTime boughtAt) {
        this.player = player;
        this.gameId = gameId;
        this.favorite = favorite;
        this.boughtAt = boughtAt;
    }

    public static JpaLibraryItemEntity fromDomain(LibraryItem item, JpaPlayerEntity player) {
        return new JpaLibraryItemEntity(
                player,
                item.getGameId().id(),
                item.isFavorite(),
                item.getBoughtAt()
        );
    }

    public LibraryItem toDomain() {
        return new LibraryItem(
                new GameId(gameId),
                favorite,
                boughtAt
        );
    }
}
