package ua.foxminded.car_rest_service.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;
import ua.foxminded.car_rest_service.repository.CarRepository;
import ua.foxminded.car_rest_service.repository.CarType;
import ua.foxminded.car_rest_service.repository.ManufacturerRepository;
import ua.foxminded.car_rest_service.repository.ModelRepository;
import ua.foxminded.car_rest_service.repository.entity.Car;
import ua.foxminded.car_rest_service.repository.entity.Manufacturer;
import ua.foxminded.car_rest_service.repository.entity.Model;

@Component
@EnableTransactionManagement
@Order(1)
public class TestDataLoader implements ApplicationRunner {

    public static final Logger log = LoggerFactory.getLogger(TestDataLoader.class);
    private final CarRepository carRepository;
    private final ManufacturerRepository manufacturerRepository;
    private final ModelRepository modelRepository;


    public TestDataLoader(CarRepository carRepository, ManufacturerRepository manufacturerRepository, ModelRepository modelRepository) {
        this.carRepository = carRepository;
        this.manufacturerRepository = manufacturerRepository;
        this.modelRepository = modelRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        try {
            log.info("Starting test data loading...");
            loadTestData();
        } catch (Exception e) {
            log.error("Failed to load test data: {}", e.getMessage(), e);
            System.exit(1);
        }
    }

    private void loadTestData() {

        //abstract entities for testing purposes
        if (manufacturerRepository.count() == 0) {
            log.info("Loading test manufacturers data...");
            manufacturerRepository.save(new Manufacturer(null, "manufacturer", "country"));
        }

        if (modelRepository.count() == 0) {
            log.info("Loading test models data...");
            modelRepository.save(new Model(null, "model", 1970, manufacturerRepository.getReferenceById(1L)));
        }

        if (carRepository.count() == 0) {
            log.info("Loading test cars data...");
            carRepository.save(new Car(null, "serial", 1970, "color", 1000, CarType.OTHER, modelRepository.getReferenceById(1L)));
        }
    }
}
