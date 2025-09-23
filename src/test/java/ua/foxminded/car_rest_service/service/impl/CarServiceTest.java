package ua.foxminded.car_rest_service.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import ua.foxminded.car_rest_service.repository.CarRepository;
import ua.foxminded.car_rest_service.repository.CarType;
import ua.foxminded.car_rest_service.repository.entity.Car;
import ua.foxminded.car_rest_service.repository.entity.Manufacturer;
import ua.foxminded.car_rest_service.repository.entity.Model;
import ua.foxminded.car_rest_service.rest.dto.CarDTO;
import ua.foxminded.car_rest_service.service.mapper.CarMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CarServiceTest {

    @Mock
    private CarRepository carRepository;

    @Mock
    private CarMapper carMapper;

    @InjectMocks
    private CarService carService;

    @Test
    void shouldSearchCarsAndReturnPageOfDTOs() {
        // Arrange
        String manufacturerName = "Toyota";
        String modelName = "Corolla";
        Integer minYear = 2018;
        Integer maxYear = 2022;
        String type = "SEDAN";
        Pageable pageable = PageRequest.of(0, 10);

        Manufacturer toyota = new Manufacturer(1L, "Toyota", "Japan");
        Model corolla = new Model(1L, "Corolla", "2020", toyota);
        Car car = new Car(1L, "ABC123", 2020, "Red", 50000, CarType.SEDAN, corolla);
        Page<Car> carPage = new PageImpl<>(List.of(car), pageable, 1);

        CarDTO carDTO = new CarDTO(1L, "ABC123", 2020, "Red", 50000, 1L, 1L, "SEDAN");
        Page<CarDTO> carDTOPage = new PageImpl<>(List.of(carDTO), pageable, 1);

        when(carRepository.findByFilters(manufacturerName, modelName, minYear, maxYear, CarType.valueOf(type), pageable)).thenReturn(carPage);
        when(carMapper.toDTOPage(carPage)).thenReturn(carDTOPage);

        // Act
        Page<CarDTO> result = carService.searchCars(manufacturerName, modelName, minYear, maxYear, type, pageable);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).id()).isEqualTo(1L);

        verify(carRepository).findByFilters(manufacturerName, modelName, minYear, maxYear, CarType.valueOf(type), pageable);
        verify(carMapper).toDTOPage(carPage);
    }
}