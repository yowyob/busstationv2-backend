package cm.yowyob.bus_station_backend.infrastructure.outbound.persistence.r2dbc;

import cm.yowyob.bus_station_backend.infrastructure.outbound.persistence.entity.AgenceVoyageEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface AgenceVoyageR2dbcRepository extends R2dbcRepository<AgenceVoyageEntity, UUID> {

    Mono<AgenceVoyageEntity> findByUserId(UUID userId);

    Flux<AgenceVoyageEntity> findByOrganisationId(UUID organisationId);

    Flux<AgenceVoyageEntity> findByGareRoutiereId(UUID gareRoutiereId);

    @Query("SELECT COUNT(*) > 0 FROM agences_voyage WHERE name = :longName")
    Mono<Boolean> existsByLongName(String longName);

    @Query("SELECT * FROM agences_voyage WHERE name = :longName")
    Mono<AgenceVoyageEntity> findByLongName(String longName);

    Mono<Boolean> existsByShortName(String shortName);

    @Query("""
            SELECT a.* FROM agences_voyage a
            JOIN lignes_voyage l ON l.id_agence_voyage = a.agency_id
            WHERE l.id_voyage = :voyageId
            LIMIT 1
            """)
    Mono<AgenceVoyageEntity> findByVoyageId(UUID voyageId);
}