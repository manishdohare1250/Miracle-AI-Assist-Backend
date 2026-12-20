
package com.miraclesoft.miracleaiassist.config;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	/*
	 * JWT Decoder Uses the same HS256 secret as JwtService.
	 */
	@Bean
	public JwtDecoder jwtDecoder(@Value("${app.jwt.secret}") String secret) {

		if (secret == null || secret.isBlank()) {
			throw new IllegalArgumentException("JWT secret must not be empty.");
		}

		byte[] keyBytes = secret.getBytes(java.nio.charset.StandardCharsets.UTF_8);

		if (keyBytes.length < 32) {
			throw new IllegalArgumentException("JWT secret must contain at least 32 bytes.");
		}

		SecretKey secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");

		return NimbusJwtDecoder.withSecretKey(secretKey).macAlgorithm(MacAlgorithm.HS256).build();
	}

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

		http
				// CORS configuration
				.cors(Customizer.withDefaults())

				// Disable CSRF for REST API usage
				.csrf(csrf -> csrf.disable())

				// Keep sessions available for Google OAuth2 login
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))

				// Authorization rules
				.authorizeHttpRequests(auth -> auth

						// Allow CORS preflight requests
						.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

						// Public authentication and OAuth2 endpoints
						.requestMatchers("/api/auth/**", "/oauth2/**", "/login/**", "/actuator/health",
								"/api/shares/public/**")
						.permitAll()

						// Public model listing
						.requestMatchers(HttpMethod.GET, "/api/models", "/api/models/**").permitAll()

						// All remaining endpoints require authentication
						.anyRequest().authenticated())

				// JWT Bearer token authentication for REST APIs
				.oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))

				// Google OAuth2 login remains enabled
				.oauth2Login(Customizer.withDefaults())

				// Return HTTP 401 instead of redirecting API requests
				// to Google's login page
				.exceptionHandling(exception -> exception.defaultAuthenticationEntryPointFor(
						new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
						request -> request.getRequestURI().startsWith("/api/")));

		return http.build();
	}
}
