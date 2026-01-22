package com.travelrent.trip.controller;

import com.travelrent.trip.entity.Materiel;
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

    @GetMapping("/home")
    public String home() {
        return "user/home";
    }

    // ✅ Form réservation
    @GetMapping("/reservations/new/{materielId}")
    public String reservationForm(@PathVariable Long materielId, Model model) {

        Materiel materiel = materielRepository.findById(materielId)
                .orElseThrow(() -> new RuntimeException("Matériel introuvable"));

        model.addAttribute("materiel", materiel);
        return "user/reservation-form";
    }

    // ✅ Créer réservation
    @PostMapping("/reservations")
    public String creerReservation(Authentication authentication,
                                  @RequestParam Long materielId,
                                  @RequestParam String dateDebut,
                                  @RequestParam String dateFin,
                                  Model model) {
        try {
            String username = authentication.getName();
            reservationService.creerReservation(username, materielId,
                    LocalDate.parse(dateDebut),
                    LocalDate.parse(dateFin));

            return "redirect:/user/reservations/my?success";

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            Materiel materiel = materielRepository.findById(materielId)
                    .orElseThrow(() -> new RuntimeException("Matériel introuvable"));
            model.addAttribute("materiel", materiel);
            return "user/reservation-form";
        }
    }

    // ✅ Mes réservations
    @GetMapping("/reservations/my")
    public String mesReservations(Authentication authentication, Model model) {
        String username = authentication.getName();
        model.addAttribute("reservations", reservationService.mesReservations(username));
        return "user/my-reservations";
    }
}
