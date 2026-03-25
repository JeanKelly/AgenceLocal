package com.example.agencelocal.repository;

import com.example.agencelocal.model.AgentLocal;
import com.example.agencelocal.model.AgenceLocal;
import com.example.agencelocal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AgentLocalRepository extends JpaRepository<AgentLocal, Long> {

    @Query(value = "SELECT * FROM agent_local a WHERE a.code_agence_local = :codeAgence", nativeQuery = true)
    List<AgentLocal> findByCodeAgence(@Param("codeAgence") String codeAgence);

    List<AgentLocal> findByAgenceLocal(AgenceLocal agenceLocal);

    // ✅ Chache agent pa User li — Spring Data jenere query otomatikman
    Optional<AgentLocal> findByUser(User user);
}