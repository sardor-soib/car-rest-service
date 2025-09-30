package ua.foxminded.car_rest_service.rest;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ua.foxminded.car_rest_service.rest.dto.ManufacturerDTO;
import ua.foxminded.car_rest_service.service.ManufacturerManager;

@RestController
@Validated
@RequestMapping("/api/v1/manufacturers")
public class ManufacturerController {

    private final ManufacturerManager manufacturerManager;

    @Autowired
    public ManufacturerController(ManufacturerManager manufacturerManager) {
        this.manufacturerManager = manufacturerManager;
    }

    @GetMapping
    public Page<ManufacturerDTO> getAllManufacturers(Pageable pageable) {
        return manufacturerManager.findAll(pageable);
    }

    @GetMapping("/{manufacturer}")
    public ManufacturerDTO getManufacturer(@PathVariable String manufacturer) {
        return manufacturerManager.findByName(manufacturer);
    }

    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED) // 201 for successful creation
    public ManufacturerDTO createManufacturer(@RequestBody @Valid ManufacturerDTO manufacturerDTO) {
        return manufacturerManager.createManufacturer(manufacturerDTO);
    }

    @PutMapping("/{manufacturer}")
    public ManufacturerDTO updateManufacturer(@PathVariable String manufacturer, @RequestBody @Valid ManufacturerDTO manufacturerDTO) {
        return manufacturerManager.updateManufacturer(manufacturer, manufacturerDTO);
    }

    @DeleteMapping("/{manufacturer}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // 204 for successful deletion with no body
    public void deleteManufacturer(@PathVariable String manufacturer) {
        manufacturerManager.deleteByName(manufacturer);
    }
}
