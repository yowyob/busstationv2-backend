package cm.yowyob.bus_station_backend.application.port.in;

import cm.yowyob.bus_station_backend.application.dto.registration.RegistrationRequestDTO;
import cm.yowyob.bus_station_backend.application.dto.registration.RegistrationRequestResponseDTO;
import reactor.core.publisher.Mono;

public interface RegistrationRequestUseCase {
    Mono<RegistrationRequestResponseDTO> submit(RegistrationRequestDTO dto);
    Mono<String> approve(String token);
    Mono<String> reject(String token);
}
