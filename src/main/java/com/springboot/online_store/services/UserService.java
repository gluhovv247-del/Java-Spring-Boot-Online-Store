package com.springboot.online_store.services;

import com.springboot.online_store.dtos.user.*;
import com.springboot.online_store.entities.Cart;
import com.springboot.online_store.entities.User;
import com.springboot.online_store.enums.UserRole;
import com.springboot.online_store.enums.UserStatus;
import com.springboot.online_store.exceptions.custom.AccountSuspendedException;
import com.springboot.online_store.exceptions.custom.UserAlreadyExistsException;
import com.springboot.online_store.mappers.UserMapper;
import com.springboot.online_store.repositories.CartRepository;
import com.springboot.online_store.repositories.UserRepository;
import com.springboot.online_store.security.JwtUtil;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final CartRepository cartRepository;
    private final UserMapper mapper;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil, AuthenticationManager authenticationManager, CartRepository cartRepository, UserMapper mapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
        this.cartRepository = cartRepository;
        this.mapper = mapper;
    }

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

        log.debug("user with email {} successfully registered", userDto.email());

        return new AuthResponse(jwtUtil.generateToken(user));
    }

    @Transactional
    public AuthResponse login(UserLogin userDto){
        log.debug("Login user with email {}", userDto.email());

        var user = userRepository.findByEmailWithCart(userDto.email())
                .orElseThrow(EntityNotFoundException::new);

        if(user.getSuspendUntil() != null && user.getSuspendUntil().isBefore(LocalDateTime.now())){
            user.setStatus(UserStatus.ACTIVE);
            user.setSuspendUntil(null);
            log.debug("status changed to active");
        }
        else{
            log.debug("account suspended until {}", user.getSuspendUntil());
            throw new AccountSuspendedException("your account suspended until " +
                    user.getSuspendUntil());
        }

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        userDto.email(),
                        userDto.password()
                )
        );

        UserDetails userDetails =
                (UserDetails) authentication.getPrincipal();

        assert userDetails != null;

        log.debug("user with email {} successfully login", userDto.email());

        return new AuthResponse(
                jwtUtil.generateToken(userDetails)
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
}
