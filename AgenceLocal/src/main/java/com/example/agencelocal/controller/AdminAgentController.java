package com.example.agencelocal.controller;

import com.example.agencelocal.model.User;
import com.example.agencelocal.model.Role;
import com.example.agencelocal.model.AgentLocal;
import com.example.agencelocal.repository.UserRepository;
import com.example.agencelocal.service.AgentLocalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAgentController {

    @Autowired
    private AgentLocalService agentLocalService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ===============================
    // LISTE AGENTS
    // ===============================
    @GetMapping("/agents")
    public String listAgents(Model model) {
        model.addAttribute("agents", agentLocalService.getAllAgents());
        return "admin/agents";
    }

    // ===============================
    // FORM AJOUT AGENT (/add ak /creer — toulede fonksyone)
    // ===============================
    @GetMapping({"/agents/add", "/agents/creer"})  //
    public String showAgentForm(Model model) {
        model.addAttribute("agentLocal", new AgentLocal());
        return "admin/addAgent";
    }

    // ===============================
    // AJOUT AGENT
    // ===============================
    @PostMapping({"/agents/add", "/agents/creer"})
    public String addAgent(@ModelAttribute AgentLocal agentLocal) {
    User user = new User();
    user.setUsername(agentLocal.getEmail());
    user.setEmail(agentLocal.getEmail());
    user.setRole(Role.ROLE_AGENT);
    user.setPassword(passwordEncoder.encode("Agent123!"));
    user.setSexe(agentLocal.getSexe()); // ✅ Pase sexe agent bay user
    userRepository.save(user);

    agentLocal.setUser(user);
    agentLocalService.addAgent(agentLocal);
    return "redirect:/admin/agents";
}
    // ===============================
    // DELETE AGENT
    // ===============================
    @GetMapping("/agents/delete/{id}")
    public String deleteAgent(@PathVariable Long id) {
        agentLocalService.deleteAgent(id);
        return "redirect:/admin/agents";
    }
}