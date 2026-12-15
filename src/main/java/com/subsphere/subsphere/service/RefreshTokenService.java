package com.subsphere.subsphere.service;


import com.subsphere.subsphere.dto.LoginResponse;
import com.subsphere.subsphere.entity.RefreshToken;
import com.subsphere.subsphere.entity.User;
import com.subsphere.subsphere.exception.InvalidRefreshTokenException;
import com.subsphere.subsphere.repository.RefreshTokenRepository;
import com.subsphere.subsphere.security.JwtService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class RefreshTokenService {

    private final JwtService jwtService;
    private final SecureRandom secureRandom = new SecureRandom();
    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            JwtService jwtService) {

        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
    }
    private String generateRawToken() {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

    }

    private String hashToken(String token) {
        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hashBytes =
                    digest.digest(token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "SHA-256 algorithm unavailable", e);
        }
    }

    @Transactional
    public String createRefreshToken(User user) {

        String rawToken = generateRawToken();
        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setTokenHash(tokenHash);
        refreshToken.setUser(user);

        refreshToken.setExpiryDate(
                Instant.now().plus(7, ChronoUnit.DAYS)
        );

        refreshToken.setRevoked(false);

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }
    private RefreshToken validateRefreshToken(String rawToken) {

        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new InvalidRefreshTokenException(
                                "Invalid refresh token"));

        if (refreshToken.isRevoked()) {
            throw new InvalidRefreshTokenException(
                    "Invalid refresh token");
        }

        if (!Instant.now().isBefore(refreshToken.getExpiryDate())) {
            throw new InvalidRefreshTokenException(
                    "Invalid refresh token");
        }

        if (!refreshToken.getUser().isActive()) {
            throw new InvalidRefreshTokenException(
                    "Invalid refresh token");
        }

        return refreshToken;
    }

    @Transactional
    public LoginResponse rotateRefreshToken(String rawToken) {

        RefreshToken oldToken = validateRefreshToken(rawToken);
        User user = oldToken.getUser();
        oldToken.setRevoked(true);
        String accessToken = jwtService.generateToken(user.getEmail());
        String refreshToken = createRefreshToken(user);
        return new LoginResponse(accessToken, refreshToken, "Bearer");
    }

    @Transactional
    public void revokeRefreshToken(String rawToken) {

        String tokenHash = hashToken(rawToken);

        refreshTokenRepository.findByTokenHash(tokenHash)
                .ifPresent(token -> token.setRevoked(true));
    }
}
