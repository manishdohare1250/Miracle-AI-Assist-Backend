package com.miraclesoft.miracleaiassist.dto.response;

public record ModelResponse(

        String provider,

        String providerDisplayName,

        String modelId,

        String modelName,

        boolean supportsStreaming,

        boolean supportsDocuments,

        boolean enabled

) {
}