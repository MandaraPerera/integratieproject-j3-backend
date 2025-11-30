package be.kdg.ip.platform_service_backend.user.api.dto;


import be.kdg.ip.platform_service_backend.user.domain.library.Library;

import java.util.Set;
import java.util.stream.Collectors;

public record LibraryDto(
        Set<LibraryItemDto> items
) {
    public static LibraryDto from(Library library) {
        return new LibraryDto(
                library.getItems()
                        .stream()
                        .map(LibraryItemDto::from)
                        .collect(Collectors.toSet())
        );
    }
}