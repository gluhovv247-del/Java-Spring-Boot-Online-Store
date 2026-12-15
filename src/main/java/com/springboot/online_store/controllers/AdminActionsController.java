package com.springboot.online_store.controllers;

import com.springboot.online_store.dtos.user.ChangeRoleDto;
import com.springboot.online_store.dtos.user.ChangeStatusDto;
import com.springboot.online_store.dtos.user.UserInfo;
import com.springboot.online_store.services.UserService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/admin")
public class AdminActionsController {
    private final UserService userService;

    public AdminActionsController(UserService userService) {
        this.userService = userService;
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @PutMapping("/{id}/role")
    public ResponseEntity<UserInfo> changeUserRole(
            @PathVariable Long id,
            @RequestBody @Valid ChangeRoleDto role
    ) {
        log.info("change user role");
        return ResponseEntity.status(HttpStatus.OK).body(
                userService.changeRole(id, role)
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN')")
    @PutMapping("/{id}/status")
    public ResponseEntity<UserInfo> changeUserStatus(
            @PathVariable Long id,
            @RequestBody @Valid ChangeStatusDto status
    ) {
        log.info("change user status");
        return ResponseEntity.status(HttpStatus.OK).body(
                userService.changeStatus(id, status)
        );
    }
}
