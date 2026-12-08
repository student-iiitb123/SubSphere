package com.subsphere.subsphere.service;

import com.subsphere.subsphere.dto.LoginRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class AuthService {


    private final AuthenticationManager authenticationManager;

    public AuthService(AuthenticationManager manager){
        this.authenticationManager = manager;
    }


    public void login(LoginRequest request) {
        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);
        String password = request.getPassword();
        UsernamePasswordAuthenticationToken token =
                new UsernamePasswordAuthenticationToken(email, password);
        Authentication authentication =
                authenticationManager.authenticate(token);
    }

}
