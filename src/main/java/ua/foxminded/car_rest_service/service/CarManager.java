package ua.foxminded.car_rest_service.service;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ua.foxminded.car_rest_service.rest.dto.CarDTO;

public interface CarManager {

    boolean exists(@NotNull Long id);

    CarDTO createCar(@NotNull CarDTO carDTO);

    boolean exists(@NotNull String serial);

    Page<CarDTO> searchCars(String manufacturer, String model, Integer minYear, Integer maxYear,
                            String type, Pageable pageable);

    CarDTO updateCar(@NotNull Long id, @NotNull CarDTO carDto);

    void deleteById(@NotNull Long id);
}
