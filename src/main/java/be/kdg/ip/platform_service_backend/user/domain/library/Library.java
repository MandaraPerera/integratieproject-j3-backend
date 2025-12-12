package be.kdg.ip.platform_service_backend.user.domain.library;

import be.kdg.ip.platform_service_backend.game.domain.game.GameId;
import org.jmolecules.ddd.annotation.Entity;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Library {

    private final Set<LibraryItem> items;

    public Library() {
        this.items = new HashSet<>();
    }

    public static Library fromItems(Set<LibraryItem> items) {
        Library library = new Library();
        if (items != null) {
            library.items.addAll(items);
        }
        return library;
    }

    public void addGame(GameId gameId) {
        boolean exists = items.stream()
                .anyMatch(item -> item.getGameId().equals(gameId));


        if (!exists) {
            items.add(new LibraryItem(gameId, false, LocalDateTime.now()));
        }
    }

    public Set<LibraryItem> getItems() {
        return Collections.unmodifiableSet(items);
    }
}
