package cm.yowyob.bus_station_backend.application.service;

import cm.yowyob.bus_station_backend.application.dto.registration.RegistrationRequestDTO;
import cm.yowyob.bus_station_backend.application.dto.registration.RegistrationRequestResponseDTO;
import cm.yowyob.bus_station_backend.application.port.in.RegistrationRequestUseCase;
import cm.yowyob.bus_station_backend.application.port.out.GareRoutierePersistencePort;
import cm.yowyob.bus_station_backend.application.port.out.RegistrationRequestPersistencePort;
import cm.yowyob.bus_station_backend.application.port.out.UserPersistencePort;
import cm.yowyob.bus_station_backend.infrastructure.config.email.EmailConfig;
import cm.yowyob.bus_station_backend.domain.enums.RegistrationStatus;
import cm.yowyob.bus_station_backend.domain.enums.RoleType;
import cm.yowyob.bus_station_backend.domain.exception.ResourceNotFoundException;
import cm.yowyob.bus_station_backend.domain.model.GareRoutiere;
import cm.yowyob.bus_station_backend.domain.model.RegistrationRequest;
import cm.yowyob.bus_station_backend.domain.model.User;
import cm.yowyob.bus_station_backend.infrastructure.outbound.email.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class RegistrationRequestService implements RegistrationRequestUseCase {

    private final RegistrationRequestPersistencePort registrationRequestPersistencePort;
    private final UserPersistencePort userPersistencePort;
    private final GareRoutierePersistencePort gareRoutierePersistencePort;
    private final EmailService emailService;
    private final EmailConfig emailConfig;
    private final PasswordEncoder passwordEncoder;
    private final TransactionalOperator rxtx;

    @Override
    public Mono<RegistrationRequestResponseDTO> submit(RegistrationRequestDTO dto) {
        RegistrationRequest request = RegistrationRequest.builder()
                .prenom(dto.getPrenom())
                .nom(dto.getNom())
                .email(dto.getEmail())
                .telNumber(dto.getTelNumber())
                .nomGare(dto.getNomGare())
                .ville(dto.getVille())
                .adresse(dto.getAdresse())
                .status(RegistrationStatus.PENDING)
                .validationToken(UUID.randomUUID().toString())
                .tokenExpiresAt(LocalDateTime.now().plusHours(72))
                .createdAt(LocalDateTime.now())
                .build();

        return registrationRequestPersistencePort.save(request)
                .flatMap(saved ->
                        emailService.sendAdminRegistrationNotification(saved, emailConfig.getAdminEmail())
                                .onErrorResume(e -> {
                                    log.error("Échec notification admin pour demande {}", saved.getId(), e);
                                    return Mono.empty();
                                })
                                .thenReturn(saved)
                )
                .map(this::toResponseDTO);
    }

    @Override
    public Mono<String> approve(String token) {
        return registrationRequestPersistencePort.findByToken(token)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Demande introuvable ou token invalide")))
                .flatMap(request -> {
                    if (request.getStatus() != RegistrationStatus.PENDING) {
                        return Mono.error(new IllegalStateException("Cette demande a déjà été traitée"));
                    }
                    if (request.getTokenExpiresAt().isBefore(LocalDateTime.now())) {
                        return Mono.error(new IllegalStateException("Ce lien d'approbation a expiré"));
                    }

                    String username = generateUsername(request.getPrenom(), request.getNom());
                    String tempPassword = "BSM_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

                    User bsmUser = User.builder()
                            .nom(request.getNom())
                            .prenom(request.getPrenom())
                            .email(request.getEmail())
                            .username(username)
                            .password(passwordEncoder.encode(tempPassword))
                            .telNumber(request.getTelNumber())
                            .roles(List.of(RoleType.BUS_STATION_MANAGER))
                            .build();

                    return userPersistencePort.save(bsmUser)
                            .flatMap(savedUser -> {
                                GareRoutiere gare = GareRoutiere.builder()
                                        .nomGareRoutiere(request.getNomGare())
                                        .ville(request.getVille())
                                        .adresse(request.getAdresse())
                                        .managerId(savedUser.getUserId())
                                        .build();

                                return gareRoutierePersistencePort.saveGareRoutiere(gare)
                                        .then(updateStatus(request, RegistrationStatus.APPROVED))
                                        .then(emailService.sendBsmCredentials(request, username, tempPassword)
                                                .onErrorResume(e -> {
                                                    log.error("Échec envoi identifiants BSM à {}", request.getEmail(), e);
                                                    return Mono.empty();
                                                }))
                                        .thenReturn("Compte BSM créé avec succès. Les identifiants ont été envoyés à " + request.getEmail());
                            })
                            .as(rxtx::transactional);
                });
    }

    @Override
    public Mono<String> reject(String token) {
        return registrationRequestPersistencePort.findByToken(token)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Demande introuvable ou token invalide")))
                .flatMap(request -> {
                    if (request.getStatus() != RegistrationStatus.PENDING) {
                        return Mono.error(new IllegalStateException("Cette demande a déjà été traitée"));
                    }
                    return updateStatus(request, RegistrationStatus.REJECTED)
                            .then(emailService.sendRejectionNotification(request)
                                    .onErrorResume(e -> {
                                        log.error("Échec notification rejet à {}", request.getEmail(), e);
                                        return Mono.empty();
                                    }))
                            .thenReturn("Demande rejetée.");
                });
    }

    private Mono<RegistrationRequest> updateStatus(RegistrationRequest request, RegistrationStatus status) {
        request.setStatus(status);
        return registrationRequestPersistencePort.save(request);
    }

    private String generateUsername(String prenom, String nom) {
        String base = (prenom + "." + nom).toLowerCase()
                .replaceAll("\\s+", "")
                .replaceAll("[^a-z0-9.]", "");
        return base + "." + UUID.randomUUID().toString().substring(0, 4);
    }

    private RegistrationRequestResponseDTO toResponseDTO(RegistrationRequest r) {
        return RegistrationRequestResponseDTO.builder()
                .id(r.getId())
                .prenom(r.getPrenom())
                .nom(r.getNom())
                .email(r.getEmail())
                .nomGare(r.getNomGare())
                .ville(r.getVille())
                .status(r.getStatus())
                .createdAt(r.getCreatedAt())
                .build();
    }
}
