package com.springboot.online_store.services;

import com.springboot.online_store.entities.RefreshToken;
import com.springboot.online_store.entities.User;
import com.springboot.online_store.exceptions.custom.RefreshTokenException;
import com.springboot.online_store.repositories.RefreshTokenRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refresh.expiration}")
    private long refreshExpiration;

    public String create(User user){
        log.debug("Called method 'createToken' in RefreshTokenService");
        refreshTokenRepository.deleteAllByUser(user);

        String token = UUID.randomUUID().toString();
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(hashToken(token));
        refreshToken.setExpiresAt(Instant.now().plusMillis(refreshExpiration));

        log.debug("refresh token created fo user with id {}", user.getId());

        refreshTokenRepository.save(refreshToken);
        return token;
    }

    public void verify(RefreshToken token){
        log.debug("Called method 'verify' in RefreshTokenService");

        if(token.isExpired() || token.isRevoked()){
            refreshTokenRepository.delete(token);
            throw new RefreshTokenException("Refresh token expired. Please login again.");
        }
        log.debug("Refresh token successfully verified");
    }

    public void revoke(String stringToken){
        log.debug("Called method 'revoke' in RefreshTokenService");

        RefreshToken token = refreshTokenRepository.findByToken(hashToken(stringToken))
                .orElseThrow(() -> new EntityNotFoundException("Refresh token not found"));

        token.setRevoked(true);
        refreshTokenRepository.save(token);

        log.debug("Refresh token successfully revoked");
    }

    public RefreshToken getTokenByString(String stringToken) {
        return refreshTokenRepository.findByToken(hashToken(stringToken)).orElseThrow(() ->
                new RefreshTokenException("Refresh token not found"));
    }

    private String hashToken(String token){
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);
        }
        catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }


}
