/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.agencelocal.controller;

/**
 *
 * @author KHAdmin
 */

import com.example.agencelocal.repository.EvenementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    @Autowired
    private EvenementRepository evenementRepo;

    // Categories pa defò — sove nan memwa aplikasyon an
    // (Si ou vle pèsistans: ajoute yon table Category nan DB apre)
    private static final List<String> DEFAULT_CATEGORIES = Arrays.asList(
        "Football", "Concert", "Conférence", "Festival",
        "Sport", "Théâtre", "Culturel", "Autre"
    );

    // Liste modifyab — statik pou tout sesyon aplikasyon an
    private static List<String> categories = new ArrayList<>(DEFAULT_CATEGORIES);

    // ═══════════════════════════════════════
    // LISTE — GET /admin/categories
    // ═══════════════════════════════════════
    @GetMapping
    public String listeCategories(Model model) {
        // Konte evènman pa kategori
        Map<String, Long> countMap = new LinkedHashMap<>();
        for (String cat : categories) {
            long count = evenementRepo.findByCategorieIgnoreCase(cat).size();
            countMap.put(cat, count);
        }
        model.addAttribute("categories", categories);
        model.addAttribute("countMap", countMap);
        model.addAttribute("totalCategories", categories.size());
        return "admin/categories/liste";
    }

    // ═══════════════════════════════════════
    // AJOUTE — POST /admin/categories/ajouter
    // ═══════════════════════════════════════
    @PostMapping("/ajouter")
    public String ajouterCategorie(@RequestParam String nom,
                                    RedirectAttributes ra) {
        String nomClean = nom == null ? "" : nom.trim();

        if (nomClean.isEmpty()) {
            ra.addFlashAttribute("errorMessage", "❌ Le nom de la catégorie ne peut pas être vide.");
            return "redirect:/admin/categories";
        }
        if (nomClean.length() > 50) {
            ra.addFlashAttribute("errorMessage", "❌ Le nom ne peut pas dépasser 50 caractères.");
            return "redirect:/admin/categories";
        }

        // Verifye pa gen doublòn (ignore case)
        boolean exists = categories.stream()
                .anyMatch(c -> c.equalsIgnoreCase(nomClean));
        if (exists) {
            ra.addFlashAttribute("errorMessage", "❌ La catégorie « " + nomClean + " » existe déjà.");
            return "redirect:/admin/categories";
        }

        // Capitalize premye lèt
        String formatted = Character.toUpperCase(nomClean.charAt(0)) + nomClean.substring(1);
        categories.add(formatted);
        ra.addFlashAttribute("successMessage", "✅ Catégorie « " + formatted + " » ajoutée.");
        return "redirect:/admin/categories";
    }

    // ═══════════════════════════════════════
    // EFASE — POST /admin/categories/supprimer
    // ═══════════════════════════════════════
    @PostMapping("/supprimer")
    public String supprimerCategorie(@RequestParam String nom,
                                      RedirectAttributes ra) {
        // Verifye si evènman itilize kategori sa
        long usageCount = evenementRepo.findByCategorieIgnoreCase(nom).size();
        if (usageCount > 0) {
            ra.addFlashAttribute("errorMessage",
                "❌ Impossible de supprimer « " + nom + " » — " + usageCount + " évènement(s) l'utilisent.");
            return "redirect:/admin/categories";
        }

        boolean removed = categories.removeIf(c -> c.equalsIgnoreCase(nom));
        if (removed) {
            ra.addFlashAttribute("successMessage", "✅ Catégorie « " + nom + " » supprimée.");
        } else {
            ra.addFlashAttribute("errorMessage", "❌ Catégorie introuvable.");
        }
        return "redirect:/admin/categories";
    }

    // ═══════════════════════════════════════
    // RENOME — POST /admin/categories/renommer
    // ═══════════════════════════════════════
    @PostMapping("/renommer")
    public String renommerCategorie(@RequestParam String ancien,
                                     @RequestParam String nouveau,
                                     RedirectAttributes ra) {
        String nouveauClean = nouveau == null ? "" : nouveau.trim();

        if (nouveauClean.isEmpty()) {
            ra.addFlashAttribute("errorMessage", "❌ Le nouveau nom ne peut pas être vide.");
            return "redirect:/admin/categories";
        }

        boolean exists = categories.stream()
                .anyMatch(c -> c.equalsIgnoreCase(nouveauClean));
        if (exists && !nouveauClean.equalsIgnoreCase(ancien)) {
            ra.addFlashAttribute("errorMessage", "❌ « " + nouveauClean + " » existe déjà.");
            return "redirect:/admin/categories";
        }

        String formatted = Character.toUpperCase(nouveauClean.charAt(0)) + nouveauClean.substring(1);
        int idx = -1;
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).equalsIgnoreCase(ancien)) { idx = i; break; }
        }
        if (idx == -1) {
            ra.addFlashAttribute("errorMessage", "❌ Catégorie « " + ancien + " » introuvable.");
            return "redirect:/admin/categories";
        }

        // Mete ajou nan liste
        categories.set(idx, formatted);

        // Mete ajou tout evènman ki te itilize ansyen non an
        evenementRepo.findByCategorieIgnoreCase(ancien).forEach(ev -> {
            ev.setCategorie(formatted);
            evenementRepo.save(ev);
        });

        ra.addFlashAttribute("successMessage",
            "✅ « " + ancien + " » renommée en « " + formatted + " ».");
        return "redirect:/admin/categories";
    }

    // ═══════════════════════════════════════
    // ENDPOINT STATIK — pou lòt controllers
    // kapab jwenn liste categories la
    // ═══════════════════════════════════════
    public static List<String> getCategories() {
        return Collections.unmodifiableList(categories);
    }
}