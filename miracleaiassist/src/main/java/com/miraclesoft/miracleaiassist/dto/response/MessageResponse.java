package com.miraclesoft.miracleaiassist.dto.response;

import com.miraclesoft.miracleaiassist.entity.Message.MessageRole;

import java.time.LocalDateTime;

public record MessageResponse(

        Long id,

        Long conversationId,

        MessageRole role,

        String content,

        String provider,

        String model,

        LocalDateTime createdAt

) {
}