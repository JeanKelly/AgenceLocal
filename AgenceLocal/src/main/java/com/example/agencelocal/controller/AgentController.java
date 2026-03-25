package com.example.agencelocal.controller;

import com.example.agencelocal.model.AgentLocal;
import com.example.agencelocal.model.EvenementLocal;
import com.example.agencelocal.model.User;
import com.example.agencelocal.model.VenteTicket;
import com.example.agencelocal.service.AgentLocalService;
import com.example.agencelocal.service.EvenementService;
import com.example.agencelocal.service.VenteTicketService;
import com.example.agencelocal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

// ✅ Ranplase AgentDashboardController + AgentVenteController + AgentPasswordController
// ✅ Efase 3 vye controller yo epi mete sa sèlman
@Controller
@PreAuthorize("hasRole('AGENT')")
public class AgentController {

    @Autowired private AgentLocalService  agentService;
    @Autowired private EvenementService   evenementService;
    @Autowired private VenteTicketService venteService;
    @Autowired private UserRepository     userRepository;
    @Autowired private PasswordEncoder    passwordEncoder;

    // ═══════════════════════════════════════════════
    // HELPER — jwenn AgentLocal depi Authentication
    // ✅ Sipòte koneksyon pa username OU email
    // ═══════════════════════════════════════════════
    private AgentLocal getAgent(Authentication auth) {
        if (auth == null) return null;
        String identifier = auth.getName();
        User user = userRepository.findByUsername(identifier)
                .orElseGet(() -> userRepository.findByEmail(identifier).orElse(null));
        if (user == null) return null;
        return agentService.findByUser(user);
    }

    private void addAgentToModel(Authentication auth, Model model) {
        AgentLocal agent = getAgent(auth);
        model.addAttribute("agent", agent);
    }

    // ═══════════════════════════════════════════════
    // HOME AGENT — /homeAgent
    // ✅ Konpatib ak AgentDashboardController
    // ═══════════════════════════════════════════════
    @GetMapping("/homeAgent")
    public String homeAgent(Authentication auth, Model model) {
        if (auth == null) return "redirect:/login";

        AgentLocal agent = getAgent(auth);
        if (agent == null) return "redirect:/login";
        model.addAttribute("agent", agent);

        // Tickets disponib (evenman aktif)
        List<EvenementLocal> ticketsDisponibles = evenementService.getAllEvents().stream()
                .filter(EvenementLocal::isActif)
                .collect(Collectors.toList());
        model.addAttribute("ticketsDisponibles", ticketsDisponibles);

        int totalDispo = ticketsDisponibles.stream()
                .mapToInt(e -> e.getNombreTickets() != null ? e.getNombreTickets() : 0).sum();
        model.addAttribute("totalTicketsDisponibles", totalDispo);

        // Vant agent sa a sèlman
        Long userId = agent.getUser() != null ? agent.getUser().getId() : -1L;
        List<VenteTicket> toutesVentes = venteService.getAllVentes().stream()
                .filter(v -> v.getUser() != null && v.getUser().getId().equals(userId))
                .collect(Collectors.toList());

        model.addAttribute("totalVentesAgent", toutesVentes.size());

        double revenus = toutesVentes.stream()
                .mapToDouble(v -> v.getMontantTotal() != null ? v.getMontantTotal() : 0).sum();
        model.addAttribute("revenusTotal", String.format("%.2f", revenus));

        long ventesJour = toutesVentes.stream()
                .filter(v -> v.getDateVente() != null &&
                        v.getDateVente().toLocalDate().equals(LocalDate.now()))
                .count();
        model.addAttribute("ventesJour", ventesJour);

        // 5 dènyè transactions
        List<VenteTicket> recentes = toutesVentes.stream()
                .sorted((a, b) -> {
                    if (b.getDateVente() == null) return -1;
                    if (a.getDateVente() == null) return  1;
                    return b.getDateVente().compareTo(a.getDateVente());
                })
                .limit(5)
                .collect(Collectors.toList());
        model.addAttribute("recentTransactions", recentes);

        return "homeAgent";
    }

    // ═══════════════════════════════════════════════
    // UPLOAD FOTO PROFIL — /agent/uploadProfileImage
    // ═══════════════════════════════════════════════
    @PostMapping("/agent/uploadProfileImage")
    public String uploadProfileImage(
            @RequestParam("profileImage") MultipartFile file,
            Authentication auth) {

        if (file == null || file.isEmpty())         return "redirect:/homeAgent?error=empty";
        if (file.getSize() > 5 * 1024 * 1024)      return "redirect:/homeAgent?error=tooLarge";
        String ct = file.getContentType();
        if (ct == null || !ct.startsWith("image/")) return "redirect:/homeAgent?error=invalidtype";

        try {
            String identifier = auth.getName();
            User user = userRepository.findByUsername(identifier)
                    .orElseGet(() -> userRepository.findByEmail(identifier).orElse(null));
            if (user == null) return "redirect:/homeAgent?error=upload";

            Path uploadPath = Paths.get("uploads/profile/");
            if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);

            String ext = (file.getOriginalFilename() != null && file.getOriginalFilename().contains("."))
                    ? file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."))
                    : ".jpg";
            String filename = auth.getName() + "_" + System.currentTimeMillis() + ext;

            if (user.getProfileImage() != null && !user.getProfileImage().isEmpty()) {
                try { Files.deleteIfExists(Paths.get(user.getProfileImage().replaceFirst("^/", ""))); }
                catch (Exception ignored) {}
            }
            Files.copy(file.getInputStream(), uploadPath.resolve(filename),
                    StandardCopyOption.REPLACE_EXISTING);
            user.setProfileImage("/uploads/profile/" + filename);
            userRepository.save(user);

            return "redirect:/homeAgent?success=photo";
        } catch (IOException e) {
            e.printStackTrace();
            return "redirect:/homeAgent?error=upload";
        }
    }

    // ═══════════════════════════════════════════════
    // VANN TICKET — GET /agent/vendre
    // ✅ + alias /agent/tickets/vendre (pou homeAgent.html)
    // ═══════════════════════════════════════════════
    @GetMapping({"/agent/vendre", "/agent/tickets/vendre"})
    public String showVendreForm(
            @RequestParam(required = false) Long evenementId,
            Authentication auth, Model model) {

        addAgentToModel(auth, model);

        List<EvenementLocal> events = evenementService.getAllEvents().stream()
                .filter(EvenementLocal::isActif).collect(Collectors.toList());
        model.addAttribute("events", events);

        if (evenementId != null) {
            evenementService.getEventById(evenementId)
                    .ifPresent(e -> model.addAttribute("evenementSelectionne", e));
        }

        return "agent/vendre";
    }

    // ═══════════════════════════════════════════════
    // VANN TICKET — POST /agent/vendre
    // ✅ Konpatib ak AgentVenteController
    // ═══════════════════════════════════════════════
    @PostMapping("/agent/vendre")
    public String vendreTicket(
            @RequestParam Long evenementId,
            @RequestParam(defaultValue = "1") Integer quantite,
            Authentication auth,
            RedirectAttributes redirectAttributes) {
        try {
            // ✅ Jwenn vrè username — pa email
            String identifier = auth.getName();
            User user = userRepository.findByUsername(identifier)
                    .orElseGet(() -> userRepository.findByEmail(identifier).orElse(null));
            if (user == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "❌ Utilisateur introuvable.");
                return "redirect:/agent/vendre";
            }
            VenteTicket vente = venteService.vendreTicket(evenementId, quantite, user.getUsername());
            redirectAttributes.addFlashAttribute("venteSuccess", vente);
            redirectAttributes.addFlashAttribute("successMessage",
                    "✅ " + quantite + " ticket(s) vendus ! Code : " + vente.getTicketCode());
            return "redirect:/agent/vendre?success=" + vente.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "❌ " + e.getMessage());
            return "redirect:/agent/vendre";
        }
    }

    // ═══════════════════════════════════════════════
    // RECU — GET /agent/recu/{id}
    // ✅ Konpatib ak AgentVenteController
    // ═══════════════════════════════════════════════
    @GetMapping("/agent/recu/{id}")
    public String showRecu(@PathVariable Long id, Model model,
                           RedirectAttributes redirectAttributes) {
        VenteTicket vente = venteService.getVenteById(id).orElse(null);
        if (vente == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "❌ Vente introuvable.");
            return "redirect:/agent/vendre";
        }
        model.addAttribute("vente", vente);
        // Ajoute agent pou sidebar
        return "agent/recu";
    }

    // ═══════════════════════════════════════════════
    // TRANSACTIONS — GET /agent/transactions
    // ✅ + alias /agent/tickets/transactions
    // ═══════════════════════════════════════════════
    @GetMapping({"/agent/transactions", "/agent/tickets/transactions"})
    public String transactions(Authentication auth, Model model) {
        AgentLocal agent = getAgent(auth);
        if (agent == null) return "redirect:/login";
        model.addAttribute("agent", agent);

        Long userId = agent.getUser() != null ? agent.getUser().getId() : -1L;
        List<VenteTicket> ventes = venteService.getAllVentes().stream()
                .filter(v -> v.getUser() != null && v.getUser().getId().equals(userId))
                .sorted((a, b) -> {
                    if (b.getDateVente() == null) return -1;
                    if (a.getDateVente() == null) return  1;
                    return b.getDateVente().compareTo(a.getDateVente());
                })
                .collect(Collectors.toList());

        model.addAttribute("transactions", ventes);
        double total = ventes.stream()
                .mapToDouble(v -> v.getMontantTotal() != null ? v.getMontantTotal() : 0).sum();
        model.addAttribute("totalRevenu", String.format("%.2f", total));

        int totalTickets = ventes.stream()
                .mapToInt(v -> v.getNombreTicket() != null ? v.getNombreTicket() : 0).sum();
        model.addAttribute("totalTicketsVendus", totalTickets);

        return "agent/transactions";
    }

    // ═══════════════════════════════════════════════
    // RAPPORT — GET /agent/rapports
    // ═══════════════════════════════════════════════
    @GetMapping("/agent/rapports")
    public String rapports(Authentication auth, Model model) {
        AgentLocal agent = getAgent(auth);
        if (agent == null) return "redirect:/login";
        model.addAttribute("agent", agent);

        Long userId = agent.getUser() != null ? agent.getUser().getId() : -1L;
        List<VenteTicket> ventes = venteService.getAllVentes().stream()
                .filter(v -> v.getUser() != null && v.getUser().getId().equals(userId))
                .collect(Collectors.toList());

        model.addAttribute("totalVentes",  ventes.size());
        model.addAttribute("totalTickets", ventes.stream().mapToInt(VenteTicket::getNombreTicket).sum());
        model.addAttribute("totalRevenu",  String.format("%.2f",
                ventes.stream().mapToDouble(v -> v.getMontantTotal() != null ? v.getMontantTotal() : 0).sum()));
        model.addAttribute("ventesJour", ventes.stream()
                .filter(v -> v.getDateVente() != null && v.getDateVente().toLocalDate().equals(LocalDate.now()))
                .count());
        model.addAttribute("ventes", ventes);

        return "agent/rapports";
    }

    // ═══════════════════════════════════════════════
    // CHANJE MOT DE PASSE — GET + POST
    // ✅ Konpatib ak AgentPasswordController
    // ═══════════════════════════════════════════════
    @GetMapping("/agent/change-password")
    public String showChangePasswordForm(Authentication auth, Model model) {
        addAgentToModel(auth, model);
        return "agent/change-password";
    }

    @PostMapping("/agent/change-password")
    public String changePassword(
            @RequestParam String oldPassword,
            @RequestParam String newPassword,
            Authentication auth, Model model) {

        addAgentToModel(auth, model);
        User user = userRepository.findByUsername(auth.getName()).orElseThrow();

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            model.addAttribute("error", "Ancien mot de passe incorrect !");
            return "agent/change-password";
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        model.addAttribute("success", "Mot de passe modifié avec succès !");
        return "agent/change-password";
    }
}