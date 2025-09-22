package ua.foxminded.car_rest_service.service;

import ua.foxminded.car_rest_service.rest.dto.UserDTO;

import java.util.List;

public interface UserManager {

    void addUser(UserDTO userDto);

    UserDTO findById(Long id);

    UserDTO findByUsername(String username);

    List<UserDTO> findAll();

    void updateUser(UserDTO userDto);

    void deleteById(Long id);
}
