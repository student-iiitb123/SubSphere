package com.subsphere.subsphere.service;

import com.subsphere.subsphere.dto.LoginRequest;
import com.subsphere.subsphere.dto.LoginResponse;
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
    public AuthService(AuthenticationManager manager,JwtService jwtService){
        this.authenticationManager = manager;
        this.jwtService = jwtService;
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
        String AuthenticatedEmail  =authentication.getName();
        String j =jwtService.generateToken(AuthenticatedEmail);

         return new LoginResponse(j,"Bearer");


    }

}
