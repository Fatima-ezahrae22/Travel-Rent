package com.travelrent.trip.service;

import com.travelrent.trip.entity.Materiel;
import com.travelrent.trip.entity.Penalite;
import com.travelrent.trip.entity.Reservation;
import com.travelrent.trip.enums.StatutReservation;
import com.travelrent.trip.exception.ResourceNotFoundException;
import com.travelrent.trip.repository.MaterielRepository;
import com.travelrent.trip.repository.PenaliteRepository;
import com.travelrent.trip.repository.ReservationRepository;
import com.travelrent.trip.repository.UserRepository;
import com.travelrent.trip.security.User;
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

    // ✅ Vérifier disponibilité
    public boolean estDisponible(Long materielId, LocalDate dateDebut, LocalDate dateFin) {
        return !reservationRepository.existsReservationOverlap(materielId, dateDebut, dateFin);
    }

    // ✅ Créer réservation USER
    public Reservation creerReservation(String username, Long materielId, LocalDate dateDebut, LocalDate dateFin) {

        if (dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException("Les dates sont obligatoires.");
        }

        if (dateDebut.isAfter(dateFin)) {
            throw new IllegalArgumentException("dateDebut doit être avant ou égale à dateFin.");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User introuvable : " + username));

        Materiel materiel = materielRepository.findById(materielId)
                .orElseThrow(() -> new ResourceNotFoundException("Matériel introuvable id=" + materielId));

        if (!estDisponible(materielId, dateDebut, dateFin)) {
            throw new IllegalArgumentException("❌ Ce matériel est déjà réservé sur cette période !");
        }

        Reservation reservation = new Reservation();
        reservation.setUser(user);
        reservation.setMateriel(materiel);
        reservation.setDateDebut(dateDebut);
        reservation.setDateFin(dateFin);
        reservation.setStatut(StatutReservation.EN_COURS);

        return reservationRepository.save(reservation);
    }

    // ✅ Admin: Retour matériel + pénalité
    public Reservation retourMateriel(Long reservationId, LocalDate dateRetour) {

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation introuvable id=" + reservationId));

        if (dateRetour == null) {
            dateRetour = LocalDate.now();
        }

        reservation.setDateRetour(dateRetour);

        // Calcul retard
        long retard = ChronoUnit.DAYS.between(reservation.getDateFin(), dateRetour);

        if (retard > 0) {
            reservation.setStatut(StatutReservation.EN_RETARD);

            Penalite penalite = new Penalite();
            penalite.setReservation(reservation);
            penalite.setJoursRetard((int) retard);

            double prixParJour = reservation.getMateriel().getPrixParJour();
            double montant = retard * prixParJour * 0.1; // ✅ formule choisie
            penalite.setMontant(montant);

            penalite.setDateCalcul(LocalDate.now());

            penaliteRepository.save(penalite);
            reservation.setPenalite(penalite);

        } else {
            reservation.setStatut(StatutReservation.TERMINEE);
        }

        return reservationRepository.save(reservation);
    }

    // ✅ Liste réservations d’un user
    public List<Reservation> mesReservations(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User introuvable : " + username));

        return reservationRepository.findByUser(user);
    }

    // ✅ Admin: liste toutes réservations
    public List<Reservation> toutesReservations() {
        return reservationRepository.findAll();
    }
}
