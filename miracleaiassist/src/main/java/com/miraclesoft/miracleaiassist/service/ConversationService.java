
package com.miraclesoft.miracleaiassist.service;

import com.miraclesoft.miracleaiassist.dto.response.ConversationResponse;
import com.miraclesoft.miracleaiassist.entity.Conversation;
import com.miraclesoft.miracleaiassist.entity.User;
import com.miraclesoft.miracleaiassist.exception.ResourceNotFoundException;
import com.miraclesoft.miracleaiassist.repository.ConversationRepository;
import com.miraclesoft.miracleaiassist.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;
    private final String defaultConversationTitle;

    public ConversationService(
            ConversationRepository conversationRepository,
            UserRepository userRepository,
            @Value("${app.conversation.default-title:New Chat}")
            String defaultConversationTitle) {

        this.conversationRepository = conversationRepository;
        this.userRepository = userRepository;
        this.defaultConversationTitle = defaultConversationTitle;
    }

    public ConversationResponse createConversation(String email) {

        User user = getUser(email);

        Conversation conversation = new Conversation();
        conversation.setUser(user);
        conversation.setTitle(defaultConversationTitle);
        conversation.setDeleted(false);

        Conversation savedConversation =
                conversationRepository.save(conversation);

        return mapToResponse(savedConversation);
    }

    // Update title using the first user message.
    public ConversationResponse updateConversationTitle(
            Long conversationId,
            String title,
            String email) {

        Conversation conversation =
                getConversation(conversationId, email);

        if (title == null || title.isBlank()) {
            return mapToResponse(conversation);
        }

        conversation.setTitle(title.trim());

        Conversation updatedConversation =
                conversationRepository.save(conversation);

        return mapToResponse(updatedConversation);
    }

    @Transactional(readOnly = true)
    public List<ConversationResponse> getUserConversations(String email) {

        User user = getUser(email);

        return conversationRepository
                .findByUserAndDeletedFalseOrderByUpdatedAtDesc(user)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Conversation getConversation(
            Long conversationId,
            String email) {

        User user = getUser(email);

        return conversationRepository
                .findByIdAndUserAndDeletedFalse(conversationId, user)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Conversation not found."));
    }

    public ConversationResponse renameConversation(
            Long conversationId,
            String title,
            String email) {

        Conversation conversation =
                getConversation(conversationId, email);

        conversation.setTitle(title);

        Conversation updatedConversation =
                conversationRepository.save(conversation);

        return mapToResponse(updatedConversation);
    }

    public void deleteConversation(Long conversationId, String email) {

        Conversation conversation =
                getConversation(conversationId, email);

        conversation.setDeleted(true);

        conversationRepository.save(conversation);
    }

    private User getUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found."));
    }

    private ConversationResponse mapToResponse(
            Conversation conversation) {

        return new ConversationResponse(
                conversation.getId(),
                conversation.getTitle(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt()
        );
    }
}
