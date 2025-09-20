package ua.foxminded.car_rest_service.service;

import ua.foxminded.car_rest_service.rest.dto.UserDto;

import java.util.List;

public interface UserManager {

    void addUser(UserDto userDto);

    UserDto findById(Long id);

    UserDto findByUsername(String username);

    List<UserDto> findAll();

    void updateUser(UserDto userDto);

    void deleteById(Long id);
}
