package ua.foxminded.car_rest_service.repository;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ua.foxminded.car_rest_service.repository.entity.Car;

@Repository
public interface CarRepository extends JpaRepository<Car, Long> {

    @Query("SELECT c FROM Car c WHERE " +
            "(:manufacturer IS NULL OR c.manufacturer.name = :manufacturer) AND " +
            "(:model IS NULL OR c.model.name = :model) AND " +
            "(:minYear IS NULL OR c.year >= :minYear) AND " +
            "(:maxYear IS NULL OR c.year <= :maxYear) AND " +
            "(:type IS NULL OR c.type = :type)")
    Page<Car> findByFilters(@Param("manufacturer") String manufacturer,
                            @Param("model") String model,
                            @Param("minYear") Integer minYear,
                            @Param("maxYear") Integer maxYear,
                            @Param("type") CarType type,
                            Pageable pageable);

    boolean existsBySerial(@NotNull String serial);
}
