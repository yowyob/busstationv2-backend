package cm.yowyob.bus_station_backend.infrastructure.outbound.persistence.adapter;

import cm.yowyob.bus_station_backend.application.port.out.RegistrationRequestPersistencePort;
import cm.yowyob.bus_station_backend.domain.model.RegistrationRequest;
import cm.yowyob.bus_station_backend.infrastructure.outbound.persistence.mapper.RegistrationRequestPersistenceMapper;
import cm.yowyob.bus_station_backend.infrastructure.outbound.persistence.r2dbc.RegistrationRequestR2dbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class RegistrationRequestPersistenceAdapter implements RegistrationRequestPersistencePort {

    private final RegistrationRequestR2dbcRepository repository;
    private final RegistrationRequestPersistenceMapper mapper;

    @Override
    public Mono<RegistrationRequest> save(RegistrationRequest request) {
        var entity = mapper.toEntity(request);
        if (entity.getId() == null) {
            entity.setId(UUID.randomUUID());
            entity.setAsNew();
        }
        return repository.save(entity).map(mapper::toDomain);
    }

    @Override
    public Mono<RegistrationRequest> findByToken(String token) {
        return repository.findByValidationToken(token).map(mapper::toDomain);
    }
}
