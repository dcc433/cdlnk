package com.ecobank.cardlinkingprimeapi.dto;

import java.util.Set;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Request DTO for creating new API client
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateApiClientRequestDTO {
    
    @NotBlank(message = "Client ID is required")
    @Size(min = 5, max = 50, message = "Client ID must be between 5 and 50 characters")
    @Schema(description = "Unique client identifier", example = "partner-bank-client-001")
    private String clientId;
    
    @NotBlank(message = "Client secret is required")
    @Size(min = 16, max = 100, message = "Client secret must be between 16 and 100 characters")
    @Schema(description = "Client secret key", example = "super-secure-secret-key-123")
    private String clientSecret;
    
    @NotBlank(message = "Description is required")
    @Size(max = 200, message = "Description must not exceed 200 characters")
    @Schema(description = "Description of the client/partner", example = "ABC Bank Integration")
    private String description;
    
    @NotEmpty(message = "At least one scope is required")
    @Schema(description = "Set of permissions/scopes for the client", example = "[\"account:read\", \"account:write\"]")
    private Set<String> scopes;
    
    @Schema(description = "Client contact email", example = "integration@partnerbank.com")
    private String contactEmail;
    
    @Schema(description = "Whether client is active", example = "true", defaultValue = "true")
    private Boolean active = true;
}