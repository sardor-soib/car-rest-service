package ua.foxminded.car_rest_service.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ua.foxminded.car_rest_service.rest.dto.ManufacturerDTO;

public interface ManufacturerManager {

    boolean exists(@NotNull String name);

    ManufacturerDTO createManufacturer(@NotNull @Valid ManufacturerDTO manufacturerDTO);

    ManufacturerDTO findByName(@NotNull String name);

    Page<ManufacturerDTO> findAll(@NotNull Pageable pageable);

    ManufacturerDTO updateManufacturer(@NotNull String name, @NotNull @Valid ManufacturerDTO manufacturerDTO);

    void deleteByName(@NotNull String name);
}
