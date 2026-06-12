package com.travelrent.trip.entity;

import com.travelrent.trip.enums.CategorieMateriel;
import com.travelrent.trip.enums.EtatMateriel;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "materiels")
public class Materiel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    @Column(nullable=false)
    private String nom;

    @NotNull(message = "La catégorie est obligatoire")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategorieMateriel categorie;

    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private EtatMateriel etat = EtatMateriel.DISPONIBLE;

    @Min(value = 0, message = "Le stock ne peut pas être négatif")
    @Column(nullable = false)
    private int stock = 0;

    @Positive(message = "Le prix par jour doit être strictement positif")
    @Column(nullable=false)
    private double prixParJour;

    @Column
    private String imageUrl; 

    private double rating = 5.0;
    private int nbReservations = 0;
    private String localisation;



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

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getNbReservations() { return nbReservations; }
    public void setNbReservations(int nbReservations) { this.nbReservations = nbReservations; }

    public String getLocalisation() { return localisation; }
    public void setLocalisation(String localisation) { this.localisation = localisation; }
}

