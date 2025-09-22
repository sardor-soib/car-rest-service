package ua.foxminded.car_rest_service.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ua.foxminded.car_rest_service.rest.dto.ModelDTO;

public interface ModelManager {

    ModelDTO createModel(ModelDTO modelDTO);

    ModelDTO findByName(String name);

    Page<ModelDTO> findAll(Pageable pageable);

    ModelDTO updateModel(ModelDTO modelDTO);

    void deleteByName(String name);
}
