package com.example.agencelocal.repository;

import com.example.agencelocal.model.User;
import com.example.agencelocal.model.Role;
import com.example.agencelocal.model.AgenceLocal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Rechèch pa username
    Optional<User> findByUsername(String username);

    // Rechèch pa email
    Optional<User> findByEmail(String email);

    // Verifye si username egziste
    boolean existsByUsername(String username);

    // Verifye si email egziste
    boolean existsByEmail(String email);

    // ✅ Lis itilizatè pa wòl — Role enum sèlman (retire duplikat String la)
    List<User> findByRole(Role role);

    // ✅ Filtre pa wòl ak agence — Role enum
    List<User> findByRoleAndAgenceLocal(Role role, AgenceLocal agenceLocal);

    // ✅ Konte pa wòl — Role enum
    long countByRole(Role role);
}