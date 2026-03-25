package com.example.agencelocal.service;

import com.example.agencelocal.model.EvenementLocal;
import com.example.agencelocal.model.User;
import com.example.agencelocal.repository.EvenementRepository;
import com.example.agencelocal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EvenementService {

    @Autowired
    private EvenementRepository evenementRepo;

    @Autowired
    private UserRepository userRepository;

    // ═══════════════════════════════════════
    // Récupérer événements selon utilisateur
    // ═══════════════════════════════════════
    public List<EvenementLocal> getEventsForCurrentUser(Authentication auth) {
        User user = getUserFromAuth(auth);
        if (user == null) return List.of();
        if (user.isAdmin()) return evenementRepo.findAll();
        if (user.getAgenceLocal() != null) {
            return evenementRepo.findByAgenceLocal(user.getAgenceLocal());
        }
        return List.of();
    }

    // ═══════════════════════════════════════
    // Get event pa ID
    // ═══════════════════════════════════════
    public Optional<EvenementLocal> getEventById(Long id) {
        return evenementRepo.findById(id);
    }

    // ═══════════════════════════════════════
    // Get all events
    // ═══════════════════════════════════════
    public List<EvenementLocal> getAllEvents() {
        return evenementRepo.findAll();
    }

    // ═══════════════════════════════════════
    // Get events aktif sèlman (pou user/client)
    // ═══════════════════════════════════════
    public List<EvenementLocal> getActiveEvents() {
        return evenementRepo.findByActifTrue();
    }

    // ═══════════════════════════════════════
    // KREYE event — ADMIN sèlman
    // ═══════════════════════════════════════
    public EvenementLocal createEvent(EvenementLocal event) {
        // Sync nom ak titre
        if (event.getNom() == null && event.getTitre() != null) {
            event.setNom(event.getTitre());
        }
        return evenementRepo.save(event);
    }

    // ═══════════════════════════════════════
    // MODIFYE event — ADMIN sèlman
    // ═══════════════════════════════════════
    public EvenementLocal updateEvent(Long id, EvenementLocal updated) {
        EvenementLocal event = evenementRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Évènement non trouvé : " + id));

        event.setTitre(updated.getTitre());
        event.setNom(updated.getTitre()); // sync
        event.setDescription(updated.getDescription());
        event.setCategorie(updated.getCategorie());
        event.setDateDebut(updated.getDateDebut());
        event.setDateFin(updated.getDateFin());
        event.setPrixAchat(updated.getPrixAchat());
        event.setPrixVente(updated.getPrixVente());
        event.setNombreTickets(updated.getNombreTickets());
        event.setActif(updated.isActif());
        event.setPhotoUrl(updated.getPhotoUrl());
        event.setAgenceLocal(updated.getAgenceLocal());

        return evenementRepo.save(event);
    }

    // ═══════════════════════════════════════
    // EFASE event — ADMIN sèlman
    // ═══════════════════════════════════════
    public void deleteEvent(Long id) {
        if (!evenementRepo.existsById(id)) {
            throw new RuntimeException("Évènement non trouvé : " + id);
        }
        evenementRepo.deleteById(id);
    }

    // ═══════════════════════════════════════
    // Helper
    // ═══════════════════════════════════════
    private User getUserFromAuth(Authentication auth) {
        if (auth == null) return null;
        return userRepository.findByUsername(auth.getName()).orElse(null);
    }
}