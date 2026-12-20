package com.miraclesoft.miracleaiassist.dto.response;

import com.miraclesoft.miracleaiassist.dto.request.ShareRequest.ResourceType;

import java.time.LocalDateTime;

public record ShareResponse(

        Long id,

        String shareToken,

        String shareUrl,

        ResourceType resourceType,

        Long resourceId,

        LocalDateTime createdAt,

        LocalDateTime expiresAt,

        boolean active

) {
}