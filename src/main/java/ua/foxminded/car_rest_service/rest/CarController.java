package ua.foxminded.car_rest_service.rest;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ua.foxminded.car_rest_service.rest.dto.CarDTO;
import ua.foxminded.car_rest_service.service.CarManager;

import java.util.Map;
import java.util.Set;

@RestController
@Validated
@RequestMapping("/api/v1/cars")
public class CarController {

    private final CarManager carManager;

    @Autowired
    public CarController(CarManager carManager) {
        this.carManager = carManager;
    }

    @GetMapping("/search")
    public Page<CarDTO> searchCars(
            @RequestParam Map<String, String> allParams,
            Pageable pageable
    ) {
        // Allowed params
        Set<String> allowed = Set.of("manufacturer", "model", "minYear", "maxYear", "type", "page", "size", "sort");
        for (String key : allParams.keySet()) {
            if (!allowed.contains(key)) {
                throw new IllegalArgumentException("Unsupported parameter: " + key);
            }
        }
        return carManager.searchCars(
                allParams.get("manufacturer"),
                allParams.get("model"),
                allParams.get("minYear") != null ? Integer.valueOf(allParams.get("minYear")) : null,
                allParams.get("maxYear") != null ? Integer.valueOf(allParams.get("maxYear")) : null,
                allParams.get("type"),
                pageable
        );
    }

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public CarDTO createCar(@Valid @RequestBody CarDTO carDto) {
        return carManager.createCar(carDto);
    }

    @PutMapping("/{id}/update")
    public CarDTO updateCar(@PathVariable Long id, @Valid @RequestBody CarDTO carDto) {
        return carManager.updateCar(id, carDto);
    }

    @DeleteMapping("/{id}/delete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCar(@PathVariable Long id) {
        carManager.deleteById(id);
    }
}
