
package com.travelrent.trip.service;

import com.travelrent.trip.entity.Materiel;
import com.travelrent.trip.enums.CategorieMateriel;
import com.travelrent.trip.exception.ResourceNotFoundException;
import com.travelrent.trip.repository.MaterielRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MaterielService {

    private final MaterielRepository materielRepository;

    public MaterielService(MaterielRepository materielRepository) {
        this.materielRepository = materielRepository;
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

    public void delete(Long id) {

        //  supprimer seulement si existe
        Materiel materiel = getById(id);
        materielRepository.delete(materiel);
    }

    /**
     * Recherche:
     * - keyword dans nom
     * - catégorie optionnelle
     */
    public List<Materiel> search(String keyword, CategorieMateriel categorie) {
        if (keyword != null && keyword.isBlank()) keyword = null;
        return materielRepository.search(keyword, categorie);
    }
}
