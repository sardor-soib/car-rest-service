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

import static org.hamcrest.Matchers.containsString;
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

    @Test
    void getAllManufacturers_returnsPage() throws Exception {
        mockMvc.perform(get("/api/v1/manufacturers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(4)) // 4 inserted in SQL
                .andExpect(jsonPath("$.content[?(@.name=='Toyota')]").exists())
                .andExpect(jsonPath("$.content[?(@.name=='Honda')]").exists());
    }

    @Test
    void getManufacturer_returnsToyota() throws Exception {
        mockMvc.perform(get("/api/v1/manufacturers/Toyota"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Toyota"))
                .andExpect(jsonPath("$.country").value("Japan"));
    }

    @Test
    void getManufacturer_nonExistent_returnsEmptyManufacturer() throws Exception {
        mockMvc.perform(get("/api/v1/manufacturers/NonExistentName"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getManufacturers_withUnsupportedParameter_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/manufacturers")
                        .param("unsupported", "value"))
                .andExpect(status().isBadRequest())
                .andExpect(result -> result.getResolvedException().getMessage().contains("Unsupported parameter: unsupported"));
    }

    // POST

    @Test
    void createManufacturer_withJwt_returnsCreatedManufacturer() throws Exception {
        ManufacturerDTO newManufacturer = new ManufacturerDTO(null, "Nissan", "Japan");

        mockMvc.perform(post("/api/v1/manufacturers")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:manufacturers")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newManufacturer)))
                .andExpect(status().isCreated())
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
    void createManufacturer_withExistingName_returnsBadRequest() throws Exception {
        var manufacturer = new ManufacturerDTO(null, "Toyota", "Japan");

        mockMvc.perform(post("/api/v1/manufacturers")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:manufacturers")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(manufacturer)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("already exists")));
    }

    @Test
    void createManufacturer_withoutJwt_returnsUnauthorized() throws Exception {
        var newManufacturer = new ManufacturerDTO(null, "Nissan", "Japan");

        mockMvc.perform(post("/api/v1/manufacturers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newManufacturer)))
                .andExpect(status().isUnauthorized());
    }

    // PUT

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
                .andExpect(status().isNotFound());
    }

    @Test
    void updateManufacturer_withEmptyFields_returnsBadRequest() throws Exception {
        var manufacturer = new ManufacturerDTO(null, "", "");

        mockMvc.perform(put("/api/v1/manufacturers/Toyota")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:manufacturers")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(manufacturer)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("name cannot be empty")))
                .andExpect(content().string(containsString("country cannot be empty")));
    }

    @Test
    void updateManufacturer_withoutJwt_returnsUnauthorized() throws Exception {
        var manufacturer = new ManufacturerDTO(null, "Toyota", "Japan");

        mockMvc.perform(put("/api/v1/manufacturers/Toyota")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(manufacturer)))
                .andExpect(status().isUnauthorized());
    }

    // DELETE

    @Test
    void deleteManufacturer_withJwt_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/v1/manufacturers/Audi")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:manufacturers"))))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteManufacturer_nonExistent_returnsNotFound() throws Exception {
        mockMvc.perform(delete("/api/v1/manufacturers/NonExistent")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:manufacturers"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteManufacturer_withAssociated_returnsForbidden() throws Exception {
        mockMvc.perform(delete("/api/v1/manufacturers/BMW")
                        .with(jwt().jwt(jwt -> jwt.claim("scope", "write:manufacturers"))))
                .andExpect(status().isConflict());
    }

    @Test
    void deleteManufacturer_withoutJwt_returnsUnauthorized() throws Exception {
        mockMvc.perform(delete("/api/v1/manufacturers/Toyota"))
                .andExpect(status().isUnauthorized());
    }
}
