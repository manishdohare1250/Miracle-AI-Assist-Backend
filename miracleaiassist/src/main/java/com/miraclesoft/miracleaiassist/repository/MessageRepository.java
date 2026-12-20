
package com.miraclesoft.miracleaiassist.repository;

import com.miraclesoft.miracleaiassist.entity.Conversation;
import com.miraclesoft.miracleaiassist.entity.Message;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MessageRepository
        extends JpaRepository<Message, Long> {

    List<Message> findByConversationOrderByCreatedAtAsc(
            Conversation conversation);

    List<Message> findByConversationIdOrderByCreatedAtAsc(
            Long conversationId);

    Optional<Message> findByIdAndConversation(
            Long id,
            Conversation conversation);

    long countByConversation(Conversation conversation);

    void deleteAllByConversationId(Long conversationId);
}
