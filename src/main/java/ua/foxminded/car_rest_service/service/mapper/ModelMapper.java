package ua.foxminded.car_rest_service.service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ua.foxminded.car_rest_service.repository.entity.Model;
import ua.foxminded.car_rest_service.rest.dto.ModelDTO;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ModelMapper {

    @Mapping(target = "manufacturerId", source = "manufacturer.id")
    ModelDTO toDTO(Model model);

    @Mapping(target = "manufacturer.id", source = "manufacturerId")
    Model toEntity(ModelDTO modelDTO);

    List<ModelDTO> toDTOList(List<Model> models);

    List<Model> toEntityList(List<ModelDTO> modelDTOS);
}
