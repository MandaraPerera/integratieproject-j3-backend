package be.kdg.ip.platform_service_backend.user.infrastructure.persistence.library;

import be.kdg.ip.platform_service_backend.shared.domain.LibraryId;
import be.kdg.ip.platform_service_backend.shared.domain.PlayerId;
import be.kdg.ip.platform_service_backend.user.domain.library.Library;
import be.kdg.ip.platform_service_backend.user.domain.library.LibraryRepository;
import be.kdg.ip.platform_service_backend.user.infrastructure.persistence.library.jpa.JpaLibraryEntity;
import be.kdg.ip.platform_service_backend.user.infrastructure.persistence.library.jpa.JpaLibraryRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DbLibraryRepository implements LibraryRepository {
    private final JpaLibraryRepository jpalibraryRepository;

    public DbLibraryRepository(JpaLibraryRepository jpalibraryRepository) {
        this.jpalibraryRepository = jpalibraryRepository;
    }

    @Override
    public Optional<Library> findById(LibraryId libraryId) {
        return this.jpalibraryRepository.findById(libraryId.id()).
                map(JpaLibraryEntity::toDomain);
    }

    @Override
    public Optional<Library> findByPlayerId(PlayerId playerId) {
        return this.jpalibraryRepository.findByPlayerId(playerId.id())
                .map(JpaLibraryEntity::toDomain);
    }

    @Override
    public Library save(Library library) {
        JpaLibraryEntity entity = jpalibraryRepository.findById(library.getId().id())
                .orElseGet(() -> {
                    JpaLibraryEntity newEntity = new JpaLibraryEntity();
                    return JpaLibraryEntity.fromDomain(library);
                });

        if (jpalibraryRepository.existsById(library.getId().id())) {
            entity.updateFromDomain(library);
        }

        return this.jpalibraryRepository.save(entity).toDomain();
    }
}
