
package com.miraclesoft.miracleaiassist.service;

import com.miraclesoft.miracleaiassist.dto.request.ShareRequest;
import com.miraclesoft.miracleaiassist.dto.response.ShareResponse;
import com.miraclesoft.miracleaiassist.dto.response.SharedContentResponse;
import com.miraclesoft.miracleaiassist.dto.response.SharedContentResponse.ConversationInfo;
import com.miraclesoft.miracleaiassist.dto.response.SharedContentResponse.SharedMessage;
import com.miraclesoft.miracleaiassist.entity.Conversation;
import com.miraclesoft.miracleaiassist.entity.Message;
import com.miraclesoft.miracleaiassist.entity.SharedLink;
import com.miraclesoft.miracleaiassist.entity.User;
import com.miraclesoft.miracleaiassist.exception.ResourceNotFoundException;
import com.miraclesoft.miracleaiassist.repository.ConversationRepository;
import com.miraclesoft.miracleaiassist.repository.MessageRepository;
import com.miraclesoft.miracleaiassist.repository.SharedLinkRepository;
import com.miraclesoft.miracleaiassist.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class ShareService {

    private final SharedLinkRepository sharedLinkRepository;
    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public ShareService(
            SharedLinkRepository sharedLinkRepository,
            ConversationRepository conversationRepository,
            MessageRepository messageRepository,
            UserRepository userRepository) {

        this.sharedLinkRepository = sharedLinkRepository;
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
    }

    public ShareResponse createShareLink(
            ShareRequest request,
            String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found."));

        validateResourceOwnership(
                request.resourceType(),
                request.resourceId(),
                user
        );

        SharedLink link = new SharedLink();

        link.setShareToken(UUID.randomUUID().toString());

        link.setResourceType(
                SharedLink.ResourceType.valueOf(
                        request.resourceType().name()
                )
        );

        link.setResourceId(request.resourceId());
        link.setCreatedBy(user);
        link.setExpiresAt(request.expiresAt());
        link.setActive(true);

        SharedLink savedLink = sharedLinkRepository.save(link);

        return mapToResponse(savedLink);
    }

    /**
     * Retrieves public content using the share token.
     * Returns DTOs instead of JPA entities to avoid lazy-loading
     * serialization errors and exposing unnecessary entity fields.
     */
    @Transactional(readOnly = true)
    public SharedContentResponse getPublicShare(String token) {

        SharedLink link = sharedLinkRepository
                .findByShareTokenAndActiveTrue(token)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Shared link not found or revoked."
                        ));

        if (link.getExpiresAt() != null &&
                !link.getExpiresAt().isAfter(LocalDateTime.now())) {

            throw new ResourceNotFoundException(
                    "This shared link has expired."
            );
        }

        if (link.getResourceType() ==
                SharedLink.ResourceType.CONVERSATION) {

            return getSharedConversation(link);
        }

        if (link.getResourceType() ==
                SharedLink.ResourceType.MESSAGE) {

            return getSharedMessage(link);
        }

        throw new ResourceNotFoundException(
                "Unsupported shared resource."
        );
    }

    private SharedContentResponse getSharedConversation(
            SharedLink link) {

        Conversation conversation = conversationRepository
                .findById(link.getResourceId())
                .filter(c -> !c.isDeleted())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Shared conversation not found."
                        ));

        List<Message> conversationMessages =
                messageRepository
                        .findByConversationIdOrderByCreatedAtAsc(
                                conversation.getId()
                        );

        List<SharedMessage> messages =
                conversationMessages.stream()
                        .map(this::mapToSharedMessage)
                        .toList();

        ConversationInfo conversationInfo =
                new ConversationInfo(
                        conversation.getId(),
                        conversation.getTitle(),
                        conversation.getCreatedAt(),
                        conversation.getUpdatedAt()
                );

        return new SharedContentResponse(
                "conversation",
                link.getShareToken(),
                link.getCreatedAt(),
                null,
                null,
                conversationInfo,
                messages
        );
    }

    private SharedContentResponse getSharedMessage(
            SharedLink link) {

        Message message = messageRepository
                .findById(link.getResourceId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Shared message not found."
                        ));

        Conversation conversation = message.getConversation();

        if (conversation.isDeleted()) {
            throw new ResourceNotFoundException(
                    "Shared conversation not found."
            );
        }

        SharedMessage sharedMessage =
                mapToSharedMessage(message);

        return new SharedContentResponse(
                "message",
                link.getShareToken(),
                link.getCreatedAt(),
                conversation.getTitle(),
                sharedMessage,
                null,
                null
        );
    }

    private SharedMessage mapToSharedMessage(Message message) {

        return new SharedMessage(
                message.getId(),
                message.getConversation().getId(),
                message.getRole().name().toLowerCase(Locale.ROOT),
                message.getContent(),
                "complete",
                message.getCreatedAt(),
                message.getModel(),
                message.getProvider()
        );
    }

    public void revokeShare(Long shareId, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found."));

        SharedLink link = sharedLinkRepository
                .findByIdAndCreatedBy(shareId, user)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Share link not found."
                        ));

        link.setActive(false);

        sharedLinkRepository.save(link);
    }

    private void validateResourceOwnership(
            ShareRequest.ResourceType resourceType,
            Long resourceId,
            User user) {

        if (resourceType ==
                ShareRequest.ResourceType.CONVERSATION) {

            conversationRepository
                    .findByIdAndUserAndDeletedFalse(
                            resourceId,
                            user
                    )
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Conversation not found."
                            ));

        } else if (resourceType ==
                ShareRequest.ResourceType.MESSAGE) {

            Message message = messageRepository
                    .findById(resourceId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Message not found."
                            ));

            if (!message.getConversation()
                    .getUser()
                    .getId()
                    .equals(user.getId())) {

                throw new ResourceNotFoundException(
                        "Message not found."
                );
            }
        }
    }

    private ShareResponse mapToResponse(SharedLink link) {

        ShareRequest.ResourceType resourceType =
                ShareRequest.ResourceType.valueOf(
                        link.getResourceType().name()
                );

        return new ShareResponse(
                link.getId(),
                link.getShareToken(),
                frontendUrl + "/share/" + link.getShareToken(),
                resourceType,
                link.getResourceId(),
                link.getCreatedAt(),
                link.getExpiresAt(),
                link.isActive()
        );
    }
}
