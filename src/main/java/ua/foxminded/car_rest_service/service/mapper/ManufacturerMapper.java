package ua.foxminded.car_rest_service.service.mapper;

import org.mapstruct.Mapper;
import ua.foxminded.car_rest_service.repository.entity.Manufacturer;
import ua.foxminded.car_rest_service.rest.dto.ManufacturerDTO;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ManufacturerMapper {

    ManufacturerDTO toDTO(Manufacturer manufacturer);

    Manufacturer toEntity(ManufacturerDTO manufacturerDTO);

    List<ManufacturerDTO> toDTOList(List<Manufacturer> manufacturers);

    List<Manufacturer> toEntityList(List<ManufacturerDTO> manufacturerDTOS);
}
