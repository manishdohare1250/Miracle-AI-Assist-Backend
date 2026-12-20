
package com.miraclesoft.miracleaiassist.repository;

import com.miraclesoft.miracleaiassist.entity.Conversation;
import com.miraclesoft.miracleaiassist.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository
        extends JpaRepository<Conversation, Long> {

    List<Conversation> findByUserAndDeletedFalseOrderByUpdatedAtDesc(
            User user);

    Optional<Conversation> findByIdAndUserAndDeletedFalse(
            Long id,
            User user);

    boolean existsByIdAndUserAndDeletedFalse(
            Long id,
            User user);
}
