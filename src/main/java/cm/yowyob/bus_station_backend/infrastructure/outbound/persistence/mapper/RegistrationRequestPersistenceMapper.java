package cm.yowyob.bus_station_backend.infrastructure.outbound.persistence.mapper;

import cm.yowyob.bus_station_backend.domain.model.RegistrationRequest;
import cm.yowyob.bus_station_backend.infrastructure.outbound.persistence.entity.RegistrationRequestEntity;
import org.springframework.stereotype.Component;

@Component
public class RegistrationRequestPersistenceMapper {

    public RegistrationRequest toDomain(RegistrationRequestEntity entity) {
        return RegistrationRequest.builder()
                .id(entity.getId())
                .prenom(entity.getPrenom())
                .nom(entity.getNom())
                .email(entity.getEmail())
                .telNumber(entity.getTelNumber())
                .nomGare(entity.getNomGare())
                .ville(entity.getVille())
                .adresse(entity.getAdresse())
                .status(entity.getStatus())
                .validationToken(entity.getValidationToken())
                .tokenExpiresAt(entity.getTokenExpiresAt())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public RegistrationRequestEntity toEntity(RegistrationRequest domain) {
        return RegistrationRequestEntity.builder()
                .id(domain.getId())
                .prenom(domain.getPrenom())
                .nom(domain.getNom())
                .email(domain.getEmail())
                .telNumber(domain.getTelNumber())
                .nomGare(domain.getNomGare())
                .ville(domain.getVille())
                .adresse(domain.getAdresse())
                .status(domain.getStatus())
                .validationToken(domain.getValidationToken())
                .tokenExpiresAt(domain.getTokenExpiresAt())
                .createdAt(domain.getCreatedAt())
                .build();
    }
}
