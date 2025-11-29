package be.kdg.ip.platform_service_backend.user.api.dto;

import be.kdg.ip.platform_service_backend.user.domain.library.LibraryItem;

import java.time.LocalDateTime;
import java.util.UUID;

public record LibraryItemDto(
        UUID uuid,
        boolean favorite,
        LocalDateTime boughtAt
) {
    public static LibraryItemDto from(LibraryItem item) {
        return new LibraryItemDto(
                item.getGameId().uuid(),  
                item.isFavorite(),
                item.getBoughtAt()
        );
    }
}