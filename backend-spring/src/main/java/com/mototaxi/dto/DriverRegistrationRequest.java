package com.mototaxi.dto;

import com.mototaxi.model.Driver;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class DriverRegistrationRequest extends RegisterRequest {

    private String licenseNumber;

    private String idCardPhoto;

    private String licensePhoto;

    private Driver.VehicleType vehicleType;

    @NotBlank(message = "Vehicle plate is required")
    private String vehiclePlate;
}
