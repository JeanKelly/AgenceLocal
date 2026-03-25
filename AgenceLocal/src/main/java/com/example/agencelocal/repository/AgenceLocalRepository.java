package com.example.agencelocal.repository;

import com.example.agencelocal.model.AgenceLocal;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgenceLocalRepository extends JpaRepository<AgenceLocal, String> {
}