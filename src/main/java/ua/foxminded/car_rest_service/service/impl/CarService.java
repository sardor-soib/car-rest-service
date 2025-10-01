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
import ua.foxminded.car_rest_service.repository.CarRepository;
import ua.foxminded.car_rest_service.repository.CarType;
import ua.foxminded.car_rest_service.repository.entity.Car;
import ua.foxminded.car_rest_service.rest.dto.CarDTO;
import ua.foxminded.car_rest_service.service.CarManager;
import ua.foxminded.car_rest_service.service.mapper.CarMapper;

import java.util.Set;

@Service
@Validated
@Transactional
public class CarService implements CarManager {

    private static final Logger log = LoggerFactory.getLogger(CarService.class);

    private final CarRepository carRepository;
    private final CarMapper carMapper;


    @Autowired
    public CarService(CarRepository carRepository, CarMapper carMapper) {
        this.carRepository = carRepository;
        this.carMapper = carMapper;
    }

    @Override
    public boolean exists(@NotNull Long id) {
        log.info("Checking if car with id {} exists", id);
        return carRepository.existsById(id);
    }

    @Override
    public boolean exists(@NotNull String serial) {
        log.info("Checking if car with serial {} exists", serial);
        return carRepository.existsBySerial(serial);
    }

    @Override
    public Page<CarDTO> searchCars(String manufacturer, String model, Integer minYear, Integer maxYear, String type, Pageable pageable) {
        log.info("Searching cars for manufacturer: {}, model: {}, minYear: {}, maxYear: {}, type: {}, pageRequest: {}",
                manufacturer, model, minYear, maxYear, type, pageable);

        CarType carType = null;

        if (type != null && !type.isBlank()) {
            try {
                carType = CarType.valueOf(type.toUpperCase());
            } catch (IllegalArgumentException e) {
                log.error("Invalid car type: {}", type);
                throw new IllegalArgumentException("Invalid car type: " + type);
            }
        }

        Page<CarDTO> result = carMapper.toDTOPage(carRepository.findByFilters(manufacturer, model, minYear, maxYear, carType, pageable));
        if (result.isEmpty()) {
            throw new ResourceNotFoundException("No cars found for the given filters");
        }
        return result;
    }

    @Override
    public CarDTO createCar(@NotNull CarDTO carDTO) {
        log.info("Creating car: {}", carDTO);
        if (exists(carDTO.serial())) {
            throw new IllegalArgumentException(String.format("Car with serial %s already exists", carDTO.serial()));
        }
        Car car = carMapper.toEntity(carDTO);
        return carMapper.toDTO(carRepository.save(car));
    }

    @Override
    public CarDTO updateCar(@NotNull Long id, @NotNull CarDTO carDto) {
        log.info("Updating car with id: {}", id);

        if (!exists(id)) {
            throw new ResourceNotFoundException(String.format("Car with id %d not found", id));
        }
        Car carToUpdate = carMapper.toEntity(carDto);
        carToUpdate.setId(id);
        return carMapper.toDTO(carRepository.save(carToUpdate));
    }

    @Override
    public void deleteById(@NotNull Long id) {
        log.info("Deleting car by id: {}", id);
        if (!exists(id)) {
            throw new ResourceNotFoundException(String.format("Car with id %d not found", id));
        }
        carRepository.deleteById(id);
        log.debug("Car with id {} was successfully deleted", id);
    }
}
