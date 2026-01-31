package ru.falcons.request.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.falcons.request.dto.CreateRequestDto;
import ru.falcons.request.dto.RequestResponse;
import ru.falcons.request.entity.RequestEntity;
import ru.falcons.request.entity.RequestStatus;
import ru.falcons.request.repository.RequestRepository;
import ru.falcons.service.entity.ServiceEntity;
import ru.falcons.service.repository.ServiceRepository;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class RequestServiceImplTest {

    @Mock
    private RequestRepository requestRepository;

    @Mock
    private ServiceRepository serviceRepository;

    @InjectMocks
    private RequestServiceImpl requestService;

    @Test
    void create_ShouldCreateRequest_WhenUsersAreDifferent() {
        // GIVEN (Дано)
        Long requesterId = 100L;
        Long ownerId = 200L; // Другой человек
        Long serviceId = 1L;

        CreateRequestDto dto = new CreateRequestDto(serviceId, "Хочу купить");

        ServiceEntity mockService = new ServiceEntity();
        mockService.setId(serviceId);
        mockService.setOwnerUserId(ownerId);
        mockService.setTitle("Test Service");

        // Настраиваем поведение моков
        Mockito.when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(mockService));

        // Когда сохраняем, возвращаем объект с ID
        Mockito.when(requestRepository.save(any(RequestEntity.class))).thenAnswer(invocation -> {
            RequestEntity entity = invocation.getArgument(0);
            entity.setId(555L); // Имитируем, что БД присвоила ID
            return entity;
        });

        // WHEN (Действие)
        RequestResponse result = requestService.create(dto, requesterId);

        // THEN (Проверка)
        Assertions.assertNotNull(result);
        Assertions.assertEquals(RequestStatus.PENDING, result.status());
        Assertions.assertEquals(555L, result.id());

        // Проверяем, что метод save действительно был вызван
        Mockito.verify(requestRepository).save(any(RequestEntity.class));
    }

    @Test
    void create_ShouldThrowException_WhenRequesterIsOwner() {
        // GIVEN
        Long userId = 100L; // И заказчик, и владелец - один ID
        Long serviceId = 1L;

        CreateRequestDto dto = new CreateRequestDto(serviceId, "Хочу купить сам у себя");

        ServiceEntity mockService = new ServiceEntity();
        mockService.setId(serviceId);
        mockService.setOwnerUserId(userId); // Владелец тот же

        Mockito.when(serviceRepository.findById(serviceId)).thenReturn(Optional.of(mockService));

        // WHEN & THEN (Действие и ожидание ошибки)
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            requestService.create(dto, userId);
        });

        // Проверяем, что сохранение в базу НЕ вызывалось
        Mockito.verify(requestRepository, Mockito.never()).save(any());
    }
}