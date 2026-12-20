
package com.miraclesoft.miracleaiassist.repository;

import com.miraclesoft.miracleaiassist.entity.SharedLink;
import com.miraclesoft.miracleaiassist.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SharedLinkRepository
        extends JpaRepository<SharedLink, Long> {

    Optional<SharedLink> findByShareTokenAndActiveTrue(
            String shareToken);

    Optional<SharedLink> findByIdAndCreatedBy(
            Long id,
            User createdBy);

    List<SharedLink> findByCreatedByOrderByCreatedAtDesc(
            User createdBy);

    List<SharedLink> findByResourceTypeAndResourceId(
            SharedLink.ResourceType resourceType,
            Long resourceId);
}
