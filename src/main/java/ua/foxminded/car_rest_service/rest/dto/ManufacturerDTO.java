package ua.foxminded.car_rest_service.rest.dto;

import jakarta.validation.constraints.NotBlank;

public record ManufacturerDTO(
        Long id,

        @NotBlank(message = "Manufacturer name cannot be empty")
        String name,

        @NotBlank(message = "Manufacturer country cannot be empty")
        String country
) {
}