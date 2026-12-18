package cm.yowyob.bus_station_backend.infrastructure.outbound.email;

import cm.yowyob.bus_station_backend.domain.model.RegistrationRequest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import cm.yowyob.bus_station_backend.infrastructure.config.email.EmailConfig;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final EmailConfig emailConfig;

    public Mono<Void> sendAdminRegistrationNotification(RegistrationRequest request, String adminEmail) {
        String approveUrl = emailConfig.getBackendUrl() + "/registration-requests/approve?token=" + request.getValidationToken();
        String rejectUrl = emailConfig.getBackendUrl() + "/registration-requests/reject?token=" + request.getValidationToken();

        String subject = "Nouvelle demande BSM - " + request.getNomGare() + " (" + request.getVille() + ")";
        String body = buildAdminEmailBody(request, approveUrl, rejectUrl);

        return sendEmail(adminEmail, subject, body);
    }

    public Mono<Void> sendBsmCredentials(RegistrationRequest request, String username, String tempPassword) {
        String subject = "Votre compte Bus Station Manager a été créé";
        String body = buildBsmCredentialsEmailBody(request.getPrenom(), username, tempPassword);
        return sendEmail(request.getEmail(), subject, body);
    }

    private Mono<Void> sendEmail(String to, String subject, String htmlBody) {
        return Mono.fromRunnable(() -> {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
                helper.setFrom(emailConfig.getFromEmail(), emailConfig.getFromName());
                helper.setTo(to);
                helper.setSubject(subject);
                helper.setText(htmlBody, true);
                ClassPathResource logo = new ClassPathResource("static/logo.png");
                if (logo.exists()) {
                    helper.addInline("logo", logo);
                }
                mailSender.send(message);
                log.info("Email envoyé à {}", to);
            } catch (Exception e) {
                log.error("Échec envoi email à {}: {}", to, e.getMessage());
                throw new RuntimeException("Échec envoi email", e);
            }
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }

    private String buildAdminEmailBody(RegistrationRequest r, String approveUrl, String rejectUrl) {
        return """
                <html><body style="font-family: Arial, sans-serif; color: #333;">
                <img src="cid:logo" alt="BusStation" style="height:40px;margin-bottom:16px;" /><br/>
                <h2>Nouvelle demande de création de compte BSM</h2>
                <p>Les informations du demandeur :</p>
                <table style="border-collapse: collapse;">
                  <tr><td style="padding:4px 12px 4px 0;"><strong>Nom</strong></td><td>%s %s</td></tr>
                  <tr><td style="padding:4px 12px 4px 0;"><strong>Email</strong></td><td>%s</td></tr>
                  <tr><td style="padding:4px 12px 4px 0;"><strong>Téléphone</strong></td><td>%s</td></tr>
                  <tr><td style="padding:4px 12px 4px 0;"><strong>Gare</strong></td><td>%s</td></tr>
                  <tr><td style="padding:4px 12px 4px 0;"><strong>Ville</strong></td><td>%s</td></tr>
                  <tr><td style="padding:4px 12px 4px 0;"><strong>Adresse</strong></td><td>%s</td></tr>
                </table>
                <br>
                <a href="%s" style="background:#28a745;color:#fff;padding:10px 20px;text-decoration:none;border-radius:4px;margin-right:12px;">
                  Approuver
                </a>
                <a href="%s" style="background:#dc3545;color:#fff;padding:10px 20px;text-decoration:none;border-radius:4px;">
                  Rejeter
                </a>
                <br><br>
                <small style="color:#888;">Ce lien expire dans 72 heures.</small>
                </body></html>
                """.formatted(r.getPrenom(), r.getNom(), r.getEmail(), r.getTelNumber(),
                r.getNomGare(), r.getVille(), r.getAdresse(), approveUrl, rejectUrl);
    }

    public Mono<Void> sendDepartureNotification(String to, String prenom,
            String agenceDepart, String vehiculeNom, String plaqueMatricule,
            LocalDateTime heureArrivee) {
        String subject = "Départ en cours – véhicule en route vers votre gare";
        String body = """
                <html><body style="font-family: Arial, sans-serif; color: #333;">
                <div style="max-width:520px;margin:40px auto;border:1px solid #e5e7eb;border-radius:8px;overflow:hidden;">
                  <div style="background:#2563EB;padding:24px 32px;">
                    <img src="cid:logo" alt="BusStation" style="height:40px;" />
                  </div>
                  <div style="padding:32px;">
                    <p>Bonjour %s,</p>
                    <p>Un véhicule est en route depuis <strong>%s</strong> vers votre agence.</p>
                    <table style="border-collapse:collapse;width:100%%;">
                      <tr><td style="padding:6px 12px 6px 0;color:#6b7280;">Véhicule</td><td style="padding:6px 0;font-weight:bold;">%s</td></tr>
                      <tr><td style="padding:6px 12px 6px 0;color:#6b7280;">Immatriculation</td><td style="padding:6px 0;font-weight:bold;">%s</td></tr>
                      <tr><td style="padding:6px 12px 6px 0;color:#6b7280;">Heure d'arrivée prévue</td><td style="padding:6px 0;font-weight:bold;">%s</td></tr>
                    </table>
                    <p style="color:#888;font-size:13px;margin-top:24px;">L'équipe BusStation</p>
                  </div>
                </div>
                </body></html>
                """.formatted(
                prenom,
                agenceDepart,
                vehiculeNom != null ? vehiculeNom : "—",
                plaqueMatricule != null ? plaqueMatricule : "—",
                heureArrivee != null ? heureArrivee.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) : "—"
        );
        return sendEmail(to, subject, body);
    }

    public Mono<Void> sendRejectionNotification(RegistrationRequest request) {
        String subject = "Votre demande de compte BSM a été refusée";
        String body = buildRejectionEmailBody(request.getPrenom(), request.getNomGare());
        return sendEmail(request.getEmail(), subject, body);
    }

    private String buildRejectionEmailBody(String prenom, String nomGare) {
        return """
                <html><body style="font-family: Arial, sans-serif; color: #333;">
                <div style="max-width:520px;margin:40px auto;border:1px solid #e5e7eb;border-radius:8px;overflow:hidden;">
                  <div style="background:#2563EB;padding:24px 32px;">
                    <img src="cid:logo" alt="BusStation" style="height:40px;" />
                  </div>
                  <div style="padding:32px;">
                    <p>Bonjour %s,</p>
                    <p>Nous avons bien examiné votre demande de création de compte Bus Station Manager pour la gare <strong>%s</strong>.</p>
                    <p>Après étude, nous ne sommes malheureusement pas en mesure de donner suite à votre demande pour le moment.</p>
                    <p>Si vous pensez qu'il s'agit d'une erreur ou souhaitez plus d'informations, vous pouvez nous contacter en répondant à cet email.</p>
                    <br>
                    <p style="color:#888;font-size:13px;">L'équipe BusStation</p>
                  </div>
                </div>
                </body></html>
                """.formatted(prenom, nomGare);
    }

    private String buildBsmCredentialsEmailBody(String prenom, String username, String tempPassword) {
        return """
                <html><body style="font-family: Arial, sans-serif; color: #333;">
                <img src="cid:logo" alt="BusStation" style="height:40px;margin-bottom:16px;" /><br/>
                <h2>Bienvenue sur BusStation !</h2>
                <p>Bonjour %s,</p>
                <p>Votre demande de compte Bus Station Manager a été approuvée. Voici vos identifiants :</p>
                <table style="border-collapse: collapse;">
                  <tr><td style="padding:4px 12px 4px 0;"><strong>Nom d'utilisateur</strong></td><td>%s</td></tr>
                  <tr><td style="padding:4px 12px 4px 0;"><strong>Mot de passe temporaire</strong></td><td>%s</td></tr>
                </table>
                <br>
                <p style="color:#888;font-size:13px;">Veuillez changer votre mot de passe après votre première connexion.</p>
                </body></html>
                """.formatted(prenom, username, tempPassword);
    }
}
