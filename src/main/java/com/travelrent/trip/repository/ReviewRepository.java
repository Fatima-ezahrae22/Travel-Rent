package com.travelrent.trip.repository;

import com.travelrent.trip.entity.Review;
import com.travelrent.trip.entity.Materiel;
import com.travelrent.trip.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByMaterielIdOrderByDateDesc(Long materielId);
    
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.materiel = :materiel")
    Double getAverageRatingForMateriel(@Param("materiel") Materiel materiel);
    
    boolean existsByMaterielAndUser(Materiel materiel, User user);
}
