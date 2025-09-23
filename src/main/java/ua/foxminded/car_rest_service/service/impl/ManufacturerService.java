package ua.foxminded.car_rest_service.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import ua.foxminded.car_rest_service.repository.ManufacturerRepository;
import ua.foxminded.car_rest_service.repository.entity.Manufacturer;
import ua.foxminded.car_rest_service.rest.dto.ManufacturerDTO;
import ua.foxminded.car_rest_service.service.ManufacturerManager;
import ua.foxminded.car_rest_service.service.mapper.ManufacturerMapper;

@Service
@Validated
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
    public ManufacturerDTO createManufacturer(ManufacturerDTO manufacturerDTO) {
        log.info("Creating manufacturer: {}", manufacturerDTO);

        Manufacturer manufacturer = manufacturerMapper.toEntity(manufacturerDTO);
        return manufacturerMapper.toDTO(manufacturerRepository.save(manufacturer));
    }

    @Override
    public ManufacturerDTO findByName(String name) {
        log.info("Finding manufacturer by name: {}", name);
        return manufacturerRepository.findByName(name)
                .map(manufacturerMapper::toDTO)
                .orElse(ManufacturerDTO.builder().build());

    }

    @Override
    public Page<ManufacturerDTO> findAll(Pageable pageable) {
        log.info("Finding all manufacturers.");
        return manufacturerRepository.findAll(pageable)
                .map(manufacturerMapper::toDTO);
    }

    @Override
    public ManufacturerDTO updateManufacturer(ManufacturerDTO manufacturerDTO) {
        log.info("Updating manufacturer: {}", manufacturerDTO);
        Manufacturer manufacturer = manufacturerMapper.toEntity(manufacturerDTO);
        return manufacturerMapper.toDTO(manufacturerRepository.save(manufacturer));
    }

    @Override
    public void deleteByName(String name) {
        log.info("Deleting manufacturer by name: {}", name);
        manufacturerRepository.findByName(name)
                .ifPresent(manufacturerRepository::delete);
    }
}
