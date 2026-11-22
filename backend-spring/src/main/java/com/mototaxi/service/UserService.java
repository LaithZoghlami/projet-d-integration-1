package com.mototaxi.service;

import com.mototaxi.dto.PagedResponse;
import com.mototaxi.exception.ResourceNotFoundException;
import com.mototaxi.model.Driver;
import com.mototaxi.model.Rating;
import com.mototaxi.model.Ride;
import com.mototaxi.model.User;
import com.mototaxi.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final DriverRepository driverRepository;
    private final RideRepository rideRepository;
    private final PaymentRepository paymentRepository;
    private final RatingRepository ratingRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    @Transactional
    public User updateUser(Long id, User updatedUser) {
        User user = getUserById(id);
        if (updatedUser.getFirstName() != null) user.setFirstName(updatedUser.getFirstName());
        if (updatedUser.getLastName() != null) user.setLastName(updatedUser.getLastName());
        if (updatedUser.getPhone() != null) user.setPhone(updatedUser.getPhone());
        if (updatedUser.getAvatarUrl() != null) user.setAvatarUrl(updatedUser.getAvatarUrl());
        return userRepository.save(user);
    }

    @Transactional
    public User resetPasswordByAdmin(Long id, String newPassword) {
        User user = getUserById(id);
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        return userRepository.save(user);
    }

    public PagedResponse<User> getAllUsers(Pageable pageable) {
        Page<User> page = userRepository.findAll(pageable);
        return PagedResponse.<User>builder()
                .content(page.getContent())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .currentPage(page.getNumber())
                .build();
    }

    public List<User> getAllUsersList() {
        return userRepository.findAll();
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'id : " + id));

        // 1. Si l'utilisateur est un chauffeur ou a un profil chauffeur
        driverRepository.findByUserId(id).ifPresent(driver -> {
            // Supprimer toutes les courses associées au chauffeur
            List<Ride> driverRides = rideRepository.findByDriver(driver);
            for (Ride ride : driverRides) {
                paymentRepository.findByRideId(ride.getId()).ifPresent(paymentRepository::delete);
                ratingRepository.findByRideId(ride.getId()).ifPresent(ratingRepository::delete);
                chatMessageRepository.deleteByRideId(ride.getId());
                rideRepository.delete(ride);
            }
            // Supprimer les avis résiduels liés au chauffeur
            List<Rating> driverRatings = ratingRepository.findByDriverId(driver.getId());
            ratingRepository.deleteAll(driverRatings);

            // Supprimer le profil chauffeur
            driverRepository.delete(driver);
        });

        // 2. Si l'utilisateur a des courses en tant que client
        List<Ride> customerRides = rideRepository.findByCustomer(user);
        for (Ride ride : customerRides) {
            paymentRepository.findByRideId(ride.getId()).ifPresent(paymentRepository::delete);
            ratingRepository.findByRideId(ride.getId()).ifPresent(ratingRepository::delete);
            chatMessageRepository.deleteByRideId(ride.getId());
            rideRepository.delete(ride);
        }

        // 3. Supprimer les avis déposés par ce client
        List<Rating> customerRatings = ratingRepository.findByCustomerId(id);
        ratingRepository.deleteAll(customerRatings);

        // 4. Supprimer les messages de chat envoyés par ce client
        chatMessageRepository.deleteBySenderId(id);

        // 5. Supprimer l'utilisateur de la base de données
        userRepository.delete(user);
    }
}
