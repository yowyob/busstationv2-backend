package cm.yowyob.bus_station_backend.infrastructure.outbound.persistence.r2dbc;

import cm.yowyob.bus_station_backend.infrastructure.outbound.persistence.entity.RegistrationRequestEntity;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface RegistrationRequestR2dbcRepository extends R2dbcRepository<RegistrationRequestEntity, UUID> {
    Mono<RegistrationRequestEntity> findByValidationToken(String validationToken);
}
