package ua.foxminded.car_rest_service.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.car_rest_service.rest.dto.ManufacturerDTO;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Sql(scripts = "/test-data.sql")
class ManufacturerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // ---------------- GET /api/v1/manufacturers (public) ----------------
    @Test
    void getAllManufacturers_returnsPage() throws Exception {
        mockMvc.perform(get("/api/v1/manufacturers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(4)) // 4 inserted in SQL
                .andExpect(jsonPath("$.content[?(@.name=='Toyota')]").exists())
                .andExpect(jsonPath("$.content[?(@.name=='Honda')]").exists());
    }

    // ---------------- GET /api/v1/manufacturers/{manufacturer} (public) ----------------
    @Test
    void getManufacturer_returnsToyota() throws Exception {
        mockMvc.perform(get("/api/v1/manufacturers/Toyota"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Toyota"))
                .andExpect(jsonPath("$.country").value("Japan"));
    }

    @Test
    void getManufacturer_nonExistent_returnsEmptyManufacturer() throws Exception {
        mockMvc.perform(get("/api/v1/manufacturers/NonExistent"))
                .andExpect(jsonPath("$.name").doesNotExist())
                .andExpect(jsonPath("$.country").doesNotExist());
    }

    // ---------------- POST /api/v1/manufacturers (requires JWT) ----------------
    @Test
    void createManufacturer_withJwt_returnsCreatedManufacturer() throws Exception {
        ManufacturerDTO newManufacturer = new ManufacturerDTO(null, "Nissan", "Japan");

        mockMvc.perform(post("/api/v1/manufacturers")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:manufacturers")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newManufacturer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Nissan"))
                .andExpect(jsonPath("$.country").value("Japan"));
    }

    @Test
    void createManufacturer_invalidData_returnsBadRequest() throws Exception {
        var invalidManufacturer = new ManufacturerDTO(null, "", "");

        mockMvc.perform(post("/api/v1/manufacturers")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:manufacturers")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidManufacturer)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createManufacturer_duplicateName_returnsBadRequest() throws Exception {
        var duplicateManufacturer = new ManufacturerDTO(null, "Toyota", "Japan");

        mockMvc.perform(post("/api/v1/manufacturers")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:manufacturers")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateManufacturer)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createManufacturer_withEmptyName_returnsBadRequest() throws Exception {
        var manufacturer = new ManufacturerDTO(null, "", "Japan");

        mockMvc.perform(post("/api/v1/manufacturers")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:manufacturers")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(manufacturer)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name cannot be empty")));
    }

    @Test
    void createManufacturer_withEmptyCountry_returnsBadRequest() throws Exception {
        var manufacturer = new ManufacturerDTO(null, "Toyota", "");

        mockMvc.perform(post("/api/v1/manufacturers")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:manufacturers")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(manufacturer)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("country cannot be empty")));
    }

    @Test
    void createManufacturer_withExistingName_returnsBadRequest() throws Exception {
        var manufacturer = new ManufacturerDTO(null, "Toyota", "USA");

        mockMvc.perform(post("/api/v1/manufacturers")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:manufacturers")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(manufacturer)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("already exists")));
    }

    // ---------------- PUT /api/v1/manufacturers/{manufacturer} (requires JWT) ----------------
    @Test
    void updateManufacturer_withJwt_updatesCountry() throws Exception {
        var updatedManufacturer = new ManufacturerDTO(null, "Cadillac", "USA");

        mockMvc.perform(put("/api/v1/manufacturers/Toyota")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:manufacturers")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updatedManufacturer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Cadillac"))
                .andExpect(jsonPath("$.country").value("USA"));
    }

    @Test
    void updateManufacturer_nonExistent_returnsNotFound() throws Exception {
        var manufacturer = new ManufacturerDTO(null, "NonExistent", "USA");

        mockMvc.perform(put("/api/v1/manufacturers/NonExistent")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:manufacturers")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(manufacturer)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateManufacturer_withEmptyName_returnsBadRequest() throws Exception {
        var manufacturer = new ManufacturerDTO(null, "", "Japan");

        mockMvc.perform(put("/api/v1/manufacturers/Toyota")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:manufacturers")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(manufacturer)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("name cannot be empty")));
    }

    @Test
    void updateManufacturer_withEmptyCountry_returnsBadRequest() throws Exception {
        var manufacturer = new ManufacturerDTO(null, "Toyota", "");

        mockMvc.perform(put("/api/v1/manufacturers/Toyota")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:manufacturers")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(manufacturer)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("country cannot be empty")));
    }

    // ---------------- DELETE /api/v1/manufacturers/{manufacturer} (requires JWT) ----------------
    @Test
    void deleteManufacturer_withJwt_returnsOk() throws Exception {
        mockMvc.perform(delete("/api/v1/manufacturers/Audi")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:manufacturers"))))
                .andExpect(status().isOk());
    }

    @Test
    void deleteManufacturer_nonExistent_returnsNotFound() throws Exception {
        mockMvc.perform(delete("/api/v1/manufacturers/NonExistent")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:manufacturers"))))
                .andExpect(status().isNotFound());
    }

    // ---------------- POST unauthorized (no JWT) ----------------
    @Test
    void createManufacturer_withoutJwt_returnsUnauthorized() throws Exception {
        var newManufacturer = new ManufacturerDTO(null, "Nissan", "Japan");

        mockMvc.perform(post("/api/v1/manufacturers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newManufacturer)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void updateManufacturer_withoutJwt_returnsUnauthorized() throws Exception {
        var manufacturer = new ManufacturerDTO(null, "Toyota", "Japan");

        mockMvc.perform(put("/api/v1/manufacturers/Toyota")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(manufacturer)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deleteManufacturer_withoutJwt_returnsUnauthorized() throws Exception {
        mockMvc.perform(delete("/api/v1/manufacturers/Toyota"))
                .andExpect(status().isUnauthorized());
    }
}
