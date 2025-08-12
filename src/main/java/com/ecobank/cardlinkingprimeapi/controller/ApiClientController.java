package com.ecobank.cardlinkingprimeapi.controller;

import com.ecobank.cardlinkingprimeapi.dto.*;
import com.ecobank.cardlinkingprimeapi.service.ApiClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin/clients")
@Slf4j
@Tag(name = "API Client Management", description = "Operations for managing API client credentials")
@SecurityRequirement(name = "cardlinkingapi-api") // Assuming you have admin authentication
public class ApiClientController {

    @Autowired
    private ApiClientService apiClientService;

    @PostMapping
    @Operation(summary = "Create new API client", description = "Creates a new API client with credentials for partner integration")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Client created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "409", description = "Client ID already exists"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PreAuthorize("hasRole('ADMIN')") // Only admins can create clients
    public ResponseEntity<ApiResponseDTO<ApiClientResponseDTO>> createClient(
            @Valid @RequestBody CreateApiClientRequestDTO request) {
        
        log.info("Creating new API client with ID: {}", request.getClientId());
        
        try {
            ApiClientResponseDTO createdClient = apiClientService.createClient(request);
            log.info("Successfully created API client: {}", request.getClientId());
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponseDTO.success("Client created successfully", createdClient));
                    
        } catch (IllegalArgumentException e) {
            log.warn("Client creation failed - client already exists: {}", request.getClientId());
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponseDTO.error("Client ID already exists", "CLIENT_ALREADY_EXISTS"));
                    
        } catch (Exception e) {
            log.error("Error creating client: {}", request.getClientId(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponseDTO.error("Failed to create client", "INTERNAL_SERVER_ERROR"));
        }
    }

    @GetMapping
    @Operation(summary = "List API clients", description = "Retrieves a paginated list of API clients")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDTO<ApiClientPageResponseDTO>> listClients(
            @Parameter(description = "Page number (0-based)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            
            @Parameter(description = "Page size", example = "10")
            @RequestParam(defaultValue = "10") int size,
            
            @Parameter(description = "Sort field", example = "createdAt")
            @RequestParam(defaultValue = "createdAt") String sortBy,
            
            @Parameter(description = "Sort direction", example = "desc")
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        try {
            Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
            
            ApiClientPageResponseDTO clients = apiClientService.getAllClients(pageable);
            
            return ResponseEntity.ok(ApiResponseDTO.success("Clients retrieved successfully", clients));
            
        } catch (Exception e) {
            log.error("Error retrieving clients", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponseDTO.error("Failed to retrieve clients", "INTERNAL_SERVER_ERROR"));
        }
    }

    @GetMapping("/{clientId}")
    @Operation(summary = "Get API client by ID", description = "Retrieves a specific API client by ID")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDTO<ApiClientResponseDTO>> getClient(
            @Parameter(description = "Client ID", required = true)
            @PathVariable String clientId) {
        
        try {
            ApiClientResponseDTO client = apiClientService.getClientById(clientId);
            
            if (client == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponseDTO.error("Client not found", "CLIENT_NOT_FOUND"));
            }
            
            return ResponseEntity.ok(ApiResponseDTO.success("Client retrieved successfully", client));
            
        } catch (Exception e) {
            log.error("Error retrieving client: {}", clientId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponseDTO.error("Failed to retrieve client", "INTERNAL_SERVER_ERROR"));
        }
    }

    @PutMapping("/{clientId}")
    @Operation(summary = "Update API client", description = "Updates an existing API client")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDTO<ApiClientResponseDTO>> updateClient(
            @Parameter(description = "Client ID", required = true)
            @PathVariable String clientId,
            
            @Valid @RequestBody UpdateApiClientRequestDTO request) {
        
        log.info("Updating API client: {}", clientId);
        
        try {
            ApiClientResponseDTO updatedClient = apiClientService.updateClient(clientId, request);
            
            if (updatedClient == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponseDTO.error("Client not found", "CLIENT_NOT_FOUND"));
            }
            
            log.info("Successfully updated API client: {}", clientId);
            return ResponseEntity.ok(ApiResponseDTO.success("Client updated successfully", updatedClient));
            
        } catch (Exception e) {
            log.error("Error updating client: {}", clientId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponseDTO.error("Failed to update client", "INTERNAL_SERVER_ERROR"));
        }
    }


    // @PostMapping("/{clientId}/regenerate-secret")
    // @Operation(summary = "Regenerate client secret", description = "Generates a new secret for the specified client")
    // @PreAuthorize("hasRole('ADMIN')")
    // public ResponseEntity<ApiResponseDTO<String>> regenerateSecret(
    //         @Parameter(description = "Client ID", required = true)
    //         @PathVariable String clientId, @RequestBody RegenerateClientSecretRequestDTO generateSecret) {
        
    //     log.info("Regenerating secret for client: {}", clientId);
        
    //     try {
    //         String newSecret = apiClientService.regenerateClientSecret(clientId, generateSecret.getNewwSecret());
            
    //         if (newSecret == null) {
    //             return ResponseEntity.status(HttpStatus.NOT_FOUND)
    //                     .body(ApiResponseDTO.error("Client not found", "CLIENT_NOT_FOUND"));
    //         }
            
    //         log.info("Successfully regenerated secret for client: {}", clientId);
    //         return ResponseEntity.ok(ApiResponseDTO.success("Client secret regenerated successfully", newSecret));
            
    //     } catch (Exception e) {
    //         log.error("Error regenerating secret for client: {}", clientId, e);
    //         return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
    //                 .body(ApiResponseDTO.error("Failed to regenerate secret", "INTERNAL_SERVER_ERROR"));
    //     }
    // }

    @GetMapping("/active")
    @Operation(summary = "List active clients", description = "Retrieves only active API clients")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponseDTO<java.util.List<ApiClientResponseDTO>>> getActiveClients() {
        try {
            java.util.List<ApiClientResponseDTO> activeClients = apiClientService.getActiveClients();
            return ResponseEntity.ok(ApiResponseDTO.success("Active clients retrieved successfully", activeClients));
            
        } catch (Exception e) {
            log.error("Error retrieving active clients", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponseDTO.error("Failed to retrieve active clients", "INTERNAL_SERVER_ERROR"));
        }
    }
}