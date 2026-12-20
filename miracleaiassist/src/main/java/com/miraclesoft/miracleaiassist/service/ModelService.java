
package com.miraclesoft.miracleaiassist.service;

import com.miraclesoft.miracleaiassist.config.AiConfig;
import com.miraclesoft.miracleaiassist.dto.response.ModelResponse;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ModelService {

    private final AiConfig aiConfig;

    public ModelService(AiConfig aiConfig) {
        this.aiConfig = aiConfig;
    }

    public List<ModelResponse> getAvailableModels() {

        List<ModelResponse> models = new ArrayList<>();

        // Gemini models
        for (String modelId : aiConfig.getGemini().getSupportedModels()) {

            models.add(new ModelResponse(
                    "GEMINI",
                    "Google Gemini",
                    modelId,
                    modelId,
                    true,
                    true,
                    true
            ));
        }

        // Groq models
        for (String modelId : aiConfig.getGroq().getSupportedModels()) {

            models.add(new ModelResponse(
                    "GROQ",
                    "Groq",
                    modelId,
                    modelId,
                    true,
                    false,
                    true
            ));
        }

        // OpenRouter models
        for (String modelId : aiConfig.getOpenrouter().getSupportedModels()) {

            models.add(new ModelResponse(
                    "OPENROUTER",
                    "OpenRouter",
                    modelId,
                    modelId,
                    true,
                    false,
                    true
            ));
        }

        return models;
    }
}
