package com.nowfel.cargotracker.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateShipmentRequest(
        @NotBlank
        @Pattern(regexp = "^[A-Za-z]{3}$", message = "must be a 3-letter IATA airport code")
        String origin,

        @NotBlank
        @Pattern(regexp = "^[A-Za-z]{3}$", message = "must be a 3-letter IATA airport code")
        String destination,

        @NotNull
        @DecimalMin(value = "0.1", message = "must be at least 0.1 kg")
        @DecimalMax(value = "50000", message = "must not exceed 50000 kg")
        BigDecimal weightKg,

        @NotBlank
        @Size(max = 100)
        String shipper
) {
}
