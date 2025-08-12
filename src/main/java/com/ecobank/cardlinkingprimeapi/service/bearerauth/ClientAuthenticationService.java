package com.ecobank.cardlinkingprimeapi.service.bearerauth;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ecobank.cardlinkingprimeapi.model.ApiClient;
import com.ecobank.cardlinkingprimeapi.repository.ApiClientRepository;

@Service
public class ClientAuthenticationService {
    
    @Autowired
    private ApiClientRepository clientRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtTokenService jwtTokenService;
    
    public Optional<String> authenticateAndGenerateToken(String clientId, String clientSecret, List<String> requestedScopes) {
        Optional<ApiClient> clientOpt = clientRepository.findByClientIdAndActiveTrue(clientId);
        
        if (clientOpt.isEmpty()) {
            return Optional.empty();
        }
        
        ApiClient client = clientOpt.get();
        
        // Verify client secret
        if (!passwordEncoder.matches(clientSecret, client.getClientSecret())) {
            return Optional.empty();
        }
        
        // Get allowed scopes from the client (use getScopes() instead of getAllowedScopes())
        Set<String> allowedScopes = client.getScopes();
        
        // Handle null or empty scopes
        if (allowedScopes == null || allowedScopes.isEmpty()) {
            return Optional.empty(); // No scopes means no access
        }
        
        // Validate requested scopes
        List<String> validScopes;
        if (requestedScopes == null || requestedScopes.isEmpty()) {
            // If no specific scopes requested, grant all allowed scopes
            validScopes = new ArrayList<>(allowedScopes);
        } else {
            // Filter requested scopes to only include allowed ones
            validScopes = requestedScopes.stream()
                    .filter(allowedScopes::contains)
                    .collect(Collectors.toList());
            
            // If none of the requested scopes are allowed, return empty
            if (validScopes.isEmpty()) {
                return Optional.empty();
            }
        }
        
        // Generate JWT token
        String token = jwtTokenService.generateToken(clientId, validScopes);
        return Optional.of(token);
    }
    
    // Additional helper method to validate if client has specific scope
    public boolean clientHasScope(String clientId, String scope) {
        Optional<ApiClient> clientOpt = clientRepository.findByClientIdAndActiveTrue(clientId);
        
        if (clientOpt.isEmpty()) {
            return false;
        }
        
        Set<String> clientScopes = clientOpt.get().getScopes();
        return clientScopes != null && clientScopes.contains(scope);
    }
    
    // Method to get all scopes for a client
    public Set<String> getClientScopes(String clientId) {
        Optional<ApiClient> clientOpt = clientRepository.findByClientIdAndActiveTrue(clientId);
        
        if (clientOpt.isEmpty()) {
            return Set.of(); // Return empty set if client not found
        }
        
        Set<String> scopes = clientOpt.get().getScopes();
        return scopes != null ? scopes : Set.of();
    }
}

// package com.ecobank.cardlinkingprimeapi.service.bearerauth;

// import java.util.ArrayList;
// import java.util.List;
// import java.util.Optional;
// import java.util.Set;
// import java.util.stream.Collectors;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.stereotype.Service;

// import com.ecobank.cardlinkingprimeapi.model.ApiClient;
// import com.ecobank.cardlinkingprimeapi.repository.ApiClientRepository;

// @Service
// public class ClientAuthenticationService {
    
//     @Autowired
//     private ApiClientRepository clientRepository;
    
//     @Autowired
//     private PasswordEncoder passwordEncoder;
    
//     @Autowired
//     private JwtTokenService jwtTokenService;
    
//     public Optional<String> authenticateAndGenerateToken(String clientId, String clientSecret, List<String> requestedScopes) {
//         Optional<ApiClient> clientOpt = clientRepository.findByClientIdAndActiveTrue(clientId);
        
//         if (clientOpt.isEmpty()) {
//             return Optional.empty();
//         }
        
//         ApiClient client = clientOpt.get();
        
//         // Verify client secret
//         if (!passwordEncoder.matches(clientSecret, client.getClientSecret())) {
//             return Optional.empty();
//         }
        
//         // Validate requested scopes
//         Set<String> allowedScopes = client.getAllowedScopes();
//         List<String> validScopes = requestedScopes.stream()
//                 .filter(allowedScopes::contains)
//                 .collect(Collectors.toList());
        
//         if (validScopes.isEmpty()) {
//             validScopes = new ArrayList<>(allowedScopes); // Default to all allowed scopes
//         }
        
//         // Generate JWT token
//         String token = jwtTokenService.generateToken(clientId, validScopes);
//         return Optional.of(token);
//     }
// }
