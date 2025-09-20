package ua.foxminded.car_rest_service.service;

import ua.foxminded.car_rest_service.rest.dto.ManufacturerDTO;

import java.util.List;

public interface ManufacturerManager {

    void addManufacturer(ManufacturerDTO manufacturerDTO);

    ManufacturerDTO findById(Long id);

    List<ManufacturerDTO> findAll();

    void updateManufacturer(ManufacturerDTO manufacturerDTO);

    void deleteById(Long id);
}
