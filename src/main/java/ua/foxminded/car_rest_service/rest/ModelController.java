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
import ua.foxminded.car_rest_service.rest.dto.ModelDTO;
import ua.foxminded.car_rest_service.service.ModelManager;

@RestController
@Validated
@Tag(name = "Model Controller", description = "Model Management Controller")
@RequestMapping("/api/v1/manufacturers/{manufacturer}/models")
public class ModelController {

    private final ModelManager modelManager;

    @Autowired
    public ModelController(ModelManager modelManager) {
        this.modelManager = modelManager;
    }

    @Operation(summary = "Get models for a manufacturer", description = "Retrieve a paginated list of models for a specific manufacturer")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Manufacturer name", required = true)
    @GetMapping
    public Page<ModelDTO> getModelsForManufacturer(@PathVariable String manufacturer, Pageable pageable) {
        return modelManager.findByManufacturer(manufacturer, pageable);
    }

    @Operation(summary = "Get model by name", description = "Retrieve a model by its name for a specific manufacturer")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Manufacturer name", required = true)
    @GetMapping("/{model}")
    public ModelDTO getModel(@PathVariable String manufacturer, @PathVariable String model) {
        return modelManager.findByName(manufacturer, model);
    }

    @Operation(summary = "Create a new model", description = "Add a new model to a specific manufacturer")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Manufacturer name and model details to create", required = true)
    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public ModelDTO createModel(@PathVariable String manufacturer, @Valid @RequestBody ModelDTO modelDTO) {
        return modelManager.createModel(manufacturer, modelDTO);
    }

    @Operation(summary = "Update an existing model", description = "Update details of an existing model by name for a specific manufacturer")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Manufacturer name and model details to update", required = true)
    @PutMapping("/{model}")
    public ModelDTO updateModel(@PathVariable String manufacturer, @PathVariable String model, @Valid @RequestBody ModelDTO modelDTO) {
        return modelManager.updateModel(manufacturer, model, modelDTO);
    }

    @Operation(summary = "Delete a model", description = "Delete a model from a specific manufacturer by name")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Manufacturer name", required = true)
    @DeleteMapping("/{model}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteModel(@PathVariable String manufacturer, @PathVariable String model) {
        modelManager.deleteByName(manufacturer, model);
    }
}
