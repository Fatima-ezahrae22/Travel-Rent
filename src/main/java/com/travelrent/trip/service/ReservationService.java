package com.travelrent.trip.service;

import com.travelrent.trip.entity.Materiel;
import com.travelrent.trip.entity.Penalite;
import com.travelrent.trip.entity.Reservation;
import com.travelrent.trip.entity.User;
import com.travelrent.trip.enums.StatutReservation;
import com.travelrent.trip.exception.ResourceNotFoundException;
import com.travelrent.trip.repository.MaterielRepository;
import com.travelrent.trip.repository.PenaliteRepository;
import com.travelrent.trip.repository.ReservationRepository;
import com.travelrent.trip.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final PenaliteRepository penaliteRepository;
    private final MaterielRepository materielRepository;
    private final UserRepository userRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              PenaliteRepository penaliteRepository,
                              MaterielRepository materielRepository,
                              UserRepository userRepository) {
        this.reservationRepository = reservationRepository;
        this.penaliteRepository = penaliteRepository;
        this.materielRepository = materielRepository;
        this.userRepository = userRepository;
    }

    /**
     * Calcule combien d'unités sont déjà réservées sur une période (stock réel)
     */
    public int quantiteDejaReservee(Long materielId, LocalDate dateDebut, LocalDate dateFin) {

        return reservationRepository.sumQuantiteReserveeSurPeriode(
                materielId,
                dateDebut,
                dateFin,
                List.of(StatutReservation.EN_COURS, StatutReservation.EN_RETARD)
        );
    }

    /**
     *  Calcule combien d'unités restent disponibles sur une période
     */
    public int stockRestantSurPeriode(Materiel materiel, LocalDate dateDebut, LocalDate dateFin) {

        int reserve = quantiteDejaReservee(materiel.getId(), dateDebut, dateFin);
        return materiel.getStock() - reserve;
    }

    /**
     * Vérifie si un matériel est disponible sur une période pour une quantité donnée
     */
    public boolean estDisponible(Long materielId, LocalDate dateDebut, LocalDate dateFin, int quantite) {

        Materiel materiel = materielRepository.findById(materielId)
                .orElseThrow(() -> new ResourceNotFoundException("Matériel introuvable id=" + materielId));

        int restant = stockRestantSurPeriode(materiel, dateDebut, dateFin);

        return restant >= quantite;
    }

    /**
     *  Créer réservation USER (avec stock réel + prix total correct)
     */
    public Reservation creerReservation(String username, Long materielId,
                                        LocalDate dateDebut, LocalDate dateFin,
                                        int quantite) {

        // ===================== VALIDATIONS =====================
        if (dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException("Les dates sont obligatoires.");
        }

        if (dateDebut.isAfter(dateFin)) {
            throw new IllegalArgumentException("dateDebut doit être avant ou égale à dateFin.");
        }

        if (dateDebut.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("dateDebut doit être aujourd’hui ou une date future.");
        }

        if (quantite <= 0) {
            throw new IllegalArgumentException("Quantité invalide !");
        }

        // ===================== LOAD USER + MATERIEL =====================
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User introuvable : " + username));

        Materiel materiel = materielRepository.findById(materielId)
                .orElseThrow(() -> new ResourceNotFoundException("Matériel introuvable id=" + materielId));

        // ===================== STOCK CHECK =====================
        int restant = stockRestantSurPeriode(materiel, dateDebut, dateFin);

        if (quantite > restant) {
            throw new IllegalArgumentException(
                    "❌ Stock insuffisant sur cette période. Restant = " + restant + " unité(s)."
            );
        }

        // ===================== PRIX TOTAL =====================
        long nbJours = ChronoUnit.DAYS.between(dateDebut, dateFin) + 1; // inclusif

        double prixTotal = nbJours * materiel.getPrixParJour() * quantite;

        // ===================== CREATE RESERVATION =====================
        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setMateriel(materiel);
        reservation.setDateDebut(dateDebut);
        reservation.setDateFin(dateFin);
        reservation.setQuantite(quantite);
        reservation.setPrixTotal(prixTotal);
        reservation.setStatut(StatutReservation.EN_COURS);

        return reservationRepository.save(reservation);
    }

    /**
     *  Admin: Retour matériel + pénalité
     * - si retard => EN_RETARD + pénalité
     * - sinon => TERMINEE
     */
    public Reservation retourMateriel(Long reservationId, LocalDate dateRetour) {

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation introuvable id=" + reservationId));

        // empêcher double retour
        if (reservation.getDateRetour() != null) {
            throw new IllegalArgumentException("Ce matériel est déjà retourné !");
        }

        if (dateRetour == null) {
            dateRetour = LocalDate.now();
        }

        reservation.setDateRetour(dateRetour);

        // retard = dateRetour - dateFin
        long retard = ChronoUnit.DAYS.between(reservation.getDateFin(), dateRetour);

        if (retard > 0) {
            reservation.setStatut(StatutReservation.EN_RETARD);

            Penalite penalite = new Penalite();
            penalite.setReservation(reservation);
            penalite.setJoursRetard((int) retard);

            // ✅ pénalité proportionnelle à la quantité
            double prixParJour = reservation.getMateriel().getPrixParJour();
            int quantite = reservation.getQuantite();

            // Exemple de règle: 10% du prix total/jour par jour de retard
            double montant = retard * prixParJour * quantite * 0.1;

            penalite.setMontant(montant);
            penalite.setDateCalcul(LocalDate.now());

            penaliteRepository.save(penalite);
            reservation.setPenalite(penalite);

        } else {
            reservation.setStatut(StatutReservation.TERMINEE);
        }

        return reservationRepository.save(reservation);
    }

    /**
     *  Liste réservations d’un user
     */
    public List<Reservation> mesReservations(String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User introuvable : " + username));

        return reservationRepository.findByUser(user);
    }

    public List<Reservation> mesReservations(String username, StatutReservation statut) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User introuvable : " + username));
        if (statut == null) {
            return reservationRepository.findByUser(user);
        }
        return reservationRepository.findByUserAndStatut(user, statut);
    }

    /**
     * Admin : toutes réservations
     */
    public List<Reservation> toutesReservations() {
        return reservationRepository.findAll();
    }

    public List<Reservation> toutesReservations(StatutReservation statut) {
        if (statut == null) {
            return reservationRepository.findAll();
        }
        return reservationRepository.findByStatut(statut);
    }

    /**
     *  User annule sa réservation (seulement si pas retournée)
     */
    public void annulerReservation(Long reservationId, String username) {

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation introuvable id=" + reservationId));

        // sécurité : user peut annuler seulement ses réservations
        if (!reservation.getUser().getUsername().equals(username)) {
            throw new IllegalArgumentException("❌ Vous ne pouvez pas annuler cette réservation !");
        }

        // si déjà retourné => annulation impossible
        if (reservation.getDateRetour() != null) {
            throw new IllegalArgumentException("❌ Impossible d'annuler : matériel déjà retourné !");
        }

        // empêcher annulation si terminée
        if (reservation.getStatut() == StatutReservation.TERMINEE) {
            throw new IllegalArgumentException("❌ Impossible d'annuler : réservation terminée !");
        }

        reservation.setStatut(StatutReservation.ANNULEE);
        reservationRepository.save(reservation);
    }

    public long countByStatut(StatutReservation statut) {
        return reservationRepository.countByStatut(statut);
    }

    public double getRevenusTotaux() {
        return reservationRepository.sumTotalRevenu();
    }
}

