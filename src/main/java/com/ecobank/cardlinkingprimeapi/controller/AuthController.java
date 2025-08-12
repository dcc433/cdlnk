package com.ecobank.cardlinkingprimeapi.controller;

import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.ecobank.cardlinkingprimeapi.payload.TokenRequest;
import com.ecobank.cardlinkingprimeapi.payload.TokenResponse;
import com.ecobank.cardlinkingprimeapi.service.bearerauth.ClientAuthenticationService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/oauth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Auth Middleware", description = "Controller for token generation and authentication")
public class AuthController {
    
    @Autowired
    private ClientAuthenticationService authService;
    
    @Value("${bank.jwt.expiration}")
    private Long jwtExpiration;
    
    @PostMapping("/token")
    @ResponseStatus(HttpStatus.OK)
    @ApiResponse(responseCode = "400", description = "Please enter a valid credentials")
    @ApiResponse(responseCode = "201", description = "Token generated successfully")
    @ApiResponse(responseCode = "200", description = "success")
    @Operation(summary = "Gebnerate a token for client credentials grant type")
    public ResponseEntity<?> getToken(@RequestBody TokenRequest request) {
        if (!"client_credentials".equals(request.getGrantType())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "unsupported_grant_type"));
        }
        
        Optional<String> tokenOpt = authService.authenticateAndGenerateToken(
                request.getClientId(), 
                request.getClientSecret(), 
                request.getScopes()
        );
        
        if (tokenOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "invalid_client"));
        }
        
        TokenResponse response = new TokenResponse(
                tokenOpt.get(), 
                jwtExpiration / 1000, // Convert to seconds
                request.getScopes()
        );
        
        return ResponseEntity.ok(response);
    }
}
