package com.kaftanstudio.model;

public class Caftan {
    private int id;
    private String nom, couleur, taille, image;
    private double prixJour;

    public Caftan(int id, String nom, String couleur, String taille, double prixJour, String image) {
        this.id = id; this.nom = nom; this.couleur = couleur;
        this.taille = taille; this.prixJour = prixJour; this.image = image;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getCouleur() { return couleur; }
    public void setCouleur(String couleur) { this.couleur = couleur; }
    public String getTaille() { return taille; }
    public void setTaille(String taille) { this.taille = taille; }
    public double getPrixJour() { return prixJour; }
    public void setPrixJour(double prixJour) { this.prixJour = prixJour; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    @Override
    public String toString() { return nom + " - " + couleur; }   // pour la ComboBox
}
