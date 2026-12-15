package com.springboot.online_store.dtos.user;

import com.springboot.online_store.enums.UserStatus;

import java.time.LocalDateTime;

public record ChangeStatusDto(UserStatus status, LocalDateTime suspendUntil) {
}
