package com.subsphere.subsphere.service;

import com.subsphere.subsphere.dto.LoginRequest;
import com.subsphere.subsphere.dto.LoginResponse;
import com.subsphere.subsphere.entity.User;
import com.subsphere.subsphere.exception.UserNotFoundException;
import com.subsphere.subsphere.repository.UserRepository;
import com.subsphere.subsphere.security.CustomUserDetails;
import com.subsphere.subsphere.security.JwtService;
import io.jsonwebtoken.Jwt;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthService {


    private final AuthenticationManager authenticationManager;
     private final JwtService jwtService;
    private final UserRepository userRepository;
    private final RefreshTokenService refreshTokenService;
    public AuthService(AuthenticationManager manager,JwtService jwtService,UserRepository userRepository,RefreshTokenService refreshTokenService){
        this.authenticationManager = manager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.userRepository = userRepository;
    }


    public LoginResponse login(LoginRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        String password = request.getPassword();

        UsernamePasswordAuthenticationToken token =
                new UsernamePasswordAuthenticationToken(email, password);

        Authentication authentication =
                authenticationManager.authenticate(token);

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() ->
                        new UserNotFoundException("User not found"));

        String accessToken =
                jwtService.generateToken(authentication.getName());

        String refreshToken =
                refreshTokenService.createRefreshToken(user);

        return new LoginResponse(accessToken, refreshToken, "Bearer");
    }

}
