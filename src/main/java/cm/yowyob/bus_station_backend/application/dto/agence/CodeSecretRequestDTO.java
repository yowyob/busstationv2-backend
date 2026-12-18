package cm.yowyob.bus_station_backend.application.dto.agence;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CodeSecretRequestDTO {
    @NotBlank
    @Size(min = 4, max = 20, message = "Le code secret doit contenir entre 4 et 20 caractères")
    private String codeSecret;
}
