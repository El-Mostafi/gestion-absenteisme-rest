package org.example.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;

/**
 * Classe représentant un étudiant avec ses informations d'absentéisme
 * Version REST API
 */
public class Student implements Serializable, Comparable<Student> {
    private static final long serialVersionUID = 1L;
    
    // Nombre total d'heures de cours (pour calculer le taux)
    private static final double TOTAL_HEURES_COURS = 100.0;
    
    @JsonProperty("cne")
    private String cne;
    
    @JsonProperty("nom")
    private String nom;
    
    @JsonProperty("prenom")
    private String prenom;
    
    @JsonProperty("niveau")
    private String niveau;
    
    @JsonProperty("heuresAbsence")
    private double heuresAbsence;
    
    @JsonProperty("tauxAbsence")
    private double tauxAbsence;
    
    public Student() {
    }
    
    public Student(String cne, String nom, String prenom, String niveau, double heuresAbsence) {
        this.cne = cne;
        this.nom = nom;
        this.prenom = prenom;
        this.niveau = niveau;
        this.heuresAbsence = heuresAbsence;
        this.tauxAbsence = calculerTauxAbsence();
    }
    
    public String getCne() {
        return cne;
    }
    
    public void setCne(String cne) {
        this.cne = cne;
    }
    
    public String getNom() {
        return nom;
    }
    
    public void setNom(String nom) {
        this.nom = nom;
    }
    
    public String getPrenom() {
        return prenom;
    }
    
    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }
    
    public String getNiveau() {
        return niveau;
    }
    
    public void setNiveau(String niveau) {
        this.niveau = niveau;
    }
    
    public double getHeuresAbsence() {
        return heuresAbsence;
    }
    
    public void setHeuresAbsence(double heuresAbsence) {
        this.heuresAbsence = heuresAbsence;
        this.tauxAbsence = calculerTauxAbsence();
    }
    
    public double getTauxAbsence() {
        return tauxAbsence;
    }
    
    public void setTauxAbsence(double tauxAbsence) {
        this.tauxAbsence = tauxAbsence;
    }
    
    private double calculerTauxAbsence() {
        if (TOTAL_HEURES_COURS == 0) return 0.0;
        return (heuresAbsence / TOTAL_HEURES_COURS) * 100.0;
    }
    
    public String getNomComplet() {
        return prenom + " " + nom;
    }
    
    public boolean estDansListeNoire(double seuilPourcentage) {
        return tauxAbsence >= seuilPourcentage;
    }
    
    @Override
    public int compareTo(Student other) {
        int compareHeures = Double.compare(other.heuresAbsence, this.heuresAbsence);
        if (compareHeures != 0) {
            return compareHeures;
        }
        return this.nom.compareToIgnoreCase(other.nom);
    }
    
    @Override
    public String toString() {
        return String.format("Student{cne='%s', nom='%s', prenom='%s', niveau='%s', heuresAbsence=%.1f, tauxAbsence=%.2f%%}",
                cne, nom, prenom, niveau, heuresAbsence, tauxAbsence);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student student = (Student) o;
        return cne != null && cne.equals(student.cne);
    }
    
    @Override
    public int hashCode() {
        return cne != null ? cne.hashCode() : 0;
    }
}
