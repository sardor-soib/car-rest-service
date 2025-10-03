package ua.foxminded.car_rest_service.rest.dto;

import jakarta.validation.constraints.*;

public record CarDTO(
        Long id,

        @NotBlank(message = "Serial number cannot be empty")
        String serial,

        @NotNull(message = "Year cannot be null")
        @Min(value = 1886, message = "Year must be no earlier than 1886")
        @Max(value = 2100, message = "Year must be realistic")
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
