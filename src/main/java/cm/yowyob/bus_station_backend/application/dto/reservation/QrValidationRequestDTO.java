package cm.yowyob.bus_station_backend.application.dto.reservation;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class QrValidationRequestDTO {
    @NotBlank
    private String qrToken;
    @NotBlank
    private String codeSecret;
}
