package com.miraclesoft.miracleaiassist.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record ShareRequest(

        @NotNull(message = "Resource type is required")
        ResourceType resourceType,

        @NotNull(message = "Resource ID is required")
        @Positive(message = "Resource ID must be positive")
        Long resourceId,

        LocalDateTime expiresAt

) {

    public enum ResourceType {
        MESSAGE,
        CONVERSATION
    }
}