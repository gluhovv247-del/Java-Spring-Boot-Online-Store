package com.springboot.online_store.controllers;

import com.springboot.online_store.dtos.user.*;
import com.springboot.online_store.security.SecurityHelper;
import com.springboot.online_store.security.cookie.CookieManager;
import com.springboot.online_store.services.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthenticationController {
    private final UserService userService;
    private final CookieManager cookieManager;

    public AuthenticationController(UserService userService, CookieManager cookieManager) {
        this.userService = userService;
        this.cookieManager = cookieManager;
    }

    @PostMapping("/signin")
    public ResponseEntity<AuthResponse> loginUser(@Valid @RequestBody UserLogin userLogin,
                                                  HttpServletResponse response){
        log.info("login user");
        var tokens = userService.login(userLogin);
        cookieManager.setRefreshCookie(response, tokens.refreshToken());

        return ResponseEntity.status(HttpStatus.OK).body(
                tokens);
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthResponse> registerUser(@Valid @RequestBody UserCreateDto createDto,
                                                     HttpServletResponse response){
        log.info("register user");
        var tokens = userService.registerUser(createDto);
        cookieManager.setRefreshCookie(response, tokens.refreshToken());

        return ResponseEntity.status(HttpStatus.OK).body(
                tokens);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshTokens(@CookieValue("refreshToken") String refreshToken,
                                                      HttpServletResponse response){
        log.info("refresh user");

        AuthResponse tokens = userService.refresh(refreshToken);

        cookieManager.setRefreshCookie(response, tokens.refreshToken());

        return ResponseEntity.status(HttpStatus.OK).body(
                tokens);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logoutUser(@CookieValue("refreshToken") String refreshToken){
        log.info("logout user");
        userService.logout(refreshToken);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken csrfToken) {
        return csrfToken;
    }
}

