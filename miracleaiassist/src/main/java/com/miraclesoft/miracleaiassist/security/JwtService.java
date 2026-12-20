package com.miraclesoft.miracleaiassist.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Service;

import com.nimbusds.jose.jwk.source.ImmutableSecret;

@Service
public class JwtService {

	private final JwtEncoder jwtEncoder;
	private final JwtDecoder jwtDecoder;
	private final long expiration;
	private final String issuer;

	public JwtService(@Value("${app.jwt.secret}") String secret,
			@Value("${app.jwt.access-token-expiration}") long expiration, @Value("${app.jwt.issuer}") String issuer) {

		if (secret == null || secret.isBlank()) {
			throw new IllegalArgumentException("JWT secret must not be empty.");
		}

		byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);

		if (keyBytes.length < 32) {
			throw new IllegalArgumentException("JWT secret must contain at least 32 bytes.");
		}

		if (expiration <= 0) {
			throw new IllegalArgumentException("JWT expiration must be greater than zero.");
		}

		if (issuer == null || issuer.isBlank()) {
			throw new IllegalArgumentException("JWT issuer must not be empty.");
		}

		SecretKey secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");

		this.jwtEncoder = new NimbusJwtEncoder(new ImmutableSecret<>(secretKey));

		this.jwtDecoder = NimbusJwtDecoder.withSecretKey(secretKey).macAlgorithm(MacAlgorithm.HS256).build();

		this.expiration = expiration;
		this.issuer = issuer;
	}

	public String generateAccessToken(String email) {

		Instant now = Instant.now();

		JwtClaimsSet claims = JwtClaimsSet.builder().issuer(issuer).subject(email).issuedAt(now)
				.expiresAt(now.plusMillis(expiration)).claim("type", "access").build();

		// Explicitly specify HS256 so the encoder selects
		// the correct symmetric signing key.
		JwsHeader jwsHeader = JwsHeader.with(MacAlgorithm.HS256).build();

		return jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, claims)).getTokenValue();
	}

	public String extractEmail(String token) {
		return jwtDecoder.decode(token).getSubject();
	}

	public boolean isTokenValid(String token, String email) {

		try {
			Jwt jwt = jwtDecoder.decode(token);

			return email.equals(jwt.getSubject()) && "access".equals(jwt.getClaimAsString("type"))
					&& issuer.equals(jwt.getIssuer().toString());

		} catch (Exception exception) {
			return false;
		}
	}

	public boolean isTokenValid(String token) {

		try {
			Jwt jwt = jwtDecoder.decode(token);

			return "access".equals(jwt.getClaimAsString("type")) && issuer.equals(jwt.getIssuer().toString());

		} catch (Exception exception) {
			return false;
		}
	}
}