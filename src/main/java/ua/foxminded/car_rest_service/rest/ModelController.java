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
    public Page<ModelDTO> getAllModels(@PathVariable String manufacturer, Pageable pageable
    ) {
        return modelManager.findAll(pageable);
    }

    @GetMapping("/{model}")
    public ModelDTO getModel(@PathVariable String manufacturer, @PathVariable String model) {
        return modelManager.findByName(model);
    }

    @PostMapping("/create")
    public ModelDTO createModel(@PathVariable String manufacturer, @RequestBody ModelDTO modelDTO) {
        return modelManager.createModel(modelDTO);
    }

    @PutMapping("/{model}/update")
    public ModelDTO updateModel(@PathVariable String manufacturer, @PathVariable String model, @RequestBody ModelDTO modelDTO) {
        return modelManager.updateModel(modelDTO);
    }

    @DeleteMapping("/{model}/delete")
    public void deleteModel(@PathVariable String manufacturer, @PathVariable String model) {
        modelManager.deleteByName(model);
    }
}
