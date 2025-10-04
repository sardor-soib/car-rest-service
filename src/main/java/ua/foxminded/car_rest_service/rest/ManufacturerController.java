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
import ua.foxminded.car_rest_service.rest.dto.ManufacturerDTO;
import ua.foxminded.car_rest_service.service.ManufacturerManager;

@RestController
@Validated
@Tag(name = "Manufacturer Controller", description = "Manufacturer Management Controller")
@RequestMapping("/api/v1/manufacturers")
public class ManufacturerController {

    private final ManufacturerManager manufacturerManager;

    @Autowired
    public ManufacturerController(ManufacturerManager manufacturerManager) {
        this.manufacturerManager = manufacturerManager;
    }

    @Operation(summary = "Get all manufacturers", description = "Retrieve a paginated list of all manufacturers")
    @GetMapping
    public Page<ManufacturerDTO> getAllManufacturers(Pageable pageable) {
        return manufacturerManager.findAll(pageable);
    }

    @Operation(summary = "Get manufacturer by name", description = "Retrieve a manufacturer by its name")
    @GetMapping("/{manufacturer}")
    public ManufacturerDTO getManufacturer(@PathVariable String manufacturer) {
        return manufacturerManager.findByName(manufacturer);
    }

    @Operation(summary = "Create a new manufacturer", description = "Add a new manufacturer to the database")
    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public ManufacturerDTO createManufacturer(@RequestBody @Valid ManufacturerDTO manufacturerDTO) {
        return manufacturerManager.createManufacturer(manufacturerDTO);
    }

    @Operation(summary = "Update an existing manufacturer", description = "Update details of an existing manufacturer by name")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Manufacturer details to update", required = true)
    @PutMapping("/{manufacturer}")
    public ManufacturerDTO updateManufacturer(@PathVariable String manufacturer, @RequestBody @Valid ManufacturerDTO manufacturerDTO) {
        return manufacturerManager.updateManufacturer(manufacturer, manufacturerDTO);
    }

    @Operation(summary = "Delete a manufacturer", description = "Delete a manufacturer from the database by name")
    @DeleteMapping("/{manufacturer}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // 204 for successful deletion with no body
    public void deleteManufacturer(@PathVariable String manufacturer) {
        manufacturerManager.deleteByName(manufacturer);
    }
}
