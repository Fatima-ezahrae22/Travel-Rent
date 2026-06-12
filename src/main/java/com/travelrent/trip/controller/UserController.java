package com.travelrent.trip.controller;

import com.travelrent.trip.entity.Materiel;
import com.travelrent.trip.entity.User;
import com.travelrent.trip.entity.Review;
import com.travelrent.trip.entity.Reservation;
import com.travelrent.trip.enums.CategorieMateriel;
import com.travelrent.trip.enums.StatutReservation;
import com.travelrent.trip.repository.MaterielRepository;
import com.travelrent.trip.repository.UserRepository;
import com.travelrent.trip.service.ReservationService;
import com.travelrent.trip.service.MaterielService;
import com.travelrent.trip.service.ReviewService;
import com.travelrent.trip.exception.ResourceNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/user")
public class UserController {

    private final MaterielRepository materielRepository;
    private final ReservationService reservationService;
    private final UserRepository userRepository;
    private final MaterielService materielService;
    private final ReviewService reviewService;

    public UserController(MaterielRepository materielRepository,
                          ReservationService reservationService,
                          UserRepository userRepository,
                          MaterielService materielService,
                          ReviewService reviewService) {
        this.materielRepository = materielRepository;
        this.reservationService = reservationService;
        this.userRepository = userRepository;
        this.materielService = materielService;
        this.reviewService = reviewService;
    }

    // ===================== HOME USER =====================
    @GetMapping("/home")
    public String home(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());
        return "user/home";
    }

    // ===================== LISTE MATERIELS + SEARCH + FILTER + PAGINATION =====================
    @GetMapping("/materiels")
    public String materiels(@RequestParam(required = false) String keyword,
                            @RequestParam(required = false) String categorie,
                            @RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "6") int size,
                            @RequestParam(defaultValue = "id,desc") String sort,
                            Model model) {

        CategorieMateriel catEnum = null;

        try {
            if (categorie != null && !categorie.isBlank()) {
                catEnum = CategorieMateriel.valueOf(categorie);
            }
        } catch (Exception e) {
            catEnum = null;
        }

        String[] sortParts = sort.split(",");
        Sort sortObj = Sort.by(sortParts[0]);
        if (sortParts.length > 1 && "desc".equalsIgnoreCase(sortParts[1])) {
            sortObj = sortObj.descending();
        } else {
            sortObj = sortObj.ascending();
        }

        Pageable pageable = PageRequest.of(page, size, sortObj);
        Page<Materiel> pageResult = materielService.searchPageable(keyword, catEnum, pageable);

        model.addAttribute("materiels", pageResult.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", pageResult.getTotalPages());
        model.addAttribute("totalItems", pageResult.getTotalElements());
        model.addAttribute("keyword", keyword);
        model.addAttribute("categorie", categorie);
        model.addAttribute("sort", sort);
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
    public String mesReservations(Authentication authentication,
                                   @RequestParam(required = false) String statut,
                                   Model model) {

        String username = authentication.getName();
        StatutReservation statEnum = null;
        try {
            if (statut != null && !statut.isBlank()) {
                statEnum = StatutReservation.valueOf(statut);
            }
        } catch (Exception e) {
            statEnum = null;
        }

        model.addAttribute("reservations", reservationService.mesReservations(username, statEnum));
        model.addAttribute("selectedStatut", statut);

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

    // ===================== USER PROFILE =====================
    @GetMapping("/profile")
    public String profile(Authentication authentication, Model model) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé: " + username));

        List<Reservation> userRes = reservationService.mesReservations(username);
        long nbReservations = userRes.size();
        long nbTerminees = userRes.stream().filter(r -> r.getStatut() == StatutReservation.TERMINEE).count();
        long nbEnCours = userRes.stream().filter(r -> r.getStatut() == StatutReservation.EN_COURS || r.getStatut() == StatutReservation.EN_RETARD).count();

        model.addAttribute("user", user);
        model.addAttribute("nbReservations", nbReservations);
        model.addAttribute("nbTerminees", nbTerminees);
        model.addAttribute("nbEnCours", nbEnCours);

        return "user/profile";
    }

    @PostMapping("/profile")
    public String updateProfile(Authentication authentication, @ModelAttribute("user") User userForm) {
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé: " + username));

        user.setFirstName(userForm.getFirstName());
        user.setLastName(userForm.getLastName());
        user.setEmail(userForm.getEmail());
        user.setPhone(userForm.getPhone());
        user.setAddress(userForm.getAddress());
        user.setProfilePicture(userForm.getProfilePicture());

        userRepository.save(user);
        return "redirect:/user/profile?profileSaved";
    }


    // ===================== MATERIEL DETAIL =====================
    @GetMapping("/materiels/detail/{id}")
    public String materielDetail(@PathVariable Long id, Authentication authentication, Model model) {
        Materiel materiel = materielRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Matériel non trouvé id=" + id));

        List<Review> reviews = reviewService.getReviewsForMateriel(id);

        model.addAttribute("materiel", materiel);
        model.addAttribute("reviews", reviews);
        model.addAttribute("username", authentication.getName());
        return "user/materiel-detail";
    }

    // ===================== ADD REVIEW =====================
    @PostMapping("/reviews/add")
    public String addReview(Authentication authentication,
                            @RequestParam Long materielId,
                            @RequestParam int rating,
                            @RequestParam String commentaire) {
        try {
            String username = authentication.getName();
            reviewService.addReview(username, materielId, rating, commentaire);
            return "redirect:/user/materiels/detail/" + materielId + "?reviewSuccess";
        } catch (Exception e) {
            return "redirect:/user/materiels/detail/" + materielId + "?error=" + e.getMessage();
        }
    }
}

