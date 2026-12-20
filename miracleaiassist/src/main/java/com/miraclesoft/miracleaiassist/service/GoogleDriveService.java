
package com.miraclesoft.miracleaiassist.service;

import com.miraclesoft.miracleaiassist.entity.GoogleDriveConnection;
import com.miraclesoft.miracleaiassist.entity.User;
import com.miraclesoft.miracleaiassist.exception.ResourceNotFoundException;
import com.miraclesoft.miracleaiassist.repository.GoogleDriveConnectionRepository;
import com.miraclesoft.miracleaiassist.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class GoogleDriveService {

    private final GoogleDriveConnectionRepository connectionRepository;
    private final UserRepository userRepository;

    public GoogleDriveService(
            GoogleDriveConnectionRepository connectionRepository,
            UserRepository userRepository) {
        this.connectionRepository = connectionRepository;
        this.userRepository = userRepository;
    }

    public GoogleDriveConnection saveConnection(
            String email,
            String googleAccountId,
            String accessToken,
            String refreshToken,
            LocalDateTime tokenExpiry,
            String scopes) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found."));

        GoogleDriveConnection connection =
                connectionRepository.findByUserId(user.getId())
                        .orElseGet(GoogleDriveConnection::new);

        connection.setUser(user);
        connection.setGoogleAccountId(googleAccountId);
        connection.setAccessToken(accessToken);
        connection.setRefreshToken(refreshToken);
        connection.setTokenExpiry(tokenExpiry);
        connection.setScopes(scopes);

        return connectionRepository.save(connection);
    }

    @Transactional(readOnly = true)
    public GoogleDriveConnection getConnection(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found."));

        return connectionRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Google Drive is not connected."));
    }

    public void disconnect(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found."));

        connectionRepository.deleteByUserId(user.getId());
    }

    @Transactional(readOnly = true)
    public boolean isConnected(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found."));

        return connectionRepository.existsByUserId(user.getId());
    }
}