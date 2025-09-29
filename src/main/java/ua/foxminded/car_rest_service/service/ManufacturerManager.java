package ua.foxminded.car_rest_service.service;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ua.foxminded.car_rest_service.rest.dto.ManufacturerDTO;

public interface ManufacturerManager {

    boolean exists(String name);

    ManufacturerDTO createManufacturer(@NotNull ManufacturerDTO manufacturerDTO);

    ManufacturerDTO findByName(@NotNull String name);

    Page<ManufacturerDTO> findAll(@NotNull Pageable pageable);

    ManufacturerDTO updateManufacturer(@NotNull String name, @NotNull ManufacturerDTO manufacturerDTO);

    void deleteByName(@NotNull String name);
}
