package com.ecobank.cardlinkingprimeapi.service;

import com.ecobank.cardlinkingprimeapi.dto.*;
import com.ecobank.cardlinkingprimeapi.model.ApiClient;
import com.ecobank.cardlinkingprimeapi.repository.ApiClientRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class ApiClientService {

    @Autowired
    private ApiClientRepository clientRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final SecureRandom secureRandom = new SecureRandom();

    public ApiClientResponseDTO createClient(CreateApiClientRequestDTO request) {
        log.info("Creating API client with ID: {}", request.getClientId());

        // Check if client already exists
        Optional<ApiClient> existingClient = clientRepository.findByClientIdAndActiveTrue(request.getClientId());
        if (existingClient.isPresent()) {
            throw new IllegalArgumentException("Client with ID " + request.getClientId() + " already exists");
        }

        // Create new client
        ApiClient apiClient = new ApiClient();
        apiClient.setClientId(request.getClientId());
        apiClient.setClientSecret(passwordEncoder.encode(request.getClientSecret()));
        apiClient.setDescription(request.getDescription());
        apiClient.setScopes(request.getScopes());
        apiClient.setContactEmail(request.getContactEmail());
        apiClient.setActive(request.getActive() != null ? request.getActive() : true);
        apiClient.setCreatedAt(LocalDateTime.now());
        apiClient.setUpdatedAt(LocalDateTime.now());

        ApiClient savedClient = clientRepository.save(apiClient);
        log.info("Successfully created API client: {}", savedClient.getClientId());

        return mapToResponseDTO(savedClient);
    }

    @Transactional(readOnly = true)
    public ApiClientPageResponseDTO getAllClients(Pageable pageable) {
        Page<ApiClient> clientPage = clientRepository.findAll(pageable);

        List<ApiClientResponseDTO> clientDTOs = clientPage.getContent()
                .stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());

        return ApiClientPageResponseDTO.builder()
                .clients(clientDTOs)
                .currentPage(clientPage.getNumber())
                .totalPages(clientPage.getTotalPages())
                .totalElements(clientPage.getTotalElements())
                .pageSize(clientPage.getSize())
                .build();
    }

    @Transactional(readOnly = true)
    public ApiClientResponseDTO getClientById(String clientId) {
        Optional<ApiClient> client = clientRepository.findByClientIdAndActiveTrue(clientId);
        return client.map(this::mapToResponseDTO).orElse(null);
    }

    public ApiClientResponseDTO updateClient(String clientId, UpdateApiClientRequestDTO request) {
        Optional<ApiClient> optionalClient = clientRepository.findByClientIdAndActiveTrue(clientId);
        
        if (optionalClient.isEmpty()) {
            return null;
        }

        ApiClient client = optionalClient.get();

        // Update fields if provided
        if (request.getDescription() != null) {
            client.setDescription(request.getDescription());
        }
        if (request.getScopes() != null) {
            client.setScopes(request.getScopes());
        }
        if (request.getContactEmail() != null) {
            client.setContactEmail(request.getContactEmail());
        }
        if (request.getActive() != null) {
            client.setActive(request.getActive());
        }

        client.setUpdatedAt(LocalDateTime.now());
        ApiClient updatedClient = clientRepository.save(client);

        log.info("Successfully updated API client: {}", clientId);
        return mapToResponseDTO(updatedClient);
    }

    public boolean deleteClient(String clientId) {
        Optional<ApiClient> optionalClient = clientRepository.findByClientIdAndActiveTrue(clientId);
        
        if (optionalClient.isEmpty()) {
            return false;
        }

        ApiClient client = optionalClient.get();
        client.setActive(false);
        client.setUpdatedAt(LocalDateTime.now());
        clientRepository.save(client);

        log.info("Successfully soft deleted API client: {}", clientId);
        return true;
    }

    public String regenerateClientSecret(String clientId, String foundSecret) {
        Optional<ApiClient> optionalClient = clientRepository.findByClientIdAndActiveTrue(clientId);
        
        if (optionalClient.isEmpty()) {
            return null;
        }

        ApiClient client = optionalClient.get();
        
        // Generate new secure secret
        // String newSecret = generateSecureSecret();
        client.setClientSecret(passwordEncoder.encode(foundSecret));
        client.setUpdatedAt(LocalDateTime.now());
        
        clientRepository.save(client);
        
        log.info("Successfully regenerated secret for API client: {}", clientId);
        return foundSecret; // Return plain text secret (only time it's visible)
    }

    @Transactional(readOnly = true)
    public List<ApiClientResponseDTO> getActiveClients() {
        List<ApiClient> activeClients = clientRepository.findByActiveTrue();
        return activeClients.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public boolean validateClient(String clientId, String clientSecret) {
        Optional<ApiClient> optionalClient = clientRepository.findByClientIdAndActiveTrue(clientId);
        
        if (optionalClient.isEmpty()) {
            return false;
        }

        ApiClient client = optionalClient.get();
        return passwordEncoder.matches(clientSecret, client.getClientSecret());
    }

    @Transactional(readOnly = true)
    public ApiClient getClientByIdInternal(String clientId) {
        return clientRepository.findByClientIdAndActiveTrue(clientId).orElse(null);
    }

    private ApiClientResponseDTO mapToResponseDTO(ApiClient client) {
        return ApiClientResponseDTO.builder()
                .clientId(client.getClientId())
                .description(client.getDescription())
                .scopes(client.getScopes())
                .contactEmail(client.getContactEmail())
                .active(client.getActive())
                .createdAt(client.getCreatedAt())
                .updatedAt(client.getUpdatedAt())
                .build();
    }

    private String generateSecureSecret() {
        // Generate a 32-byte (256-bit) secure random secret
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        return Base64.getEncoder().encodeToString(randomBytes);
    }

    // Method to get client scopes for authorization
    @Transactional(readOnly = true)
    public java.util.Set<String> getClientScopes(String clientId) {
        Optional<ApiClient> client = clientRepository.findByClientIdAndActiveTrue(clientId);
        return client.map(ApiClient::getScopes).orElse(java.util.Set.of());
    }
}