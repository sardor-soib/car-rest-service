package ua.foxminded.car_rest_service.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.jdbc.Sql;
import ua.foxminded.car_rest_service.repository.entity.Car;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@Sql("/test-data.sql")
class CarRepositoryTest {

    @Autowired
    private CarRepository carRepository;

    @Test
    void shouldFindByManufacturer() {
        Page<Car> result = carRepository.findByFilters("Toyota", null, null, null, null, PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getManufacturer().getName()).isEqualTo("Toyota");
    }

    @Test
    void shouldFindByModel() {
        Page<Car> result = carRepository.findByFilters(null, "Civic", null, null, null, PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getModel().getName()).isEqualTo("Civic");
    }

    @Test
    void shouldFindByYearRange() {
        Page<Car> result = carRepository.findByFilters(null, null, 2018, 2020, null, PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent().get(0).getYear()).isEqualTo(2020);
    }

    @Test
    void shouldFindByType() {
        Page<Car> result = carRepository.findByFilters(null, null, null, null, CarType.SEDAN, PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent().get(0).getType()).isEqualTo(CarType.SEDAN);
    }

    @Test
    void shouldReturnEmptyWhenNoMatch() {
        Page<Car> result = carRepository.findByFilters("NonExistent", null, null, null, null, PageRequest.of(0, 10));

        assertThat(result.getContent()).isEmpty();
    }

    @Test
    void shouldFindAllWhenAllFiltersNull() {
        Page<Car> result = carRepository.findByFilters(null, null, null, null, null, PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(4);
    }
}