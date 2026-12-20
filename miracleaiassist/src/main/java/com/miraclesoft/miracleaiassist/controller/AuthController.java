package com.miraclesoft.miracleaiassist.controller;

import com.miraclesoft.miracleaiassist.dto.request.LoginRequest;
import com.miraclesoft.miracleaiassist.dto.request.RegisterRequest;
import com.miraclesoft.miracleaiassist.dto.response.AuthResponse;
import com.miraclesoft.miracleaiassist.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/register")
	public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {

		return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
	}

	@PostMapping("/login")
	public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {

		return ResponseEntity.ok(authService.login(request));
	}
}