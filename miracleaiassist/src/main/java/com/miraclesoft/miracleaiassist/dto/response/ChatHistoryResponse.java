
package com.miraclesoft.miracleaiassist.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record ChatHistoryResponse(
        ConversationResponse conversation,
        List<HistoryMessage> messages
) {
    public record HistoryMessage(
            Long id,
            Long conversationId,
            String role,
            String content,
            String providerId,
            String modelId,
            LocalDateTime createdAt
    ) {
    }
}
