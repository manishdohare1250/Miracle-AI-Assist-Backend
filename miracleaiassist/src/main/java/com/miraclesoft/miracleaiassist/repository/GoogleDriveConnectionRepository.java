
package com.miraclesoft.miracleaiassist.repository;

import com.miraclesoft.miracleaiassist.entity.GoogleDriveConnection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GoogleDriveConnectionRepository
        extends JpaRepository<GoogleDriveConnection, Long> {

    Optional<GoogleDriveConnection> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    void deleteByUserId(Long userId);
}
