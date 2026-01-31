package ru.falcons.request.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateRequestDto(
        @Schema(description = "ID of the service you want to request", example = "15")
        @NotNull(message = "Service ID is required")
        Long serviceId,

        @Schema(description = "Message to the service provider", example = "Can you do it by Friday?")
        @Size(max = 1000, message = "Message is too long")
        String message
) {}