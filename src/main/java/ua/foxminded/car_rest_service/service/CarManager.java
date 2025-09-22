package ua.foxminded.car_rest_service.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ua.foxminded.car_rest_service.rest.dto.CarDTO;

public interface CarManager {

    CarDTO createCar(CarDTO carDTO);

    Page<CarDTO> searchCars(String manufacturer, String model, Integer minYear, Integer maxYear,
                            String type, Pageable pageable);

    CarDTO updateCar(CarDTO carDto);

    void deleteById(Long id);
}
