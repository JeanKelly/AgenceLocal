package com.example.agencelocal.model;

import jakarta.persistence.*;

@Entity
@Table(name = "agence_local")
public class AgenceLocal {

    @Id
    @Column(name = "code", nullable = false)
    private String code;  // ✅ PK = varchar(255), matche baz done a

    @Column(nullable = false)
    private String nomAgence;
    private String adresseAgence;
    private String emailAgence;
    private String telephoneAgence;
    private String siteWebAgence;
    private String nomProprietaire;
    private String prenomProprietaire;
    private String sexeProprietaire;
    private String emailProprietaire;
    private String telephoneProprietaire;

    // ===== GETTERS & SETTERS =====

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    // Konpatibilite ak kòd ki rele getId() / setId()
    public String getId() { return code; }
    public void setId(String id) { this.code = id; }

    public String getNomAgence() { return nomAgence; }
    public void setNomAgence(String nomAgence) { this.nomAgence = nomAgence; }

    public String getAdresseAgence() { return adresseAgence; }
    public void setAdresseAgence(String adresseAgence) { this.adresseAgence = adresseAgence; }

    public String getEmailAgence() { return emailAgence; }
    public void setEmailAgence(String emailAgence) { this.emailAgence = emailAgence; }

    public String getTelephoneAgence() { return telephoneAgence; }
    public void setTelephoneAgence(String telephoneAgence) { this.telephoneAgence = telephoneAgence; }

    public String getSiteWebAgence() { return siteWebAgence; }
    public void setSiteWebAgence(String siteWebAgence) { this.siteWebAgence = siteWebAgence; }

    public String getNomProprietaire() { return nomProprietaire; }
    public void setNomProprietaire(String nomProprietaire) { this.nomProprietaire = nomProprietaire; }

    public String getPrenomProprietaire() { return prenomProprietaire; }
    public void setPrenomProprietaire(String prenomProprietaire) { this.prenomProprietaire = prenomProprietaire; }

    public String getSexeProprietaire() { return sexeProprietaire; }
    public void setSexeProprietaire(String sexeProprietaire) { this.sexeProprietaire = sexeProprietaire; }

    public String getEmailProprietaire() { return emailProprietaire; }
    public void setEmailProprietaire(String emailProprietaire) { this.emailProprietaire = emailProprietaire; }

    public String getTelephoneProprietaire() { return telephoneProprietaire; }
    public void setTelephoneProprietaire(String telephoneProprietaire) { this.telephoneProprietaire = telephoneProprietaire; }
}