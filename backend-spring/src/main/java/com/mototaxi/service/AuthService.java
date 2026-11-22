package com.mototaxi.service;

import com.mototaxi.dto.*;
import com.mototaxi.exception.BadRequestException;
import com.mototaxi.model.Driver;
import com.mototaxi.model.User;
import com.mototaxi.repository.DriverRepository;
import com.mototaxi.repository.UserRepository;
import com.mototaxi.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final DriverRepository driverRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadRequestException("Utilisateur introuvable"));

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        Long driverId = null;
        if (user.getRole() == User.Role.DRIVER) {
            Driver driver = driverRepository.findByUserId(user.getId())
                    .orElseThrow(() -> new BadRequestException("Profil chauffeur introuvable"));

            if (driver.getStatus() == Driver.DriverStatus.PENDING) {
                throw new BadRequestException("Votre compte est en attente de validation par l'administrateur. Vous ne pouvez pas vous connecter tant que votre dossier n'est pas approuvé.");
            }
            if (driver.getStatus() == Driver.DriverStatus.REFUSED) {
                throw new BadRequestException("Votre candidature de chauffeur a été refusée par l'administration. Veuillez contacter le support.");
            }

            driverId = driver.getId();
        }

        return AuthResponse.builder()
                .token(token)
                .role(user.getRole().name())
                .userId(user.getId())
                .driverId(driverId)
                .fullName(user.getFirstName() + " " + user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .build();
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Cet email est déjà utilisé par un autre compte");
        }

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole() != null ? request.getRole() : User.Role.CUSTOMER)
                .build();

        user = userRepository.save(user);

        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtUtil.generateToken(userDetails);

        return AuthResponse.builder()
                .token(token)
                .role(user.getRole().name())
                .userId(user.getId())
                .fullName(user.getFirstName() + " " + user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .build();
    }

    @Transactional
    public AuthResponse driverRegister(DriverRegistrationRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Cet email est déjà utilisé par un autre chauffeur");
        }

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(User.Role.DRIVER)
                .build();

        user = userRepository.save(user);

        String licenseNum = (request.getLicenseNumber() != null && !request.getLicenseNumber().isBlank())
                ? request.getLicenseNumber()
                : "PERM-" + System.currentTimeMillis();

        Driver driver = Driver.builder()
                .user(user)
                .licenseNumber(licenseNum)
                .idCardPhoto(request.getIdCardPhoto())
                .licensePhoto(request.getLicensePhoto())
                .vehicleType(request.getVehicleType() != null ? request.getVehicleType() : Driver.VehicleType.MOTO)
                .vehiclePlate(request.getVehiclePlate())
                .isAvailable(false)
                .status(Driver.DriverStatus.PENDING)
                .totalEarnings(0.0)
                .build();

        driver = driverRepository.save(driver);

        // Pas de token JWT actif : le compte reste inactif jusqu'à validation administrative
        return AuthResponse.builder()
                .token(null)
                .role(user.getRole().name())
                .userId(user.getId())
                .driverId(driver.getId())
                .fullName(user.getFirstName() + " " + user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .build();
    }
}
