package com.fisiofino.model;

import java.time.LocalDate;

public class Pacient {
    private int idPatient;
    private String nom;
    private String cognoms;
    private String dniNie;
    private LocalDate dataNaixement;
    private String genere;
    private String adreca;
    private String ciutat;
    private String codiPostal;
    private String pais;
    private String telefon;
    private String mail;

    public Pacient() {
    }

    public Pacient(int idPatient, String nom, String cognoms, String dniNie, LocalDate dataNaixement, String genere, String adreca, String ciutat, String codiPostal, String pais, String telefon, String mail) {
        this.idPatient = idPatient;
        this.nom = nom;
        this.cognoms = cognoms;
        this.dniNie = dniNie;
        this.dataNaixement = dataNaixement;
        this.genere = genere;
        this.adreca = adreca;
        this.ciutat = ciutat;
        this.codiPostal = codiPostal;
        this.pais = pais;
        this.telefon = telefon;
        this.mail = mail;
    }

    public int getIdPatient() {
        return idPatient;
    }

    public void setIdPatient(int idPatient) {
        this.idPatient = idPatient;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getCognoms() {
        return cognoms;
    }

    public void setCognoms(String cognoms) {
        this.cognoms = cognoms;
    }

    public String getDniNie() {
        return dniNie;
    }

    public void setDniNie(String dniNie) {
        this.dniNie = dniNie;
    }

    public LocalDate getDataNaixement() {
        return dataNaixement;
    }

    public void setDataNaixement(LocalDate dataNaixement) {
        this.dataNaixement = dataNaixement;
    }

    public String getGenere() {
        return genere;
    }

    public void setGenere(String genere) {
        this.genere = genere;
    }

    public String getAdreca() {
        return adreca;
    }

    public void setAdreca(String adreca) {
        this.adreca = adreca;
    }

    public String getCiutat() {
        return ciutat;
    }

    public void setCiutat(String ciutat) {
        this.ciutat = ciutat;
    }

    public String getCodiPostal() {
        return codiPostal;
    }

    public void setCodiPostal(String codiPostal) {
        this.codiPostal = codiPostal;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

    @Override
    public String toString() {
        return "idPatient=" + idPatient
                + ", " + "nom=" + nom
                + ", " + "cognoms=" + cognoms
                + ", " + "dniNie=" + dniNie
                + ", " + "dataNaixement=" + dataNaixement
                + ", " + "genere=" + genere
                + ", " + "adreca=" + adreca
                + ", " + "ciutat=" + ciutat
                + ", " + "codiPostal=" + codiPostal
                + ", " + "pais=" + pais
                + ", " + "telefon=" + telefon
                + ", " + "mail=" + mail;
    }
}
