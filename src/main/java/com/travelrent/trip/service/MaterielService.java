package com.travelrent.trip.service;

import com.travelrent.trip.entity.Materiel;
import com.travelrent.trip.enums.CategorieMateriel;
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
                .orElseThrow(() -> new RuntimeException("Matériel introuvable"));
    }

    public Materiel save(Materiel materiel) {
        return materielRepository.save(materiel);
    }

    public void delete(Long id) {
        materielRepository.deleteById(id);
    }

    // Search + Filter par catégorie (admin / user)
    public List<Materiel> search(String keyword, CategorieMateriel categorie) {
        if (keyword != null && keyword.isBlank()) keyword = null;
        return materielRepository.search(keyword, categorie);
    }
}
