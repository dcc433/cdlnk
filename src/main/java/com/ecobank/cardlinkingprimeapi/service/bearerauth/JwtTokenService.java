package com.ecobank.cardlinkingprimeapi.service.bearerauth;

import java.security.Key;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;


@Service
public class JwtTokenService {
    
    @Value("${bank.jwt.secret}")
    private String jwtSecret;
    
    @Value("${bank.jwt.expiration}") // 1 hour default
    private Long jwtExpiration;
    
    private Key getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    
    public String generateToken(String clientId, List<String> scopes) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + jwtExpiration);
        
        return Jwts.builder()
                .setSubject(clientId)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .claim("scopes", scopes)
                .claim("type", "client_credentials")
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }
    
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
    
    public Claims getClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    
    public String getClientIdFromToken(String token) {
        return getClaimsFromToken(token).getSubject();
    }
    
    @SuppressWarnings("unchecked")
    public List<String> getScopesFromToken(String token) {
        return (List<String>) getClaimsFromToken(token).get("scopes");
    }
}
