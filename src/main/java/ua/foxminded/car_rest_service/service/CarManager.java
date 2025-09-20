package ua.foxminded.car_rest_service.service;

import ua.foxminded.car_rest_service.rest.dto.CarDto;

import java.util.List;

public interface CarManager {

    void addCar(CarDto carDto);

    CarDto findById(Long id);

    List<CarDto> findAll();

    void updateCar(CarDto carDto);

    void deleteById(Long id);
}
