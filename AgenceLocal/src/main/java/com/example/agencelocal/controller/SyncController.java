package com.example.agencelocal.controller;

import com.example.agencelocal.dto.CentralEventDTO;
import com.example.agencelocal.service.CentralSyncService;
import com.example.agencelocal.service.CentralSyncService.SyncResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * SyncController — Gere sinkwonizasyon ak sistèm santral la.
 *
 * PULL (AgenceLocal tire depi santral):
 *   GET  /sync/central-events          — Tire tout evenman depi santral
 *
 * PUSH (Santral pouse bay AgenceLocal):
 *   POST   /sync/evenements            — Santral voye yon evenman
 *   DELETE /sync/evenements/{id}       — Santral efase yon evenman
 *   POST   /sync/evenements/batch      — Santral voye plizyè evenman
 *
 * PING:
 *   GET  /sync/status                  — Verifye koneksyon
 *
 * Sekirite: Header X-API-KEY obligatwa pou tout endpoint yo.
 */
@RestController
@RequestMapping("/sync")
public class SyncController {

    @Autowired
    private CentralSyncService centralSyncService;

    @Value("${central.api.key:DEFAULT_CHANGE_ME}")
    private String apiKey;

    // ═══════════════════════════════════════════════════
    // HELPER — Verifye API Key
    // ═══════════════════════════════════════════════════
    private boolean isAuthorized(String headerKey) {
        return headerKey != null && headerKey.equals(apiKey);
    }

    private ResponseEntity<Map<String, Object>> unauthorized() {
        Map<String, Object> body = new HashMap<>();
        body.put("success", false);
        body.put("message", "API Key invalide. Header requis: X-API-KEY");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    // ═══════════════════════════════════════════════════
    // PING — GET /sync/status
    // ═══════════════════════════════════════════════════
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status(
            @RequestHeader(value = "X-API-KEY", required = false) String headerKey) {

        if (!isAuthorized(headerKey)) return unauthorized();

        Map<String, Object> body = new HashMap<>();
        body.put("success", true);
        body.put("message", "AgenceLocal opérationnelle — prête à recevoir");
        body.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(body);
    }

    // ═══════════════════════════════════════════════════
    // PULL — GET /sync/central-events
    // ✅ Konpatib ak vye kòd ou a — menm URL
    // AgenceLocal ale chache evenman depi santral
    // ═══════════════════════════════════════════════════
    @GetMapping("/central-events")
    public ResponseEntity<Map<String, Object>> syncFromCentral(
            @RequestHeader(value = "X-API-KEY", required = false) String headerKey) {

        if (!isAuthorized(headerKey)) return unauthorized();

        SyncResult result = centralSyncService.syncEventsFromCentral();

        Map<String, Object> body = new HashMap<>();
        body.put("success",  result.isSuccess());
        body.put("message",  result.getMessage());
        body.put("created",  result.created);
        body.put("updated",  result.updated);

        return ResponseEntity.status(result.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_GATEWAY)
                .body(body);
    }

    // ═══════════════════════════════════════════════════
    // PUSH — POST /sync/evenements
    // Santral voye yon evenman bay AgenceLocal
    //
    // Body JSON:
    // {
    //   "id": 42,
    //   "nom": "Concert Kompa",
    //   "titre": "Concert Kompa",
    //   "description": "...",
    //   "categorie": "Concert",
    //   "dateDebut": "2026-04-15",
    //   "dateFin": "2026-04-15",
    //   "prix": 500.0,
    //   "prixVente": 500.0,
    //   "nombreTickets": 200,
    //   "photoUrl": "https://...",
    //   "actif": true
    // }
    // ═══════════════════════════════════════════════════
    @PostMapping("/evenements")
    public ResponseEntity<Map<String, Object>> receiveEvenement(
            @RequestHeader(value = "X-API-KEY", required = false) String headerKey,
            @RequestBody CentralEventDTO dto) {

        if (!isAuthorized(headerKey)) return unauthorized();

        SyncResult result = centralSyncService.receiveFromCentral(dto);

        Map<String, Object> body = new HashMap<>();
        body.put("success", result.isSuccess());
        body.put("action",  result.getAction());
        body.put("message", result.getMessage());

        HttpStatus status = !result.isSuccess()       ? HttpStatus.BAD_REQUEST
                          : "CREATED".equals(result.getAction()) ? HttpStatus.CREATED
                          : HttpStatus.OK;

        return ResponseEntity.status(status).body(body);
    }

    // ═══════════════════════════════════════════════════
    // DELETE — DELETE /sync/evenements/{centralId}
    // Santral efase yon evenman — AgenceLocal efase l tou
    // ═══════════════════════════════════════════════════
    @DeleteMapping("/evenements/{centralId}")
    public ResponseEntity<Map<String, Object>> deleteEvenement(
            @RequestHeader(value = "X-API-KEY", required = false) String headerKey,
            @PathVariable Long centralId) {

        if (!isAuthorized(headerKey)) return unauthorized();

        SyncResult result = centralSyncService.deleteFromCentral(centralId);

        Map<String, Object> body = new HashMap<>();
        body.put("success",       result.isSuccess());
        body.put("action",        result.getAction());
        body.put("message",       result.getMessage());
        body.put("centralEventId", centralId);

        return ResponseEntity.status(result.isSuccess() ? HttpStatus.OK : HttpStatus.NOT_FOUND)
                .body(body);
    }

    // ═══════════════════════════════════════════════════
    // BATCH PUSH — POST /sync/evenements/batch
    // Santral voye plizyè evenman yon sèl fwa
    //
    // Body JSON:
    // [ {...}, {...}, {...} ]
    // ═══════════════════════════════════════════════════
    @PostMapping("/evenements/batch")
    public ResponseEntity<Map<String, Object>> batchReceive(
            @RequestHeader(value = "X-API-KEY", required = false) String headerKey,
            @RequestBody CentralEventDTO[] dtos) {

        if (!isAuthorized(headerKey)) return unauthorized();

        int created = 0, updated = 0, errors = 0;

        for (CentralEventDTO dto : dtos) {
            try {
                SyncResult r = centralSyncService.receiveFromCentral(dto);
                if (!r.isSuccess())              errors++;
                else if (r.created > 0)          created++;
                else if (r.updated > 0)          updated++;
            } catch (Exception e) {
                errors++;
            }
        }

        Map<String, Object> body = new HashMap<>();
        body.put("success", errors < dtos.length);
        body.put("total",   dtos.length);
        body.put("created", created);
        body.put("updated", updated);
        body.put("errors",  errors);
        body.put("message", created + " créés, " + updated + " mis à jour, " + errors + " erreurs");

        return ResponseEntity.ok(body);
    }
}
