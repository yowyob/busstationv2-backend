package cm.yowyob.bus_station_backend.application.dto.registration;

import cm.yowyob.bus_station_backend.domain.enums.RegistrationStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class RegistrationRequestResponseDTO {
    private UUID id;
    private String prenom;
    private String nom;
    private String email;
    private String nomGare;
    private String ville;
    private RegistrationStatus status;
    private LocalDateTime createdAt;
}
