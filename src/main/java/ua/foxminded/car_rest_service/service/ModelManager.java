package ua.foxminded.car_rest_service.service;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ua.foxminded.car_rest_service.rest.dto.ModelDTO;

public interface ModelManager {

    boolean exists(@NotNull String manufacturer, @NotNull String name);

    ModelDTO createModel(@NotNull String manufacturer, @NotNull ModelDTO modelDTO);

    ModelDTO findByName(@NotNull String manufacturer, @NotNull String name);

    Page<ModelDTO> findByManufacturer(@NotNull String manufacturer, @NotNull Pageable pageable);

    ModelDTO updateModel(@NotNull String manufacturer, @NotNull String model, @NotNull ModelDTO modelDTO);

    void deleteByName(@NotNull String manufacturer, @NotNull String name);
}
