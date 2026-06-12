package com.travelrent.trip.config;

import com.travelrent.trip.entity.*;
import com.travelrent.trip.enums.*;
import com.travelrent.trip.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MaterielRepository materielRepository;
    private final ReservationRepository reservationRepository;
    private final PenaliteRepository penaliteRepository;
    private final ReviewRepository reviewRepository;
    private final JdbcTemplate jdbcTemplate;

    public DataInitializer(RoleRepository roleRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           MaterielRepository materielRepository,
                           ReservationRepository reservationRepository,
                           PenaliteRepository penaliteRepository,
                           ReviewRepository reviewRepository,
                           JdbcTemplate jdbcTemplate) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.materielRepository = materielRepository;
        this.reservationRepository = reservationRepository;
        this.penaliteRepository = penaliteRepository;
        this.reviewRepository = reviewRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {

        // ===================== SCHEMA FIX =====================
        try {
            jdbcTemplate.execute("ALTER TABLE reservations MODIFY COLUMN statut VARCHAR(50) NOT NULL");
            System.out.println("🔧 Schema modifié : reservations.statut mis à jour en VARCHAR(50)");
        } catch (Exception e) {
            System.out.println("⚠️ Warning : Échec de la modification du schéma pour reservations.statut (peut-être déjà fait ou H2 local) : " + e.getMessage());
        }

        // ===================== ROLES =====================
        Role adminRole = roleRepository.findByName(RoleName.ROLE_ADMIN)
                .orElseGet(() -> roleRepository.save(new Role(RoleName.ROLE_ADMIN)));

        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseGet(() -> roleRepository.save(new Role(RoleName.ROLE_USER)));

        // ===================== ADMIN =====================
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@travelrent.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFirstName("Admin");
            admin.setLastName("TravelRent");
            admin.setPhone("0600000000");
            admin.setAddress("Casablanca, Maroc");
            admin.setEnabled(true);
            admin.setDateInscription(LocalDate.of(2024, 1, 1));
            admin.getRoles().add(adminRole);
            userRepository.save(admin);
            System.out.println("✅ Admin créé : admin / admin123");
        }

        // ===================== DATABASE CLEANUP & RESET =====================
        System.out.println("🧹 Nettoyage de la base de données pour initialisation...");
        penaliteRepository.deleteAll();
        reviewRepository.deleteAll();
        reservationRepository.deleteAll();
        materielRepository.deleteAll();
        
        userRepository.findAll().forEach(u -> {
            if (!u.getUsername().equals("admin")) {
                userRepository.delete(u);
            }
        });


        System.out.println("🚀 Initialisation des données de démonstration...");

        // ===================== SAMPLE USERS =====================
        User user1 = createUser("yassine", "yassine@gmail.com", "Yassine", "El Amrani",
                "0661234567", "Rabat, Maroc", userRole, LocalDate.of(2024, 3, 15));

        User user2 = createUser("fatima", "fatima@gmail.com", "Fatima", "Benali",
                "0670987654", "Marrakech, Maroc", userRole, LocalDate.of(2024, 5, 20));

        User user3 = createUser("omar", "omar@gmail.com", "Omar", "Tahiri",
                "0655443322", "Fès, Maroc", userRole, LocalDate.of(2024, 7, 10));

        User user4 = createUser("sara", "sara@gmail.com", "Sara", "Chraibi",
                "0633221100", "Tanger, Maroc", userRole, LocalDate.of(2024, 9, 1));

        User user5 = createUser("karim", "karim@gmail.com", "Karim", "Ouazzani",
                "0699887766", "Agadir, Maroc", userRole, LocalDate.of(2025, 1, 5));

        System.out.println("✅ 5 utilisateurs créés");

        // ===================== MATERIELS =====================

        // --- CAMPING ---
        Materiel m1 = createMateriel("Tente Quechua 3 Places", CategorieMateriel.CAMPING,
                "Tente de camping légère et facile à monter, idéale pour 3 personnes. " +
                "Imperméable avec double toit, ventilation optimale.",
                150.0, 8, 4.7, 23,
                "https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?w=600&auto=format&fit=crop",
                "Casablanca", EtatMateriel.DISPONIBLE);

        Materiel m2 = createMateriel("Sac de Couchage -10°C", CategorieMateriel.CAMPING,
                "Sac de couchage haute performance pour conditions extrêmes. " +
                "Garnissage synthétique, compact et léger. Confort garanti.",
                80.0, 15, 4.5, 31,
                "https://images.unsplash.com/photo-1445308394109-4ec2920981b1?w=600&auto=format&fit=crop",
                "Rabat", EtatMateriel.DISPONIBLE);

        Materiel m3 = createMateriel("Réchaud Camping Gaz", CategorieMateriel.CAMPING,
                "Réchaud portable avec allumage piezo, puissance 2900W. " +
                "Compatible avec cartouches standard. Parfait pour la cuisine en plein air.",
                45.0, 12, 4.3, 18,
                "https://images.unsplash.com/photo-1510312305653-8ed496efae75?w=600&auto=format&fit=crop",
                "Marrakech", EtatMateriel.DISPONIBLE);

        // --- RANDONNEE ---
        Materiel m4 = createMateriel("Sac à Dos Trekking 65L", CategorieMateriel.RANDONNEE,
                "Sac à dos ergonomique grande capacité avec armature en aluminium. " +
                "Système de ventilation dorsale, ceinture de hanches rembourrée.",
                120.0, 10, 4.8, 42,
                "https://images.unsplash.com/photo-1622260614153-03223fb72052?w=600&auto=format&fit=crop",
                "Ifrane", EtatMateriel.DISPONIBLE);

        Materiel m5 = createMateriel("Bâtons de Randonnée Carbone", CategorieMateriel.RANDONNEE,
                "Paire de bâtons en carbone ultra-légers (185g/pièce). " +
                "Réglables en hauteur, poignées liège ergonomiques.",
                35.0, 20, 4.6, 15,
                "https://images.unsplash.com/photo-1551632811-561732d1e306?w=600&auto=format&fit=crop",
                "Chefchaouen", EtatMateriel.DISPONIBLE);

        Materiel m6 = createMateriel("Chaussures Trail Salomon", CategorieMateriel.RANDONNEE,
                "Chaussures de trail running imperméables avec semelle Contagrip. " +
                "Amorti OrthoLite, idéales pour sentiers techniques.",
                70.0, 6, 4.9, 55,
                "https://images.unsplash.com/photo-1606107557195-0e29a4b5b4aa?w=600&auto=format&fit=crop",
                "Rabat", EtatMateriel.DISPONIBLE);

        // --- PLAGE ---
        Materiel m7 = createMateriel("Paddle Board Gonflable", CategorieMateriel.PLAGE,
                "Stand-up paddle gonflable 320cm avec pompe, pagaie et leash. " +
                "Supporte jusqu'à 120kg. Parfait pour explorer la côte.",
                200.0, 5, 4.4, 28,
                "https://images.unsplash.com/photo-1526290325485-18e63a5e7087?w=600&auto=format&fit=crop",
                "Essaouira", EtatMateriel.DISPONIBLE);

        Materiel m8 = createMateriel("Kit Snorkeling Pro", CategorieMateriel.PLAGE,
                "Masque panoramique anti-buée + tuba sec + palmes réglables. " +
                "Vision 180°, idéal pour la plongée en apnée côtière.",
                55.0, 18, 4.2, 12,
                "https://images.unsplash.com/photo-1544551763-46a013bb70d5?w=600&auto=format&fit=crop",
                "Agadir", EtatMateriel.DISPONIBLE);

        Materiel m9 = createMateriel("Parasol Plage XL", CategorieMateriel.PLAGE,
                "Parasol de plage 2m avec ancrage sable renforcé. " +
                "Protection UV 50+, inclinable. Housse de transport incluse.",
                30.0, 25, 4.0, 8,
                "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=600&auto=format&fit=crop",
                "Tanger", EtatMateriel.DISPONIBLE);

        // --- VOYAGE ---
        Materiel m10 = createMateriel("Valise Cabine Samsonite", CategorieMateriel.VOYAGE,
                "Valise cabine rigide 55cm, 4 roues pivotantes silencieuses. " +
                "Serrure TSA intégrée, compartiment organiseur.",
                90.0, 10, 4.7, 37,
                "https://images.unsplash.com/photo-1565026057447-bc90a3dceb87?w=600&auto=format&fit=crop",
                "Casablanca", EtatMateriel.DISPONIBLE);

        Materiel m11 = createMateriel("GPS Randonnée Garmin", CategorieMateriel.VOYAGE,
                "GPS portable avec cartographie topographique du Maroc. " +
                "Autonomie 25h, étanche IPX7, boussole 3 axes.",
                65.0, 7, 4.8, 19,
                "https://images.unsplash.com/photo-1527004013197-933c4bb611b3?w=600&auto=format&fit=crop",
                "Rabat", EtatMateriel.DISPONIBLE);

        Materiel m12 = createMateriel("Kit Premier Secours Voyage", CategorieMateriel.VOYAGE,
                "Trousse de secours complète 85 pièces. " +
                "Bandages, antiseptique, ciseaux, couverture de survie, sifflet.",
                25.0, 30, 4.1, 9,
                "https://images.unsplash.com/photo-1603398938378-e54eab446dde?w=600&auto=format&fit=crop",
                "Marrakech", EtatMateriel.DISPONIBLE);

        // --- ACCESSOIRES ---
        Materiel m13 = createMateriel("Lampe Frontale LED 1200lm", CategorieMateriel.ACCESSOIRES,
                "Lampe frontale rechargeable USB avec 5 modes d'éclairage. " +
                "1200 lumens, étanche IPX6, batterie 4000mAh.",
                20.0, 35, 4.5, 26,
                "https://images.unsplash.com/photo-1585399000684-d2f72660f092?w=600&auto=format&fit=crop",
                "Fès", EtatMateriel.DISPONIBLE);

        Materiel m14 = createMateriel("Gourde Isotherme 1L", CategorieMateriel.ACCESSOIRES,
                "Gourde inox double paroi, garde froid 24h / chaud 12h. " +
                "Sans BPA, bouchon sport anti-fuite.",
                15.0, 40, 4.3, 44,
                "https://images.unsplash.com/photo-1602143407151-7111542de6e8?w=600&auto=format&fit=crop",
                "Casablanca", EtatMateriel.DISPONIBLE);

        Materiel m15 = createMateriel("Batterie Externe 20000mAh", CategorieMateriel.ACCESSOIRES,
                "Power bank grande capacité avec charge rapide PD 65W. " +
                "2 ports USB-C + 1 USB-A. Charge simultanée de 3 appareils.",
                25.0, 22, 4.6, 33,
                "https://images.unsplash.com/photo-1609091839311-d5365f9ff1c5?w=600&auto=format&fit=crop",
                "Agadir", EtatMateriel.DISPONIBLE);

        // --- LOISIRS ---
        Materiel m16 = createMateriel("Jumelles Observation 10x42", CategorieMateriel.LOISIRS,
                "Jumelles haute performance avec optique ED. " +
                "Grossissement 10x, traitement anti-reflet. Étanches et robustes.",
                50.0, 8, 4.4, 11,
                "https://images.unsplash.com/photo-1516733725897-1aa73b87c8e8?w=600&auto=format&fit=crop",
                "Ifrane", EtatMateriel.DISPONIBLE);

        Materiel m17 = createMateriel("Hamac Double avec Moustiquaire", CategorieMateriel.LOISIRS,
                "Hamac en parachute ultra-léger (600g) pour 2 personnes. " +
                "Moustiquaire intégrée, sangles d'accroche incluses.",
                40.0, 14, 4.7, 21,
                "https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=600&auto=format&fit=crop",
                "Essaouira", EtatMateriel.DISPONIBLE);

        Materiel m18 = createMateriel("Appareil Photo Étanche", CategorieMateriel.LOISIRS,
                "Caméra d'action 4K étanche 30m avec stabilisation. " +
                "Écran tactile, WiFi intégré, accessoires de fixation inclus.",
                95.0, 4, 4.8, 47,
                "https://images.unsplash.com/photo-1502920917128-1aa500764cbd?w=600&auto=format&fit=crop",
                "Casablanca", EtatMateriel.LOUE);

        System.out.println("✅ 18 matériels créés");

        // ===================== RESERVATIONS =====================

        // --- Réservation 1: Terminée avec succès (user1 → tente) ---
        Reservation r1 = createReservation(user1, m1, LocalDate.of(2025, 3, 1),
                LocalDate.of(2025, 3, 5), 1, 750.0, StatutReservation.TERMINEE,
                LocalDate.of(2025, 3, 5));

        // --- Réservation 2: Terminée avec retard + pénalité (user2 → paddle) ---
        Reservation r2 = createReservation(user2, m7, LocalDate.of(2025, 4, 10),
                LocalDate.of(2025, 4, 15), 1, 1200.0, StatutReservation.EN_RETARD,
                LocalDate.of(2025, 4, 18));
        createPenalite(r2, 3, 60.0, LocalDate.of(2025, 4, 18));

        // --- Réservation 3: En cours (user3 → sac trekking) ---
        createReservation(user3, m4, LocalDate.of(2025, 6, 8),
                LocalDate.of(2025, 6, 20), 1, 1560.0, StatutReservation.EN_COURS, null);

        // --- Réservation 4: Terminée (user1 → GPS) ---
        Reservation r4 = createReservation(user1, m11, LocalDate.of(2025, 2, 15),
                LocalDate.of(2025, 2, 20), 1, 390.0, StatutReservation.TERMINEE,
                LocalDate.of(2025, 2, 20));

        // --- Réservation 5: Annulée (user4 → snorkeling) ---
        createReservation(user4, m8, LocalDate.of(2025, 5, 1),
                LocalDate.of(2025, 5, 5), 2, 550.0, StatutReservation.ANNULEE, null);

        // --- Réservation 6: En cours (user5 → valise) ---
        createReservation(user5, m10, LocalDate.of(2025, 6, 5),
                LocalDate.of(2025, 6, 15), 1, 990.0, StatutReservation.EN_COURS, null);

        // --- Réservation 7: Terminée (user2 → lampe frontale) ---
        Reservation r7 = createReservation(user2, m13, LocalDate.of(2025, 1, 10),
                LocalDate.of(2025, 1, 15), 3, 300.0, StatutReservation.TERMINEE,
                LocalDate.of(2025, 1, 15));

        // --- Réservation 8: En retard + pénalité (user3 → chaussures trail) ---
        Reservation r8 = createReservation(user3, m6, LocalDate.of(2025, 5, 20),
                LocalDate.of(2025, 5, 25), 1, 420.0, StatutReservation.EN_RETARD,
                LocalDate.of(2025, 5, 30));
        createPenalite(r8, 5, 35.0, LocalDate.of(2025, 5, 30));

        // --- Réservation 9: Terminée (user4 → hamac) ---
        Reservation r9 = createReservation(user4, m17, LocalDate.of(2025, 4, 1),
                LocalDate.of(2025, 4, 7), 1, 280.0, StatutReservation.TERMINEE,
                LocalDate.of(2025, 4, 7));

        // --- Réservation 10: En cours (user1 → réchaud + sac couchage) ---
        createReservation(user1, m3, LocalDate.of(2025, 6, 10),
                LocalDate.of(2025, 6, 18), 1, 405.0, StatutReservation.EN_COURS, null);

        // --- Réservation 11: Terminée (user5 → bâtons randonnée) ---
        Reservation r11 = createReservation(user5, m5, LocalDate.of(2025, 3, 20),
                LocalDate.of(2025, 3, 25), 2, 420.0, StatutReservation.TERMINEE,
                LocalDate.of(2025, 3, 25));

        // --- Réservation 12: Annulée (user2 → parasol) ---
        createReservation(user2, m9, LocalDate.of(2025, 6, 1),
                LocalDate.of(2025, 6, 3), 1, 90.0, StatutReservation.ANNULEE, null);

        // --- Réservation 13: Terminée (user4 → jumelles) ---
        Reservation r13 = createReservation(user4, m16, LocalDate.of(2025, 2, 1),
                LocalDate.of(2025, 2, 5), 1, 250.0, StatutReservation.TERMINEE,
                LocalDate.of(2025, 2, 5));

        // --- Réservation 14: En cours (user2 → appareil photo) ---
        createReservation(user2, m18, LocalDate.of(2025, 6, 5),
                LocalDate.of(2025, 6, 12), 1, 760.0, StatutReservation.EN_COURS, null);

        // --- Réservation 15: Terminée (user5 → gourde) ---
        Reservation r15 = createReservation(user5, m14, LocalDate.of(2025, 4, 10),
                LocalDate.of(2025, 4, 20), 2, 330.0, StatutReservation.TERMINEE,
                LocalDate.of(2025, 4, 20));

        // --- Réservation 16: Terminée (user1 → batterie externe) ---
        Reservation r16 = createReservation(user1, m15, LocalDate.of(2025, 5, 1),
                LocalDate.of(2025, 5, 10), 1, 250.0, StatutReservation.TERMINEE,
                LocalDate.of(2025, 5, 10));

        System.out.println("✅ 16 réservations créées (avec pénalités)");

        // ===================== REVIEWS =====================
        createReview(user1, m1, 5, "Excellente tente ! Montage ultra rapide en 2 minutes. Très imperméable même sous la pluie. Je recommande vivement.", LocalDate.of(2025, 3, 6));
        createReview(user2, m7, 4, "Super paddle board, très stable pour les débutants. Juste un peu lourd à transporter gonfler.", LocalDate.of(2025, 4, 19));
        createReview(user1, m11, 5, "GPS fiable avec une autonomie impressionnante. Les cartes topo du Maroc sont très détaillées.", LocalDate.of(2025, 2, 21));
        createReview(user3, m6, 5, "Les meilleures chaussures de trail que j'ai testées ! Accroche parfaite sur tous les terrains.", LocalDate.of(2025, 5, 31));
        createReview(user4, m17, 4, "Hamac très confortable et léger. La moustiquaire est un vrai plus. Un peu complexe à installer la première fois.", LocalDate.of(2025, 4, 8));
        createReview(user2, m13, 5, "Lampe frontale puissante ! Les 5 modes sont pratiques. La recharge USB est un gros avantage.", LocalDate.of(2025, 1, 16));
        createReview(user5, m5, 4, "Bâtons légers et robustes. Les poignées en liège sont agréables. Bon rapport qualité-prix.", LocalDate.of(2025, 3, 26));
        createReview(user4, m16, 5, "Jumelles parfaites pour l'observation d'oiseaux à Ifrane. Optique cristalline et très lumineuse.", LocalDate.of(2025, 2, 6));
        createReview(user5, m14, 4, "Gourde solide qui garde l'eau fraîche toute la journée. Le bouchon sport est pratique.", LocalDate.of(2025, 4, 21));
        createReview(user1, m15, 5, "Batterie externe indispensable ! Charge rapide et grande capacité. A survécu à 3 jours de trek.", LocalDate.of(2025, 5, 11));
        createReview(user5, m1, 4, "Bonne tente, spacieuse pour 3 personnes. Un peu chaude en été mais parfaite en mi-saison.", LocalDate.of(2025, 5, 15));
        createReview(user3, m4, 5, "Sac à dos ultra-confortable même chargé à 15kg. Le système de ventilation dorsale est top.", LocalDate.of(2025, 6, 9));

        System.out.println("✅ 12 reviews créées");
        System.out.println("🎉 Initialisation complète !");
    }

    // ===================== HELPER METHODS =====================

    private User createUser(String username, String email, String firstName, String lastName,
                            String phone, String address, Role userRole, LocalDate dateInscription) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode("123456"));
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPhone(phone);
        user.setAddress(address);
        user.setEnabled(true);
        user.setDateInscription(dateInscription);
        user.getRoles().add(userRole);
        return userRepository.save(user);
    }

    private Materiel createMateriel(String nom, CategorieMateriel categorie, String description,
                                     double prixParJour, int stock, double rating, int nbReservations,
                                     String imageUrl, String localisation, EtatMateriel etat) {
        Materiel m = new Materiel();
        m.setNom(nom);
        m.setCategorie(categorie);
        m.setDescription(description);
        m.setPrixParJour(prixParJour);
        m.setStock(stock);
        m.setRating(rating);
        m.setNbReservations(nbReservations);
        m.setImageUrl(imageUrl);
        m.setLocalisation(localisation);
        m.setEtat(etat);
        return materielRepository.save(m);
    }

    private Reservation createReservation(User user, Materiel materiel,
                                           LocalDate dateDebut, LocalDate dateFin,
                                           int quantite, double prixTotal,
                                           StatutReservation statut, LocalDate dateRetour) {
        Reservation r = new Reservation();
        r.setUser(user);
        r.setMateriel(materiel);
        r.setDateDebut(dateDebut);
        r.setDateFin(dateFin);
        r.setQuantite(quantite);
        r.setPrixTotal(prixTotal);
        r.setStatut(statut);
        r.setDateRetour(dateRetour);
        return reservationRepository.save(r);
    }

    private void createPenalite(Reservation reservation, int joursRetard,
                                 double montant, LocalDate dateCalcul) {
        Penalite p = new Penalite();
        p.setReservation(reservation);
        p.setJoursRetard(joursRetard);
        p.setMontant(montant);
        p.setDateCalcul(dateCalcul);
        penaliteRepository.save(p);
    }

    private void createReview(User user, Materiel materiel, int rating,
                               String commentaire, LocalDate date) {
        Review review = new Review();
        review.setUser(user);
        review.setMateriel(materiel);
        review.setRating(rating);
        review.setCommentaire(commentaire);
        review.setDate(date);
        reviewRepository.save(review);
    }
}
