package com.mototaxi.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "drivers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    @JsonIgnoreProperties({"passwordHash", "hibernateLazyInitializer", "handler"})
    private User user;

    @Column(nullable = true)
    private String licenseNumber;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String idCardPhoto;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String licensePhoto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleType vehicleType;

    @Column(nullable = false)
    private String vehiclePlate;

    @Column(nullable = false)
    @Builder.Default
    private boolean isAvailable = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private DriverStatus status = DriverStatus.PENDING;

    private Double currentLat;

    private Double currentLng;

    @Builder.Default
    private Double totalEarnings = 0.0;

    private String documents;

    public enum VehicleType {
        MOTO, TAXI, EXPRESS
    }

    public enum DriverStatus {
        PENDING, VALIDATED, REFUSED
    }
}
