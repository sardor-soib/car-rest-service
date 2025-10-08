package ua.foxminded.car_rest_service.service.impl;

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
import ua.foxminded.car_rest_service.repository.ModelRepository;
import ua.foxminded.car_rest_service.repository.entity.Model;
import ua.foxminded.car_rest_service.rest.dto.ModelDTO;
import ua.foxminded.car_rest_service.service.ManufacturerManager;
import ua.foxminded.car_rest_service.service.ModelManager;
import ua.foxminded.car_rest_service.service.mapper.ModelMapper;

@Service
@Validated
@Transactional
public class ModelService implements ModelManager {

    private static final Logger log = LoggerFactory.getLogger(ModelService.class);

    private final ManufacturerManager manufacturerManager;
    private final ModelRepository modelRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public ModelService(ManufacturerManager manufacturerManager, ModelRepository modelRepository, ModelMapper modelMapper) {
        this.manufacturerManager = manufacturerManager;
        this.modelRepository = modelRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public boolean exists(@NotNull String manufacturer, @NotNull String name) {
        log.info("Checking if model with name '{}' exists for manufacturer '{}'", name, manufacturer);
        return modelRepository.existsByManufacturerNameAndNameIgnoreCase(manufacturer, name);
    }

    @Override
    public ModelDTO createModel(@NotNull String manufacturer, @NotNull ModelDTO modelDTO) {
        log.info("Creating model: {}", modelDTO);
        if (!manufacturerManager.exists(manufacturer)) {
            throw new ResourceNotFoundException("Manufacturer with name " + manufacturer + " not found");
        }
        if (exists(manufacturer, modelDTO.name())) {
            throw new IllegalArgumentException(String
                    .format("Model with name %s already exists for manufacturer %s", modelDTO.name(), manufacturer));
        }
        Model model = modelMapper.toEntity(modelDTO);
        return modelMapper.toDTO(modelRepository.save(model));
    }

    @Override
    public ModelDTO findByName(@NotNull String manufacturer, @NotNull String name) {
        log.info("Finding model by name: {}", name);
        return modelRepository.findByManufacturerNameAndNameIgnoreCase(manufacturer, name).map(modelMapper::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Model with name '%s' not found for manufacturer '%s'", name, manufacturer)));
    }

    @Override
    public Page<ModelDTO> findByManufacturer(@NotNull String manufacturer, @NotNull Pageable pageable) {
        log.info("Finding all models for manufacturer: {}", manufacturer);
        return modelRepository.findByManufacturerNameIgnoreCase(manufacturer, pageable).map(modelMapper::toDTO);
    }

    @Override
    public ModelDTO updateModel(@NotNull String manufacturer, @NotNull String model, @NotNull ModelDTO modelDTO) {
        log.info("Updating model: {}", modelDTO);
        if (!modelRepository.existsByManufacturerNameAndNameIgnoreCase(manufacturer, model)) {
            throw new ResourceNotFoundException(
                    String.format("Model with name %s and manufacturer %s not found", modelDTO.name(), manufacturer));
        }
        return modelMapper.toDTO(modelRepository.save(modelMapper.toEntity(modelDTO)));
    }

    @Override
    public void deleteByName(@NotNull String manufacturer, @NotNull String name) {
        log.info("Deleting model by name: {} for manufacturer: {}", name, manufacturer);
        Model model = modelRepository.findByManufacturerNameAndNameIgnoreCase(manufacturer, name)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Model with name '%s' not found for manufacturer '%s'", name, manufacturer)));
        modelRepository.delete(model);
        log.debug("Model '{}' for manufacturer '{}' was successfully deleted", name, manufacturer);
    }
}
