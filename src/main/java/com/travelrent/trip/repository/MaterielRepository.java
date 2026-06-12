package com.travelrent.trip.repository;

import com.travelrent.trip.entity.Materiel;
import com.travelrent.trip.enums.CategorieMateriel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MaterielRepository extends JpaRepository<Materiel, Long> {

    @Query("""
        SELECT m FROM Materiel m
        WHERE (:keyword IS NULL OR 
               LOWER(m.nom) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
               LOWER(m.description) LIKE LOWER(CONCAT('%', :keyword, '%')))
          AND (:categorie IS NULL OR m.categorie = :categorie)
    """)
    List<Materiel> search(@Param("keyword") String keyword,
                          @Param("categorie") CategorieMateriel categorie);

    @Query("""
        SELECT m FROM Materiel m
        WHERE (:keyword IS NULL OR 
               LOWER(m.nom) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
               LOWER(m.description) LIKE LOWER(CONCAT('%', :keyword, '%')))
          AND (:categorie IS NULL OR m.categorie = :categorie)
    """)
    Page<Materiel> searchPageable(@Param("keyword") String keyword,
                                 @Param("categorie") CategorieMateriel categorie,
                                 Pageable pageable);

    List<Materiel> findTop3ByOrderByNbReservationsDesc();
}


