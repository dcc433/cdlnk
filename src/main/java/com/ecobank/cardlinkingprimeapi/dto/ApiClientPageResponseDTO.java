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

// DTO for listing clients with pagination
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ApiClientPageResponseDTO {
    
    @Schema(description = "List of API clients")
    private java.util.List<ApiClientResponseDTO> clients;
    
    @Schema(description = "Current page number")
    private int currentPage;
    
    @Schema(description = "Total pages")
    private int totalPages;
    
    @Schema(description = "Total elements")
    private long totalElements;
    
    @Schema(description = "Page size")
    private int pageSize;
}