package com.example.agencelocal.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;

/**
*/
@JsonIgnoreProperties(ignoreUnknown = true)
public class CentralEventDTO {

    // ✅ Champ vye kòd ou a te gen deja
    private Long    id;
    private String  nom;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Double  prix;          // prixAchat orijinal
    private Integer nombreTickets;
    private String  photoUrl;

    // ✅ Nouvo champ ajoute
    private String  titre;         // si santral voye titre separe
    private String  description;
    private String  categorie;
    private Double  prixVente;     // si santral voye prix vente separe
    private Double  prixAchat;     // alias pou prix
    private boolean actif = true;  // defaut aktif

    // ================= GETTERS & SETTERS =================
    public Long getId()               { return id; }
    public void setId(Long id)        { this.id = id; }

    public String getNom()            { return nom; }
    public void setNom(String nom)    { this.nom = nom; }

    public String getTitre()          { return titre != null ? titre : nom; }
    public void setTitre(String v)    { this.titre = v; }

    public String getDescription()    { return description; }
    public void setDescription(String v) { this.description = v; }

    public String getCategorie()      { return categorie; }
    public void setCategorie(String v) { this.categorie = v; }

    public LocalDate getDateDebut()   { return dateDebut; }
    public void setDateDebut(LocalDate v) { this.dateDebut = v; }

    public LocalDate getDateFin()     { return dateFin; }
    public void setDateFin(LocalDate v) { this.dateFin = v; }

    // prix — retounen prixAchat si prix null
    public Double getPrix()           { return prix != null ? prix : prixAchat; }
    public void setPrix(Double v)     { this.prix = v; }

    public Double getPrixAchat()      { return prixAchat != null ? prixAchat : prix; }
    public void setPrixAchat(Double v) { this.prixAchat = v; }

    public Double getPrixVente()      { return prixVente != null ? prixVente : prix; }
    public void setPrixVente(Double v) { this.prixVente = v; }

    public Integer getNombreTickets() { return nombreTickets; }
    public void setNombreTickets(Integer v) { this.nombreTickets = v; }

    public String getPhotoUrl()       { return photoUrl; }
    public void setPhotoUrl(String v) { this.photoUrl = v; }

    public boolean isActif()          { return actif; }
    public void setActif(boolean v)   { this.actif = v; }
}