package com.springboot.online_store.controllers;

import com.springboot.online_store.dtos.user.*;
import com.springboot.online_store.services.UserService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthenticationController {
    private final UserService userService;

    public AuthenticationController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/signin")
    public ResponseEntity<AuthResponse> loginUser(@Valid @RequestBody UserLogin userLogin){
        log.info("login user");
        return ResponseEntity.status(HttpStatus.OK).body(
                userService.login(userLogin)
        );
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> registerUser(@Valid @RequestBody UserCreateDto createDto){
        log.info("register user");
        return ResponseEntity.status(HttpStatus.OK).body(
                userService.registerUser(createDto));
    }
}

