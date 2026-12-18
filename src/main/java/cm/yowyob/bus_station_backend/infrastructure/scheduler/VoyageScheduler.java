package cm.yowyob.bus_station_backend.infrastructure.scheduler;

import cm.yowyob.bus_station_backend.application.port.out.AgencePersistencePort;
import cm.yowyob.bus_station_backend.application.port.out.UserPersistencePort;
import cm.yowyob.bus_station_backend.application.port.out.VoyagePersistencePort;
import cm.yowyob.bus_station_backend.domain.enums.StatutChauffeur;
import cm.yowyob.bus_station_backend.domain.enums.StatutVehicule;
import cm.yowyob.bus_station_backend.domain.enums.StatutVoyage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class VoyageScheduler {

    private final VoyagePersistencePort voyagePersistencePort;
    private final AgencePersistencePort agencePersistencePort;
    private final UserPersistencePort userPersistencePort;

    @Scheduled(fixedDelay = 60000)
    public void demarrerVoyagesPrevus() {
        LocalDateTime now = LocalDateTime.now();
        voyagePersistencePort.findVoyagesPubliesADemarrer(now)
                .flatMap(voyage -> {
                    voyage.setStatusVoyage(StatutVoyage.EN_COURS);
                    return voyagePersistencePort.save(voyage)
                            .then(mettreRessourcesEnService(voyage.getIdVoyage()))
                            .onErrorResume(e -> {
                                log.error("Erreur lors du démarrage du voyage {}: {}", voyage.getIdVoyage(), e.getMessage());
                                return Mono.empty();
                            });
                })
                .subscribe(
                        v -> log.debug("Voyage démarré automatiquement: {}", v),
                        e -> log.error("Erreur scheduler démarrage voyages: {}", e.getMessage())
                );
    }

    @Scheduled(fixedDelay = 60000)
    public void terminerVoyagesExpires() {
        LocalDateTime now = LocalDateTime.now();
        voyagePersistencePort.findVoyagesEnCoursATerminer(now)
                .flatMap(voyage -> {
                    voyage.setStatusVoyage(StatutVoyage.TERMINE);
                    return voyagePersistencePort.save(voyage)
                            .then(libererRessources(voyage.getIdVoyage(), voyage.getPointArrivee()))
                            .onErrorResume(e -> {
                                log.error("Erreur lors de la terminaison du voyage {}: {}", voyage.getIdVoyage(), e.getMessage());
                                return Mono.empty();
                            });
                })
                .subscribe(
                        v -> log.debug("Voyage terminé automatiquement: {}", v),
                        e -> log.error("Erreur scheduler voyages: {}", e.getMessage())
                );
    }

    private Mono<Void> mettreRessourcesEnService(java.util.UUID voyageId) {
        return voyagePersistencePort.findLigneVoyageByVoyageId(voyageId)
                .flatMap(ligne -> {
                    Mono<Void> updateVehicule = agencePersistencePort.findVehiculeById(ligne.getIdVehicule())
                            .flatMap(vehicule -> {
                                vehicule.setStatut(StatutVehicule.EN_SERVICE);
                                return agencePersistencePort.saveVehicule(vehicule);
                            })
                            .then();

                    Mono<Void> updateChauffeur = userPersistencePort.findChauffeurById(ligne.getIdChauffeur())
                            .flatMap(chauffeur -> {
                                chauffeur.setStatusChauffeur(StatutChauffeur.OCCUPE);
                                return userPersistencePort.saveChauffeur(chauffeur);
                            })
                            .then();

                    return Mono.when(updateVehicule, updateChauffeur);
                })
                .onErrorResume(e -> {
                    log.warn("Impossible de mettre en service les ressources du voyage {}: {}", voyageId, e.getMessage());
                    return Mono.empty();
                });
    }

    private Mono<Void> libererRessources(java.util.UUID voyageId, String pointArrivee) {
        return voyagePersistencePort.findLigneVoyageByVoyageId(voyageId)
                .flatMap(ligne -> {
                    Mono<Void> updateVehicule = agencePersistencePort.findVehiculeById(ligne.getIdVehicule())
                            .flatMap(vehicule -> {
                                vehicule.setStatut(StatutVehicule.DISPONIBLE);
                                if (pointArrivee != null && pointArrivee.contains("-")) {
                                    String agenceNom = pointArrivee.substring(pointArrivee.lastIndexOf('-') + 1).trim();
                                    return agencePersistencePort.findByLongName(agenceNom)
                                            .flatMap(agence -> {
                                                vehicule.setIdAgenceVoyage(agence.getAgencyId());
                                                return agencePersistencePort.saveVehicule(vehicule);
                                            })
                                            .switchIfEmpty(agencePersistencePort.saveVehicule(vehicule));
                                }
                                return agencePersistencePort.saveVehicule(vehicule);
                            })
                            .then();

                    Mono<Void> updateChauffeur = userPersistencePort.findChauffeurById(ligne.getIdChauffeur())
                            .flatMap(chauffeur -> {
                                chauffeur.setStatusChauffeur(StatutChauffeur.LIBRE);
                                if (pointArrivee != null && pointArrivee.contains("-")) {
                                    String agenceNom = pointArrivee.substring(pointArrivee.lastIndexOf('-') + 1).trim();
                                    return agencePersistencePort.findByLongName(agenceNom)
                                            .flatMap(agence -> {
                                                chauffeur.setAgenceVoyageId(agence.getAgencyId());
                                                return userPersistencePort.saveChauffeur(chauffeur);
                                            })
                                            .switchIfEmpty(userPersistencePort.saveChauffeur(chauffeur));
                                }
                                return userPersistencePort.saveChauffeur(chauffeur);
                            })
                            .then();

                    return Mono.when(updateVehicule, updateChauffeur);
                })
                .onErrorResume(e -> {
                    log.warn("Impossible de libérer les ressources du voyage {}: {}", voyageId, e.getMessage());
                    return Mono.empty();
                });
    }
}
