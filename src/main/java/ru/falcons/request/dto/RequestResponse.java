package ru.falcons.request.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.falcons.request.entity.RequestEntity;
import ru.falcons.request.entity.RequestStatus;

import java.time.LocalDateTime;

public record RequestResponse(
        Long id,
        Long serviceId,
        String serviceTitle,
        Long requesterId,
        Long providerId,
        String message,
        RequestStatus status,
        LocalDateTime createdAt
) {
    public static RequestResponse fromEntity(RequestEntity entity) {
        return new RequestResponse(
                entity.getId(),
                entity.getService().getId(),
                entity.getService().getTitle(),
                entity.getRequesterId(),
                entity.getService().getOwnerUserId(),
                entity.getMessage(),
                entity.getStatus(),
                entity.getCreatedAt()
        );
    }
}