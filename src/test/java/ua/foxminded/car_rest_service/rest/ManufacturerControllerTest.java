package ua.foxminded.car_rest_service.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ua.foxminded.car_rest_service.rest.dto.ManufacturerDTO;
import ua.foxminded.car_rest_service.service.ManufacturerManager;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ManufacturerController.class)
class ManufacturerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ManufacturerManager manufacturerManager;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldGetAllManufacturers() throws Exception {
        ManufacturerDTO manufacturer = ManufacturerDTO.builder()
                .name("Toyota")
                .build();
        Page<ManufacturerDTO> page = new PageImpl<>(List.of(manufacturer));
        when(manufacturerManager.findAll(any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/manufacturers")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "name"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Toyota"));
    }

    @Test
    void shouldGetManufacturerByName() throws Exception {
        ManufacturerDTO manufacturer = ManufacturerDTO.builder()
                .name("Toyota")
                .build();
        when(manufacturerManager.findByName("toyota")).thenReturn(manufacturer);

        mockMvc.perform(get("/api/v1/manufacturers/toyota"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Toyota"));
    }

    @Test
    void shouldCreateManufacturer() throws Exception {
        ManufacturerDTO manufacturer = ManufacturerDTO.builder()
                .name("Honda")
                .build();
        when(manufacturerManager.createManufacturer(any(ManufacturerDTO.class))).thenReturn(manufacturer);

        mockMvc.perform(post("/api/v1/manufacturers/honda")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(manufacturer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Honda"));
    }

    @Test
    void shouldUpdateManufacturer() throws Exception {
        ManufacturerDTO manufacturer = ManufacturerDTO.builder()
                .name("BMW")
                .build();
        when(manufacturerManager.updateManufacturer(any(ManufacturerDTO.class))).thenReturn(manufacturer);

        mockMvc.perform(put("/api/v1/manufacturers/bmw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(manufacturer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("BMW"));
    }

    @Test
    void shouldDeleteManufacturer() throws Exception {
        mockMvc.perform(delete("/api/v1/manufacturers/toyota"))
                .andExpect(status().isOk());

        verify(manufacturerManager).deleteByName("toyota");
    }
}