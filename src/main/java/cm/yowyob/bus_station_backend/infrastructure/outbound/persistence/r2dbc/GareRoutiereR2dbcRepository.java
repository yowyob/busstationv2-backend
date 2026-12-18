package cm.yowyob.bus_station_backend.infrastructure.outbound.persistence.r2dbc;

import cm.yowyob.bus_station_backend.infrastructure.outbound.persistence.entity.GareRoutiereEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface GareRoutiereR2dbcRepository extends ReactiveCrudRepository<GareRoutiereEntity, UUID> {

    Flux<GareRoutiereEntity> findByManagerId(UUID managerId);

    @Query("""
        SELECT g.* FROM gare_routiere g
        JOIN affiliation_agence_voyage a ON a.gare_routiere_id = g.id_gare_routiere
        WHERE LOWER(g.ville) = LOWER(:ville)
        AND a.agency_id = :agencyId
        AND g.id_gare_routiere != :excludeGareId
    """)
    Flux<GareRoutiereEntity> findByVilleAndAgencyId(String ville, UUID agencyId, UUID excludeGareId);
}
