package ua.foxminded.car_rest_service.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ua.foxminded.car_rest_service.rest.dto.ManufacturerDTO;

public interface ManufacturerManager {

    ManufacturerDTO createManufacturer(ManufacturerDTO manufacturerDTO);

    ManufacturerDTO findByName(String name);

    Page<ManufacturerDTO> findAll(Pageable pageable);

    ManufacturerDTO updateManufacturer(ManufacturerDTO manufacturerDTO);

    void deleteByName(String name);
}
