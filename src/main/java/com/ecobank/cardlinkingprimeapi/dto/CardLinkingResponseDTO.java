package com.ecobank.cardlinkingprimeapi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonInclude;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CardLinkingResponseDTO {
    private String status;
    private String message;
    private String requestId;
    private String timestamp;
    private String errorCode; // Only present in error responses
}