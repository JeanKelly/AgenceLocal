package com.example.agencelocal.controller;

import com.example.agencelocal.model.User;
import com.example.agencelocal.model.Role;
import com.example.agencelocal.model.EvenementLocal;
import com.example.agencelocal.model.VenteTicket;
import com.example.agencelocal.service.EvenementService;
import com.example.agencelocal.service.UserService;
import com.example.agencelocal.service.VenteTicketService;
import com.example.agencelocal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.beans.PropertyEditorSupport;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class UserController {

    @Autowired private UserService userService;
    @Autowired private EvenementService evenementService;
    @Autowired private UserRepository userRepository;
    @Autowired private VenteTicketService venteTicketService;

    private final String ADMIN_SECRET = "ModPassAdmin123!";
    private User pendingAdmin;

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(Role.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                if (text == null || text.isBlank()) setValue(Role.ROLE_USER);
                else setValue(Role.valueOf(text.trim()));
            }
        });
    }

    // ========== REDIRECTION PAGE RACINE ==========
    @GetMapping("/")
    public String redirectToHome(Authentication authentication) {
        if (authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")))
            return "redirect:/homeAdmin";
        else if (authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT")))
            return "redirect:/homeAgent";
        else if (authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")))
            return "redirect:/homeUser";
        return "redirect:/login";
    }

    // ================= REGISTER ===================
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") User user, Model model) {
        boolean userExists = userService.userExists(user.getUsername(), user.getEmail());
        if (userExists) {
            model.addAttribute("errorMessage",
                "Un compte avec ce nom d'utilisateur ou cet e-mail existe déjà.");
            return "register";
        }
        if (user.getRole() == null) user.setRole(Role.ROLE_USER);
        if (user.getRole() == Role.ROLE_ADMIN) {
            pendingAdmin = user;
            return "redirect:/verify-admin-password";
        }
        userService.createUser(user);
        return "redirect:/login";
    }

    @GetMapping("/verify-admin-password")
    public String showAdminPasswordPage() { return "verifyAdminPassword"; }

    @PostMapping("/verify-admin-password")
    public String verifyAdminPassword(@RequestParam String adminPassword, Model model) {
        if (adminPassword.equals(ADMIN_SECRET)) {
            userService.createUser(pendingAdmin);
            pendingAdmin = null;
            return "redirect:/login";
        }
        model.addAttribute("errorMessage", "Mot de passe administrateur incorrect.");
        return "verifyAdminPassword";
    }

    @GetMapping("/login")
    public String showLoginPage() { return "login"; }

    // ================= HOME USER ===================
    @GetMapping("/homeUser")
    public String showUserHomePage(Authentication authentication, Model model) {
        if (authentication == null) return "redirect:/login";

        String identifier = authentication.getName();
        User user = userRepository.findByUsername(identifier)
                .orElseGet(() -> userRepository.findByEmail(identifier).orElse(null));
        if (user == null) throw new RuntimeException("Utilisateur non trouvé !");

        model.addAttribute("user", user);

        // ✅ Evenman aktif yo — menm done admin kreye yo
        List<EvenementLocal> allEvents = evenementService.getAllEvents();
        List<EvenementLocal> activeEvents = allEvents.stream()
                .filter(EvenementLocal::isActif)
                .collect(Collectors.toList());
        model.addAttribute("events", allEvents);
        model.addAttribute("activeEvents", activeEvents);

        // ✅ Stats achat user la
        try {
            List<VenteTicket> ventes = venteTicketService.getVentesByUser(user.getId());
            int totalTickets = ventes.stream().mapToInt(VenteTicket::getNombreTicket).sum();
            double totalDepense = ventes.stream()
                    .mapToDouble(v -> v.getMontantTotal() != null ? v.getMontantTotal() : 0).sum();
            model.addAttribute("totalTicketsAchetes", totalTickets);
            model.addAttribute("totalDepense", String.format("%.2f", totalDepense));
        } catch (Exception e) {
            model.addAttribute("totalTicketsAchetes", 0);
            model.addAttribute("totalDepense", "0.00");
        }

        return "homeUser";
    }

    // ================= HOME ADMIN ==================
    @GetMapping({"/homeAdmin", "/admin/homeAdmin"})
    public String showAdminHomePage(Authentication authentication, Model model) {
        if (authentication == null) return "redirect:/login";

        String identifier = authentication.getName();
        User user = userRepository.findByUsername(identifier)
                .orElseGet(() -> userRepository.findByEmail(identifier).orElse(null));

        if (user == null) model.addAttribute("message", "Bienvenue Administrateur!");
        else model.addAttribute("user", user);

        List<EvenementLocal> allEvents = evenementService.getAllEvents();
        model.addAttribute("events", allEvents);
        model.addAttribute("activeEvents", allEvents.stream()
                .filter(EvenementLocal::isActif).collect(Collectors.toList()));
        model.addAttribute("agents", userRepository.findByRole(Role.ROLE_AGENT));

        // ✅ Stats vant pou admin
        try {
            List<VenteTicket> toutesVentes = venteTicketService.getAllVentes();
            model.addAttribute("totalVentesAdmin", toutesVentes.size());
            double revenueTotal = toutesVentes.stream()
                    .mapToDouble(v -> v.getMontantTotal() != null ? v.getMontantTotal() : 0).sum();
            model.addAttribute("revenueTotal", String.format("%.2f", revenueTotal));
        } catch (Exception e) {
            model.addAttribute("totalVentesAdmin", 0);
            model.addAttribute("revenueTotal", "0.00");
        }

        return "homeAdmin";
    }

    // ================= ACHTE TICKET — GET ===================
    @GetMapping("/evenements/{id}/acheter")
    public String showAchatForm(@PathVariable Long id,
                                 Authentication authentication,
                                 Model model) {
        if (authentication == null) return "redirect:/login";

        String identifier = authentication.getName();
        User user = userRepository.findByUsername(identifier)
                .orElseGet(() -> userRepository.findByEmail(identifier).orElse(null));
        model.addAttribute("user", user);

        evenementService.getEventById(id).ifPresent(e -> model.addAttribute("evenement", e));

        return "acheter";
    }

    // ================= ACHTE TICKET — POST ===================
    @PostMapping("/evenements/{id}/acheter")
    public String acheterTicket(@PathVariable Long id,
                                 @RequestParam(defaultValue = "1") Integer quantite,
                                 Authentication authentication,
                                 Model model) {
        if (authentication == null) return "redirect:/login";

        String identifier = authentication.getName();
        User user = userRepository.findByUsername(identifier)
                .orElseGet(() -> userRepository.findByEmail(identifier).orElse(null));
        model.addAttribute("user", user);

        try {
            VenteTicket vente = venteTicketService.vendreTicket(id, quantite, authentication.getName());
            model.addAttribute("venteReussie", true);
            model.addAttribute("venteId", vente.getId());
            model.addAttribute("ticketCode", vente.getTicketCode());
            model.addAttribute("successMessage",
                    "✅ Achat confirmé ! " + quantite + " ticket(s) réservé(s). Code : " + vente.getTicketCode());
        } catch (Exception e) {
            model.addAttribute("venteReussie", false);
            model.addAttribute("errorMessage", "❌ " + e.getMessage());
        }

        // Re-chaje evenman pou paj la
        evenementService.getEventById(id).ifPresent(ev -> model.addAttribute("evenement", ev));

        return "acheter";
    }

    // ================= UPLOAD FOTO PROFIL — USER ===================
    @PostMapping("/user/uploadProfileImage")
    public String uploadProfileImage(
            @RequestParam("profileImage") MultipartFile file,
            Authentication authentication) {

        if (file == null || file.isEmpty()) return "redirect:/homeUser?error=empty";
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) return "redirect:/homeUser?error=invalidtype";
        if (file.getSize() > 5 * 1024 * 1024) return "redirect:/homeUser?error=tooLarge";

        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            Path uploadPath = Paths.get("uploads/profile/");
            if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);

            String ext = (file.getOriginalFilename() != null && file.getOriginalFilename().contains("."))
                    ? file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".")) : ".jpg";
            String filename = username + "_" + System.currentTimeMillis() + ext;

            if (user.getProfileImage() != null && !user.getProfileImage().isEmpty()) {
                try { Files.deleteIfExists(Paths.get(user.getProfileImage().replaceFirst("^/", ""))); }
                catch (Exception ignored) {}
            }
            Files.copy(file.getInputStream(), uploadPath.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
            user.setProfileImage("/uploads/profile/" + filename);
            userRepository.save(user);
            return "redirect:/homeUser?success=photo";
        } catch (IOException e) {
            e.printStackTrace();
            return "redirect:/homeUser?error=upload";
        }
    }

    // ================= UPLOAD FOTO PROFIL — ADMIN ==================
    @PostMapping("/admin/uploadProfileImage")
    public String uploadAdminProfileImage(
            @RequestParam("profileImage") MultipartFile file,
            Authentication authentication) {

        if (file == null || file.isEmpty()) return "redirect:/homeAdmin?error=empty";
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) return "redirect:/homeAdmin?error=invalidtype";
        if (file.getSize() > 5 * 1024 * 1024) return "redirect:/homeAdmin?error=tooLarge";

        try {
            String username = authentication.getName();
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

            Path uploadPath = Paths.get("uploads/profile/");
            if (!Files.exists(uploadPath)) Files.createDirectories(uploadPath);

            String ext = (file.getOriginalFilename() != null && file.getOriginalFilename().contains("."))
                    ? file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".")) : ".jpg";
            String filename = username + "_" + System.currentTimeMillis() + ext;

            if (user.getProfileImage() != null && !user.getProfileImage().isEmpty()) {
                try { Files.deleteIfExists(Paths.get(user.getProfileImage().replaceFirst("^/", ""))); }
                catch (Exception ignored) {}
            }
            Files.copy(file.getInputStream(), uploadPath.resolve(filename), StandardCopyOption.REPLACE_EXISTING);
            user.setProfileImage("/uploads/profile/" + filename);
            userRepository.save(user);
            return "redirect:/homeAdmin?success=photo";
        } catch (IOException e) {
            e.printStackTrace();
            return "redirect:/homeAdmin?error=upload";
        }
    }

    // ================= PAGES STATIK — aksesib pou tout moun ===================
    // Konekte oswa pa konekte — paj yo ouvri san pwoblèm
    // Si konekte — non itilizatè afiche nan paj la

    @GetMapping("/aide")
    public String aide(Authentication authentication, Model model) {
        addUserToModel(authentication, model);
        return "aide";
    }

    @GetMapping("/contact")
    public String contact(Authentication authentication, Model model) {
        addUserToModel(authentication, model);
        return "contact";
    }

    @PostMapping("/contact/envoyer")
    public String envoyerContact(
            @RequestParam String nom,
            @RequestParam String email,
            @RequestParam String sujet,
            @RequestParam String message) {
        // TODO: voye email si ou vle
        return "redirect:/contact?success=true";
    }

    @GetMapping("/confidentialite")
    public String confidentialite(Authentication authentication, Model model) {
        addUserToModel(authentication, model);
        return "confidentialite";
    }

    @GetMapping("/documentation")
    public String documentation(Authentication authentication, Model model) {
        addUserToModel(authentication, model);
        return "documentation";
    }

    // ================= HELPER — ajoute user nan model si konekte ===================
    private void addUserToModel(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {
            userRepository.findByUsername(authentication.getName())
                    .ifPresent(u -> model.addAttribute("user", u));
        }
    }                  
}