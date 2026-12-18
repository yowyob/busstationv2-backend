package cm.yowyob.bus_station_backend.application.port.out;

import cm.yowyob.bus_station_backend.domain.model.RegistrationRequest;
import reactor.core.publisher.Mono;

public interface RegistrationRequestPersistencePort {
    Mono<RegistrationRequest> save(RegistrationRequest request);
    Mono<RegistrationRequest> findByToken(String token);
}
