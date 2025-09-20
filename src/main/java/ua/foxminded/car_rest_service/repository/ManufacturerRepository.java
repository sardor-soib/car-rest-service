package ua.foxminded.car_rest_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.foxminded.car_rest_service.repository.entity.Manufacturer;

public interface ManufacturerRepository extends JpaRepository<Manufacturer, Long> {

}
