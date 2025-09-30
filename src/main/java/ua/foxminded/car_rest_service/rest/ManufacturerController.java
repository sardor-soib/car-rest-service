package ua.foxminded.car_rest_service.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import ua.foxminded.car_rest_service.rest.dto.ManufacturerDTO;
import ua.foxminded.car_rest_service.service.ManufacturerManager;

@RestController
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

    @PostMapping("/{manufacturer}")
    public ManufacturerDTO createManufacturer(@PathVariable String manufacturer, @RequestBody ManufacturerDTO manufacturerDTO) {
        return manufacturerManager.createManufacturer(manufacturerDTO);
    }

    @PutMapping("/{manufacturer}")
    public ManufacturerDTO updateManufacturer(@PathVariable String manufacturer, @RequestBody ManufacturerDTO manufacturerDTO) {
        return manufacturerManager.updateManufacturer(manufacturerDTO);
    }

    @DeleteMapping("/{manufacturer}")
    public void deleteManufacturer(@PathVariable String manufacturer) {
        manufacturerManager.deleteByName(manufacturer);
    }
}
