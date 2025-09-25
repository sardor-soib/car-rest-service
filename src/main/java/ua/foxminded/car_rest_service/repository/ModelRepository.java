package ua.foxminded.car_rest_service.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.foxminded.car_rest_service.repository.entity.Model;

import java.util.Optional;

@Repository
public interface ModelRepository extends JpaRepository<Model, Long> {

    Page<Model> findByManufacturerName(String manufacturerName, Pageable pageable);

    Optional<Model> findByManufacturerNameAndName(String manufacturerName, String name);

    void deleteByManufacturerNameAndName(String manufacturerName, String name);

    boolean existsByManufacturerNameAndName(String manufacturerName, String name);

}
