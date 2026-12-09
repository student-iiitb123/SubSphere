package com.subsphere.subsphere.controller.AuthController;

import com.subsphere.subsphere.dto.LoginRequest;
import com.subsphere.subsphere.dto.LoginResponse;
import com.subsphere.subsphere.entity.User;
import com.subsphere.subsphere.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest loginRequest) {

        System.out.println("Controller reached");

        LoginResponse response =authService.login(loginRequest);

        System.out.println("Authentication successful");

        return ResponseEntity.ok(response);
    }
}
