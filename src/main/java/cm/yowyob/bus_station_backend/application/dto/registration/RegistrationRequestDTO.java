package cm.yowyob.bus_station_backend.application.dto.registration;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegistrationRequestDTO {
    @NotBlank
    private String prenom;
    @NotBlank
    private String nom;
    @Email
    @NotBlank
    private String email;
    @NotBlank
    private String telNumber;
    @NotBlank
    private String nomGare;
    @NotBlank
    private String ville;
    @NotBlank
    private String adresse;
}
