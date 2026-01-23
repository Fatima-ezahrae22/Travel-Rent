package com.travelrent.trip.entity;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "penalites")
public class Penalite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int joursRetard;

    private double montant;

    private LocalDate dateCalcul;

    @OneToOne
    @JoinColumn(name = "reservation_id", nullable = false, unique = true)
    private Reservation reservation;

    public Penalite() {}

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public int getJoursRetard() { return joursRetard; }
    public void setJoursRetard(int joursRetard) { this.joursRetard = joursRetard; }

    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }

    public LocalDate getDateCalcul() { return dateCalcul; }
    public void setDateCalcul(LocalDate dateCalcul) { this.dateCalcul = dateCalcul; }

    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }
}
