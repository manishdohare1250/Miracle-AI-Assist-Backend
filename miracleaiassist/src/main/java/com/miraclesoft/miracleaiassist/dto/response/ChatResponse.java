package com.miraclesoft.miracleaiassist.dto.response;

import java.time.LocalDateTime;

public record ChatResponse(

        Long conversationId,

        Long userMessageId,

        Long assistantMessageId,

        String userMessage,

        String assistantMessage,

        String provider,

        String model,

        LocalDateTime createdAt

) {
}