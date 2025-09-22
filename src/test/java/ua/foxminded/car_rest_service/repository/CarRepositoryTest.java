package ua.foxminded.car_rest_service.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.jdbc.Sql;
import ua.foxminded.car_rest_service.repository.entity.Car;
import ua.foxminded.car_rest_service.repository.entity.Manufacturer;
import ua.foxminded.car_rest_service.repository.entity.Model;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@Sql("/test-data.sql")
class CarRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CarRepository carRepository;

    @Test
    void shouldFindByManufacturer() {
        Manufacturer toyota = new Manufacturer(null, "Toyota", "Japan");
        Model corolla = new Model(null, "Corolla", "2020", toyota);
        Car car = new Car(null, "ABC123", 2020, "Red", 50000, CarType.SEDAN, corolla);

        entityManager.persistAndFlush(toyota);
        entityManager.persistAndFlush(corolla);
        entityManager.persistAndFlush(car);

        Page<Car> result = carRepository.findByFilters("Toyota", null, null, null, null, PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getManufacturer().getName()).isEqualTo("Toyota");
    }

    @Test
    void shouldFindByModel() {
        Manufacturer honda = new Manufacturer(null, "Honda", "Japan");
        Model civic = new Model(null, "Civic", "2021", honda);
        Car car = new Car(null, "XYZ789", 2020, "Blue", 30000, CarType.HATCHBACK, civic);

        entityManager.persistAndFlush(honda);
        entityManager.persistAndFlush(civic);
        entityManager.persistAndFlush(car);

        Page<Car> result = carRepository.findByFilters(null, "Civic", null, null, null, PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getModel().getName()).isEqualTo("Civic");
    }

    @Test
    void shouldFindByYearRange() {
        Manufacturer bmw = new Manufacturer(null, "BMW", "Germany");
        Model x5 = new Model(null, "X5", "2019", bmw);
        Car car = new Car(null, "BMW123", 2019, "Black", 40000, CarType.SUV, x5);

        entityManager.persistAndFlush(bmw);
        entityManager.persistAndFlush(x5);
        entityManager.persistAndFlush(car);

        Page<Car> result = carRepository.findByFilters(null, null, 2018, 2020, null, PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getYear()).isEqualTo(2019);
    }

    @Test
    void shouldReturnEmptyWhenNoMatch() {
        Page<Car> result = carRepository.findByFilters("NonExistent", null, null, null, null, PageRequest.of(0, 10));

        assertThat(result.getContent()).isEmpty();
    }

    @Test
    void shouldFindAllWhenAllFiltersNull() {
        Manufacturer audi = new Manufacturer(null, "Audi", "Germany");
        Model a4 = new Model(null, "A4", "2022", audi);
        Car car = new Car(null, "AUDI456", 2022, "White", 20000, CarType.SEDAN, a4);

        entityManager.persistAndFlush(audi);
        entityManager.persistAndFlush(a4);
        entityManager.persistAndFlush(car);

        Page<Car> result = carRepository.findByFilters(null, null, null, null, null, PageRequest.of(0, 10));

        assertThat(result.getContent()).hasSize(1);
    }
}