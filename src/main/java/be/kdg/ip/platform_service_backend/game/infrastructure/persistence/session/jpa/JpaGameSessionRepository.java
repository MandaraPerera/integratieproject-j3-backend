package be.kdg.ip.platform_service_backend.game.infrastructure.persistence.session.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface JpaGameSessionRepository extends JpaRepository<JpaGameSessionEntity, UUID> {

    @Query("""
                select count(distinct s.id)
                from JpaGameSessionEntity s
                join s.players p
                where p.playerId = :playerId
            """)
    long countSessionsPlayedByPlayerId(@Param("playerId") UUID playerId);

    @Query("""
                select count(s)
                from JpaGameSessionEntity s
                join s.players p
                where p.playerId = :playerId
                    and s.winner = cast(:playerId as string)
            """)
    long countSessionsWonByPlayerId(@Param("playerId") UUID playerId);


    @Query("""
                select count(distinct s.id)
                from JpaGameSessionEntity s
                join s.players p
                where p.playerId = :playerId
                  and s.endedAt is not null
                  and s.winner is null
            """)
    long countDrawnSessionsByPlayerId(@Param("playerId") UUID playerId);
}
