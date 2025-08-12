
package com.ecobank.cardlinkingprimeapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiClientResponseDTO {
    
    @Schema(description = "Unique client identifier")
    private String clientId;
    
    @Schema(description = "Client description")
    private String description;
    
    @Schema(description = "Client scopes/permissions")
    private Set<String> scopes;
    
    @Schema(description = "Contact email")
    private String contactEmail;
    
    @Schema(description = "Whether client is active")
    private Boolean active;
    
    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;
    
    @Schema(description = "Last updated timestamp")
    private LocalDateTime updatedAt;
    
    // Note: clientSecret is NOT included in response for security
}
