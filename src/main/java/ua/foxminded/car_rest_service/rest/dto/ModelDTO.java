package ua.foxminded.car_rest_service.rest.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ModelDTO(
        Long id,

        @NotBlank(message = "Name cannot be empty")
        String name,

        @NotNull(message = "Year cannot be null")
        @Min(value = 1886, message = "Year must be no earlier than 1886")
        @Max(value = 2100, message = "Year must be realistic")
        Integer year,

        @NotNull(message = "Manufacturer ID cannot be null")
        Long manufacturerId
) {
}
