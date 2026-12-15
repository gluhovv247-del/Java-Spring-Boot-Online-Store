package com.springboot.online_store.services;

import com.springboot.online_store.entities.User;
import com.springboot.online_store.enums.UserRole;
import com.springboot.online_store.enums.UserStatus;
import com.springboot.online_store.repositories.UserRepository;
import com.springboot.online_store.security.CustomUserDetails;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByEmailWithCart(username).orElseThrow(()
                -> new UsernameNotFoundException("User not found with email: " + username));

        return new CustomUserDetails(
                user
        );
    }
}
