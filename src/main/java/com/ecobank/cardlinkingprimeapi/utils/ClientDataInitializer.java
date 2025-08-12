package com.ecobank.cardlinkingprimeapi.utils;

import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.ecobank.cardlinkingprimeapi.model.ApiClient;
import com.ecobank.cardlinkingprimeapi.repository.ApiClientRepository;

import jakarta.annotation.PostConstruct;

@Component
public class ClientDataInitializer {
    
    @Autowired
    private ApiClientRepository clientRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${apiclient.clientId}")
    private String clientId;

    @Value("${apiclient.clientSecret}")
    private String clientSecret;

    @Value("${apiclient.description}")
    private String description;

    @Value("${apiclient.scopes.read}")
    private String readScope;

    @Value("${apiclient.scopes.write}")
    private String writeScope;
    
    @PostConstruct
    public void initializeClients() {
        // Check if e-learning client already exists
        if (clientRepository.findByClientIdAndActiveTrue(clientId).isEmpty()) {
            Set<String> scopes = Set.of(readScope, writeScope);
            
            ApiClient elearningClient = new ApiClient(
                clientId,
                passwordEncoder.encode(clientSecret), // Hash the secret
                description,
                scopes
            );
            
            clientRepository.save(elearningClient);
            System.out.println("E-learning client initialized successfully");
        }
    }
}