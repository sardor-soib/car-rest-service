package ua.foxminded.car_rest_service.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;

public record CarDTO(
        Long id,

        @NotBlank(message = "Serial number cannot be empty")
        String serial,

        @NotNull(message = "Year cannot be null")
        @PastOrPresent(message = "Year cannot be in the future")
        Integer year,

        @NotBlank(message = "Color cannot be empty")
        String color,

        @NotNull(message = "Mileage cannot be null")
        @PositiveOrZero(message = "Mileage must be a non-negative number")
        Integer mileage,

        @NotNull(message = "Model ID cannot be null")
        Long modelId,

        @NotNull(message = "Manufacturer ID cannot be null")
        Long manufacturerId,

        @NotBlank(message = "Car type cannot be empty")
        String type
) {
}
