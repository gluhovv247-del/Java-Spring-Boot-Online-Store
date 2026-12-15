package com.springboot.online_store.controllers;

import com.springboot.online_store.dtos.user.ChangePasswordDto;
import com.springboot.online_store.dtos.user.UserInfo;
import com.springboot.online_store.dtos.user.UserUpdateDto;
import com.springboot.online_store.security.SecurityHelper;
import com.springboot.online_store.services.UserService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {
    private final UserService userService;
    private final SecurityHelper securityHelper;

    public UserController(UserService userService, SecurityHelper securityHelper) {
        this.userService = userService;
        this.securityHelper = securityHelper;
    }

    @PutMapping
    public ResponseEntity<UserInfo> updateUser(@RequestBody @Valid UserUpdateDto dto){
        log.info("update user data");
        String currentUsername = securityHelper.getCurrentName();
        return ResponseEntity.status(HttpStatus.OK)
                .body(userService.updateUser(currentUsername, dto));
    }

    @PutMapping("/password")
    public void updateUserPassword(@RequestBody @Valid ChangePasswordDto dto){
        log.info("update user password");
        String currentUsername = securityHelper.getCurrentName();
        userService.changePassword(currentUsername, dto);
    }
}
