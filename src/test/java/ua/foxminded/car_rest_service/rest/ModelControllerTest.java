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
    void shouldGetAllModels() throws Exception {
        mockMvc.perform(get("/api/v1/manufacturers/Toyota/models"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Corolla"));
    }

    @Test
    void shouldGetModelByName() throws Exception {
        // Note: Using capitalized names to match data in test-data.sql
        mockMvc.perform(get("/api/v1/manufacturers/Toyota/models/Corolla"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Corolla"));
    }

    @Test
    void shouldCreateModel() throws Exception {
        var model = new ModelDTO(null, "Prius", 2023, 1L);

        // Assuming a more RESTful endpoint like POST /api/v1/models
        mockMvc.perform(post("/api/v1/models")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:models")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(model)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Prius"));
    }

    @Test
    void shouldUpdateModel() throws Exception {
        var model = new ModelDTO(null, "Highlander", 2024, 1L);

        // Assuming a more RESTful endpoint like PUT /api/v1/models/{id}
        mockMvc.perform(put("/api/v1/models/1") // Update Corolla (id=1)
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:models")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(model)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Highlander"));
    }

    @Test
    void shouldDeleteModel() throws Exception {
        // 1. First, delete the dependent car (car with id 2 is a 'Civic', modelId 2)
        mockMvc.perform(delete("/api/v1/cars/2")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:cars"))))
                .andExpect(status().isNoContent());

        // 2. Then, delete the model itself (assuming a RESTful endpoint)
        mockMvc.perform(delete("/api/v1/models/2") // Delete Civic (id=2)
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:models"))))
                .andExpect(status().isNoContent());
    }

    @Test
    void createModel_withoutJwt_returnsUnauthorized() throws Exception {
        var model = new ModelDTO(null, "Prius", 2023, 1L);
        mockMvc.perform(post("/api/v1/models")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(model)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnNotFoundForNonExistentModel() throws Exception {
        mockMvc.perform(get("/api/v1/manufacturers/Toyota/models/NonExistent"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnBadRequestForInvalidModel() throws Exception {
        var model = new ModelDTO(null, null, null, 1L); // Missing required fields
        mockMvc.perform(post("/api/v1/models")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:models")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(model)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateModel_withoutJwt_returnsUnauthorized() throws Exception {
        var model = new ModelDTO(null, "Highlander", 2024, 1L);
        mockMvc.perform(put("/api/v1/models/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(model)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deleteModel_withoutJwt_returnsUnauthorized() throws Exception {
        mockMvc.perform(delete("/api/v1/models/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingNonExistentModel() throws Exception {
        var model = new ModelDTO(null, "Highlander", 2024, 1L);
        mockMvc.perform(put("/api/v1/models/999")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:models")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(model)))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchModels_byYearRange_returnsMatchingModels() throws Exception { // This test seems to belong in a different controller
        mockMvc.perform(get("/api/v1/models/search")
                        .param("minYear", "2020")
                        .param("maxYear", "2022"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[?(@.year >= 2020 && @.year <= 2022)]").exists());
    }
}
