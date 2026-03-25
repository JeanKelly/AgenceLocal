package com.example.agencelocal.controller;

import com.example.agencelocal.model.EvenementLocal;
import com.example.agencelocal.model.Role;
import com.example.agencelocal.repository.EvenementRepository;
import com.example.agencelocal.service.AgentLocalService;
import com.example.agencelocal.service.EvenementService;
import com.example.agencelocal.repository.UserRepository;
import com.example.agencelocal.repository.VenteTicketRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminDashboardController {

    @Autowired
    private EvenementService evenementService;
    @Autowired
    private AgentLocalService agentService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private EvenementRepository evenementRepository;
    @Autowired
    private VenteTicketRepository venteTicketRepository;

    // 📊 RAPPORTS
    @GetMapping("/admin/rapports")
    public String rapports(Model model) {
        model.addAttribute("events", evenementService.getAllEvents());
        model.addAttribute("agents", agentService.getAllAgents());
        model.addAttribute("users", userRepository.findAll());
        return "admin/rapports";
    }

    // 📊 GENERE RAPÒ — /admin/rapports/generer
    @GetMapping("/admin/rapports/generer")
    public String genererRapport(Model model, Authentication authentication) {
        model.addAttribute("totalUsers",     userRepository.count());
        model.addAttribute("totalAgents",    userRepository.countByRole(Role.ROLE_AGENT));
        model.addAttribute("totalEvents",    evenementRepository.count());
        model.addAttribute("totalVentes",    venteTicketRepository.count());
        model.addAttribute("events",         evenementService.getAllEvents());
        model.addAttribute("agents",         agentService.getAllAgents());
        model.addAttribute("users",          userRepository.findAll());
        model.addAttribute("derniersEvents", evenementRepository.findTop5ByOrderByDateDebutDesc());
        if (authentication != null) {
            String username = authentication.getName();
            userRepository.findByUsername(username).ifPresent(u -> model.addAttribute("user", u));
        }
        return "admin/rapports/generer";
    }

    // 👥 UTILISATEURS
    @GetMapping("/admin/utilisateurs")
    public String utilisateurs(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "admin/utilisateurs";
    }

    // 📈 STATISTIQUES
    @GetMapping("/statistiques")
    public String statistiques(Model model) {
        model.addAttribute("nbUsers", userRepository.count());
        model.addAttribute("nbAgents", agentService.getAllAgents().size());
        model.addAttribute("nbEvents", evenementService.getAllEvents().size());
        return "admin/statistiques";
    }

    // ⚙️ PARAMETRES
    @GetMapping("/parametres")
    public String parametres() {
        return "admin/parametres";
    }

    // ⚙️ PANEL
    @GetMapping("/admin/panel")
    public String panel(Model model, Authentication authentication) {
        model.addAttribute("totalUsers",  userRepository.count());
        model.addAttribute("totalAgents", userRepository.countByRole(Role.ROLE_AGENT));
        model.addAttribute("totalEvents", evenementRepository.count());
        model.addAttribute("totalVentes", venteTicketRepository.count());
        if (authentication != null) {
            String username = authentication.getName();
            userRepository.findByUsername(username).ifPresent(u -> model.addAttribute("user", u));
        }
        return "admin/panel";
    }

    // 📊 DASHBOARD
    @GetMapping("/admin/dashboard")
    public String dashboard(Model model) {
        long totalUsers   = userRepository.count();
        long totalEvents  = evenementRepository.count();
        long totalVentes  = venteTicketRepository.count();
        long totalAgents  = userRepository.countByRole(Role.ROLE_AGENT);
        long totalClients = userRepository.countByRole(Role.ROLE_USER);
        List<EvenementLocal> derniersEvents = evenementRepository.findTop5ByOrderByDateDebutDesc();
        model.addAttribute("totalUsers",   totalUsers);
        model.addAttribute("totalEvents",  totalEvents);
        model.addAttribute("totalVentes",  totalVentes);
        model.addAttribute("totalAgents",  totalAgents);
        model.addAttribute("totalClients", totalClients);
        model.addAttribute("events",       derniersEvents);
        return "admin/dashboard";
    }
}