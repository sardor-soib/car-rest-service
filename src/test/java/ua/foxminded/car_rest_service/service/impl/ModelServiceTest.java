package ua.foxminded.car_rest_service.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import ua.foxminded.car_rest_service.repository.ModelRepository;
import ua.foxminded.car_rest_service.repository.entity.Manufacturer;
import ua.foxminded.car_rest_service.repository.entity.Model;
import ua.foxminded.car_rest_service.rest.dto.ModelDTO;
import ua.foxminded.car_rest_service.service.ManufacturerManager;
import ua.foxminded.car_rest_service.service.mapper.ModelMapper;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelServiceTest {

    @Mock
    private ModelRepository modelRepository;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private ManufacturerManager manufacturerManager;

    @InjectMocks
    private ModelService modelService;

    private Manufacturer manufacturer;
    private Model model;
    private ModelDTO modelDTO;
    private String manufacturerName;
    private String modelName;

    @BeforeEach
    void setUp() {
        manufacturerName = "Toyota";
        modelName = "Camry";

        manufacturer = new Manufacturer(1L, manufacturerName, "Japan");
        model = new Model(1L, modelName, 2023, manufacturer);
        modelDTO = new ModelDTO(1L, modelName, 2023, 1L);
    }

    @Test
    void createModel_shouldSaveAndReturnDTO() {
        // Given
        when(manufacturerManager.exists(manufacturerName)).thenReturn(true);
        when(modelMapper.toEntity(any(ModelDTO.class))).thenReturn(model);
        when(modelRepository.save(any(Model.class))).thenReturn(model);
        when(modelMapper.toDTO(any(Model.class))).thenReturn(modelDTO);

        // When
        ModelDTO created = modelService.createModel(manufacturerName, modelDTO);

        // Then
        assertThat(created).isNotNull();
        assertThat(created.name()).isEqualTo(modelName);
        verify(manufacturerManager, times(1)).exists(manufacturerName);
        verify(modelRepository, times(1)).save(model);
    }

    @Test
    void findByName_whenModelExists_shouldReturnDTO() {
        // Given
        when(modelRepository.findByManufacturerNameAndNameIgnoreCase(manufacturerName, modelName)).thenReturn(Optional.of(model));
        when(modelMapper.toDTO(model)).thenReturn(modelDTO);

        // When
        ModelDTO found = modelService.findByName(manufacturerName, modelName);

        // Then
        assertThat(found).isNotNull();
        assertThat(found.name()).isEqualTo(modelName);
    }

    @Test
    void findByName_whenModelDoesNotExist_shouldThrowResourceNotFoundException() {
        // Given
        when(modelRepository.findByManufacturerNameAndNameIgnoreCase(anyString(), anyString())).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            modelService.findByName("Unknown", "Model");
        });
    }

    @Test
    void findByManufacturer_shouldReturnPageOfDTOs() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<Model> models = Collections.singletonList(model);
        Page<Model> modelPage = new PageImpl<>(models, pageable, 1);

        when(modelRepository.findByManufacturerNameIgnoreCase(manufacturerName, pageable)).thenReturn(modelPage);
        when(modelMapper.toDTO(model)).thenReturn(modelDTO);

        // When
        Page<ModelDTO> resultPage = modelService.findByManufacturer(manufacturerName, pageable);

        // Then
        assertThat(resultPage).isNotNull();
        assertThat(resultPage.getTotalElements()).isEqualTo(1);
        assertThat(resultPage.getContent().get(0).name()).isEqualTo(modelName);
        verify(modelRepository, times(1)).findByManufacturerNameIgnoreCase(manufacturerName, pageable);
    }

    @Test
    void updateModel_whenModelExists_shouldUpdateAndReturnDTO() {
        // Given
        when(modelRepository.existsByManufacturerNameAndNameIgnoreCase(manufacturerName, modelName)).thenReturn(true);
        when(modelMapper.toEntity(any(ModelDTO.class))).thenReturn(model);
        when(modelRepository.save(any(Model.class))).thenReturn(model);
        when(modelMapper.toDTO(any(Model.class))).thenReturn(modelDTO);

        // When
        ModelDTO updated = modelService.updateModel(manufacturerName, modelName, modelDTO);

        // Then
        assertThat(updated).isNotNull();
        assertThat(updated.name()).isEqualTo(modelName);
        verify(modelRepository, times(1)).save(model);
    }

    @Test
    void updateModel_whenModelDoesNotExist_shouldThrowResourceNotFoundException() {
        // Given
        when(modelRepository.existsByManufacturerNameAndNameIgnoreCase(manufacturerName, modelName)).thenReturn(false);

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            modelService.updateModel(manufacturerName, modelName, modelDTO);
        });

        verify(modelRepository, never()).save(any());
    }

    @Test
    void deleteByName_whenModelExists_shouldDeleteModel() {
        // Given
        when(modelRepository.findByManufacturerNameAndNameIgnoreCase(manufacturerName, modelName)).thenReturn(Optional.of(model));
        doNothing().when(modelRepository).delete(model);

        // When
        modelService.deleteByName(manufacturerName, modelName);

        // Then
        verify(modelRepository, times(1)).findByManufacturerNameAndNameIgnoreCase(manufacturerName, modelName);
        verify(modelRepository, times(1)).delete(model);
    }

    @Test
    void deleteByName_whenModelDoesNotExist_shouldThrowResourceNotFoundException() {
        // Given
        when(modelRepository.findByManufacturerNameAndNameIgnoreCase(manufacturerName, modelName)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(ResourceNotFoundException.class, () -> {
            modelService.deleteByName(manufacturerName, modelName);
        });
        verify(modelRepository, times(1)).findByManufacturerNameAndNameIgnoreCase(manufacturerName, modelName);
        verify(modelRepository, never()).delete(any());
    }
}