package com.ecobank.cardlinkingprimeapi.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecobank.cardlinkingprimeapi.cardmanagerpostcard.ServiceUtil;
import com.ecobank.cardlinkingprimeapi.dto.CardLinkingRequestDTO;
import com.ecobank.cardlinkingprimeapi.dto.CardLinkingResponseDTO;
import com.ecobank.cardlinkingprimeapi.dto.CardPayloadDTO;
import com.ecobank.cardlinkingprimeapi.service.CardLinkingService;
import com.ecobank.cardlinkingprimeapi.utils.EncryptDecryptUtil;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/card")
@SecurityRequirement(name = "cardlinkingapi-api")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Card Middleware", description = "Controller for Card Middleware for external consumption")
public class CardLinkingController {
    private final CardLinkingService cardLinkingService;

    private final ServiceUtil serviceUtil;

    @Value("${aes.secretkey}")
    private String encryptionKey;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final DateTimeFormatter timestampFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'");

    

    @Operation(summary = "Submit Card Linking Request",
            description = "Send an encrypted request to link a card with the provided details.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Transaction completed"),
            @ApiResponse(responseCode = "401", description = "Invalid credentials")
    })
    
    @PostMapping("/link")
    public ResponseEntity<CardLinkingRequestDTO> initializeTransaction(@Valid @RequestBody CardLinkingRequestDTO request) {
        String requestId = "UNKNOWN";
        LocalDateTime timestamp = LocalDateTime.now();
        
        try {
            // Step 1: Decrypt the payload
            log.info("Decrypting incoming payload...");
            String decryptedPayload = EncryptDecryptUtil.decryptString(request.getEncryptedPayload(), encryptionKey);
            log.info("Payload decrypted successfully");
            
            // Step 2: Clean and deserialize JSON to CardPayloadDTO
            log.info("Decrypted payload length: {}", decryptedPayload.length());
            
            String cleanedPayload = cleanJsonPayload(decryptedPayload);
            log.info("Cleaned payload length: {}", cleanedPayload.length());
            
            CardPayloadDTO cardDetails = objectMapper.readValue(cleanedPayload, CardPayloadDTO.class);
            requestId = cardDetails.getREQUEST_ID() != null ? cardDetails.getREQUEST_ID() : "UNKNOWN";
            
            log.info("Processing card linking request for RequestId: {}, PAN: ****{}", 
                    requestId, 
                    cardDetails.getPAN() != null ? cardDetails.getPAN().substring(Math.max(0, cardDetails.getPAN().length() - 4)) : "");
            
            // Step 3: Process card linking with Postilion (using static method)
            ServiceUtil.postFEPRequestsPrime(cardDetails);
            
            // Step 4: Create success response (assuming void method means success if no exception)
            CardLinkingResponseDTO response = CardLinkingResponseDTO.builder()
                    .status("SUCCESS")
                    .message("Card linked successfully")
                    .requestId(requestId)
                    .timestamp(timestamp.format(timestampFormatter))
                    .build();
            
            log.info("Card linking successful for RequestId: {}", requestId);
            
            // Step 5: Encrypt response and return
            String responseJson = objectMapper.writeValueAsString(response);
            String encryptedResponse = EncryptDecryptUtil.encryptString(responseJson, encryptionKey);
            
            return ResponseEntity.ok(new CardLinkingRequestDTO(encryptedResponse));
            
        } catch (IllegalArgumentException e) {
            log.error("JSON parsing error for RequestId: {}", requestId, e);
            
            CardLinkingResponseDTO errorResponse = CardLinkingResponseDTO.builder()
                    .status("ERROR")
                    .message("Invalid payload format: " + e.getMessage())
                    .errorCode("INVALID_PAYLOAD_FORMAT")
                    .requestId(requestId)
                    .timestamp(timestamp.format(timestampFormatter))
                    .build();
            
            try {
                String errorResponseJson = objectMapper.writeValueAsString(errorResponse);
                String encryptedErrorResponse = EncryptDecryptUtil.encryptString(errorResponseJson, encryptionKey);
                return ResponseEntity.badRequest().body(new CardLinkingRequestDTO(encryptedErrorResponse));
            } catch (Exception encryptionError) {
                log.error("Failed to encrypt JSON parsing error response", encryptionError);
                return ResponseEntity.status(500).body(new CardLinkingRequestDTO("Encryption failed"));
            }
            
        } catch (Exception e) {
            log.error("Error processing card linking request for RequestId: {}", requestId, e);
            
            // Create error response based on exception type
            CardLinkingResponseDTO errorResponse;
            if (e.getMessage() != null && e.getMessage().contains("Postilion")) {
                errorResponse = CardLinkingResponseDTO.builder()
                        .status("ERROR")
                        .message("Failed to connect to Postilion server")
                        .errorCode("POSTILION_CONNECTION_ERROR")
                        .requestId(requestId)
                        .timestamp(timestamp.format(timestampFormatter))
                        .build();
            } else {
                errorResponse = CardLinkingResponseDTO.builder()
                        .status("ERROR")
                        .message("Internal server error: " + e.getMessage())
                        .errorCode("INTERNAL_SERVER_ERROR")
                        .requestId(requestId)
                        .timestamp(timestamp.format(timestampFormatter))
                        .build();
            }
            
            try {
                String errorResponseJson = objectMapper.writeValueAsString(errorResponse);
                String encryptedErrorResponse = EncryptDecryptUtil.encryptString(errorResponseJson, encryptionKey);
                return ResponseEntity.status(500).body(new CardLinkingRequestDTO(encryptedErrorResponse));
            } catch (Exception encryptionError) {
                log.error("Failed to encrypt error response", encryptionError);
                return ResponseEntity.status(500).body(new CardLinkingRequestDTO("Encryption failed"));
            }
        }
    }
    
    /**
     * Cleans malformed JSON by removing extra whitespace and fixing formatting issues
     */
    private String cleanJsonPayload(String jsonPayload) {
        if (jsonPayload == null) {
            return null;
        }
        
        try {
            // First attempt: try to parse as-is and reformat
            Object jsonObject = objectMapper.readValue(jsonPayload, Object.class);
            return objectMapper.writeValueAsString(jsonObject);
        } catch (Exception e) {
            log.warn("Direct JSON parsing failed, attempting manual cleanup: {}", e.getMessage());
            
            // Manual cleanup for malformed JSON
            String cleaned = jsonPayload
                    .replaceAll("\\s*\\n\\s*", "") // Remove newlines and surrounding whitespace
                    .replaceAll("\\s*:\\s*", ":") // Clean up spaces around colons
                    .replaceAll("\\s*,\\s*", ",") // Clean up spaces around commas
                    .replaceAll("\\{\\s+", "{")   // Remove spaces after opening braces
                    .replaceAll("\\s+\\}", "}")   // Remove spaces before closing braces
                    .replaceAll("\\s+", " ")      // Replace multiple spaces with single space
                    .trim();
            
            log.info("Manual cleanup completed. Original length: {}, Cleaned length: {}", 
                     jsonPayload.length(), cleaned.length());
            
            // Try parsing the cleaned version
            try {
                Object testParse = objectMapper.readValue(cleaned, Object.class);
                return objectMapper.writeValueAsString(testParse);
            } catch (Exception parseError) {
                log.error("JSON cleanup failed. Original: {}", jsonPayload);
                log.error("Cleaned: {}", cleaned);
                throw new IllegalArgumentException("Invalid JSON format in decrypted payload: " + parseError.getMessage());
            }
        }
    }


     // Test encryption endpoint (remove in production)
    @PostMapping("/test-encryption")
    public ResponseEntity<String> testEncryption(@RequestBody String plainText) {
        try {
            String encrypted = EncryptDecryptUtil.encryptString(plainText, encryptionKey);
            String decrypted = EncryptDecryptUtil.decryptString(encrypted, encryptionKey);
            return ResponseEntity.ok("Original: " + plainText + "\nEncrypted: " + encrypted + "\nDecrypted: " + decrypted);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Encryption test failed: " + e.getMessage());
        }
    }
    
    
}
    // public ResponseEntity<String> initializeTransaction(@RequestBody CardLinkingRequestDTO request) {
    //     // String email = "";
    //     // email = authentication.getName();
    //     // cardLinkingService.processCardLinking();
    //     CardPayloadDTO cardDetails = new CardPayloadDTO();
    //     cardDetails.setACCOUNT_CLASS(cardDetails.getACCOUNT_CLASS());
    //     cardDetails.setAC_DESC(cardDetails.getAC_DESC());
    //     cardDetails.setACCT_TYPE(cardDetails.getACCT_TYPE());
    //     cardDetails.setCARD_PROGRAM(cardDetails.getCARD_PROGRAM());
    //     cardDetails.setCCY(cardDetails.getCCY());
    //     cardDetails.setEXPRY_DATE(cardDetails.getEXPRY_DATE());
    //     cardDetails.setFORACID(cardDetails.getFORACID());
    //     cardDetails.setFIRST_NAME(cardDetails.getFIRST_NAME());
    //     cardDetails.setINTERNAL_CUST_ID(cardDetails.getINTERNAL_CUST_ID());
    //     cardDetails.setLAST_NAME(cardDetails.getLAST_NAME());
    //     cardDetails.setPAN(cardDetails.getPAN());
    //     cardDetails.setREQUEST_ID(cardDetails.getREQUEST_ID());
    //     cardDetails.setBRANCH_CODE(cardDetails.getBRANCH_CODE());
    //     cardDetails.setDATE_OF_BIRTH(cardDetails.getDATE_OF_BIRTH());
    //     cardDetails.setTELEPHONE(cardDetails.getTELEPHONE());
    //     cardDetails.setISSUE_DATE(cardDetails.getISSUE_DATE());
    //     cardDetails.setTABLENAME(cardDetails.getTABLENAME());
    //     cardDetails.setSeq_nr(cardDetails.getSeq_nr());

    //     try {
    //         serviceUtil.postFEPRequestsPrime(cardDetails);
    //     } catch (Exception e) {
    //         // TODO Auto-generated catch block
    //         e.printStackTrace();
    //         log.error("error posting to postillon", e);
    //     }


    //     return ResponseEntity.ok("Card Received and processed successfully");
    // }
// }
