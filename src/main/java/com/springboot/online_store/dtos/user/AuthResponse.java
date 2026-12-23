package com.springboot.online_store.dtos.user;

import jakarta.validation.constraints.NotBlank;

public record AuthResponse(
        @NotBlank
        String accessToken,
        @NotBlank
        String refreshToken
) {

}
