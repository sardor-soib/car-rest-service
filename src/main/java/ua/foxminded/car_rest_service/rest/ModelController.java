package ua.foxminded.car_rest_service.rest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import ua.foxminded.car_rest_service.rest.dto.ModelDTO;
import ua.foxminded.car_rest_service.service.ModelManager;

@RestController
@RequestMapping("/api/v1/manufacturers/{manufacturer}/models")
public class ModelController {

    private final ModelManager modelManager;

    @Autowired
    public ModelController(ModelManager modelManager) {
        this.modelManager = modelManager;
    }

    @GetMapping
    public Page<ModelDTO> getModelsForManufacturer(@PathVariable String manufacturer, Pageable pageable) {
        return modelManager.findByManufacturer(manufacturer, pageable);
    }

    @GetMapping("/{model}")
    public ModelDTO getModel(@PathVariable String manufacturer, @PathVariable String model) {
        return modelManager.findByName(manufacturer, model);
    }

    @PostMapping("/create")
    public ModelDTO createModel(@PathVariable String manufacturer, @RequestBody ModelDTO modelDTO) {
        return modelManager.createModel(manufacturer, modelDTO);
    }

    @PutMapping("/{model}/update")
    public ModelDTO updateModel(@PathVariable String manufacturer, @PathVariable String model, @RequestBody ModelDTO modelDTO) {
        return modelManager.updateModel(manufacturer, modelDTO);
    }

    @DeleteMapping("/{model}/delete")
    public void deleteModel(@PathVariable String manufacturer, @PathVariable String model) {
        modelManager.deleteByName(manufacturer, model);
    }
}
