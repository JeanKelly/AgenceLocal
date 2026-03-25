package com.example.agencelocal.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "vente_ticket")
public class VenteTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(nullable = false)
    private Integer nombreTicket;

    @NotNull
    @Column(nullable = false)
    private Double prixAchatUnitaire;

    @NotNull
    @Column(nullable = false)
    private Double prixVenteUnitaire;

    @Column(nullable = false)
    private Double montantTotal;

    @Column(nullable = false)
    private LocalDateTime dateVente;

    // ✅ UUID inik pou chak vant — itilize nan QR code pou validasyon
    @Column(unique = true, nullable = false, length = 36)
    private String ticketCode;

    // ================= RELATIONS =================
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evenement_id", nullable = false)
    private EvenementLocal evenement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agence_code", referencedColumnName = "code", nullable = false)
    private AgenceLocal agenceLocal;

    // ================= LOGIC =================
    @PrePersist
    public void prePersist() {
        this.dateVente  = LocalDateTime.now();
        // Jenere UUID inik si pa gen yon deja
        if (this.ticketCode == null || this.ticketCode.isBlank()) {
            this.ticketCode = UUID.randomUUID().toString().toUpperCase();
        }
        calculMontant();
    }

    @PreUpdate
    public void preUpdate() {
        calculMontant();
    }

    private void calculMontant() {
        if (nombreTicket != null && prixVenteUnitaire != null) {
            this.montantTotal = nombreTicket * prixVenteUnitaire;
        } else {
            this.montantTotal = 0.0;
        }
    }

    // ================= GETTERS & SETTERS =================
    public Long getId() { return id; }

    public Integer getNombreTicket() { return nombreTicket; }
    public void setNombreTicket(Integer nombreTicket) { this.nombreTicket = nombreTicket; }

    public Double getPrixAchatUnitaire() { return prixAchatUnitaire; }
    public void setPrixAchatUnitaire(Double prixAchatUnitaire) { this.prixAchatUnitaire = prixAchatUnitaire; }

    public Double getPrixVenteUnitaire() { return prixVenteUnitaire; }
    public void setPrixVenteUnitaire(Double prixVenteUnitaire) { this.prixVenteUnitaire = prixVenteUnitaire; }

    public Double getMontantTotal() { return montantTotal; }

    public LocalDateTime getDateVente() { return dateVente; }

    public String getTicketCode() { return ticketCode; }
    public void setTicketCode(String ticketCode) { this.ticketCode = ticketCode; }

    public EvenementLocal getEvenement() { return evenement; }
    public void setEvenement(EvenementLocal evenement) { this.evenement = evenement; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public AgenceLocal getAgenceLocal() { return agenceLocal; }
    public void setAgenceLocal(AgenceLocal agenceLocal) { this.agenceLocal = agenceLocal; }
}