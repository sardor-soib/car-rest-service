package ua.foxminded.car_rest_service.service.mapper;

import org.mapstruct.Mapper;
import ua.foxminded.car_rest_service.repository.entity.User;
import ua.foxminded.car_rest_service.rest.dto.UserDTO;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDTO toDTO(User user);

    User toEntity(UserDTO userDTO);

    List<UserDTO> toDTOList(List<User> users);

    List<User> toEntityList(List<UserDTO> userDTOS);
}
