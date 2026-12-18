package cm.yowyob.bus_station_backend.domain.model;

import cm.yowyob.bus_station_backend.domain.enums.RegistrationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationRequest {
    private UUID id;
    private String prenom;
    private String nom;
    private String email;
    private String telNumber;
    private String nomGare;
    private String ville;
    private String adresse;
    private RegistrationStatus status;
    private String validationToken;
    private LocalDateTime tokenExpiresAt;
    private LocalDateTime createdAt;
}
