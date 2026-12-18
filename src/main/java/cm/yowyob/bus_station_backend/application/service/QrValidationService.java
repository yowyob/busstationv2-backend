package cm.yowyob.bus_station_backend.application.service;

import cm.yowyob.bus_station_backend.application.dto.reservation.QrValidationRequestDTO;
import cm.yowyob.bus_station_backend.application.dto.reservation.QrValidationResponseDTO;
import cm.yowyob.bus_station_backend.application.port.out.AgencePersistencePort;
import cm.yowyob.bus_station_backend.application.port.out.ReservationPersistencePort;
import cm.yowyob.bus_station_backend.application.port.out.VoyagePersistencePort;
import cm.yowyob.bus_station_backend.domain.enums.StatutReservation;
import cm.yowyob.bus_station_backend.domain.exception.ResourceNotFoundException;
import cm.yowyob.bus_station_backend.domain.model.Passager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class QrValidationService {

    private final ReservationPersistencePort reservationPersistencePort;
    private final AgencePersistencePort agencePersistencePort;
    private final VoyagePersistencePort voyagePersistencePort;
    private final PasswordEncoder passwordEncoder;

    public Mono<QrValidationResponseDTO> valider(QrValidationRequestDTO dto) {
        return reservationPersistencePort.findByQrToken(dto.getQrToken())
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("QR code invalide ou inconnu")))
                .flatMap(reservation -> {
                    if (reservation.getStatutReservation() == StatutReservation.VALIDER) {
                        return Mono.error(new IllegalStateException("Ce billet a déjà été utilisé"));
                    }
                    if (reservation.getStatutReservation() != StatutReservation.CONFIRMER) {
                        return Mono.error(new IllegalStateException("Ce billet n'est pas encore payé"));
                    }

                    return agencePersistencePort.findByVoyageId(reservation.getIdVoyage())
                            .switchIfEmpty(Mono.error(new ResourceNotFoundException("Agence introuvable pour ce voyage")))
                            .flatMap(agence -> {
                                if (agence.getCodeSecret() == null) {
                                    return Mono.error(new IllegalStateException("Cette agence n'a pas configuré son code secret"));
                                }
                                if (!passwordEncoder.matches(dto.getCodeSecret(), agence.getCodeSecret())) {
                                    return Mono.error(new IllegalStateException("Code secret incorrect"));
                                }

                                reservation.setStatutReservation(StatutReservation.VALIDER);
                                return reservationPersistencePort.save(reservation)
                                        .flatMap(saved ->
                                            Mono.zip(
                                                voyagePersistencePort.findById(saved.getIdVoyage())
                                                    .defaultIfEmpty(cm.yowyob.bus_station_backend.domain.model.Voyage.builder().build()),
                                                reservationPersistencePort.findPassagersByReservationId(saved.getIdReservation())
                                                    .collectList()
                                            ).map(tuple -> {
                                                var voyage = tuple.getT1();
                                                List<Passager> passagers = tuple.getT2();

                                                List<QrValidationResponseDTO.PassagerInfo> passagerInfos = passagers.stream()
                                                        .map(p -> QrValidationResponseDTO.PassagerInfo.builder()
                                                                .nom(p.getNom())
                                                                .place(p.getPlaceChoisis())
                                                                .nbrBagage(p.getNbrBaggage())
                                                                .build())
                                                        .toList();

                                                return QrValidationResponseDTO.builder()
                                                        .idReservation(saved.getIdReservation())
                                                        .nbrPassager(saved.getNbrPassager())
                                                        .message("Billet validé avec succès")
                                                        .lieuDepart(voyage.getLieuDepart())
                                                        .lieuArrive(voyage.getLieuArrive())
                                                        .dateDepartPrev(voyage.getDateDepartPrev())
                                                        .passagers(passagerInfos)
                                                        .build();
                                            })
                                        );
                            });
                });
    }
}
