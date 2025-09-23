package ua.foxminded.car_rest_service.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import ua.foxminded.car_rest_service.repository.ModelRepository;
import ua.foxminded.car_rest_service.repository.entity.Model;
import ua.foxminded.car_rest_service.rest.dto.ModelDTO;
import ua.foxminded.car_rest_service.service.ModelManager;
import ua.foxminded.car_rest_service.service.mapper.ModelMapper;


@Service
@Validated
public class ModelService implements ModelManager {

    private static final Logger log = LoggerFactory.getLogger(ModelService.class);

    private final ModelRepository modelRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public ModelService(ModelRepository modelRepository, ModelMapper modelMapper) {
        this.modelRepository = modelRepository;
        this.modelMapper = modelMapper;
    }


    @Override
    public ModelDTO createModel(ModelDTO modelDTO) {
        log.info("Creating model: {}", modelDTO);
        Model model = modelMapper.toEntity(modelDTO);
        return modelMapper.toDTO(modelRepository.save(model));
    }

    @Override
    public ModelDTO findByName(String name) {
        log.info("Finding model by name: {}", name);
        return modelRepository.findByName(name)
                .map(modelMapper::toDTO)
                .orElse(ModelDTO.builder().build());
    }

    @Override
    public Page<ModelDTO> findAll(Pageable pageable) {
        log.info("Finding all models");
        return modelRepository.findAll(pageable)
                .map(modelMapper::toDTO);
    }

    @Override
    public ModelDTO updateModel(ModelDTO modelDTO) {
        log.info("Updating model: {}", modelDTO);
        Model model = modelMapper.toEntity(modelDTO);
        return modelMapper.toDTO(modelRepository.save(model));
    }

    @Override
    public void deleteByName(String name) {
        log.info("Deleting model by name: {}", name);
        modelRepository.findByName(name).ifPresent(modelRepository::delete);
    }
}
