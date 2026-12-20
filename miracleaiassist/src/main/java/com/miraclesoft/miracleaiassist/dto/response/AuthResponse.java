package com.miraclesoft.miracleaiassist.dto.response;

public record AuthResponse(

		String accessToken,

		String refreshToken,

		String tokenType,

		Long userId,

		String name,

		String email,

		String profileImage

) {
}