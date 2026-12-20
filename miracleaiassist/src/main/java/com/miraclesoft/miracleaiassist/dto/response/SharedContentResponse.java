
package com.miraclesoft.miracleaiassist.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record SharedContentResponse(

        String type,

        String token,

        LocalDateTime createdAt,

        String conversationTitle,

        SharedMessage message,

        ConversationInfo conversation,

        List<SharedMessage> messages

) {

    public record SharedMessage(
            Long id,
            Long conversationId,
            String role,
            String content,
            String status,
            LocalDateTime createdAt,
            String modelId,
            String providerId
    ) {
    }

    public record ConversationInfo(
            Long id,
            String title,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
    }
}
