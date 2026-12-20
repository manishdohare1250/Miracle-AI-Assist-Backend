
package com.miraclesoft.miracleaiassist.service;

import com.miraclesoft.miracleaiassist.config.AiConfig;
import com.miraclesoft.miracleaiassist.dto.request.ChatRequest;
import com.miraclesoft.miracleaiassist.dto.response.ChatResponse;
import com.miraclesoft.miracleaiassist.dto.response.ChatHistoryResponse;
import com.miraclesoft.miracleaiassist.dto.response.ConversationResponse;

import com.miraclesoft.miracleaiassist.entity.Conversation;
import com.miraclesoft.miracleaiassist.entity.Document;
import com.miraclesoft.miracleaiassist.entity.Message;

import com.miraclesoft.miracleaiassist.exception.ResourceNotFoundException;

import com.miraclesoft.miracleaiassist.repository.MessageRepository;
import com.miraclesoft.miracleaiassist.repository.UserRepository;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.content.Media;

import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.ai.openai.OpenAiChatOptions;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.MimeType;
import org.springframework.util.MimeTypeUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class ChatService {

    private static final int MAX_TITLE_LENGTH = 100;

    private final ChatClient geminiChatClient;
    private final ChatClient groqChatClient;
    private final ChatClient openRouterChatClient;

    private final ConversationService conversationService;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    private final AiConfig aiConfig;
    private final DocumentService documentService;
    private final DocumentContentExtractor documentContentExtractor;

    public ChatService(
            @Qualifier("geminiChatClient")
            ChatClient geminiChatClient,

            @Qualifier("groqChatClient")
            ChatClient groqChatClient,

            @Qualifier("openRouterChatClient")
            ChatClient openRouterChatClient,

            ConversationService conversationService,
            MessageRepository messageRepository,
            UserRepository userRepository,
            AiConfig aiConfig,
            DocumentService documentService,
            DocumentContentExtractor documentContentExtractor) {

        this.geminiChatClient = geminiChatClient;
        this.groqChatClient = groqChatClient;
        this.openRouterChatClient = openRouterChatClient;

        this.conversationService = conversationService;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;

        this.aiConfig = aiConfig;
        this.documentService = documentService;
        this.documentContentExtractor = documentContentExtractor;
    }

    @Transactional
    public ChatResponse sendMessage(
            ChatRequest request,
            String email) {

        userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found."));

        Conversation conversation;

        boolean isNewConversation =
                request.conversationId() == null;

        if (isNewConversation) {

            Long newId = conversationService
                    .createConversation(email).id();

            conversation = conversationService
                    .getConversation(newId, email);

            String title = createConversationTitle(
                    request.message());

            conversationService.updateConversationTitle(
                    conversation.getId(),
                    title,
                    email);

        } else {

            conversation = conversationService
                    .getConversation(request.conversationId(), email);
        }

        String provider = resolveProvider(request.provider());
        String model = resolveModel(provider, request.model());

        Message userMessage = new Message();

        userMessage.setConversation(conversation);
        userMessage.setRole(Message.MessageRole.USER);
        userMessage.setContent(request.message());

        userMessage = messageRepository.save(userMessage);

        String response = generateResponse(
                provider,
                model,
                request.message(),
                request.attachmentIds(),
                email);

        if (response == null || response.isBlank()) {
            throw new IllegalStateException(
                    "The AI provider returned an empty response.");
        }

        Message assistantMessage = new Message();

        assistantMessage.setConversation(conversation);
        assistantMessage.setRole(Message.MessageRole.ASSISTANT);
        assistantMessage.setContent(response);
        assistantMessage.setProvider(provider);
        assistantMessage.setModel(model);

        assistantMessage = messageRepository.save(assistantMessage);

        return new ChatResponse(
                conversation.getId(),
                userMessage.getId(),
                assistantMessage.getId(),
                userMessage.getContent(),
                assistantMessage.getContent(),
                provider,
                model,
                assistantMessage.getCreatedAt());
    }

    private String generateResponse(
            String provider,
            String model,
            String message,
            List<Long> attachmentIds,
            String email) {

        if (attachmentIds == null || attachmentIds.isEmpty()) {
            return generateTextResponse(provider, model, message);
        }

        StringBuilder documentContext = new StringBuilder();

        List<Media> imageMedia = new ArrayList<>();

        for (Long attachmentId : attachmentIds) {

            Document document =
                    documentService.getDocumentForAnalysis(
                            attachmentId,
                            email);

            String extension = document.getFileType()
                    .toLowerCase(Locale.ROOT);

            try {

                if (List.of("png", "jpg", "jpeg")
                        .contains(extension)) {

                    if (!"GEMINI".equals(provider)) {
                        throw new IllegalArgumentException(
                                "Image analysis currently requires Gemini.");
                    }

                    ByteArrayResource image =
                            documentContentExtractor.loadImage(document);

                    MimeType mimeType = extension.equals("png")
                            ? MimeTypeUtils.IMAGE_PNG
                            : MimeTypeUtils.IMAGE_JPEG;

                    imageMedia.add(new Media(mimeType, image));

                } else {

                    String extractedText =
                            documentContentExtractor.extractText(document);

                    if (extractedText.isBlank()) {
                        throw new IllegalArgumentException(
                                "No readable text found in "
                                        + document.getFileName());
                    }

                    documentContext
                            .append("\n\nDocument: ")
                            .append(document.getFileName())
                            .append("\n")
                            .append(extractedText);
                }

            } catch (IOException exception) {

                throw new IllegalStateException(
                        "Unable to process document: "
                                + document.getFileName(),
                        exception);
            }
        }

        String combinedPrompt = """
                You are an AI assistant that can analyze user-provided documents
                and images.

                Answer the user's question using the provided attachment content.

                Do not claim that no attachment was provided when attachment
                content is available.

                User question:
                %s

                Extracted document content:
                %s
                """.formatted(message, documentContext);

        if (!imageMedia.isEmpty()) {

            if (!"GEMINI".equals(provider)) {
                throw new IllegalArgumentException(
                        "Image analysis requires Gemini.");
            }

            UserMessage userMessage = UserMessage.builder()
                    .text(combinedPrompt)
                    .media(imageMedia.toArray(new Media[0]))
                    .build();

            return geminiChatClient.prompt()
                    .messages(userMessage)
                    .options(GoogleGenAiChatOptions.builder()
                            .model(model))
                    .call()
                    .content();
        }

        return generateTextResponse(
                provider,
                model,
                combinedPrompt);
    }

    private String generateTextResponse(
            String provider,
            String model,
            String message) {

        return switch (provider) {

            case "GEMINI" -> geminiChatClient.prompt()
                    .user(message)
                    .options(GoogleGenAiChatOptions.builder()
                            .model(model))
                    .call()
                    .content();

            case "GROQ" -> groqChatClient.prompt()
                    .user(message)
                    .options(OpenAiChatOptions.builder()
                            .model(model))
                    .call()
                    .content();

            case "OPENROUTER" -> openRouterChatClient.prompt()
                    .user(message)
                    .options(OpenAiChatOptions.builder()
                            .model(model))
                    .call()
                    .content();

            default -> throw new IllegalArgumentException(
                    "Unsupported AI provider: " + provider);
        };
    }

    @Transactional(readOnly = true)
    public ChatHistoryResponse getConversationHistory(
            Long conversationId,
            String email) {

        Conversation conversation =
                conversationService.getConversation(
                        conversationId,
                        email);

        List<ChatHistoryResponse.HistoryMessage> messages =
                messageRepository
                        .findByConversationIdOrderByCreatedAtAsc(
                                conversationId)
                        .stream()
                        .map(message ->
                                new ChatHistoryResponse.HistoryMessage(
                                        message.getId(),
                                        conversation.getId(),
                                        message.getRole().name(),
                                        message.getContent(),
                                        message.getProvider(),
                                        message.getModel(),
                                        message.getCreatedAt()))
                        .toList();

        ConversationResponse conversationResponse =
                new ConversationResponse(
                        conversation.getId(),
                        conversation.getTitle(),
                        conversation.getCreatedAt(),
                        conversation.getUpdatedAt());

        return new ChatHistoryResponse(
                conversationResponse,
                messages);
    }

    private String createConversationTitle(String message) {

        if (message == null || message.isBlank()) {
            return "New Chat";
        }

        String title = message.trim();

        if (title.length() > MAX_TITLE_LENGTH) {
            title = title.substring(0, MAX_TITLE_LENGTH).trim() + "...";
        }

        return title;
    }

    private String resolveProvider(String requestedProvider) {

        String provider = requestedProvider == null
                || requestedProvider.isBlank()
                ? aiConfig.getDefaultProvider()
                : requestedProvider.trim();

        if (provider == null || provider.isBlank()) {
            throw new IllegalStateException(
                    "Default AI provider is not configured.");
        }

        return provider.toUpperCase(Locale.ROOT);
    }

    private String resolveModel(
            String provider,
            String requestedModel) {

        String selectedModel = requestedModel == null
                || requestedModel.isBlank()
                        ? null
                        : requestedModel.trim();

        switch (provider) {

            case "GEMINI" -> {

                var config = aiConfig.getGemini();

                if (selectedModel == null) {
                    return config.getDefaultModel();
                }

                if (!config.getSupportedModels().contains(selectedModel)) {
                    throw new IllegalArgumentException(
                            "Unsupported Gemini model: " + selectedModel);
                }

                return selectedModel;
            }

            case "GROQ" -> {

                var config = aiConfig.getGroq();

                if (selectedModel == null) {
                    return config.getDefaultModel();
                }

                if (!config.getSupportedModels().contains(selectedModel)) {
                    throw new IllegalArgumentException(
                            "Unsupported Groq model: " + selectedModel);
                }

                return selectedModel;
            }

            case "OPENROUTER" -> {

                var config = aiConfig.getOpenrouter();

                if (selectedModel == null) {
                    return config.getDefaultModel();
                }

                if (!config.getSupportedModels().contains(selectedModel)) {
                    throw new IllegalArgumentException(
                            "Unsupported OpenRouter model: " + selectedModel);
                }

                return selectedModel;
            }

            default -> throw new IllegalArgumentException(
                    "Unsupported AI provider: " + provider);
        }
    }
}
