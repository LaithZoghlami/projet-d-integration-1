package com.mototaxi.controller;

import com.mototaxi.dto.PriceEstimateRequest;
import com.mototaxi.dto.PriceEstimateResponse;
import com.mototaxi.dto.RideRequest;
import com.mototaxi.dto.RideResponse;
import com.mototaxi.exception.BadRequestException;
import com.mototaxi.exception.ResourceNotFoundException;
import com.mototaxi.model.Driver;
import com.mototaxi.model.User;
import com.mototaxi.repository.DriverRepository;
import com.mototaxi.repository.UserRepository;
import com.mototaxi.service.RideService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rides")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RideController {

    private final RideService rideService;
    private final UserRepository userRepository;
    private final DriverRepository driverRepository;

    @PostMapping("/estimate")
    public ResponseEntity<PriceEstimateResponse> estimatePrice(@Valid @RequestBody PriceEstimateRequest request) {
        return ResponseEntity.ok(rideService.estimatePrice(request));
    }

    @PostMapping
    public ResponseEntity<RideResponse> requestRide(@Valid @RequestBody RideRequest request, Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new BadRequestException("Authentification requise pour commander une course");
        }

        User authUser = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable: " + authentication.getName()));

        Long customerId;
        if (authUser.getRole() == User.Role.ADMIN) {
            if (request.getCustomerId() != null) {
                User targetCustomer = userRepository.findById(request.getCustomerId())
                        .orElseThrow(() -> new ResourceNotFoundException("Client introuvable"));
                customerId = targetCustomer.getId();
            } else {
                customerId = authUser.getId();
            }
        } else if (authUser.getRole() == User.Role.CUSTOMER) {
            customerId = authUser.getId();
        } else {
            throw new BadRequestException("Seuls les clients peuvent commander une course");
        }

        return ResponseEntity.ok(rideService.requestRide(request, customerId));
    }

    @GetMapping("/pending")
    public ResponseEntity<List<RideResponse>> getPendingRides(@RequestParam(required = false) Long driverId) {
        if (driverId != null) {
            return ResponseEntity.ok(rideService.getPendingRidesForDriver(driverId));
        }
        return ResponseEntity.ok(rideService.getPendingRides());
    }

    @GetMapping("/driver/{driverId}/active")
    public ResponseEntity<RideResponse> getActiveRideForDriver(@PathVariable Long driverId) {
        RideResponse active = rideService.getActiveRideForDriver(driverId);
        return ResponseEntity.ok(active);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RideResponse> getRideById(@PathVariable Long id) {
        return ResponseEntity.ok(rideService.getRideById(id));
    }

    @PutMapping("/{id}/accept")
    public ResponseEntity<RideResponse> acceptRide(@PathVariable Long id,
                                                   @RequestParam(required = false) Long driverId,
                                                   Authentication authentication) {
        Long effectiveDriverId = driverId;
        if (authentication != null && authentication.getName() != null) {
            User user = userRepository.findByEmail(authentication.getName()).orElse(null);
            if (user != null && user.getRole() == User.Role.DRIVER) {
                Driver driver = driverRepository.findByUserId(user.getId()).orElse(null);
                if (driver != null) {
                    effectiveDriverId = driver.getId();
                }
            }
        }
        if (effectiveDriverId == null) {
            throw new BadRequestException("Identifiant du chauffeur requis");
        }
        return ResponseEntity.ok(rideService.acceptRide(id, effectiveDriverId));
    }

    @PutMapping("/{id}/start")
    public ResponseEntity<RideResponse> startRide(@PathVariable Long id) {
        return ResponseEntity.ok(rideService.startRide(id));
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<RideResponse> completeRide(@PathVariable Long id) {
        return ResponseEntity.ok(rideService.completeRide(id));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<RideResponse> cancelRide(@PathVariable Long id, Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new BadRequestException("Authentification requise pour annuler une course");
        }
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur authentifié introuvable"));
        return ResponseEntity.ok(rideService.cancelRide(id, user.getId()));
    }

    @GetMapping("/customer/{id}")
    public ResponseEntity<List<RideResponse>> getRidesByCustomer(@PathVariable Long id, Authentication authentication) {
        if (authentication != null && authentication.getName() != null) {
            User authUser = userRepository.findByEmail(authentication.getName()).orElse(null);
            if (authUser != null && authUser.getRole() == User.Role.CUSTOMER) {
                id = authUser.getId();
            }
        }
        return ResponseEntity.ok(rideService.getRidesByCustomer(id));
    }

    @GetMapping("/my-rides")
    public ResponseEntity<List<RideResponse>> getMyRides(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new BadRequestException("Authentification requise");
        }
        User authUser = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
        return ResponseEntity.ok(rideService.getRidesByCustomer(authUser.getId()));
    }

    @GetMapping("/driver/{id}")
    public ResponseEntity<List<RideResponse>> getRidesByDriver(@PathVariable Long id, Authentication authentication) {
        if (authentication != null && authentication.getName() != null) {
            User user = userRepository.findByEmail(authentication.getName()).orElse(null);
            if (user != null && user.getRole() == User.Role.DRIVER) {
                Driver driver = driverRepository.findByUserId(user.getId()).orElse(null);
                if (driver != null) {
                    id = driver.getId();
                }
            }
        }
        return ResponseEntity.ok(rideService.getRidesByDriver(id));
    }

    @GetMapping("/driver/my-rides")
    public ResponseEntity<List<RideResponse>> getMyDriverRides(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new BadRequestException("Authentification requise");
        }
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
        Driver driver = driverRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Profil chauffeur introuvable"));
        return ResponseEntity.ok(rideService.getRidesByDriver(driver.getId()));
    }
}
