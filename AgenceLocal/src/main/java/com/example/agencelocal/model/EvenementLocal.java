package com.example.agencelocal.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

@Entity
@Table(name = "evenement_local")
public class EvenementLocal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le titre est obligatoire")
    @Column(nullable = false)
    private String titre;

    @Column(length = 2000)
    private String description;

    private String nom;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Double prixAchat;
    private Double prixVente;
    private Integer nombreTickets;
    private boolean actif;

    // ✅ URL foto depi entènèt
    @Column(length = 1000)
    private String photoUrl;

    // ✅ NON FICHYE foto uploade depi laptop/telefòn
    @Column(name = "image_file_name")
    private String imageFileName;

    private Long centralEventId;

    @Column(nullable = false)
    private String categorie;

    // ================= RELATION AVEC AGENCE =================
    @ManyToOne
    @JoinColumn(name = "agence_code", referencedColumnName = "code")
    private AgenceLocal agenceLocal;

    // ================= GETTERS & SETTERS =================
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) {
        this.titre = titre;
        this.nom = titre;
    }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getNom() { return nom != null ? nom : titre; }
    public void setNom(String nom) { this.nom = nom; }

    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }

    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }

    public Double getPrixAchat() { return prixAchat; }
    public void setPrixAchat(Double prixAchat) { this.prixAchat = prixAchat; }

    public Double getPrixVente() { return prixVente; }
    public void setPrixVente(Double prixVente) { this.prixVente = prixVente; }

    public Integer getNombreTickets() { return nombreTickets; }
    public void setNombreTickets(Integer nombreTickets) { this.nombreTickets = nombreTickets; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    // ✅ Getter/Setter pou imageFileName
    public String getImageFileName() { return imageFileName; }
    public void setImageFileName(String imageFileName) { this.imageFileName = imageFileName; }

    public Long getCentralEventId() { return centralEventId; }
    public void setCentralEventId(Long centralEventId) { this.centralEventId = centralEventId; }

    public AgenceLocal getAgenceLocal() { return agenceLocal; }
    public void setAgenceLocal(AgenceLocal agenceLocal) { this.agenceLocal = agenceLocal; }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    // ✅ Helper — retounen URL foto kèlkeswa sous la
    public String getPhotoDisplay() {
        if (imageFileName != null && !imageFileName.isEmpty()) {
            return "/uploads/events/" + imageFileName;
        }
        return photoUrl;
    }
}