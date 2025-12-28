package be.kdg.ip.platform_service_backend.user.domain.library;

import be.kdg.ip.platform_service_backend.shared.domain.LibraryId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import org.jmolecules.ddd.annotation.Repository;

import java.util.Optional;

@Repository
public interface LibraryRepository {
    Optional<Library> findById(LibraryId id);
    Optional<Library> findByPlayerId(PlayerId playerId);
    Library save(Library library);
}

