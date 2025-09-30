package ua.foxminded.car_rest_service.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.car_rest_service.rest.dto.ModelDTO;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Sql(scripts = "/test-data.sql")
class ModelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getModelsForManufacturer_returnsModels() throws Exception {
        mockMvc.perform(get("/api/v1/manufacturers/Toyota/models"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].name").value("Corolla"));
    }

    @Test
    void getModel_returnsModel() throws Exception {
        mockMvc.perform(get("/api/v1/manufacturers/Toyota/models/Corolla"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Corolla"));
    }

    @Test
    void getModel_nonExistent_returnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/manufacturers/Toyota/models/NonExistent"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createModel_invalidData_returnsBadRequest() throws Exception {
        var invalidModel = new ModelDTO(null, "", null, null);
        mockMvc.perform(post("/api/v1/manufacturers/Toyota/models/create")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:models")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidModel)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createModel_withJwt_returnsCreated() throws Exception {
        var model = new ModelDTO(null, "NewModel", 2022, 1L);
        mockMvc.perform(post("/api/v1/manufacturers/Toyota/models/create")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:models")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(model)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("NewModel"))
                .andExpect(jsonPath("$.year").value(2022));
    }

    @Test
    void createModel_nonExistentManufacturer_returnsNotFound() throws Exception {
        var model = new ModelDTO(null, "NewModel", 2022, 999L);
        mockMvc.perform(post("/api/v1/manufacturers/NonExistentManufacturer/models/create")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:models")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(model)))
                .andExpect(status().isNotFound())
                .andExpect(result -> result.getResolvedException().getMessage()
                        .contains("Manufacturer with name NonExistentManufacturer not found"));
    }

    @Test
    void createModel_duplicateModel_returnsBadRequest() throws Exception {
        var duplicateModel = new ModelDTO(null, "Corolla", 2022, 1L);
        mockMvc.perform(post("/api/v1/manufacturers/Toyota/models/create")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:models")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateModel)))
                .andExpect(status().isBadRequest())
                .andExpect(result -> result.getResolvedException().getMessage()
                        .contains("Model with name Corolla already exists for manufacturer Toyota"));
    }

    @Test
    void updateModel_withJwt_returnsUpdated() throws Exception {
        var model = new ModelDTO(null, "Corolla", 2021, 1L);
        mockMvc.perform(put("/api/v1/manufacturers/Toyota/models/Corolla/update")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:models")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(model)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Corolla"))
                .andExpect(jsonPath("$.year").value(2021));
    }

    @Test
    void updateModel_invalidData_returnsBadRequest() throws Exception {
        var invalidModel = new ModelDTO(null, "", null, null);
        mockMvc.perform(put("/api/v1/manufacturers/Toyota/models/Corolla/update")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:models")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidModel)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateModel_nonExistent_returnsNotFound() throws Exception {
        var model = new ModelDTO(null, "NonExistent", 2020, 1L);
        mockMvc.perform(put("/api/v1/manufacturers/Toyota/models/NonExistent/update")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:models")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(model)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteModel_nonExistent_returnsNotFound() throws Exception {
        mockMvc.perform(delete("/api/v1/manufacturers/Toyota/models/NonExistent/delete")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:models"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteModel_withJwt_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/manufacturers/BMW/models/M4/delete")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:models"))))
                .andExpect(status().isNoContent());
    }
}
