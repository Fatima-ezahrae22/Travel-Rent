
package com.travelrent.trip.repository;

import com.travelrent.trip.entity.Materiel;

import com.travelrent.trip.entity.Reservation;
import com.travelrent.trip.entity.User;
import com.travelrent.trip.enums.StatutReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /**
     *  somme des quantités réservées sur une période (pour un matériel)
     * On ne compte que les réservations EN_COURS et EN_RETARD
     */
    @Query("""
        SELECT COALESCE(SUM(r.quantite), 0)
        FROM Reservation r
        WHERE r.materiel.id = :materielId
          AND r.dateDebut <= :dateFin
          AND r.dateFin >= :dateDebut
          AND r.statut IN :statuts
    """)
    int sumQuantiteReserveeSurPeriode(@Param("materielId") Long materielId,
                                      @Param("dateDebut") LocalDate dateDebut,
                                      @Param("dateFin") LocalDate dateFin,
                                      @Param("statuts") List<StatutReservation> statuts);

    // Liste réservations d'un user
    List<Reservation> findByUser(User user);
    List<Reservation> findByUserAndStatut(User user, StatutReservation statut);
    boolean existsByUser(User user); 
    boolean existsByMateriel(Materiel materiel);

    long countByStatut(StatutReservation statut);

    List<Reservation> findByStatut(StatutReservation statut);

    @Query("SELECT COALESCE(SUM(r.prixTotal), 0.0) FROM Reservation r WHERE r.statut != com.travelrent.trip.enums.StatutReservation.ANNULEE")
    double sumTotalRevenu();
}

