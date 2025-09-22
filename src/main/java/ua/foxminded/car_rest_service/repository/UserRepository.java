package ua.foxminded.car_rest_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ua.foxminded.car_rest_service.repository.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

}
