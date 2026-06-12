package com.travelrent.trip.service;

import com.travelrent.trip.entity.Materiel;
import com.travelrent.trip.entity.Review;
import com.travelrent.trip.entity.User;
import com.travelrent.trip.exception.ResourceNotFoundException;
import com.travelrent.trip.repository.MaterielRepository;
import com.travelrent.trip.repository.ReviewRepository;
import com.travelrent.trip.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final MaterielRepository materielRepository;
    private final UserRepository userRepository;

    public ReviewService(ReviewRepository reviewRepository,
                         MaterielRepository materielRepository,
                         UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.materielRepository = materielRepository;
        this.userRepository = userRepository;
    }

    public List<Review> getReviewsForMateriel(Long materielId) {
        return reviewRepository.findByMaterielIdOrderByDateDesc(materielId);
    }

    @Transactional
    public Review addReview(String username, Long materielId, int rating, String commentaire) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("La note doit être comprise entre 1 et 5.");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé: " + username));

        Materiel materiel = materielRepository.findById(materielId)
                .orElseThrow(() -> new ResourceNotFoundException("Matériel non trouvé id=" + materielId));

        if (reviewRepository.existsByMaterielAndUser(materiel, user)) {
            throw new IllegalArgumentException("Vous avez déjà laissé un avis pour ce matériel.");
        }

        Review review = new Review();
        review.setUser(user);
        review.setMateriel(materiel);
        review.setRating(rating);
        review.setCommentaire(commentaire);
        review.setDate(LocalDate.now());

        Review savedReview = reviewRepository.save(review);

        Double avgRating = reviewRepository.getAverageRatingForMateriel(materiel);
        if (avgRating != null) {
            double roundedRating = Math.round(avgRating * 10.0) / 10.0;
            materiel.setRating(roundedRating);
        } else {
            materiel.setRating(rating);
        }
        materielRepository.save(materiel);

        return savedReview;
    }
}
