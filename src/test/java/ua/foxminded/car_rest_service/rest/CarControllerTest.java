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
import ua.foxminded.car_rest_service.rest.dto.CarDTO;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Sql(scripts = "/test-data.sql")
class CarControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;


    @Test
    void searchCars_public_returnsToyotaCar() throws Exception {
        mockMvc.perform(get("/api/v1/cars/search")
                        .param("manufacturer", "Toyota"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].manufacturerId").value(1))
                .andExpect(jsonPath("$.content[0].serial").value("ABC123"));
    }

    @Test
    void searchCars_byManufacturer_returnsToyotaCar() throws Exception {
        mockMvc.perform(get("/api/v1/cars/search")
                        .param("manufacturer", "Toyota"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].manufacturerId").value(1))
                .andExpect(jsonPath("$.content[0].serial").value("ABC123"));
    }

    @Test
    void searchCars_byModel_returnsMatchingCars() throws Exception {
        mockMvc.perform(get("/api/v1/cars/search")
                        .param("model", "Corolla"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].modelId").value(1));
    }

    @Test
    void searchCars_byYearRange_returnsMatchingCars() throws Exception {
        mockMvc.perform(get("/api/v1/cars/search")
                        .param("yearFrom", "2020")
                        .param("yearTo", "2022"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[?(@.year >= 2020 && @.year <= 2022)]").exists());
    }

    @Test
    void searchCars_byColor_returnsMatchingCars() throws Exception {
        mockMvc.perform(get("/api/v1/cars/search")
                        .param("color", "Red"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].color").value("Red"));
    }

    @Test
    void searchCars_byType_returnsMatchingCars() throws Exception {
        mockMvc.perform(get("/api/v1/cars/search")
                        .param("type", "SEDAN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.type=='SEDAN')]").exists());
    }

    @Test
    void searchCars_byMultipleParams_returnsFilteredResults() throws Exception {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("manufacturer", "Toyota");
        params.add("color", "Red");
        params.add("type", "SEDAN");

        mockMvc.perform(get("/api/v1/cars/search")
                        .params(params))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].manufacturerId").value(1))
                .andExpect(jsonPath("$.content[0].color").value("Red"))
                .andExpect(jsonPath("$.content[0].type").value("SEDAN"));
    }

    @Test
    void searchCars_withPagination_returnsPagedResults() throws Exception {
        mockMvc.perform(get("/api/v1/cars/search")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "year,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    void searchCars_noResults_returnsEmptyPage() throws Exception {
        mockMvc.perform(get("/api/v1/cars/search")
                        .param("manufacturer", "NonExistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    void searchCars_withUnsupportedParameter_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/cars/search")
                        .param("name", "test"))
                .andExpect(status().isBadRequest())
                .andExpect(result -> result.getResolvedException().getMessage().contains("Unsupported parameter: name"));
    }


    @Test
    void createCar_withJwt_returnsCreatedCar() throws Exception {
        var newCar = new CarDTO(
                null, "serial0", 2023, "White", 0, 1L, 1L, "SEDAN");

        mockMvc.perform(post("/api/v1/cars/create")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:cars")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newCar)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.manufacturerId").value(1))
                .andExpect(jsonPath("$.year").value(2023));
    }

    @Test
    void createCar_withoutJwt_returnsUnauthorized() throws Exception {
        var newCar = new ua.foxminded.car_rest_service.rest.dto.CarDTO(
                null, "serial2", 2023, "Silver", 0, 3L, 3L, "SEDAN");

        mockMvc.perform(post("/api/v1/cars/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newCar)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createCar_invalidData_returnsBadRequest() throws Exception {
        var invalidCar = new CarDTO(null, null, null, null, null, null, null, null);
        mockMvc.perform(post("/api/v1/cars/create")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:cars")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidCar)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createCar_duplicateSerial_returnsBadRequest() throws Exception {
        var carWithDuplicateSerial = new CarDTO(
                null, "ABC123", 2023, "White", 0, 1L, 1L, "SEDAN");

        mockMvc.perform(post("/api/v1/cars/create")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:cars")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(carWithDuplicateSerial)))
                .andExpect(status().isBadRequest());
    }


    @Test
    void updateCar_withJwt_returnsUpdatedCar() throws Exception {
        var updatedCar = new CarDTO(
                null, "serial1", 2021, "Green", 55000, 2L, 2L, "SEDAN");

        mockMvc.perform(put("/api/v1/cars/1/update")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:cars")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedCar)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.manufacturerId").value(2))
                .andExpect(jsonPath("$.color").value("Green"))
                .andExpect(jsonPath("$.year").value(2021));
    }

    @Test
    void updateCar_nonExistent_returnsNotFound() throws Exception {
        var car = new CarDTO(999L, "ABC123", 2020, "Red", 0, 1L, 1L, "SEDAN");
        mockMvc.perform(put("/api/v1/cars/999/update")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:cars")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(car)))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateCar_invalidData_returnsBadRequest() throws Exception {
        var invalidCar = new CarDTO(1L, null, null, null, null, null, null, null);
        mockMvc.perform(put("/api/v1/cars/1/update")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:cars")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidCar)))
                .andExpect(status().isBadRequest());
    }


    @Test
    void deleteCar_withJwt_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/cars/2/delete")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:cars"))))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteCar_nonExistent_returnsNotFound() throws Exception {
        mockMvc.perform(delete("/api/v1/cars/999/delete")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:cars"))))
                .andExpect(status().isNotFound());
    }
}
