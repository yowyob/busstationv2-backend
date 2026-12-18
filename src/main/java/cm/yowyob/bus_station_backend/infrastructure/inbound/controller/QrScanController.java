package cm.yowyob.bus_station_backend.infrastructure.inbound.controller;

import cm.yowyob.bus_station_backend.application.dto.reservation.QrValidationRequestDTO;
import cm.yowyob.bus_station_backend.application.dto.reservation.QrValidationResponseDTO;
import cm.yowyob.bus_station_backend.application.service.QrValidationService;
import cm.yowyob.bus_station_backend.domain.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/reservation/scan")
@RequiredArgsConstructor
public class QrScanController {

    private final QrValidationService qrValidationService;

    @GetMapping(produces = MediaType.TEXT_HTML_VALUE)
    public Mono<ResponseEntity<String>> scanPage(@RequestParam String token) {
        return Mono.just(ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(buildScanPage(token)));
    }

    @PostMapping(produces = MediaType.TEXT_HTML_VALUE)
    public Mono<ResponseEntity<String>> validate(
            @RequestParam String token,
            org.springframework.web.server.ServerWebExchange exchange) {

        return exchange.getFormData()
                .flatMap(formData -> {
                    String codeSecret = formData.getFirst("codeSecret");
                    if (codeSecret == null || codeSecret.isBlank()) {
                        return Mono.just(ResponseEntity.status(400)
                                .contentType(MediaType.TEXT_HTML)
                                .body(buildErrorPage("Erreur de saisie", "Le code secret est requis")));
                    }

                    QrValidationRequestDTO dto = new QrValidationRequestDTO();
                    dto.setQrToken(token);
                    dto.setCodeSecret(codeSecret);

                    return qrValidationService.valider(dto)
                            .map(result -> ResponseEntity.ok()
                                    .contentType(MediaType.TEXT_HTML)
                                    .body(buildSuccessPage(result)))
                            .onErrorResume(ResourceNotFoundException.class, e ->
                                    Mono.just(ResponseEntity.status(404)
                                            .contentType(MediaType.TEXT_HTML)
                                            .body(buildErrorPage("Billet introuvable", e.getMessage()))))
                            .onErrorResume(e ->
                                    Mono.just(ResponseEntity.status(400)
                                            .contentType(MediaType.TEXT_HTML)
                                            .body(buildErrorPage("Validation échouée", e.getMessage()))));
                });
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SCAN PAGE
    // ─────────────────────────────────────────────────────────────────────────

    private String buildScanPage(String token) {
        String tokenPreview = token.length() > 8 ? token.substring(0, 8).toUpperCase() + "..." : token.toUpperCase();
        return """
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>BusStation — Validation</title>
  <style>
    *, *::before, *::after { margin: 0; padding: 0; box-sizing: border-box; }
    body {
      font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
      background: #0f172a;
      min-height: 100vh;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 24px 16px;
    }

    /* ── Brand ── */
    .brand {
      display: flex;
      align-items: center;
      gap: 10px;
      margin-bottom: 32px;
    }
    .brand-logo { height: 40px; width: auto; object-fit: contain; }
    .brand-name { font-size: 20px; font-weight: 800; color: #fff; letter-spacing: -0.5px; }
    .brand-tag { font-size: 12px; color: #64748b; font-weight: 500; margin-top: 1px; }

    /* ── Card ── */
    .card {
      background: #1e293b;
      border: 1px solid #334155;
      border-radius: 24px;
      padding: 36px 32px 40px;
      width: 100%%;
      max-width: 420px;
      box-shadow: 0 25px 60px rgba(0,0,0,0.5);
    }

    /* ── Ticket icon ── */
    .icon-wrap {
      width: 64px; height: 64px;
      background: linear-gradient(135deg, #1d4ed8, #3b82f6);
      border-radius: 18px;
      display: flex; align-items: center; justify-content: center;
      margin: 0 auto 24px;
      box-shadow: 0 8px 20px rgba(37,99,235,0.4);
    }

    .card-title {
      text-align: center;
      font-size: 22px;
      font-weight: 800;
      color: #f1f5f9;
      letter-spacing: -0.5px;
      margin-bottom: 8px;
    }
    .card-sub {
      text-align: center;
      font-size: 14px;
      color: #64748b;
      line-height: 1.6;
      margin-bottom: 32px;
    }

    /* ── Form ── */
    .field-label {
      font-size: 12px;
      font-weight: 700;
      color: #94a3b8;
      letter-spacing: 0.08em;
      text-transform: uppercase;
      margin-bottom: 10px;
      display: block;
    }
    .input-wrap {
      position: relative;
      margin-bottom: 8px;
    }
    input[type="password"] {
      width: 100%%;
      padding: 16px 20px;
      background: #0f172a;
      border: 1.5px solid #334155;
      border-radius: 14px;
      font-size: 18px;
      color: #f1f5f9;
      outline: none;
      transition: border-color 0.2s, box-shadow 0.2s;
    }
    input[type="password"]:focus {
      border-color: #2563EB;
      box-shadow: 0 0 0 3px rgba(37,99,235,0.25);
    }
    .hint {
      font-size: 12px;
      color: #475569;
      text-align: center;
      margin-bottom: 28px;
    }

    /* ── Button ── */
    button[type="submit"] {
      width: 100%%;
      padding: 16px;
      background: linear-gradient(135deg, #1d4ed8, #2563EB);
      color: #fff;
      border: none;
      border-radius: 14px;
      font-size: 16px;
      font-weight: 700;
      cursor: pointer;
      transition: opacity 0.2s, transform 0.1s;
      display: flex; align-items: center; justify-content: center; gap: 10px;
      letter-spacing: 0.01em;
    }
    button[type="submit"]:hover { opacity: 0.92; }
    button[type="submit"]:active { transform: scale(0.98); }
    button[type="submit"].loading { opacity: 0.7; pointer-events: none; }

    /* ── Divider ── */
    .sep {
      display: flex; align-items: center; gap: 12px;
      margin: 28px 0 20px;
    }
    .sep-line { flex: 1; height: 1px; background: #1e3a5f30; border-top: 1px solid #334155; }
    .sep-text { font-size: 11px; color: #475569; font-weight: 600; text-transform: uppercase; letter-spacing: 0.08em; }

    /* ── Token pill ── */
    .token-pill {
      display: flex; align-items: center; justify-content: center; gap: 8px;
      background: #0f172a;
      border: 1px solid #1e3a5f;
      border-radius: 99px;
      padding: 8px 16px;
    }
    .token-dot { width: 6px; height: 6px; background: #2563EB; border-radius: 50%%; }
    .token-text { font-size: 12px; color: #475569; font-family: 'Courier New', monospace; letter-spacing: 0.05em; }
  </style>
</head>
<body>
  <div class="brand">
    <img src="/logo.png" class="brand-logo" alt="BusStation"/>
  </div>

  <div class="card">
    <div class="card-title">Valider l'embarquement</div>
    <div class="card-sub">Saisissez le code secret de l'agence pour autoriser l'accès à bord</div>

    <form method="POST" action="/reservation/scan?token=%s" onsubmit="this.querySelector('button').classList.add('loading'); this.querySelector('button span').textContent='Vérification...'">

      <label class="field-label" for="code">Code secret agence</label>
      <div class="input-wrap">
        <input type="password" id="code" name="codeSecret" maxlength="20" autofocus autocomplete="off" required/>
      </div>
      <div class="hint">Code confidentiel, ne pas divulguer</div>

      <button type="submit">
        <span>Valider l'embarquement</span>
      </button>
    </form>
  </div>
</body>
</html>
""".formatted(token);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // SUCCESS PAGE
    // ─────────────────────────────────────────────────────────────────────────

    private String buildSuccessPage(QrValidationResponseDTO result) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy · HH:mm");
        String dateStr = result.getDateDepartPrev() != null ? result.getDateDepartPrev().format(fmt) : "—";
        String lieuDepart = result.getLieuDepart() != null ? result.getLieuDepart() : "—";
        String lieuArrive = result.getLieuArrive() != null ? result.getLieuArrive() : "—";
        String ref = result.getIdReservation() != null
                ? result.getIdReservation().toString().substring(0, 8).toUpperCase()
                : "—";

        StringBuilder passagersHtml = new StringBuilder();
        if (result.getPassagers() != null) {
            for (var p : result.getPassagers()) {
                passagersHtml.append("""
                    <div class="pax-card">
                      <div class="pax-avatar">%s</div>
                      <div class="pax-info">
                        <div class="pax-name">%s</div>
                        <div class="pax-badges">
                          <span class="badge blue">Siège %d</span>
                          <span class="badge gray">%d bagage%s</span>
                        </div>
                      </div>
                    </div>
                """.formatted(
                        p.getNom().substring(0, 1).toUpperCase(),
                        p.getNom(),
                        p.getPlace(),
                        p.getNbrBagage(),
                        p.getNbrBagage() > 1 ? "s" : ""
                ));
            }
        }

        return """
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>BusStation — Embarquement autorisé</title>
  <style>
    *, *::before, *::after { margin: 0; padding: 0; box-sizing: border-box; }
    body {
      font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
      background: #0f172a;
      min-height: 100vh;
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 24px 16px 48px;
    }

    /* ── Brand ── */
    .brand {
      display: flex; align-items: center; gap: 10px;
      margin-bottom: 24px; align-self: flex-start;
      max-width: 440px; width: 100%%; margin-left: auto; margin-right: auto;
    }
    .brand-logo { height: 36px; width: auto; object-fit: contain; }
    .brand-name { font-size: 17px; font-weight: 800; color: #fff; letter-spacing: -0.3px; }

    /* ── Success banner ── */
    .success-banner {
      width: 100%%; max-width: 440px;
      background: linear-gradient(135deg, #166534, #15803d);
      border-radius: 20px;
      padding: 24px;
      display: flex; align-items: center; gap: 18px;
      margin-bottom: 16px;
      box-shadow: 0 12px 32px rgba(21,128,61,0.35);
    }
    .check-ring {
      width: 60px; height: 60px; flex-shrink: 0;
      background: rgba(255,255,255,0.15);
      border-radius: 50%%;
      display: flex; align-items: center; justify-content: center;
      border: 2px solid rgba(255,255,255,0.25);
    }
    .banner-title { font-size: 19px; font-weight: 800; color: #fff; letter-spacing: -0.3px; }
    .banner-sub { font-size: 13px; color: rgba(255,255,255,0.75); margin-top: 4px; }

    /* ── Card ── */
    .card {
      background: #1e293b;
      border: 1px solid #334155;
      border-radius: 20px;
      width: 100%%; max-width: 440px;
      overflow: hidden;
      box-shadow: 0 20px 50px rgba(0,0,0,0.4);
      margin-bottom: 12px;
    }

    /* ── Route block ── */
    .route-block {
      padding: 24px;
      background: linear-gradient(135deg, #1e3a5f, #1e293b);
      border-bottom: 1px solid #334155;
    }
    .route-row {
      display: flex; align-items: center; gap: 12px;
    }
    .route-city { font-size: 20px; font-weight: 800; color: #f1f5f9; }
    .route-sub { font-size: 12px; color: #64748b; margin-top: 3px; }
    .route-arrow {
      flex: 1; display: flex; align-items: center; justify-content: center; gap: 6px;
    }
    .route-line { flex: 1; height: 1px; border-top: 1.5px dashed #334155; }
    .route-bus {
      width: 32px; height: 32px;
      background: #1d4ed8; border-radius: 8px;
      display: flex; align-items: center; justify-content: center;
    }
    .route-date {
      display: flex; align-items: center; gap: 6px;
      margin-top: 16px;
      font-size: 13px; color: #64748b;
    }

    /* ── Section ── */
    .section { padding: 20px 24px; border-bottom: 1px solid #1e3a5f30; }
    .section:last-child { border-bottom: none; }
    .section-label {
      font-size: 11px; font-weight: 700; color: #475569;
      text-transform: uppercase; letter-spacing: 0.1em;
      margin-bottom: 14px;
    }

    /* ── Passengers ── */
    .pax-card {
      display: flex; align-items: center; gap: 14px;
      padding: 12px 0;
      border-bottom: 1px solid #1e293b;
    }
    .pax-card:last-child { border-bottom: none; padding-bottom: 0; }
    .pax-card:first-child { padding-top: 0; }
    .pax-avatar {
      width: 40px; height: 40px; flex-shrink: 0;
      background: linear-gradient(135deg, #1d4ed8, #3b82f6);
      border-radius: 12px;
      font-size: 17px; font-weight: 800; color: #fff;
      display: flex; align-items: center; justify-content: center;
    }
    .pax-name { font-size: 15px; font-weight: 700; color: #f1f5f9; margin-bottom: 6px; }
    .pax-badges { display: flex; gap: 6px; flex-wrap: wrap; }
    .badge {
      font-size: 11px; font-weight: 700;
      padding: 3px 10px; border-radius: 99px;
    }
    .badge.blue { background: rgba(37,99,235,0.2); color: #60a5fa; }
    .badge.gray { background: #1e3a5f30; color: #64748b; }

    /* ── Ref row ── */
    .ref-row {
      display: flex; align-items: center; justify-content: space-between;
    }
    .ref-label { font-size: 13px; color: #475569; }
    .ref-value {
      font-family: 'Courier New', monospace;
      font-size: 13px; color: #64748b;
      background: #0f172a; padding: 4px 12px; border-radius: 6px;
    }

    /* ── Footer ── */
    .footer { font-size: 11px; color: #334155; text-align: center; letter-spacing: 0.08em; text-transform: uppercase; }
  </style>
</head>
<body>
  <div class="brand">
    <img src="/logo.png" class="brand-logo" alt="BusStation"/>
  </div>

  <div class="success-banner">
    <div class="check-ring">
      <svg width="30" height="30" viewBox="0 0 24 24" fill="none" stroke="white" stroke-width="3" stroke-linecap="round" stroke-linejoin="round">
        <path d="M20 6 9 17l-5-5"/>
      </svg>
    </div>
    <div>
      <div class="banner-title">Embarquement autorisé</div>
      <div class="banner-sub">%d passager%s · Billet validé avec succès</div>
    </div>
  </div>

  <div class="card">
    <div class="route-block">
      <div class="route-row">
        <div>
          <div class="route-city">%s</div>
          <div class="route-sub">Départ</div>
        </div>
        <div class="route-arrow">
          <div class="route-line"></div>
          <div class="route-bus">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <rect x="2" y="7" width="20" height="14" rx="2"/>
              <path d="M16 21V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16"/>
            </svg>
          </div>
          <div class="route-line"></div>
        </div>
        <div style="text-align:right">
          <div class="route-city">%s</div>
          <div class="route-sub">Arrivée</div>
        </div>
      </div>
      <div class="route-date">
        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="#64748b" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/>
        </svg>
        %s
      </div>
    </div>

    <div class="section">
      <div class="section-label">Passagers à bord</div>
      %s
    </div>

    <div class="section">
      <div class="ref-row">
        <span class="ref-label">Référence réservation</span>
        <span class="ref-value">%s</span>
      </div>
    </div>
  </div>

  <div class="footer">BusStation Platform · Contrôle embarquement</div>
</body>
</html>
""".formatted(
                result.getNbrPassager(),
                result.getNbrPassager() > 1 ? "s" : "",
                lieuDepart, lieuArrive, dateStr,
                passagersHtml.toString(),
                ref
        );
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ERROR PAGE
    // ─────────────────────────────────────────────────────────────────────────

    private String buildErrorPage(String title, String message) {
        return """
<!DOCTYPE html>
<html lang="fr">
<head>
  <meta charset="UTF-8"/>
  <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
  <title>BusStation — %s</title>
  <style>
    *, *::before, *::after { margin: 0; padding: 0; box-sizing: border-box; }
    body {
      font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
      background: #0f172a;
      min-height: 100vh;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 24px 16px;
    }

    .brand {
      display: flex; align-items: center; gap: 10px;
      margin-bottom: 32px;
    }
    .brand-logo { height: 40px; width: auto; object-fit: contain; }
    .brand-name { font-size: 20px; font-weight: 800; color: #fff; letter-spacing: -0.5px; }

    .card {
      background: #1e293b;
      border: 1px solid #334155;
      border-radius: 24px;
      padding: 44px 32px;
      width: 100%%; max-width: 420px;
      text-align: center;
      box-shadow: 0 25px 60px rgba(0,0,0,0.5);
    }

    .error-ring {
      width: 80px; height: 80px;
      background: rgba(239,68,68,0.15);
      border: 2px solid rgba(239,68,68,0.3);
      border-radius: 50%%;
      display: flex; align-items: center; justify-content: center;
      margin: 0 auto 24px;
    }

    .error-title {
      font-size: 22px; font-weight: 800;
      color: #f1f5f9; letter-spacing: -0.5px;
      margin-bottom: 10px;
    }
    .error-message {
      font-size: 14px; color: #64748b;
      line-height: 1.7;
      margin-bottom: 32px;
      background: #0f172a;
      border: 1px solid #1e3a5f;
      border-radius: 12px;
      padding: 14px 16px;
    }

    .btn-retry {
      display: inline-flex; align-items: center; gap: 8px;
      background: linear-gradient(135deg, #1d4ed8, #2563EB);
      color: #fff;
      text-decoration: none;
      padding: 15px 32px;
      border-radius: 14px;
      font-size: 15px; font-weight: 700;
      transition: opacity 0.2s;
    }
    .btn-retry:hover { opacity: 0.88; }

    .footer { margin-top: 28px; font-size: 11px; color: #334155; text-align: center; letter-spacing: 0.08em; text-transform: uppercase; }
  </style>
</head>
<body>
  <div class="brand">
    <img src="/logo.png" class="brand-logo" alt="BusStation"/>
  </div>

  <div class="card">
    <div class="error-ring">
      <svg width="36" height="36" viewBox="0 0 24 24" fill="none" stroke="#ef4444" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
        <circle cx="12" cy="12" r="10"/>
        <line x1="12" y1="8" x2="12" y2="12"/>
        <line x1="12" y1="16" x2="12.01" y2="16"/>
      </svg>
    </div>

    <div class="error-title">%s</div>
    <div class="error-message">%s</div>

    <a href="javascript:history.back()" class="btn-retry">Réessayer</a>
  </div>

  <div class="footer">BusStation Platform · Contrôle embarquement</div>
</body>
</html>
""".formatted(title, title, message);
    }
}
