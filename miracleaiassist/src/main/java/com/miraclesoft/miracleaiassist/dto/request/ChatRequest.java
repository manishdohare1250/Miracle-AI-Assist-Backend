package com.miraclesoft.miracleaiassist.dto.request;

import java.util.List;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(
    Long conversationId,

    @NotBlank(message = "Message cannot be empty")
    String message,

    String provider,

    String model,

    List<Long> attachmentIds
) {
}