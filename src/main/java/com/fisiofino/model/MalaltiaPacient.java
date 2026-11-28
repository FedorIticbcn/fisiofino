package com.fisiofino.model;

public class MalaltiaPacient {
    private int idDiagnostic;
    private int idPatient;
    private String dniPacient;
    private String nomPacient;
    private String cognomsPacient;
    private String snomedCode;
    private String nomMalaltia;
    private String status;
    private String tractament;

    public MalaltiaPacient() {
    }

    public MalaltiaPacient(int idDiagnostic, int idPatient, String dniPacient, String nomPacient, String cognomsPacient, String snomedCode, String nomMalaltia, String status, String tractament) {
        this.idDiagnostic = idDiagnostic;
        this.idPatient = idPatient;
        this.dniPacient = dniPacient;
        this.nomPacient = nomPacient;
        this.cognomsPacient = cognomsPacient;
        this.snomedCode = snomedCode;
        this.nomMalaltia = nomMalaltia;
        this.status = status;
        this.tractament = tractament;
    }

    public int getIdDiagnostic() {
        return idDiagnostic;
    }

    public void setIdDiagnostic(int idDiagnostic) {
        this.idDiagnostic = idDiagnostic;
    }

    public int getIdPatient() {
        return idPatient;
    }

    public void setIdPatient(int idPatient) {
        this.idPatient = idPatient;
    }

    public String getDniPacient() {
        return dniPacient;
    }

    public void setDniPacient(String dniPacient) {
        this.dniPacient = dniPacient;
    }

    public String getNomPacient() {
        return nomPacient;
    }

    public void setNomPacient(String nomPacient) {
        this.nomPacient = nomPacient;
    }

    public String getCognomsPacient() {
        return cognomsPacient;
    }

    public void setCognomsPacient(String cognomsPacient) {
        this.cognomsPacient = cognomsPacient;
    }

    public String getSnomedCode() {
        return snomedCode;
    }

    public void setSnomedCode(String snomedCode) {
        this.snomedCode = snomedCode;
    }

    public String getNomMalaltia() {
        return nomMalaltia;
    }

    public void setNomMalaltia(String nomMalaltia) {
        this.nomMalaltia = nomMalaltia;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTractament() {
        return tractament;
    }

    public void setTractament(String tractament) {
        this.tractament = tractament;
    }

    @Override
    public String toString() {
        return "idDiagnostic=" + idDiagnostic
                + ", " + "idPatient=" + idPatient
                + ", " + "dniPacient=" + dniPacient
                + ", " + "nomPacient=" + nomPacient
                + ", " + "cognomsPacient=" + cognomsPacient
                + ", " + "snomedCode=" + snomedCode
                + ", " + "nomMalaltia=" + nomMalaltia
                + ", " + "status=" + status
                + ", " + "tractament=" + tractament;
    }
}
