package com.subsphere.subsphere.service;

import com.subsphere.subsphere.dto.LoginResponse;
import com.subsphere.subsphere.entity.RefreshToken;
import com.subsphere.subsphere.entity.TokenFamily;
import com.subsphere.subsphere.entity.User;
import com.subsphere.subsphere.exception.InvalidRefreshTokenException;
import com.subsphere.subsphere.repository.RefreshTokenRepository;
import com.subsphere.subsphere.repository.TokenFamilyRepository;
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
import java.util.Optional;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private final JwtService jwtService;
    private final SecureRandom secureRandom = new SecureRandom();
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenFamilyRepository tokenFamilyRepository;
    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            JwtService jwtService,
            TokenFamilyRepository tokenFamilyRepository) {

        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
        this.tokenFamilyRepository = tokenFamilyRepository;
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
                    digest.digest(
                            token.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "SHA-256 algorithm unavailable", e);
        }
    }

    @Transactional
    public String createRefreshToken(User user) {

        String familyId = UUID.randomUUID().toString();

        TokenFamily family = new TokenFamily();

        family.setId(familyId);
        family.setRevoked(false);

        tokenFamilyRepository.save(family);

        return createRefreshToken(user, familyId);
    }

    private String createRefreshToken(User user, String familyId) {

        String rawToken = generateRawToken();
        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setTokenHash(tokenHash);
        refreshToken.setUser(user);
        refreshToken.setFamilyId(familyId);

        refreshToken.setExpiryDate(
                Instant.now().plus(7, ChronoUnit.DAYS)
        );

        refreshToken.setRevoked(false);

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    private RefreshToken validateRefreshToken(
            String tokenHash, TokenFamily family) {

        RefreshToken token = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new InvalidRefreshTokenException(
                                "Invalid refresh token"));

        if (token.isRotated()) {

            family.setRevoked(true);

            throw new InvalidRefreshTokenException(
                    "Invalid refresh token");
        }

        if (token.isRevoked()) {
            throw new InvalidRefreshTokenException(
                    "Invalid refresh token");
        }

        if (!Instant.now().isBefore(token.getExpiryDate())) {
            throw new InvalidRefreshTokenException(
                    "Invalid refresh token");
        }

        if (!token.getUser().isActive()) {
            throw new InvalidRefreshTokenException(
                    "Invalid refresh token");
        }

        return token;
    }

    @Transactional(
            noRollbackFor = InvalidRefreshTokenException.class
    )
    public LoginResponse rotateRefreshToken(String rawToken) {

        String tokenHash = hashToken(rawToken);

        TokenFamily family = lockTokenFamily(tokenHash);

        if (family.isRevoked()) {
            throw new InvalidRefreshTokenException(
                    "Invalid refresh token");
        }

        RefreshToken oldToken =
                validateRefreshToken(tokenHash, family);

        User user = oldToken.getUser();

        oldToken.setRevoked(true);
        oldToken.setRotated(true);

        String accessToken =
                jwtService.generateToken(user.getEmail());

        String refreshToken =
                createRefreshToken(user, family.getId());

        return new LoginResponse(
                accessToken, refreshToken, "Bearer");
    }

    @Transactional
    public void revokeRefreshToken(String rawToken) {

        String tokenHash = hashToken(rawToken);

        Optional<String> familyId = refreshTokenRepository
                .findFamilyIdByTokenHash(tokenHash);

        if (familyId.isEmpty()) {
            return;
        }

        Optional<TokenFamily> family = tokenFamilyRepository
                .findByIdForUpdate(familyId.get());

        if (family.isEmpty()) {
            return;
        }

        family.get().setRevoked(true);

        refreshTokenRepository.findByTokenHash(tokenHash)
                .ifPresent(token -> token.setRevoked(true));
    }

    private TokenFamily lockTokenFamily(String tokenHash) {

        String familyId = refreshTokenRepository
                .findFamilyIdByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new InvalidRefreshTokenException(
                                "Invalid refresh token"));

        return tokenFamilyRepository
                .findByIdForUpdate(familyId)
                .orElseThrow(() ->
                        new InvalidRefreshTokenException(
                                "Invalid refresh token"));
    }
}