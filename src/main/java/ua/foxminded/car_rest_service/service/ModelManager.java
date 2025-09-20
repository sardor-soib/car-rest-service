package ua.foxminded.car_rest_service.service;

import ua.foxminded.car_rest_service.rest.dto.ModelDTO;

import java.util.List;

public interface ModelManager {

    void addModel(ModelDTO modelDTO);

    ModelDTO findById(Long id);

    List<ModelDTO> findAll();

    void updateModel(ModelDTO modelDTO);

    void deleteById(Long id);
}
