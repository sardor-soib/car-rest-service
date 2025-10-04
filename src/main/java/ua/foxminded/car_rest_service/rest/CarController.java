package ua.foxminded.car_rest_service.rest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ua.foxminded.car_rest_service.rest.dto.CarDTO;
import ua.foxminded.car_rest_service.service.CarManager;


@RestController
@Validated
@Tag(name = "Car Controller", description = "Car Management Controller")
@RequestMapping("/api/v1/cars")
public class CarController {

    private final CarManager carManager;

    @Autowired
    public CarController(CarManager carManager) {
        this.carManager = carManager;
    }

    @Operation(summary = "Get all cars", description = "Retrieve a list of all cars")
    @GetMapping("/search")
    public Page<CarDTO> searchCars(
            @RequestParam(name = "manufacturer", required = false) String manufacturer,
            @RequestParam(name = "model", required = false) String model,
            @RequestParam(name = "minYear", required = false) Integer minYear,
            @RequestParam(name = "maxYear", required = false) Integer maxYear,
            @RequestParam(name = "type", required = false) String type,
            Pageable pageable
    ) {
        return carManager.searchCars(manufacturer, model, minYear, maxYear, type, pageable);
    }

    @Operation(summary = "Create a new car", description = "Add a new car to the database")
    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public CarDTO createCar(@Valid @RequestBody CarDTO carDto) {
        return carManager.createCar(carDto);
    }

    @Operation(summary = "Update an existing car", description = "Update details of an existing car by ID")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Car details to update", required = true)
    @PutMapping("/{id}")
    public CarDTO updateCar(@PathVariable Long id, @Valid @RequestBody CarDTO carDto) {
        return carManager.updateCar(id, carDto);
    }

    @Operation(summary = "Delete a car", description = "Delete a car from the database by ID")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCar(@PathVariable Long id) {
        carManager.deleteById(id);
    }
}
