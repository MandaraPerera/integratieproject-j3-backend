package be.kdg.ip.platform_service_backend.game.domain;

import org.jmolecules.ddd.annotation.ValueObject;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@ValueObject
public class Library {

    private Set<LibraryItem> items = new HashSet<>();

    public Library() { }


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
