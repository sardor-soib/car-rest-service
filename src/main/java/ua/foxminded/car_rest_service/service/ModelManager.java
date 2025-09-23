package ua.foxminded.car_rest_service.service;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ua.foxminded.car_rest_service.rest.dto.ModelDTO;

public interface ModelManager {

    ModelDTO createModel(@NotNull ModelDTO modelDTO);

    ModelDTO findByName(@NotNull String name);

    Page<ModelDTO> findAll(@NotNull Pageable pageable);

    ModelDTO updateModel(@NotNull ModelDTO modelDTO);

    void deleteByName(@NotNull String name);
}
