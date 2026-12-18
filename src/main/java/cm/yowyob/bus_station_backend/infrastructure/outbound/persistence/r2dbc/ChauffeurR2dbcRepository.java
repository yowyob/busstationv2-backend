package cm.yowyob.bus_station_backend.infrastructure.outbound.persistence.r2dbc;

import cm.yowyob.bus_station_backend.domain.enums.StatutChauffeur;
import cm.yowyob.bus_station_backend.infrastructure.outbound.persistence.entity.ChauffeurEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.data.repository.query.Param;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

public interface ChauffeurR2dbcRepository extends R2dbcRepository<ChauffeurEntity, UUID> {

    Mono<ChauffeurEntity> findByUserId(@Param("userId") UUID userId);

    Flux<ChauffeurEntity> findByAgenceVoyageId(@Param("agenceId") UUID agenceId);

    Flux<ChauffeurEntity> findByAgenceVoyageIdAndStatusChauffeur(UUID agenceId, StatutChauffeur statut);

    @Query("""
        SELECT c.* FROM chauffeurs c
        WHERE c.agence_id = :agenceId
        AND NOT EXISTS (
            SELECT 1 FROM voyages vo
            JOIN lignes_voyage l ON l.id_voyage = vo.id_voyage
            WHERE l.id_chauffeur = c.id
            AND vo.status_voyage NOT IN ('ANNULER', 'TERMINE')
            AND vo.date_depart_prev < :fin
            AND vo.heure_arrive > :debut
        )
    """)
    Flux<ChauffeurEntity> findAvailableByAgence(UUID agenceId, LocalDateTime debut, LocalDateTime fin);
}
