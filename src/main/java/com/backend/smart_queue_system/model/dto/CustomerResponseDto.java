package com.backend.smart_queue_system.model.dto;

import com.backend.smart_queue_system.model.enums.CustomerStatus;

import java.time.Instant;
import java.util.UUID;

public record CustomerResponseDto(
        UUID id,
        String name,
        Instant createdAt,
        CustomerStatus status,
        Integer position
) {
}
