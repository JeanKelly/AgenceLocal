/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.agencelocal.controller;

/**
 *
 * @author KHAdmin
 */


import com.example.agencelocal.model.VenteTicket;
import com.example.agencelocal.service.VenteTicketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/tickets")
public class AdminTicketController {

    @Autowired
    private VenteTicketService venteService;

    // ═══════════════════════════════════════
    // LISTE — /admin/tickets
    // ═══════════════════════════════════════
    @GetMapping
    public String listeTickets(Model model) {
        List<VenteTicket> ventes = venteService.getAllVentes();

        // Stats rapides
        double totalRevenu = ventes.stream()
                .mapToDouble(v -> v.getMontantTotal() != null ? v.getMontantTotal() : 0)
                .sum();
        int totalTickets = ventes.stream()
                .mapToInt(v -> v.getNombreTicket() != null ? v.getNombreTicket() : 0)
                .sum();

        model.addAttribute("ventes", ventes);
        model.addAttribute("totalVentes", ventes.size());
        model.addAttribute("totalTickets", totalTickets);
        model.addAttribute("totalRevenu", totalRevenu);
        return "admin/tickets/liste";
    }

    // ═══════════════════════════════════════
    // DETAY — /admin/tickets/{id}
    // ═══════════════════════════════════════
    @GetMapping("/{id}")
    public String detailTicket(@PathVariable Long id, Model model,
                                RedirectAttributes redirectAttributes) {
        VenteTicket vente = venteService.getVenteById(id).orElse(null);
        if (vente == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "❌ Vente introuvable.");
            return "redirect:/admin/tickets";
        }
        model.addAttribute("vente", vente);
        return "admin/tickets/details";
    }
}