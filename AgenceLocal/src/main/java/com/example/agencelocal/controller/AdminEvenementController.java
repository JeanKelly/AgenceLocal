package com.example.agencelocal.controller;

import com.example.agencelocal.model.AgenceLocal;
import com.example.agencelocal.model.EvenementLocal;
import com.example.agencelocal.repository.AgenceLocalRepository;
import com.example.agencelocal.service.EvenementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;

@Controller
@RequestMapping("/admin/evenements")
public class AdminEvenementController {

    @Autowired
    private EvenementService evenementService;

    @Autowired
    private AgenceLocalRepository agenceLocalRepository;

    // ═══════════════════════════════════════
    // LISTE — /admin/evenements
    // ═══════════════════════════════════════
    @GetMapping
    public String listEvenements(Model model) {
        List<EvenementLocal> events = evenementService.getAllEvents();
        model.addAttribute("events", events);
        model.addAttribute("total", events.size());
        model.addAttribute("totalActifs", events.stream().filter(EvenementLocal::isActif).count());
        model.addAttribute("totalInactifs", events.stream().filter(e -> !e.isActif()).count());
        return "admin/evenements/liste";
    }

    // ═══════════════════════════════════════
    // FÒMULÈ KREYE — GET /admin/evenements/creer
    // ═══════════════════════════════════════
    @GetMapping("/creer")
    public String showCreerForm(Model model) {
        model.addAttribute("evenement", new EvenementLocal());
        model.addAttribute("agences", agenceLocalRepository.findAll());
        model.addAttribute("categories", getCategories());
        return "admin/evenements/creer";
    }

    // ═══════════════════════════════════════
    // ✅ KREYE — POST /admin/evenements/creer
    //    Aksepte: URL foto OU fichye lokal
    // ═══════════════════════════════════════
    @PostMapping("/creer")
    public String creerEvenement(
            @ModelAttribute EvenementLocal evenement,
            @RequestParam(value = "photoFile", required = false) MultipartFile photoFile,
            RedirectAttributes redirectAttributes) {
        try {
            // ✅ Si yon fichye foto uploade — priorite sou URL
            if (photoFile != null && !photoFile.isEmpty()) {
                String filename = sauvegarderPhoto(photoFile);
                evenement.setImageFileName(filename);
                evenement.setPhotoUrl(null); // retire URL si fichye lokal disponib
            }
            // Si pa gen fichye — photoUrl rete jan li ye a (URL entènèt)

            // Lye ak agence si pa gen
            if (evenement.getAgenceLocal() == null || evenement.getAgenceLocal().getCode() == null) {
                AgenceLocal agence = agenceLocalRepository.findAll().stream().findFirst().orElse(null);
                evenement.setAgenceLocal(agence);
            }

            evenementService.createEvent(evenement);
            redirectAttributes.addFlashAttribute("successMessage",
                    "✅ Évènement « " + evenement.getTitre() + " » créé avec succès !");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "❌ Erreur lors de la création : " + e.getMessage());
            return "redirect:/admin/evenements/creer";
        }
        return "redirect:/admin/evenements";
    }

    // ═══════════════════════════════════════
    // DETAY — /admin/evenements/details/{id}
    // ═══════════════════════════════════════
    @GetMapping("/details/{id}")
    public String detailEvenement(@PathVariable Long id, Model model,
                                   RedirectAttributes redirectAttributes) {
        EvenementLocal event = evenementService.getEventById(id).orElse(null);
        if (event == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "❌ Évènement introuvable.");
            return "redirect:/admin/evenements";
        }
        model.addAttribute("evenement", event);
        return "admin/evenements/details";
    }

    // ═══════════════════════════════════════
    // FÒMULÈ MODIFYE — GET /admin/evenements/modifier/{id}
    // ═══════════════════════════════════════
    @GetMapping("/modifier/{id}")
    public String showModifierForm(@PathVariable Long id, Model model,
                                    RedirectAttributes redirectAttributes) {
        EvenementLocal event = evenementService.getEventById(id).orElse(null);
        if (event == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "❌ Évènement introuvable.");
            return "redirect:/admin/evenements";
        }
        model.addAttribute("evenement", event);
        model.addAttribute("agences", agenceLocalRepository.findAll());
        model.addAttribute("categories", getCategories());
        return "admin/evenements/modifier";
    }

    // ═══════════════════════════════════════
    // ✅ MODIFYE — POST /admin/evenements/modifier/{id}
    //    Aksepte: URL foto OU fichye lokal
    // ═══════════════════════════════════════
    @PostMapping("/modifier/{id}")
    public String modifierEvenement(
            @PathVariable Long id,
            @ModelAttribute EvenementLocal evenement,
            @RequestParam(value = "photoFile", required = false) MultipartFile photoFile,
            RedirectAttributes redirectAttributes) {
        try {
            // ✅ Si yon nouvo fichye foto uploade
            if (photoFile != null && !photoFile.isEmpty()) {
                // Efase ansyen fichye si egziste
                EvenementLocal ancien = evenementService.getEventById(id).orElse(null);
                if (ancien != null && ancien.getImageFileName() != null) {
                    try {
                        Files.deleteIfExists(Paths.get("uploads/events/" + ancien.getImageFileName()));
                    } catch (Exception ignored) {}
                }
                String filename = sauvegarderPhoto(photoFile);
                evenement.setImageFileName(filename);
                evenement.setPhotoUrl(null);
            }
            // Si URL tape — imageFileName rete null, photoUrl pran valè a

            evenementService.updateEvent(id, evenement);
            redirectAttributes.addFlashAttribute("successMessage",
                    "✅ Évènement mis à jour avec succès !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "❌ Erreur : " + e.getMessage());
        }
        return "redirect:/admin/evenements/details/" + id;
    }

    // ═══════════════════════════════════════
    // EFASE — POST /admin/evenements/supprimer/{id}
    // ═══════════════════════════════════════
    @PostMapping("/supprimer/{id}")
    public String supprimerEvenement(@PathVariable Long id,
                                      RedirectAttributes redirectAttributes) {
        try {
            // Efase foto lokal si egziste
            EvenementLocal event = evenementService.getEventById(id).orElse(null);
            if (event != null && event.getImageFileName() != null) {
                try {
                    Files.deleteIfExists(Paths.get("uploads/events/" + event.getImageFileName()));
                } catch (Exception ignored) {}
            }
            evenementService.deleteEvent(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "✅ Évènement supprimé avec succès.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "❌ Erreur : " + e.getMessage());
        }
        return "redirect:/admin/evenements";
    }

    // ═══════════════════════════════════════
    // TOGGLE ACTIF/INACTIF
    // ═══════════════════════════════════════
    @PostMapping("/toggle/{id}")
    public String toggleActif(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            EvenementLocal event = evenementService.getEventById(id)
                    .orElseThrow(() -> new RuntimeException("Introuvable"));
            event.setActif(!event.isActif());
            evenementService.updateEvent(id, event);
            redirectAttributes.addFlashAttribute("successMessage",
                    "✅ Statut changé — évènement " + (event.isActif() ? "activé" : "désactivé") + ".");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "❌ Erreur : " + e.getMessage());
        }
        return "redirect:/admin/evenements";
    }

    // ═══════════════════════════════════════
    // ✅ METÒD PRIVE — Sove foto sou disk
    // ═══════════════════════════════════════
    private String sauvegarderPhoto(MultipartFile file) throws IOException {
        // Verifye se yon imaj
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IOException("Fichier invalide — seulement les images sont acceptées.");
        }
        // Verifye tay — max 10MB
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IOException("Fichier trop volumineux — maximum 10MB.");
        }

        Path uploadPath = Paths.get("uploads/events/");
        if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);

        String ext = (file.getOriginalFilename() != null && file.getOriginalFilename().contains("."))
                ? file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."))
                : ".jpg";
        String filename = "event_" + System.currentTimeMillis() + ext;
        Files.copy(file.getInputStream(), uploadPath.resolve(filename),
                StandardCopyOption.REPLACE_EXISTING);

        return filename;
    }

    // ═══════════════════════════════════════
    // Kategori predefinì
    // ═══════════════════════════════════════
    private List<String> getCategories() {
        return List.of("Football", "Concert", "Conférence", "Festival",
                "Sport", "Théâtre", "Culturel", "Autre");
    }
}