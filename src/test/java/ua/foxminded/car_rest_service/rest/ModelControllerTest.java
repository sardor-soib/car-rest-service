package ua.foxminded.car_rest_service.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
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
        ModelDTO model = ModelDTO.builder()
                .name("Prius")
                .year(2023)
                .manufacturerId(1L) // Toyota
                .build();

        mockMvc.perform(post("/api/v1/manufacturers/Toyota/models/create")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:models")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(model)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Prius"));
    }

    @Test
    void shouldUpdateModel() throws Exception {
        ModelDTO model = ModelDTO.builder()
                .name("Highlander")
                .year(2024)
                .manufacturerId(1L) // Toyota
                .build();

        mockMvc.perform(put("/api/v1/manufacturers/Toyota/models/Corolla/update")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:models")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(model)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Highlander"));
    }

    @Test
    void shouldDeleteModel() throws Exception {
        // 1. First, delete the dependent car (car with id 2 is a 'Civic')
        mockMvc.perform(delete("/api/v1/cars/2")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:cars"))))
                .andExpect(status().isOk());

        // 2. Then, delete the model itself
        mockMvc.perform(delete("/api/v1/manufacturers/Honda/models/Civic/delete")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:models"))))
                .andExpect(status().isOk());
    }

    @Test
    void createModel_withoutJwt_returnsUnauthorized() throws Exception {
        ModelDTO model = ModelDTO.builder().name("Prius").build();
        mockMvc.perform(post("/api/v1/manufacturers/Toyota/models/create")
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
        ModelDTO model = ModelDTO.builder().manufacturerId(1L).build(); // без обязательных полей name, year
        mockMvc.perform(post("/api/v1/manufacturers/Toyota/models/create")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:models")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(model)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateModel_withoutJwt_returnsUnauthorized() throws Exception {
        ModelDTO model = ModelDTO.builder()
                .name("Highlander")
                .year(2024)
                .build();
        mockMvc.perform(put("/api/v1/manufacturers/Toyota/models/Corolla/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(model)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deleteModel_withoutJwt_returnsUnauthorized() throws Exception {
        mockMvc.perform(delete("/api/v1/manufacturers/Toyota/models/Corolla/delete"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingNonExistentModel() throws Exception {
        ModelDTO model = ModelDTO.builder()
                .name("Highlander")
                .year(2024)
                .build();
        mockMvc.perform(put("/api/v1/manufacturers/Toyota/models/NonExistent/update")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:models")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(model)))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchModels_byYearRange_returnsMatchingModels() throws Exception {
        mockMvc.perform(get("/api/v1/manufacturers/Toyota/models/search")
                        .param("yearFrom", "2020")
                        .param("yearTo", "2022"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[?(@.year >= 2020 && @.year <= 2022)]").exists());
    }

    @Test
    void searchModels_byNamePattern_returnsMatchingModels() throws Exception {
        mockMvc.perform(get("/api/v1/manufacturers/Toyota/models/search")
                        .param("name", "Cor"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.name=='Corolla')]").exists());
    }

    @Test
    void searchModels_withPagination_returnsPagedResults() throws Exception {
        mockMvc.perform(get("/api/v1/manufacturers/Toyota/models/search")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "year,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.sort[0].property").value("year"))
                .andExpect(jsonPath("$.sort[0].direction").value("DESC"));
    }

    @Test
    void searchModels_noResults_returnsEmptyPage() throws Exception {
        mockMvc.perform(get("/api/v1/manufacturers/Toyota/models/search")
                        .param("name", "NonExistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    void searchModels_invalidYearRange_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/manufacturers/Toyota/models/search")
                        .param("yearFrom", "2022")
                        .param("yearTo", "2020"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchModels_byMultipleParams_returnsFilteredResults() throws Exception {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("yearFrom", "2020");
        params.add("yearTo", "2022");
        params.add("name", "Corolla");

        mockMvc.perform(get("/api/v1/manufacturers/Toyota/models/search")
                        .params(params))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Corolla"))
                .andExpect(jsonPath("$.content[0].year").value(2020));
    }
}
