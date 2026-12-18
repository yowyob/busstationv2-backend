package cm.yowyob.bus_station_backend.application.dto.agence;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class DestinationDTO {
    private String lieuArrive;
    private UUID pointArriveeId;
    private String pointArriveeNom;
    private UUID agenceId;
    private String agenceNom;
}
