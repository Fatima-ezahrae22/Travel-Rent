package com.travelrent.trip.controller;

import com.travelrent.trip.entity.Materiel;
import com.travelrent.trip.repository.UserRepository;
import com.travelrent.trip.repository.PenaliteRepository;
import com.travelrent.trip.service.MaterielService;
import com.travelrent.trip.service.ReservationService;
import com.travelrent.trip.enums.CategorieMateriel;
import com.travelrent.trip.enums.StatutReservation;
import com.travelrent.trip.service.UserService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.ArrayList;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final MaterielService materielService;
    private final ReservationService reservationService;
    private final UserRepository userRepository;
    private final UserService userService;
    private final PenaliteRepository penaliteRepository;

    public AdminController(MaterielService materielService,
                           ReservationService reservationService,
                           UserRepository userRepository,
                           UserService userService,
                           PenaliteRepository penaliteRepository) {
        this.materielService = materielService;
        this.reservationService = reservationService;
        this.userRepository = userRepository;
        this.userService = userService;
        this.penaliteRepository = penaliteRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        model.addAttribute("nbUsers", userRepository.count());
        model.addAttribute("nbMateriels", materielService.getAll().size());
        model.addAttribute("nbReservations", reservationService.toutesReservations().size());
        model.addAttribute("totalRevenu", reservationService.getRevenusTotaux());
        model.addAttribute("nbPenalites", penaliteRepository.count());

        model.addAttribute("nbEnCours", reservationService.countByStatut(StatutReservation.EN_COURS));
        model.addAttribute("nbTerminees", reservationService.countByStatut(StatutReservation.TERMINEE));
        model.addAttribute("nbEnRetard", reservationService.countByStatut(StatutReservation.EN_RETARD));

        List<String> catLabels = new ArrayList<>();
        List<Integer> catCounts = new ArrayList<>();
        for (CategorieMateriel cat : CategorieMateriel.values()) {
            catLabels.add(cat.name());
            catCounts.add(materielService.search(null, cat).size());
        }
        model.addAttribute("catLabels", catLabels);
        model.addAttribute("catCounts", catCounts);
        model.addAttribute("topMateriels", materielService.getTop3Popular());

        return "admin/dashboard";
    }




    // ✅ CRUD Materiel + Search & Filter
    @GetMapping("/materiels")
    public String materiels(@RequestParam(required = false) String keyword,
                            @RequestParam(required = false) String categorie,
                            Model model) {
        CategorieMateriel catEnum = null;
        try {
            if (categorie != null && !categorie.isBlank()) {
                catEnum = CategorieMateriel.valueOf(categorie);
            }
        } catch (Exception e) {
            catEnum = null;
        }

        model.addAttribute("materiels", materielService.search(keyword, catEnum));
        model.addAttribute("keyword", keyword);
        model.addAttribute("categorie", categorie);
        model.addAttribute("categories", CategorieMateriel.values());
        return "admin/materiels";
    }


    @GetMapping("/materiels/new")
    public String newMateriel(Model model) {
        model.addAttribute("materiel", new Materiel());
        model.addAttribute("categories", CategorieMateriel.values());

        return "admin/materiel-form";
    }

    @PostMapping("/materiels/save")
    public String saveMateriel(@ModelAttribute Materiel materiel) {
        materielService.save(materiel);
        return "redirect:/admin/materiels";
    }

    @GetMapping("/materiels/edit/{id}")
    public String editMateriel(@PathVariable Long id, Model model) {
        model.addAttribute("materiel", materielService.getById(id));
        model.addAttribute("categories", CategorieMateriel.values());

        return "admin/materiel-form";
    }

    @GetMapping("/materiels/delete/{id}")
    public String deleteMateriel(@PathVariable Long id) {

        try {
            materielService.delete(id);
            return "redirect:/admin/materiels?deleted=true";

        } catch (IllegalArgumentException e) {
            // ✅ exemple : "reservations"
            return "redirect:/admin/materiels?error=" + e.getMessage();

        } catch (Exception e) {
            return "redirect:/admin/materiels?error=server";
        }
    }


    // Admin liste réservations
    @GetMapping("/reservations")
    public String reservations(@RequestParam(required = false) String statut, Model model) {
        StatutReservation statEnum = null;
        try {
            if (statut != null && !statut.isBlank()) {
                statEnum = StatutReservation.valueOf(statut);
            }
        } catch (Exception e) {
            statEnum = null;
        }

        model.addAttribute("reservations", reservationService.toutesReservations(statEnum));
        model.addAttribute("selectedStatut", statut);
        
        model.addAttribute("nbEnCours", reservationService.countByStatut(StatutReservation.EN_COURS));
        model.addAttribute("nbTerminees", reservationService.countByStatut(StatutReservation.TERMINEE));
        model.addAttribute("nbEnRetard", reservationService.countByStatut(StatutReservation.EN_RETARD));
        model.addAttribute("nbAnnulees", reservationService.countByStatut(StatutReservation.ANNULEE));
        
        return "admin/reservations";
    }

 //  ACTION RETURN (POST) => /admin/reservations/return/{id}
    @PostMapping("/reservations/return/{id}")
    public String returnMateriel(@PathVariable Long id) {

        reservationService.retourMateriel(id, null); // aujourd’hui
        return "redirect:/admin/reservations?retourSuccess";
    }

    // Admin liste users
    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "admin/users";
    }
    
    @GetMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id) {

        try {
            userService.deleteUser(id);
            return "redirect:/admin/users?deleted=true";

        } catch (IllegalArgumentException e) {
            
            return "redirect:/admin/users?error=" + e.getMessage();

        } catch (Exception e) {
            return "redirect:/admin/users?error=server";
        }
    }




}
