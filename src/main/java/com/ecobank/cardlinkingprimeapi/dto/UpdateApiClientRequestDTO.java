package com.ecobank.cardlinkingprimeapi.dto;

import java.util.Set;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


// Request DTO for updating API client
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateApiClientRequestDTO {
    
    @Size(max = 200, message = "Description must not exceed 200 characters")
    @Schema(description = "Updated description")
    private String description;
    
    @Schema(description = "Updated scopes/permissions")
    private Set<String> scopes;
    
    @Schema(description = "Updated contact email")
    private String contactEmail;
    
    @Schema(description = "Whether client should be active")
    private Boolean active;
}