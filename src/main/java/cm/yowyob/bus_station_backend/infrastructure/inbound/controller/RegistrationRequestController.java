package cm.yowyob.bus_station_backend.infrastructure.inbound.controller;

import cm.yowyob.bus_station_backend.application.dto.registration.RegistrationRequestDTO;
import cm.yowyob.bus_station_backend.application.dto.registration.RegistrationRequestResponseDTO;
import cm.yowyob.bus_station_backend.application.port.in.RegistrationRequestUseCase;
import cm.yowyob.bus_station_backend.domain.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/registration-requests")
@RequiredArgsConstructor
@Tag(name = "Demandes d'inscription BSM", description = "Soumission et validation des demandes de création de compte BSM")
public class RegistrationRequestController {

    private final RegistrationRequestUseCase registrationRequestUseCase;

    @PostMapping
    @Operation(summary = "Soumettre une demande de création de compte BSM")
    public Mono<ResponseEntity<RegistrationRequestResponseDTO>> submit(
            @RequestBody @Valid RegistrationRequestDTO dto) {
        return registrationRequestUseCase.submit(dto)
                .map(resp -> ResponseEntity.status(HttpStatus.CREATED).body(resp));
    }

    @GetMapping(value = "/approve", produces = MediaType.TEXT_HTML_VALUE)
    @Operation(summary = "Approuver une demande BSM (lien email admin)")
    public Mono<ResponseEntity<String>> approve(@RequestParam String token) {
        return registrationRequestUseCase.approve(token)
                .map(message -> ResponseEntity.ok()
                        .contentType(MediaType.TEXT_HTML)
                        .body(buildSuccessPage("Demande approuvée", message,
                                "#2563EB",
                                "<svg xmlns='http://www.w3.org/2000/svg' width='64' height='64' viewBox='0 0 24 24' fill='none' stroke='white' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'><path d='M22 11.08V12a10 10 0 1 1-5.93-9.14'/><polyline points='22 4 12 14.01 9 11.01'/></svg>")))
                .onErrorResume(ResourceNotFoundException.class, e ->
                        Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .contentType(MediaType.TEXT_HTML)
                                .body(buildErrorPage("Demande introuvable", e.getMessage()))))
                .onErrorResume(e ->
                        Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .contentType(MediaType.TEXT_HTML)
                                .body(buildErrorPage("Action impossible", e.getMessage()))));
    }

    @GetMapping(value = "/reject", produces = MediaType.TEXT_HTML_VALUE)
    @Operation(summary = "Rejeter une demande BSM (lien email admin)")
    public Mono<ResponseEntity<String>> reject(@RequestParam String token) {
        return registrationRequestUseCase.reject(token)
                .map(message -> ResponseEntity.ok()
                        .contentType(MediaType.TEXT_HTML)
                        .body(buildSuccessPage("Demande rejetée", message,
                                "#6b7280",
                                "<svg xmlns='http://www.w3.org/2000/svg' width='64' height='64' viewBox='0 0 24 24' fill='none' stroke='white' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'><circle cx='12' cy='12' r='10'/><line x1='15' y1='9' x2='9' y2='15'/><line x1='9' y1='9' x2='15' y2='15'/></svg>")))
                .onErrorResume(ResourceNotFoundException.class, e ->
                        Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .contentType(MediaType.TEXT_HTML)
                                .body(buildErrorPage("Demande introuvable", e.getMessage()))))
                .onErrorResume(e ->
                        Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                .contentType(MediaType.TEXT_HTML)
                                .body(buildErrorPage("Action impossible", e.getMessage()))));
    }

    private String buildSuccessPage(String title, String message, String color, String icon) {
        return """
                <!DOCTYPE html>
                <html lang="fr">
                <head>
                  <meta charset="UTF-8"/>
                  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
                  <title>%s</title>
                  <style>
                    * { margin: 0; padding: 0; box-sizing: border-box; }
                    body {
                      font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
                      background: #f1f5f9;
                      min-height: 100vh;
                      display: flex;
                      align-items: center;
                      justify-content: center;
                    }
                    .card {
                      background: white;
                      border-radius: 20px;
                      padding: 48px 40px;
                      max-width: 480px;
                      width: 90%%;
                      text-align: center;
                      box-shadow: 0 10px 40px rgba(0,0,0,0.08);
                    }
                    .icon-circle {
                      width: 96px;
                      height: 96px;
                      border-radius: 50%%;
                      background: %s;
                      display: flex;
                      align-items: center;
                      justify-content: center;
                      margin: 0 auto 28px;
                    }
                    h1 {
                      font-size: 24px;
                      font-weight: 700;
                      color: #1e293b;
                      margin-bottom: 12px;
                    }
                    p {
                      font-size: 15px;
                      color: #64748b;
                      line-height: 1.6;
                    }
                    .badge {
                      display: inline-block;
                      margin-top: 24px;
                      padding: 6px 16px;
                      border-radius: 99px;
                      background: %s22;
                      color: %s;
                      font-size: 13px;
                      font-weight: 600;
                    }
                    .brand {
                      margin-top: 36px;
                      font-size: 12px;
                      color: #cbd5e1;
                      letter-spacing: 0.05em;
                      text-transform: uppercase;
                    }
                  </style>
                </head>
                <body>
                  <div class="card">
                    <div class="icon-circle">%s</div>
                    <h1>%s</h1>
                    <p>%s</p>
                    <span class="badge">BusStation BSM</span>
                    <div class="brand">Bus Station Platform</div>
                  </div>
                </body>
                </html>
                """.formatted(title, color, color, color, icon, title, message);
    }

    private String buildErrorPage(String title, String message) {
        return buildSuccessPage(title, message,
                "#ef4444",
                "<svg xmlns='http://www.w3.org/2000/svg' width='64' height='64' viewBox='0 0 24 24' fill='none' stroke='white' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'><circle cx='12' cy='12' r='10'/><line x1='12' y1='8' x2='12' y2='12'/><line x1='12' y1='16' x2='12.01' y2='16'/></svg>");
    }
}
