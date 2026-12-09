package com.subsphere.subsphere.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.JwkParserBuilder;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;

import java.util.Date;

import static io.jsonwebtoken.security.Keys.hmacShaKeyFor;

@Service
public class JwtService {
    @Value("${jwt.secret}")
    private String secretKey;
    @Value("${jwt.expiration}")
    private long expiration;


    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return  Keys.hmacShaKeyFor(keyBytes);
    }


    public String generateToken(String email) {

        JwtBuilder builder = Jwts.builder();
        builder.subject(email);
        builder.issuedAt(new Date(System.currentTimeMillis()));
        builder.expiration(new Date(System.currentTimeMillis()+expiration));
        builder.signWith(getSigningKey());
        return  builder.compact();

    }

    public String extractUsername(String token) {
        JwtParserBuilder jwtParserBuilder = Jwts.parser();

     jwtParserBuilder.verifyWith(getSigningKey());
     JwtParser p = jwtParserBuilder.build();
     Jws<Claims> signedClaims = p.parseSignedClaims(token);
     Claims claims = signedClaims.getPayload();
     return claims.getSubject();


    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            String username = extractUsername(token);
            // Compare username with userDetails.getUsername()
             if(userDetails.getUsername().equals(username) && userDetails.isEnabled()){
              return true;
             }
             return false;

        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

}
