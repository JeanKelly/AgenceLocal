package com.example.agencelocal.repository;

import com.example.agencelocal.model.EvenementLocal;
import com.example.agencelocal.model.AgenceLocal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public interface EvenementRepository extends JpaRepository<EvenementLocal, Long> {


    // Tout event ki aktif (pou ROLE_USER / client)
    List<EvenementLocal> findByActifTrue();

    // Chèche pa kategori
    List<EvenementLocal> findByCategorieIgnoreCase(String categorie);

    // Chèche pa non (keywords)
    List<EvenementLocal> findByNomContainingIgnoreCase(String keyword);

    // Chèche pa objè agence (si janm nesesè)
    List<EvenementLocal> findByAgenceLocal(AgenceLocal agenceLocal);

    Optional<EvenementLocal> findByCentralEventId(Long centralEventId);

    public List<EvenementLocal> findTop5ByOrderByDateDebutDesc();
}