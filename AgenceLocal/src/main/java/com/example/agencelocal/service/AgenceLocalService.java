package com.example.agencelocal.service;

import com.example.agencelocal.model.AgenceLocal;
import com.example.agencelocal.repository.AgenceLocalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AgenceLocalService {

    @Autowired
    private AgenceLocalRepository agenceLocalRepository;

    // ===============================
    // RETOURNER SEL AGENCE NAN SYSTEM LAN
    // ===============================
    public AgenceLocal getAgence() {
        return agenceLocalRepository.findAll()
                .stream()
                .findFirst()
                .orElse(null);
    }

    // ===============================
    // CREER OU UPDATE AGENCE
    // ===============================
    public AgenceLocal saveAgence(AgenceLocal agence) {
        // Si deja gen yon agence, nou kenbe menm ID a
        AgenceLocal existing = getAgence();
        if (existing != null) {
            agence.setId(existing.getId()); // ✅ Integer → Integer, pa gen pwoblèm
        }
        return agenceLocalRepository.save(agence);
    }

    // ===============================
    // VERIFIE SI AGENCE EXISTE
    // ===============================
    public boolean agenceExists() {
        return agenceLocalRepository.count() > 0;
    }

    public Object getAllAgences() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
