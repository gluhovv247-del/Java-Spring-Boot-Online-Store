package com.springboot.online_store.services;

import com.springboot.online_store.dtos.user.*;
import com.springboot.online_store.entities.Cart;
import com.springboot.online_store.entities.RefreshToken;
import com.springboot.online_store.entities.User;
import com.springboot.online_store.enums.UserRole;
import com.springboot.online_store.enums.UserStatus;
import com.springboot.online_store.exceptions.custom.AccountBannedException;
import com.springboot.online_store.exceptions.custom.AccountSuspendedException;
import com.springboot.online_store.exceptions.custom.RefreshTokenException;
import com.springboot.online_store.exceptions.custom.UserAlreadyExistsException;
import com.springboot.online_store.mappers.UserMapper;
import com.springboot.online_store.repositories.CartRepository;
import com.springboot.online_store.repositories.UserRepository;
import com.springboot.online_store.security.JwtUtil;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.security.auth.login.AccountLockedException;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final CartRepository cartRepository;
    private final UserMapper mapper;
    private final RefreshTokenService refreshTokenService;

    public AuthResponse registerUser(UserCreateDto userDto){
        log.debug("Register user with email {}", userDto.email());
        if(userRepository.existsByEmail(userDto.email())){
            log.debug("User with this Email {} already exists", userDto.email());
            throw new UserAlreadyExistsException(userDto.email());
        }

        String encodedPassword = passwordEncoder.encode(userDto.password());

        User user = new User(
                userDto.firstName(),
                userDto.lastName(),
                userDto.email(),
                encodedPassword,
                userDto.phoneNumber(),
                userDto.birthDate(),
                UserRole.CUSTOMER,
                UserStatus.ACTIVE,
                null
                );
        Cart cart = new Cart(user);

        userRepository.save(user);
        cartRepository.save(cart);

        var accessToken = jwtUtil.generateToken(user);
        var refreshToken = refreshTokenService.create(user);

        log.debug("user with email {} successfully registered", userDto.email());

        return new AuthResponse(
                accessToken,
                refreshToken
        );
    }

    @Transactional
    public AuthResponse login(UserLogin userDto){
        log.debug("Login user with email {}", userDto.email());

        var user = userRepository.findByEmailWithCart(userDto.email())
                .orElseThrow(EntityNotFoundException::new);

        checkStatus(user);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        userDto.email(),
                        userDto.password()
                )
        );

        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();

        assert userDetails != null;

        var accessToken = jwtUtil.generateToken(user);
        var refreshToken = refreshTokenService.create(user);

        log.debug("user with email {} successfully login", userDto.email());

        return new AuthResponse(
                accessToken,
                refreshToken
        );
    }

    public void logout(String refreshToken){
        refreshTokenService.revoke(refreshToken);
        log.debug("user successfully logout");
    }

    @Transactional
    public AuthResponse refresh(String refreshToken){
        log.debug("refreshing tokens");
        var token = refreshTokenService.getTokenByString(refreshToken);

        refreshTokenService.verify(token);

        var user = token.getUser();

        refreshTokenService.revoke(refreshToken);

        var accessToken = jwtUtil.generateToken(user);
        var newRefreshToken = refreshTokenService.create(user);

        log.debug("tokens successfully refreshed for user with email {}", user.getEmail());

        return new AuthResponse(
                accessToken,
                newRefreshToken
        );
    }

    @Transactional
    public UserInfo changeRole(Long id, ChangeRoleDto dto) {
        log.debug("Changing user role with id {} to role {}",  id, dto.role());

        var user = userRepository.findById(id)
                .orElseThrow(EntityNotFoundException::new);

        user.setRole(dto.role());

        log.debug("role successfully changed to {}", user.getRole());

        return mapper.toUserInfo(user);
    }

    @Transactional
    public UserInfo changeStatus(Long id, ChangeStatusDto dto) {
        log.debug("Changing user status with id {} to role {}",  id, dto.status());

        var user = userRepository.findById(id)
                .orElseThrow(EntityNotFoundException::new);

        user.setStatus(dto.status());

        if(dto.status() == UserStatus.SUSPENDED){
            log.debug("Changing user suspend_until time to {}",  dto.suspendUntil());
            user.setSuspendUntil(dto.suspendUntil());
        }

        log.debug("role status changed to {}", user.getStatus());

        return mapper.toUserInfo(user);
    }

    @Transactional
    public UserInfo updateUser(String email, UserUpdateDto dto) {
        log.debug("Updating user with email {}", email);

        var user = userRepository.findByEmail(email)
                .orElseThrow(EntityNotFoundException::new);

        user.setFirstName(dto.firstName());
        user.setLastName(dto.lastName());
        user.setEmail(dto.email());
        user.setPhoneNumber(dto.phoneNumber());
        user.setBirthDate(dto.birthDate());

        return mapper.toUserInfo(user);
    }

    @Transactional
    public void changePassword(String email, ChangePasswordDto dto) {
        log.debug("Updating user password with email {}", email);

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        dto.currentPassword()
                )
        );

        String encodedPassword = passwordEncoder.encode(dto.newPassword());

        var user = userRepository.findByEmail(email)
                .orElseThrow(EntityNotFoundException::new);

        user.setPassword(encodedPassword);

        log.debug("user password successfully updated");
    }

    private void checkStatus(User user){
        if(user.getStatus() == UserStatus.ACTIVE){
            return;
        }
        if (user.getSuspendUntil() != null && user.getSuspendUntil().isBefore(LocalDateTime.now())){
            user.setStatus(UserStatus.ACTIVE);
            user.setSuspendUntil(null);
            log.debug("status changed to active");
        }
        else if(user.getStatus() == UserStatus.SUSPENDED){
            log.debug("account suspended until {}", user.getSuspendUntil());
            throw new AccountSuspendedException("your account suspended until " +
                    user.getSuspendUntil());
        }
        else if(user.getStatus() == UserStatus.BANNED){
            log.debug("The account has been banned indefinitely");
            throw new AccountBannedException("The account has been banned indefinitely");

        }
    }
}
