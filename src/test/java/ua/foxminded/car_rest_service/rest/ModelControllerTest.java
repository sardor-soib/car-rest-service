package ua.foxminded.car_rest_service.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.car_rest_service.rest.dto.ModelDTO;
import ua.foxminded.car_rest_service.service.ModelManager;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ModelController.class)
class ModelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ModelManager modelManager;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldGetAllModels() throws Exception {
        ModelDTO model = ModelDTO.builder()
                .name("Corolla")
                .build();
        Page<ModelDTO> page = new PageImpl<>(List.of(model));
        when(modelManager.findByManufacturer(any(String.class), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/manufacturers/toyota/models")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "name"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Corolla"));
    }

    @Test
    void shouldGetModelByName() throws Exception {
        ModelDTO model = ModelDTO.builder()
                .name("Camry")
                .build();
        when(modelManager.findByName("toyota", "camry")).thenReturn(model);

        mockMvc.perform(get("/api/v1/manufacturers/toyota/models/camry"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Camry"));
    }

    @Test
    void shouldCreateModel() throws Exception {
        ModelDTO model = ModelDTO.builder()
                .name("Prius")
                .build();
        when(modelManager.createModel(any(String.class), any(ModelDTO.class))).thenReturn(model);

        mockMvc.perform(post("/api/v1/manufacturers/toyota/models/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(model)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Prius"));
    }

    @Test
    void shouldUpdateModel() throws Exception {
        ModelDTO model = ModelDTO.builder()
                .name("Highlander")
                .build();
        when(modelManager.updateModel(any(String.class), any(ModelDTO.class))).thenReturn(model);

        mockMvc.perform(put("/api/v1/manufacturers/toyota/models/highlander/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(model)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Highlander"));
    }

    @Test
    void shouldDeleteModel() throws Exception {
        mockMvc.perform(delete("/api/v1/manufacturers/toyota/models/corolla/delete")
                        .param("model", "corolla"))
                .andExpect(status().isOk());

        verify(modelManager).deleteByName("toyota", "corolla");
    }
}
