package ua.foxminded.car_rest_service.service.impl;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import ua.foxminded.car_rest_service.repository.ManufacturerRepository;
import ua.foxminded.car_rest_service.repository.entity.Manufacturer;
import ua.foxminded.car_rest_service.rest.dto.ManufacturerDTO;
import ua.foxminded.car_rest_service.service.ManufacturerManager;
import ua.foxminded.car_rest_service.service.mapper.ManufacturerMapper;

@Service
@Validated
@Transactional
public class ManufacturerService implements ManufacturerManager {

    private static final Logger log = LoggerFactory.getLogger(ManufacturerService.class);

    private final ManufacturerRepository manufacturerRepository;
    private final ManufacturerMapper manufacturerMapper;

    @Autowired
    public ManufacturerService(ManufacturerRepository manufacturerRepository, ManufacturerMapper manufacturerMapper) {
        this.manufacturerRepository = manufacturerRepository;
        this.manufacturerMapper = manufacturerMapper;
    }

    @Override
    public boolean exists(@NotNull String name) {
        return manufacturerRepository.findByNameIgnoreCase(name).isPresent();
    }

    @Override
    public ManufacturerDTO createManufacturer(@NotNull @Valid ManufacturerDTO manufacturerDTO) {
        log.info("Creating manufacturer: {}", manufacturerDTO);
        if (exists(manufacturerDTO.name())) {
            throw new IllegalArgumentException(
                    String.format("Manufacturer with name '%s' already exists", manufacturerDTO.name()));
        }

        Manufacturer manufacturer = manufacturerMapper.toEntity(manufacturerDTO);
        return manufacturerMapper.toDTO(manufacturerRepository.save(manufacturer));
    }

    @Override
    public ManufacturerDTO findByName(@NotNull String name) {
        log.info("Finding manufacturer by name: {}", name);
        return manufacturerRepository.findByNameIgnoreCase(name)
                .map(manufacturerMapper::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException(String.format("Manufacturer with name %s not found", name)));

    }

    @Override
    public Page<ManufacturerDTO> findAll(@NotNull Pageable pageable) {
        log.info("Finding all manufacturers.");
        return manufacturerRepository.findAll(pageable)
                .map(manufacturerMapper::toDTO);
    }

    @Override
    public ManufacturerDTO updateManufacturer(@NotNull String name, @NotNull @Valid ManufacturerDTO manufacturerDTO) {
        log.info("Updating manufacturer: {}", manufacturerDTO);

        // Find the existing entity to update
        Manufacturer existingManufacturer = manufacturerRepository.findByNameIgnoreCase(name)
                .orElseThrow(() -> new ResourceNotFoundException(String.format("Manufacturer with name %s not found", name)));

        // Update its properties from the DTO
        existingManufacturer.setName(manufacturerDTO.name());
        existingManufacturer.setCountry(manufacturerDTO.country());

        return manufacturerMapper.toDTO(manufacturerRepository.save(existingManufacturer));
    }

    @Override
    public void deleteByName(@NotNull String manufacturer) {
        log.info("Deleting manufacturer by name: {}", manufacturer);
        if (!exists(manufacturer)) {
            throw new ResourceNotFoundException("Manufacturer with name '" + manufacturer + "' not found");
        }
        manufacturerRepository.deleteByNameIgnoreCase(manufacturer);
        log.info("Manufacturer '{}' was successfully deleted", manufacturer);
    }
}
