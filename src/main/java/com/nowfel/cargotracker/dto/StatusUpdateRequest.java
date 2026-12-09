package com.nowfel.cargotracker.dto;

import com.nowfel.cargotracker.model.ShipmentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record StatusUpdateRequest(
        @NotNull
        ShipmentStatus status,

        @NotBlank
        @Pattern(regexp = "^[A-Za-z]{3}$", message = "must be a 3-letter IATA airport code")
        String location,

        @Size(max = 255)
        String note
) {
}
