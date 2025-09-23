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
import ua.foxminded.car_rest_service.rest.dto.CarDTO;
import ua.foxminded.car_rest_service.service.CarManager;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CarController.class)
class CarControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CarManager carManager;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldSearchCars() throws Exception {
        CarDTO car = CarDTO.builder()
                .id(1L)
                .manufacturerId(1L)
                .modelId(2L)
                .year(2020)
                .build();
        Page<CarDTO> page = new PageImpl<>(List.of(car));
        when(carManager.searchCars(any(), any(), any(), any(), any(), any(PageRequest.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/cars/search")
                        .param("manufacturer", "toyota")
                        .param("model", "corolla")
                        .param("minYear", "2015")
                        .param("maxYear", "2025")
                        .param("type", "sedan")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sort", "year"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].manufacturerId").value(1));
    }

    @Test
    void shouldCreateCar() throws Exception {
        CarDTO car = CarDTO.builder()
                .id(1L)
                .manufacturerId(2L)
                .modelId(3L)
                .year(2021)
                .build();
        when(carManager.createCar(any(CarDTO.class))).thenReturn(car);

        mockMvc.perform(post("/api/v1/cars/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(car)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.manufacturerId").value(2))
                .andExpect(jsonPath("$.modelId").value(3))
                .andExpect(jsonPath("$.year").value(2021));
    }

    @Test
    void shouldUpdateCar() throws Exception {
        CarDTO car = CarDTO.builder()
                .id(1L)
                .manufacturerId(3L)
                .modelId(4L)
                .year(2022)
                .build();
        when(carManager.updateCar(eq(1L), any(CarDTO.class))).thenReturn(car);

        mockMvc.perform(put("/api/v1/cars/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(car)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.manufacturerId").value(3));
    }

    @Test
    void shouldDeleteCar() throws Exception {
        mockMvc.perform(delete("/api/v1/cars/1"))
                .andExpect(status().isOk());

        verify(carManager).deleteById(1L);
    }
}