
package com.travelrent.trip.service;

import com.travelrent.trip.entity.Materiel;
import com.travelrent.trip.enums.CategorieMateriel;
import com.travelrent.trip.exception.ResourceNotFoundException;
import com.travelrent.trip.repository.MaterielRepository;
import com.travelrent.trip.repository.ReservationRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MaterielService {

    private final MaterielRepository materielRepository;
    private final ReservationRepository reservationRepository;


    public MaterielService(MaterielRepository materielRepository, ReservationRepository reservationRepository) {
        this.materielRepository = materielRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<Materiel> getAll() {
        return materielRepository.findAll();
    }

    public Materiel getById(Long id) {
        return materielRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Matériel introuvable id=" + id));
    }

    /**
     * Sauvegarde un matériel
     * - insert si id = null
     * - update si id existe
     */
    public Materiel save(Materiel materiel) {

        
        if (materiel.getNom() == null || materiel.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom du matériel est obligatoire !");
        }

        if (materiel.getCategorie() == null) {
            throw new IllegalArgumentException("La catégorie est obligatoire !");
        }

        if (materiel.getPrixParJour() <= 0) {
            throw new IllegalArgumentException("Le prix/jour doit être > 0 !");
        }

        if (materiel.getStock() < 0) {
            throw new IllegalArgumentException("Le stock ne peut pas être négatif !");
        }

        return materielRepository.save(materiel);
    }

    @Transactional
    public void delete(Long id) {

        Materiel materiel = materielRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Matériel introuvable id=" + id));

        // blocage si déjà utilisé dans une réservation
        if (reservationRepository.existsByMateriel(materiel)) {
            throw new IllegalArgumentException("reservations");
        }

        materielRepository.delete(materiel);
    }

    /**
     * Recherche avec pagination:
     * - keyword dans nom
     * - catégorie optionnelle
     */
    public List<Materiel> search(String keyword, CategorieMateriel categorie) {
        if (keyword != null && keyword.isBlank()) keyword = null;
        return materielRepository.search(keyword, categorie);
    }

    public org.springframework.data.domain.Page<Materiel> searchPageable(String keyword, CategorieMateriel categorie, org.springframework.data.domain.Pageable pageable) {
        if (keyword != null && keyword.isBlank()) keyword = null;
        return materielRepository.searchPageable(keyword, categorie, pageable);
    }

    public List<Materiel> getTop3Popular() {
        return materielRepository.findTop3ByOrderByNbReservationsDesc();
    }
}


