package cm.yowyob.bus_station_backend.application.dto.reservation;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class QrValidationResponseDTO {
    private UUID idReservation;
    private int nbrPassager;
    private String message;

    // Infos voyage
    private String lieuDepart;
    private String lieuArrive;
    private LocalDateTime dateDepartPrev;

    // Passagers à bord
    private List<PassagerInfo> passagers;

    @Data
    @Builder
    public static class PassagerInfo {
        private String nom;
        private int place;
        private int nbrBagage;
    }
}
