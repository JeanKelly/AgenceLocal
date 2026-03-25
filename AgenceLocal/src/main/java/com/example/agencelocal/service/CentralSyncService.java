package com.example.agencelocal.service;

import com.example.agencelocal.dto.CentralEventDTO;
import com.example.agencelocal.model.AgenceLocal;
import com.example.agencelocal.model.EvenementLocal;
import com.example.agencelocal.repository.AgenceLocalRepository;
import com.example.agencelocal.repository.EvenementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Service
public class CentralSyncService {

    @Autowired private RestTemplate           restTemplate;
    @Autowired private EvenementRepository    evenementRepository;
    @Autowired private AgenceLocalRepository  agenceLocalRepository;

    // ✅ URL santral la — nan application.properties
    @Value("${central.api.url:http://localhost:8081/api/central/events}")
    private String centralApiUrl;

    // ✅ API Key pou santral la verifye AgenceLocal
    @Value("${central.api.key:DEFAULT_CHANGE_ME}")
    private String apiKey;

    // ═══════════════════════════════════════════════════
    // HELPER — Headers ak API Key
    // ═══════════════════════════════════════════════════
    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-API-KEY", apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    // ═══════════════════════════════════════════════════
    // PULL — AgenceLocal tire evenman depi santral
    // Apele pa GET /sync/central-events
    // ═══════════════════════════════════════════════════
    public SyncResult syncEventsFromCentral() {
        SyncResult result = new SyncResult();

        try {
            HttpEntity<Void> request = new HttpEntity<>(buildHeaders());
            ResponseEntity<CentralEventDTO[]> response = restTemplate.exchange(
                    centralApiUrl, HttpMethod.GET, request, CentralEventDTO[].class);

            CentralEventDTO[] events = response.getBody();
            if (events == null || events.length == 0) {
                result.setMessage("Aucun évènement reçu du central");
                return result;
            }

            AgenceLocal agence = agenceLocalRepository.findAll().stream().findFirst().orElse(null);

            for (CentralEventDTO dto : events) {
                if (dto.getId() == null) continue;

                Optional<EvenementLocal> existing =
                        evenementRepository.findByCentralEventId(dto.getId());

                if (existing.isPresent()) {
                    // ✅ UPDATE — met à jour si deja egziste
                    EvenementLocal ev = existing.get();
                    applyDto(ev, dto, agence);
                    evenementRepository.save(ev);
                    result.updated++;
                } else {
                    // ✅ CREATE — kreye si nouvo
                    EvenementLocal ev = new EvenementLocal();
                    applyDto(ev, dto, agence);
                    evenementRepository.save(ev);
                    result.created++;
                }
            }

            result.setSuccess(true);
            result.setMessage(result.created + " créés, " + result.updated + " mis à jour");

        } catch (Exception e) {
            result.setSuccess(false);
            result.setMessage("Erreur sync: " + e.getMessage());
        }

        return result;
    }

    // ═══════════════════════════════════════════════════
    // PUSH — Santral voye yon evenman bay AgenceLocal
    // Apele pa POST /sync/evenements
    // ═══════════════════════════════════════════════════
    public SyncResult receiveFromCentral(CentralEventDTO dto) {
        SyncResult result = new SyncResult();

        try {
            if (dto.getId() == null || dto.getNom() == null) {
                result.setMessage("Données invalides — id et nom obligatoires");
                return result;
            }

            AgenceLocal agence = agenceLocalRepository.findAll().stream().findFirst().orElse(null);

            Optional<EvenementLocal> existing =
                    evenementRepository.findByCentralEventId(dto.getId());

            if (existing.isPresent()) {
                EvenementLocal ev = existing.get();
                applyDto(ev, dto, agence);
                evenementRepository.save(ev);
                result.updated = 1;
                result.setAction("UPDATED");
            } else {
                EvenementLocal ev = new EvenementLocal();
                applyDto(ev, dto, agence);
                evenementRepository.save(ev);
                result.created = 1;
                result.setAction("CREATED");
            }

            result.setSuccess(true);
            result.setMessage(result.created == 1 ? "Évènement créé" : "Évènement mis à jour");

        } catch (Exception e) {
            result.setSuccess(false);
            result.setMessage("Erreur: " + e.getMessage());
        }

        return result;
    }

    // ═══════════════════════════════════════════════════
    // DELETE — Santral efase → AgenceLocal efase tou
    // ═══════════════════════════════════════════════════
    public SyncResult deleteFromCentral(Long centralId) {
        SyncResult result = new SyncResult();

        Optional<EvenementLocal> existing =
                evenementRepository.findByCentralEventId(centralId);

        if (existing.isEmpty()) {
            result.setMessage("Évènement introuvable — centralEventId=" + centralId);
            return result;
        }

        evenementRepository.delete(existing.get());
        result.setSuccess(true);
        result.setAction("DELETED");
        result.setMessage("Évènement supprimé");
        return result;
    }

    // ═══════════════════════════════════════════════════
    // HELPER — Apike done DTO sou EvenementLocal
    // ═══════════════════════════════════════════════════
    private void applyDto(EvenementLocal ev, CentralEventDTO dto, AgenceLocal agence) {
        ev.setCentralEventId(dto.getId());

        // Titre — itilize nom si titre null
        String titre = dto.getTitre() != null ? dto.getTitre()
                     : dto.getNom()   != null ? dto.getNom()
                     : "Évènement #" + dto.getId();
        ev.setTitre(titre);
        ev.setNom(dto.getNom() != null ? dto.getNom() : titre);

        ev.setDescription(dto.getDescription());
        ev.setCategorie(dto.getCategorie() != null ? dto.getCategorie() : "Général");
        ev.setDateDebut(dto.getDateDebut());
        ev.setDateFin(dto.getDateFin());
        ev.setPrixAchat(dto.getPrix() != null ? dto.getPrix() : dto.getPrixAchat());
        ev.setPrixVente(dto.getPrixVente() != null ? dto.getPrixVente() : dto.getPrix());
        ev.setNombreTickets(dto.getNombreTickets() != null ? dto.getNombreTickets() : 0);
        ev.setActif(dto.isActif());
        if (dto.getPhotoUrl() != null) ev.setPhotoUrl(dto.getPhotoUrl());
        ev.setAgenceLocal(agence);
    }

    // ═══════════════════════════════════════════════════
    // Klas rezilta sync
    // ═══════════════════════════════════════════════════
    public static class SyncResult {
        private boolean success = false;
        private String  message = "";
        private String  action  = "";
        public  int     created = 0;
        public  int     updated = 0;

        public boolean isSuccess()        { return success; }
        public void    setSuccess(boolean v) { this.success = v; }
        public String  getMessage()       { return message; }
        public void    setMessage(String v)  { this.message = v; }
        public String  getAction()        { return action; }
        public void    setAction(String v)   { this.action = v; }
    }
}