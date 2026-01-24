package com.travelrent.trip.entity;

import com.travelrent.trip.enums.CategorieMateriel;
import com.travelrent.trip.enums.EtatMateriel;
import jakarta.persistence.*;

@Entity
@Table(name = "materiels")
public class Materiel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategorieMateriel categorie;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private EtatMateriel etat = EtatMateriel.DISPONIBLE;

    @Column(nullable = false)
    private int stock = 0;

    @Column(nullable=false)
    private double prixParJour;
    @Column
    private String imageUrl; 


    public Materiel() {}

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public CategorieMateriel getCategorie() { return categorie; }
    public void setCategorie(CategorieMateriel categorie) { this.categorie = categorie; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public EtatMateriel getEtat() { return etat; }
    public void setEtat(EtatMateriel etat) { this.etat = etat; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public double getPrixParJour() { return prixParJour; }
    public void setPrixParJour(double prixParJour) { this.prixParJour = prixParJour; }
    
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

}
