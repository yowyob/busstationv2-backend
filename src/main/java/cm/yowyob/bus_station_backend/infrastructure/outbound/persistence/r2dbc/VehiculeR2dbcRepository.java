package cm.yowyob.bus_station_backend.infrastructure.outbound.persistence.r2dbc;

import cm.yowyob.bus_station_backend.domain.enums.StatutVehicule;
import cm.yowyob.bus_station_backend.infrastructure.outbound.persistence.entity.VehiculeEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.UUID;

public interface VehiculeR2dbcRepository extends R2dbcRepository<VehiculeEntity, UUID> {

    Flux<VehiculeEntity> findByIdAgenceVoyage(UUID agenceId);

    Flux<VehiculeEntity> findByIdAgenceVoyageAndStatut(UUID agenceId, StatutVehicule statut);

    @Query("""
        SELECT v.* FROM vehicules v
        WHERE v.id_agence_voyage = :agenceId
        AND NOT EXISTS (
            SELECT 1 FROM voyages vo
            JOIN lignes_voyage l ON l.id_voyage = vo.id_voyage
            WHERE l.id_vehicule = v.id_vehicule
            AND vo.status_voyage NOT IN ('ANNULER', 'TERMINE')
            AND vo.date_depart_prev < :fin
            AND vo.heure_arrive > :debut
        )
    """)
    Flux<VehiculeEntity> findAvailableByAgence(UUID agenceId, LocalDateTime debut, LocalDateTime fin);
}
