package ua.foxminded.car_rest_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.foxminded.car_rest_service.repository.entity.Manufacturer;

import java.util.Optional;

@Repository
public interface ManufacturerRepository extends JpaRepository<Manufacturer, Long> {

    Optional<Manufacturer> findByNameIgnoreCase(String name);

    void deleteByNameIgnoreCase(String name);
}

