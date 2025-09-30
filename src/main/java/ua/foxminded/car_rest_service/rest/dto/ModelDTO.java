package ua.foxminded.car_rest_service.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

public record ModelDTO(
        Long id,

        @NotBlank(message = "Name cannot be empty")
        String name,

        @NotNull(message = "Year cannot be null")
        @PastOrPresent(message = "Year cannot be in the future")
        Integer year,

        @NotNull(message = "Manufacturer ID cannot be null")
        Long manufacturerId
) {
}
