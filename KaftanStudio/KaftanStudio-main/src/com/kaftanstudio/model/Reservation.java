package com.kaftanstudio.model;

import java.time.LocalDate;

public class Reservation {
    private int id, clientId, caftanId;
    private LocalDate dateDebut, dateFin;
    private double prixTotal;
    private String statut;
    // remplis par un JOIN, uniquement pour l'affichage dans le tableau
    private String clientNom, caftanNom;

    public Reservation(int id, int clientId, int caftanId, LocalDate dateDebut,
                       LocalDate dateFin, double prixTotal, String statut) {
        this.id = id; this.clientId = clientId; this.caftanId = caftanId;
        this.dateDebut = dateDebut; this.dateFin = dateFin;
        this.prixTotal = prixTotal; this.statut = statut;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    public int getCaftanId() { return caftanId; }
    public void setCaftanId(int caftanId) { this.caftanId = caftanId; }
    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
    public double getPrixTotal() { return prixTotal; }
    public void setPrixTotal(double prixTotal) { this.prixTotal = prixTotal; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getClientNom() { return clientNom; }
    public void setClientNom(String clientNom) { this.clientNom = clientNom; }
    public String getCaftanNom() { return caftanNom; }
    public void setCaftanNom(String caftanNom) { this.caftanNom = caftanNom; }
}
