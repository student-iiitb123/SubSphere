package com.subsphere.subsphere.security;

import com.subsphere.subsphere.dto.UserResponse;
import com.zaxxer.hikari.util.Credentials;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {


    private final JwtService jwtService;

    private final CustomUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, CustomUserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {

        String path = request.getServletPath();

        return "POST".equals(request.getMethod()) &&
                ("/api/auth/login".equals(path)
                        || "/api/auth/refresh".equals(path)
                        || "/api/auth/logout".equals(path)
                        || "/api/users/register".equals(path));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        String jwt= authHeader.substring(7);
       String username;
       try{
           username = jwtService.extractUsername(jwt);

       }catch(JwtException | IllegalArgumentException illegalArgumentException){
          response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
           return;

        }

        if (username !=null && SecurityContextHolder.getContext().getAuthentication() == null){
            UserDetails user;
            try{user = userDetailsService.loadUserByUsername(username);
            } catch (UsernameNotFoundException e) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            if(username == null || username.isBlank()){
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }


            if(jwtService.isTokenValid(jwt,user)){
                UsernamePasswordAuthenticationToken authToken= new UsernamePasswordAuthenticationToken(user,null,user.getAuthorities());
                SecurityContext context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(authToken);
                SecurityContextHolder.setContext(context);

            }else {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }


        }


        filterChain.doFilter(request,response);
    }


}


