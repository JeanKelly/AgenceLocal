package com.example.agencelocal.service;

import com.example.agencelocal.model.EvenementLocal;
import com.example.agencelocal.model.User;
import com.example.agencelocal.model.VenteTicket;
import com.example.agencelocal.repository.AgenceLocalRepository;
import com.example.agencelocal.repository.EvenementRepository;
import com.example.agencelocal.repository.UserRepository;
import com.example.agencelocal.repository.VenteTicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VenteTicketService {

    @Autowired private VenteTicketRepository venteRepo;
    @Autowired private EvenementRepository evenementRepo;
    @Autowired private UserRepository userRepository;
    @Autowired private AgenceLocalRepository agenceLocalRepository;

    // ═══════════════════════════════════════
    // Tout vant — pou admin
    // ═══════════════════════════════════════
    public List<VenteTicket> getAllVentes() {
        return venteRepo.findAll();
    }

    // ═══════════════════════════════════════
    // Yon vant pa ID
    // ═══════════════════════════════════════
    public Optional<VenteTicket> getVenteById(Long id) {
        return venteRepo.findById(id);
    }

    // ═══════════════════════════════════════
    // Vant pa evènman
    // ═══════════════════════════════════════
    public List<VenteTicket> getVentesByEvenement(Long evenementId) {
        return venteRepo.findByEvenement_Id(evenementId);
    }

    // ═══════════════════════════════════════
    // ✅ Vant pa user — pou stats homeUser
    // ═══════════════════════════════════════
    public List<VenteTicket> getVentesByUser(Long userId) {
        return venteRepo.findByUser_Id(userId);
    }

    // ═══════════════════════════════════════
    // VANN TICKET — pou agent ak user
    // ═══════════════════════════════════════
    public VenteTicket vendreTicket(Long evenementId, Integer quantite, String username) {

        // 1. Jwenn achte a
        User agent = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable."));

        // 2. Jwenn evènman an
        EvenementLocal evenement = evenementRepo.findById(evenementId)
                .orElseThrow(() -> new RuntimeException("Évènement introuvable."));

        // 3. Verifye evènman aktif
        if (!evenement.isActif()) {
            throw new RuntimeException("Cet évènement n'est pas actif.");
        }

        // 4. Verifye ase tickets
        if (evenement.getNombreTickets() == null || evenement.getNombreTickets() < quantite) {
            throw new RuntimeException("Pas assez de tickets disponibles. Disponible : "
                    + (evenement.getNombreTickets() != null ? evenement.getNombreTickets() : 0));
        }

        // 5. Kreye vant la
        VenteTicket vente = new VenteTicket();
        vente.setEvenement(evenement);
        vente.setUser(agent);
        vente.setNombreTicket(quantite);
        vente.setPrixAchatUnitaire(evenement.getPrixAchat() != null ? evenement.getPrixAchat() : 0.0);
        vente.setPrixVenteUnitaire(evenement.getPrixVente() != null ? evenement.getPrixVente() : 0.0);
        vente.setAgenceLocal(evenement.getAgenceLocal() != null
                ? evenement.getAgenceLocal()
                : agenceLocalRepository.findAll().stream().findFirst().orElse(null));

        // 6. Redui tickets disponib
        evenement.setNombreTickets(evenement.getNombreTickets() - quantite);
        evenementRepo.save(evenement);

        // 7. Sove vant la (@PrePersist ap kalkile montantTotal + dateVente)
        return venteRepo.save(vente);
    }
}