
package com.miraclesoft.miracleaiassist.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.miraclesoft.miracleaiassist.dto.request.LoginRequest;
import com.miraclesoft.miracleaiassist.dto.request.RegisterRequest;
import com.miraclesoft.miracleaiassist.dto.response.AuthResponse;
import com.miraclesoft.miracleaiassist.entity.User;
import com.miraclesoft.miracleaiassist.exception.UnauthorizedException;
import com.miraclesoft.miracleaiassist.repository.UserRepository;
import com.miraclesoft.miracleaiassist.security.JwtService;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException(
                    "An account with this email already exists.");
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setEnabled(true);
        user.setAuthProvider(User.AuthProvider.LOCAL);

        User savedUser = userRepository.save(user);

        return createAuthResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() ->
                        new UnauthorizedException("Invalid email or password."));

        if (user.getPassword() == null ||
                !passwordEncoder.matches(
                        request.password(), user.getPassword())) {
            throw new UnauthorizedException("Invalid email or password.");
        }

        if (!user.isEnabled()) {
            throw new UnauthorizedException("Your account is disabled.");
        }

        return createAuthResponse(user);
    }

    public AuthResponse processGoogleUser(
            String googleId,
            String email,
            String name,
            String profileImage) {

        User user = userRepository.findByGoogleId(googleId)
                .orElseGet(() -> userRepository.findByEmail(email)
                        .orElseGet(User::new));

        user.setGoogleId(googleId);
        user.setEmail(email);
        user.setName(name);
        user.setProfileImage(profileImage);
        user.setEnabled(true);
        user.setAuthProvider(User.AuthProvider.GOOGLE);

        return createAuthResponse(userRepository.save(user));
    }

    private AuthResponse createAuthResponse(User user) {

        String accessToken = jwtService.generateAccessToken(user.getEmail());

        return new AuthResponse(
                accessToken,
                null,
                "Bearer",
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getProfileImage()
        );
    }
}
