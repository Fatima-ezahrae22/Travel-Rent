package com.travelrent.trip.service;

import com.travelrent.trip.entity.User;
import com.travelrent.trip.exception.ResourceNotFoundException;
import com.travelrent.trip.repository.ReservationRepository;
import com.travelrent.trip.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final ReservationRepository reservationRepository;

    public UserService(UserRepository userRepository,
                       ReservationRepository reservationRepository) {
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
    }

    @Transactional
    public void deleteUser(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User introuvable id=" + id));

        if (user.getUsername().equalsIgnoreCase("admin")) {
            throw new IllegalArgumentException("admin");
        }

        if (reservationRepository.existsByUser(user)) {
            throw new IllegalArgumentException("reservations");
        }

        // option sécurité : supprimer relation roles avant suppression
        user.getRoles().clear();
        userRepository.save(user);

        userRepository.delete(user);
    }

}
