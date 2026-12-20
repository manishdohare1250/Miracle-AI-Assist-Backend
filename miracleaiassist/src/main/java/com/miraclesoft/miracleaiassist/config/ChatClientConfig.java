
package com.miraclesoft.miracleaiassist.config;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    @Bean("geminiChatClient")
    public ChatClient geminiChatClient(
            GoogleGenAiChatModel geminiChatModel) {

        return ChatClient.builder(geminiChatModel).build();
    }

    @Bean("groqChatClient")
    public ChatClient groqChatClient(
            OpenAiChatModel groqChatModel) {

        return ChatClient.builder(groqChatModel).build();
    }

    @Bean("openRouterChatClient")
    public ChatClient openRouterChatClient(AiConfig aiConfig) {

        AiConfig.OpenRouter config = aiConfig.getOpenrouter();

        OpenAiChatModel openRouterChatModel =
                OpenAiChatModel.builder()
                        .options(OpenAiChatOptions.builder()
                                .baseUrl(config.getBaseUrl())
                                .apiKey(config.getApiKey())
                                .customHeaders(Map.of(
                                        "HTTP-Referer", "http://localhost:5173",
                                        "X-Title", "Miracle AI Assist"
                                ))
                                .build())
                        .build();

        return ChatClient.builder(openRouterChatModel).build();
    }
}
