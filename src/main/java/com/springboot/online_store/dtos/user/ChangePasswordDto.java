package com.springboot.online_store.dtos.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordDto(
        @NotBlank
        String currentPassword,
        @NotBlank
        @Size(min=8, max=64)
        String newPassword
) {
}
