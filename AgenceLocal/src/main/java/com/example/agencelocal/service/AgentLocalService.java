package com.example.agencelocal.service;

import com.example.agencelocal.model.AgentLocal;
import com.example.agencelocal.model.User;
import com.example.agencelocal.repository.AgentLocalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AgentLocalService {

    @Autowired
    private AgentLocalRepository agentLocalRepo;

    public List<AgentLocal> getAllAgents() {
        return agentLocalRepo.findAll();
    }

    public AgentLocal getAgent(Long id) {
        return agentLocalRepo.findById(id).orElse(null);
    }

    public AgentLocal addAgent(AgentLocal agent) {
        agent.setDateAjout(LocalDate.now());
        return agentLocalRepo.save(agent);
    }

    public void deleteAgent(Long id) {
        agentLocalRepo.deleteById(id);
    }

    // ✅ Implementé — chache agent pa User li
    public AgentLocal findByUser(User user) {
        return agentLocalRepo.findByUser(user).orElse(null);
    }
}