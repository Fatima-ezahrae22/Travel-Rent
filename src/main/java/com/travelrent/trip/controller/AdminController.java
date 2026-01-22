package com.travelrent.trip.controller;

import com.travelrent.trip.service.ReservationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ReservationService reservationService;

    public AdminController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "admin/dashboard";
    }

    // ✅ Liste réservations
    @GetMapping("/reservations")
    public String reservations(Model model) {
        model.addAttribute("reservations", reservationService.toutesReservations());
        return "admin/reservations";
    }

    // ✅ Retour matériel + pénalité (dateRetour = aujourd'hui)
    @PostMapping("/reservations/return/{id}")
    public String retour(@PathVariable Long id) {
        reservationService.retourMateriel(id, LocalDate.now());
        return "redirect:/admin/reservations";
    }
}
