package com.travelrent.trip.repository;

import com.travelrent.trip.entity.Reservation;
import com.travelrent.trip.security.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // ✅ Vérifier conflit réservation (overlap)
    @Query("""
            SELECT COUNT(r) > 0
            FROM Reservation r
            WHERE r.materiel.id = :materielId
              AND r.dateDebut <= :dateFin
              AND r.dateFin >= :dateDebut
        """)
    boolean existsReservationOverlap(@Param("materielId") Long materielId,
                                     @Param("dateDebut") LocalDate dateDebut,
                                     @Param("dateFin") LocalDate dateFin);

    // ✅ Liste réservations d'un user
    List<Reservation> findByUser(User user);
}
