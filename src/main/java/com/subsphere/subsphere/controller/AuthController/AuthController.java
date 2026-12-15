package com.subsphere.subsphere.controller.AuthController;

import com.subsphere.subsphere.dto.LoginRequest;
import com.subsphere.subsphere.dto.LoginResponse;
import com.subsphere.subsphere.dto.RefreshTokenRequest;
import com.subsphere.subsphere.entity.User;
import com.subsphere.subsphere.service.AuthService;
import com.subsphere.subsphere.service.RefreshTokenService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final RefreshTokenService refreshTokenService;
    public AuthController(AuthService authService, RefreshTokenService refreshTokenService){
        this.authService = authService;
        this.refreshTokenService = refreshTokenService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest loginRequest) {

        System.out.println("Controller reached");

        LoginResponse response =authService.login(loginRequest);

        System.out.println("Authentication successful");

        return ResponseEntity.ok(response);
    }
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {

        String refreshToken = request.getRefreshToken();

        LoginResponse response =
                refreshTokenService.rotateRefreshToken(refreshToken);

        return ResponseEntity.ok(response);
    }
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody RefreshTokenRequest request) {

        refreshTokenService.revokeRefreshToken(
                request.getRefreshToken());

        return ResponseEntity.noContent().build();
    }
}
