package com.travelrent.trip.controller;

import com.travelrent.trip.entity.Materiel;
import com.travelrent.trip.enums.CategorieMateriel;
import com.travelrent.trip.repository.MaterielRepository;
import com.travelrent.trip.service.ReservationService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/user")
public class UserController {

    private final MaterielRepository materielRepository;
    private final ReservationService reservationService;

    public UserController(MaterielRepository materielRepository,
                          ReservationService reservationService) {
        this.materielRepository = materielRepository;
        this.reservationService = reservationService;
    }

    // ===================== HOME USER =====================
    @GetMapping("/home")
    public String home(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        return "user/home";
    }

    // ===================== LISTE MATERIELS + SEARCH + FILTER =====================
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

        model.addAttribute("materiels", materielRepository.search(keyword, catEnum));
        model.addAttribute("keyword", keyword);
        model.addAttribute("categorie", categorie);
        model.addAttribute("categories", CategorieMateriel.values());

        return "user/materiels";
    }

    // ===================== FORM RESERVATION =====================
    @GetMapping("/reservations/new/{materielId}")
    public String reservationForm(@PathVariable Long materielId, Model model) {

        Materiel materiel = materielRepository.findById(materielId)
                .orElseThrow(() -> new RuntimeException("Matériel introuvable"));

        model.addAttribute("materiel", materiel);
        return "user/reservation-form";
    }

    // ===================== CREER RESERVATION =====================
    @PostMapping("/reservations")
    public String creerReservation(Authentication authentication,
                                   @RequestParam Long materielId,
                                   @RequestParam String dateDebut,
                                   @RequestParam String dateFin,
                                   @RequestParam int quantite,
                                   Model model) {
        try {
            String username = authentication.getName();

            reservationService.creerReservation(
                    username,
                    materielId,
                    LocalDate.parse(dateDebut),
                    LocalDate.parse(dateFin),
                    quantite
            );

            return "redirect:/user/reservations/my?success";

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());

            Materiel materiel = materielRepository.findById(materielId)
                    .orElseThrow(() -> new RuntimeException("Matériel introuvable"));

            model.addAttribute("materiel", materiel);
            return "user/reservation-form";
        }
    }

    // ===================== MES RESERVATIONS =====================
    @GetMapping("/reservations/my")
    public String mesReservations(Authentication authentication, Model model) {

        String username = authentication.getName();
        model.addAttribute("reservations", reservationService.mesReservations(username));

        return "user/my-reservations";
    }

    // ===================== ANNULER RESERVATION =====================
    @PostMapping("/reservations/cancel/{id}")
    public String cancelReservation(@PathVariable Long id,
                                    Authentication authentication) {

        String username = authentication.getName();
        reservationService.annulerReservation(id, username);

        return "redirect:/user/reservations/my?cancelSuccess";
    }
}
