package ua.foxminded.car_rest_service.service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import ua.foxminded.car_rest_service.repository.entity.Car;
import ua.foxminded.car_rest_service.rest.dto.CarDTO;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CarMapper {

    @Mapping(target = "manufacturerId", source = "manufacturer.id")
    @Mapping(target = "modelId", source = "model.id")
    CarDTO toDTO(Car car);

    @Mapping(target = "manufacturer.id", source = "manufacturerId")
    @Mapping(target = "model.id", source = "modelId")
    Car toEntity(CarDTO carDTO);

    List<CarDTO> toDTOList(List<Car> cars);

    List<Car> toEntityList(List<CarDTO> carDTOS);

    default Page<CarDTO> toDTOPage(Page<Car> page) {
        List<CarDTO> dtos = toDTOList(page.getContent());
        return new PageImpl<>(dtos, page.getPageable(), page.getTotalElements());
    }
}
