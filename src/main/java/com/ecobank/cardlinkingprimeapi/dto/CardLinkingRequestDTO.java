package com.ecobank.cardlinkingprimeapi.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CardLinkingRequestDTO {
    @NotBlank(message = "payload must be encrypted")
    @Schema(description = "Send an encrypted payload", example = "1234****", requiredMode = RequiredMode.REQUIRED)
    private String encryptedPayload;
}