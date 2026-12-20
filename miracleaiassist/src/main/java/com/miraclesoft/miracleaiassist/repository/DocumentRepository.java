
package com.miraclesoft.miracleaiassist.repository;

import com.miraclesoft.miracleaiassist.entity.Document;
import com.miraclesoft.miracleaiassist.entity.Conversation;
import com.miraclesoft.miracleaiassist.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByUser(User user);

    List<Document> findByConversationAndUser(
            Conversation conversation,
            User user);

    Optional<Document> findByIdAndUser(
            Long id,
            User user);

    Optional<Document> findByExternalFileIdAndUser(
            String externalFileId,
            User user);
}
