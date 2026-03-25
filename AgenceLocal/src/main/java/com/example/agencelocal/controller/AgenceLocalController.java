package com.example.agencelocal.controller;

import com.example.agencelocal.model.AgenceLocal;
import com.example.agencelocal.model.EvenementLocal;
import com.example.agencelocal.model.VenteTicket;
import com.example.agencelocal.repository.AgenceLocalRepository;
import com.example.agencelocal.service.AgenceLocalService;
import com.example.agencelocal.service.AgentLocalService;
import com.example.agencelocal.service.EvenementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AgenceLocalController {

    @Autowired
    private EvenementService evenementService;

    @Autowired
    private AgenceLocalService agenceLocalService;

    @Autowired
    private AgentLocalService agentLocalService;

    @Autowired
    private AgenceLocalRepository agenceLocalRepository;

    // ===============================
    // DASHBOARD AGENCE
    // ===============================
    @GetMapping("/agence/dashboard")
    public String agenceDashboard(Model model) {
        var agence = agenceLocalService.getAgence();
        var agents = agentLocalService.getAllAgents();
        var events = evenementService.getAllEvents();
        model.addAttribute("agence", agence);
        model.addAttribute("agents", agents);
        model.addAttribute("events", events);
        model.addAttribute("totalAgents", agents.size());
        model.addAttribute("totalEvents", events.size());
        return "agence/dashboard";
    }

    // ===============================
    // LISTE EVENEMENTS
    // ===============================
    @GetMapping("/agence/events")
    public String listEvents(Model model) {
        model.addAttribute("events", evenementService.getAllEvents());
        return "agence/events";
    }

    // ===============================
    // UPDATE EVENT
    // ===============================
    @PostMapping("/agence/events/{id}/update")
    public String updateEvent(@PathVariable Long id,
                              @ModelAttribute EvenementLocal updatedEvent) {
        evenementService.updateEvent(id, updatedEvent);
        return "redirect:/agence/events";
    }

    // ===============================
    // DETAILS VENTE
    // ===============================
    @GetMapping("/agence/vente")
    public String venteDetails(@ModelAttribute VenteTicket v, Model model) {
        if (v.getNombreTicket() != null && v.getPrixAchatUnitaire() != null) {
            double total = v.getNombreTicket() * v.getPrixAchatUnitaire();
            model.addAttribute("total", total);
        }
        return "agence/venteDetails";
    }

    // ═══════════════════════════════════════════════════════
    // PAGE AGENCE ADMIN
    // - Si pa gen agence : montre fòm KREYE
    // - Si gen agence   : montre info + fòm MODIFIER
    // ═══════════════════════════════════════════════════════
    @GetMapping("/admin/agences")
    public String showAgence(Model model) {
        AgenceLocal agence = agenceLocalRepository.findAll()
                .stream().findFirst().orElse(null);

        model.addAttribute("agence", agence);

        // Si pa gen agence — prepare yon objè vide pou fòm kreye a
        if (agence == null) {
            model.addAttribute("nouvelleAgence", new AgenceLocal());
        }

        return "admin/agence";
    }

    // ═══════════════════════════════════════════════════════
    // KREYE AGENCE — sèlman si pa gen ankò (yon sèl agence)
    // ═══════════════════════════════════════════════════════
    @PostMapping("/admin/agences/creer")
    public String creerAgence(@ModelAttribute AgenceLocal agence,
                               RedirectAttributes redirectAttributes) {
        try {
            // Sekirite: bloke si gen yon agence deja
            long count = agenceLocalRepository.count();
            if (count > 0) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "❌ Une agence existe déjà. Utilisez le formulaire de modification.");
                return "redirect:/admin/agences";
            }

            // Verifye ke code a pa vide
            if (agence.getCode() == null || agence.getCode().trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "❌ Le code agence est obligatoire.");
                return "redirect:/admin/agences";
            }

            // Verifye ke nom lan pa vide
            if (agence.getNomAgence() == null || agence.getNomAgence().trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "❌ Le nom de l'agence est obligatoire.");
                return "redirect:/admin/agences";
            }

            agenceLocalRepository.save(agence);
            redirectAttributes.addFlashAttribute("successMessage",
                    "✅ Agence créée avec succès ! Bienvenue sur TicketLine.");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "❌ Erreur lors de la création : " + e.getMessage());
        }
        return "redirect:/admin/agences";
    }

    // ═══════════════════════════════════════════════════════
    // MODIFIER AGENCE — code pa ka chanje
    // ═══════════════════════════════════════════════════════
    @PostMapping("/admin/agences/modifier")
    public String modifierAgence(@ModelAttribute AgenceLocal agence,
                                  RedirectAttributes redirectAttributes) {
        try {
            if (!agenceLocalRepository.existsById(agence.getCode())) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "❌ Agence introuvable.");
                return "redirect:/admin/agences";
            }
            agenceLocalRepository.save(agence);
            redirectAttributes.addFlashAttribute("successMessage",
                    "✅ Informations mises à jour avec succès !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "❌ Erreur lors de la modification : " + e.getMessage());
        }
        return "redirect:/admin/agences";
    }
}