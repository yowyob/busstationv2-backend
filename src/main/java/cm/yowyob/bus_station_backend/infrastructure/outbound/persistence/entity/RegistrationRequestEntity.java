package cm.yowyob.bus_station_backend.infrastructure.outbound.persistence.entity;

import cm.yowyob.bus_station_backend.domain.enums.RegistrationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Table("registration_requests")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationRequestEntity implements Persistable<UUID> {

    @Id
    private UUID id;
    private String prenom;
    private String nom;
    private String email;
    @Column("tel_number")
    private String telNumber;
    @Column("nom_gare")
    private String nomGare;
    private String ville;
    private String adresse;
    private RegistrationStatus status;
    @Column("validation_token")
    private String validationToken;
    @Column("token_expires_at")
    private LocalDateTime tokenExpiresAt;
    @Column("created_at")
    private LocalDateTime createdAt;

    @Transient
    private boolean isNew = false;

    @Override
    public UUID getId() { return id; }

    @Override
    public boolean isNew() { return isNew || id == null; }

    public void setAsNew() { this.isNew = true; }
}
