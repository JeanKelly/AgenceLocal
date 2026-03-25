package com.example.agencelocal.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "agent_local")
public class AgentLocal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;
    private String nom;
    private String prenom;
    private String sexe;
    private LocalDate dateNaissance;
    private String telephone;
    private String adresse;
    
    private LocalDate dateAjout;
 
        // 🔥 AJOUTE SA
    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    
    @ManyToOne
    @JoinColumn(name = "code_agence_local")
    private AgenceLocal agenceLocal;
    
    
    // ================= Getters & Setters =================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getSexe() { return sexe; }
    public void setSexe(String sexe) { this.sexe = sexe; }

    public LocalDate getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(LocalDate dateNaissance) { this.dateNaissance = dateNaissance; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public LocalDate getDateAjout() { return dateAjout; }
    public void setDateAjout(LocalDate dateAjout) { this.dateAjout = dateAjout; }

    public AgenceLocal getAgenceLocal() { return agenceLocal; }
    public void setAgenceLocal(AgenceLocal agenceLocal) { this.agenceLocal = agenceLocal; }
    
    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }


}