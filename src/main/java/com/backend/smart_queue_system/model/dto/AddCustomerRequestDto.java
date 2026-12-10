package com.backend.smart_queue_system.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddCustomerRequestDto(
        @NotBlank
        @Size(min = 2, max = 50, message = "Name must be between 2 and 50 character long")
        String name
) {
}
