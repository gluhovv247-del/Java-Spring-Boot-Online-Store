package com.springboot.online_store.dtos.user;

import com.springboot.online_store.enums.UserRole;

public record ChangeRoleDto(UserRole role) {
}
