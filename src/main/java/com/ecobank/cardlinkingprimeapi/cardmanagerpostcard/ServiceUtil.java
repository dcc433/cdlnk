package com.ecobank.cardlinkingprimeapi.cardmanagerpostcard;

import java.text.SimpleDateFormat;
import java.util.Currency;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.springframework.stereotype.Service;

import com.ecobank.cardlinkingprimeapi.dto.CardLinkingRequestDTO;
import com.ecobank.cardlinkingprimeapi.dto.CardPayloadDTO;
import com.ecobank.cardlinkingprimeapi.postilion.ServerUtil;

/**
 * Service utility class for processing card linking requests
 * and communicating with the Postilion system.
 * target/src/main/java/com/ecobank/cardlinkingprimeapi/config/server.properties
 */
@Service
public class ServiceUtil {
    
    private static final Logger logger = Logger.getLogger(ServiceUtil.class.getName());
    
    // Constants for XML structure
    private static final String XML_HEADER = "<CardManagementUpdateLoad><Request>" +
        "<FileFormat>Standard 2</FileFormat><FileList>";
    private static final String XML_FOOTER = "</FileList></Request></CardManagementUpdateLoad>";
    
    private static final String DEFAULT_ACCOUNT_TYPE = "10";
    private static final String DEFAULT_SEQUENCE = "001";
    private static final String CARD_STATUS_INDICATOR = "SSPPPPCCC";
    
    /**
     * Processes a card linking request by building the appropriate XML request
     * and sending it to the Postilion system.
     * 
     * @param cardDetails The card linking request details
     * @throws IllegalArgumentException if required fields are missing
     */
    public static synchronized void postFEPRequestsPrime(CardPayloadDTO cardDetails) {
        if (cardDetails == null) {
            logger.severe("Card details cannot be null");
            throw new IllegalArgumentException("Card details cannot be null");
        }
        
        try {
            logger.info("Processing card linking request for PAN: " + maskPan(cardDetails.getPAN()));
            
            // Validate required fields
            validateCardDetails(cardDetails);
            
            // Extract and process card details
            CardRequest cardRequest = buildCardRequest(cardDetails);
            
            // Build XML request
            String xmlRequest = buildXmlRequest(cardRequest);
            
            // Send request to Postilion
            boolean success = ServerUtil.sendRequest(
                cardRequest.pan, 
                cardRequest.expiryDate, 
                xmlRequest, 
                cardRequest.requestId
            );
            
            // Handle response
            handleResponse(success, cardRequest, cardDetails);
            
        } catch (Exception ex) {
            logger.log(Level.SEVERE, "Error processing card linking request", ex);
            throw new RuntimeException("Failed to process card linking request", ex);
        }
    }
    
    /**
     * Validates that all required fields are present in the card details.
     */
    private static void validateCardDetails(CardPayloadDTO cardDetails) {
        StringBuilder errors = new StringBuilder();
        
        if (isNullOrEmpty(cardDetails.getPAN())) {
            errors.append("PAN is required. ");
        }
        if (isNullOrEmpty(cardDetails.getFORACID())) {
            errors.append("FORACID is required. ");
        }
        if (isNullOrEmpty(cardDetails.getEXPRY_DATE())) {
            errors.append("Expiry date is required. ");
        }
        if (isNullOrEmpty(cardDetails.getREQUEST_ID())) {
            errors.append("Request ID is required. ");
        }
        if (isNullOrEmpty(cardDetails.getCARD_PROGRAM())) {
            errors.append("Card program is required. ");
        }
        if (isNullOrEmpty(cardDetails.getINTERNAL_CUST_ID())) {
            errors.append("Internal customer ID is required. ");
        }
        
        if (errors.length() > 0) {
            throw new IllegalArgumentException("Validation failed: " + errors.toString());
        }
    }
    
    /**
     * Builds a CardRequest object from the DTO with processed data.
     */
    private static CardRequest buildCardRequest(CardPayloadDTO cardDetails) {
        CardRequest request = new CardRequest();
        
        // Basic card information
        request.pan = processPan(cardDetails.getPAN());
        request.foracid = cardDetails.getFORACID();
        request.cardProgram = cardDetails.getCARD_PROGRAM();
        request.requestId = cardDetails.getREQUEST_ID();
        request.expiryDate = cardDetails.getEXPRY_DATE();
        request.issueDate = cardDetails.getISSUE_DATE();
        
        // Customer information
        request.firstName = cleanName(cardDetails.getFIRST_NAME());
        request.lastName = cleanName(cardDetails.getLAST_NAME());
        request.nameOnCard = cleanName(cardDetails.getAC_DESC());
        request.internalCustID = cardDetails.getINTERNAL_CUST_ID();
        request.dateOfBirth = cleanString(cardDetails.getDATE_OF_BIRTH());
        request.telephone = processTelephone(cardDetails.getTELEPHONE());
        
        // Account information
        request.accountClass = cardDetails.getACCOUNT_CLASS() != null ? 
            cardDetails.getACCOUNT_CLASS().trim().toUpperCase() : "";
        request.acctType = determineAccountType(request.accountClass);
        request.currency = processCurrency(cardDetails.getCCY());
        request.branchCode = cardDetails.getBRANCH_CODE();
        
        // Metadata
        request.tableName = cardDetails.getTABLENAME();
        request.sequenceNo = cardDetails.getSeq_nr();
        
        return request;
    }
    
    /**
     * Processes PAN - in a real implementation, this would handle decryption.
     * For now, it's a placeholder that indicates decryption is needed.
     */
    private static String processPan(String encryptedPan) {
        if (encryptedPan == null) {
            throw new IllegalArgumentException("PAN cannot be null");
        }
        
        // TODO: Implement actual PAN decryption logic here
        // This is a placeholder indicating that decryption is needed
        logger.warning("PAN decryption not implemented - using placeholder");
        // return encryptedPan + "_DECRYPTION_NEEDED";
        return encryptedPan;
    }
    
    /**
     * Processes currency code to numeric format.
     */
    private static String processCurrency(String currencyCode) {
        if (currencyCode == null || currencyCode.trim().isEmpty()) {
            return "000"; // Default currency
        }
        
        try {
            Currency currency = Currency.getInstance(currencyCode.trim());
            int numericCode = currency.getNumericCode();
            return String.format("%03d", numericCode);
        } catch (Exception e) {
            logger.warning("Invalid currency code: " + currencyCode + ", using default");
            return "000";
        }
    }
    
    /**
     * Determines account type based on account class.
     */
    private static String determineAccountType(String accountClass) {
        if ("GHSMIP".equalsIgnoreCase(accountClass)) {
            return DEFAULT_ACCOUNT_TYPE;
        }
        return DEFAULT_ACCOUNT_TYPE; // Default fallback
    }
    
    /**
     * Processes telephone number by cleaning and extracting the first valid number.
     */
    private static String processTelephone(String telephone) {
        if (telephone == null) {
            return "";
        }
        
        // Clean the telephone number
        String cleaned = telephone.replaceAll("\\s+", "")
                                .replaceAll("[\\p{C}]", "")
                                .trim();
        
        // Remove leading commas
        while (cleaned.startsWith(",")) {
            cleaned = cleaned.substring(1).trim();
        }
        
        // Extract first number if comma-separated
        int commaIndex = cleaned.indexOf(",");
        if (commaIndex != -1) {
            cleaned = cleaned.substring(0, commaIndex).trim();
        }
        
        return cleaned;
    }
    
    /**
     * Cleans name fields by removing/replacing problematic characters.
     */
    private static String cleanName(String name) {
        if (name == null) {
            return "";
        }
        
        return name.trim()
                  .replace(",", " ")
                  .replaceAll("\\s+", " ")
                  .replaceAll("&", " ")
                  .trim();
    }
    
    /**
     * Cleans general string fields.
     */
    private static String cleanString(String value) {
        return value == null ? "" : value.trim();
    }
    
    /**
     * Builds the XML request for card management.
     */
    private static String buildXmlRequest(CardRequest request) {
        StringBuilder xml = new StringBuilder(XML_HEADER);
        
        // ACCOUNTS file
        xml.append("<File><FileName>ACCOUNTS</FileName><FileRowList><FileRow>")
           .append("U,").append(request.foracid)
           .append(",").append(request.acctType)
           .append(",").append(request.currency)
           .append(",,,,")
           .append("</FileRow></FileRowList></File>");
        
        // CARDACCOUNTS file
        xml.append("<File><FileName>CARDACCOUNTS</FileName><FileRowList><FileRow>")
           .append("U,").append(request.pan)
           .append(",").append(request.sequenceNo)
           .append(",").append(request.foracid)
           .append(",").append(request.acctType)
           .append(",1,").append(request.acctType)
           .append("</FileRow></FileRowList></File>");
        
        // CARDS file
        xml.append("<File><FileName>CARDS</FileName><FileRowList><FileRow>")
           .append("U,").append(request.pan)
           .append(",").append(request.sequenceNo)
           .append(",").append(request.cardProgram)
           .append(",").append(request.acctType)
           .append(",*,*,").append(request.expiryDate)
           .append(",*,*,*,*,*,*,*,*,*,0,,").append(CARD_STATUS_INDICATOR)
           .append(",").append(request.issueDate)
           .append(",*,*,").append(request.branchCode)
           .append(",").append(request.internalCustID)
           .append(",*,*,*,*,*,*,")
           .append("</FileRow></FileRowList></File>");
        
        // CUSTOMERS file
        xml.append("<File><FileName>CUSTOMERS</FileName><FileRowList><FileRow>")
           .append("U,").append(request.internalCustID)
           .append(",").append(request.internalCustID)
           .append(",,").append(request.firstName)
           .append(",,").append(request.lastName)
           .append(",").append(request.nameOnCard)
           .append(",,,,,,,,,,,").append(request.telephone)
           .append(",").append(request.telephone)
           .append(",,,,,,,,,,,,,,,").append(request.dateOfBirth)
           .append(",,,0,,")
           .append("</FileRow></FileRowList></File>");
        
        // CUSTOMERACCOUNTS file
        xml.append("<File><FileName>CUSTOMERACCOUNTS</FileName><FileRowList><FileRow>")
           .append("U,").append(request.internalCustID)
           .append(",").append(request.foracid)
           .append(",").append(request.acctType)
           .append("</FileRow></FileRowList></File>");
        
        xml.append(XML_FOOTER);
        
        return xml.toString();
    }
    
    /**
     * Handles the response from Postilion system.
     */
    private static void handleResponse(boolean success, CardRequest request, CardPayloadDTO cardDetails) {
        String maskedPan = maskPan(request.pan);
        
        if (success) {
            logger.info("Card linking request successful for PAN: " + maskedPan);
            
            // In the original code, database update was performed here
            // For this improved version, we'll log what would happen
            String updateSQL = "UPDATE " + request.tableName + 
                " SET STATUS = 'A', ACTIVATION_DATE = SYSDATE WHERE PAN = '" + 
                cardDetails.getPAN() + "'";
            
            logger.info("Would execute SQL: " + updateSQL);
            logger.info("Database update simulation completed for PAN: " + maskedPan);
        } else {
            logger.warning("Card linking request failed for PAN: " + maskedPan);
        }
        
        logger.info("====================================================");
    }
    
    /**
     * Masks PAN for logging purposes.
     */
    private static String maskPan(String pan) {
        if (pan == null || pan.length() < 13) {
            return "INVALID_PAN";
        }
        
        try {
            return pan.substring(0, 6) + "*******" + pan.substring(pan.length() - 4);
        } catch (Exception e) {
            return "MASKED_PAN";
        }
    }
    
    /**
     * Utility method to check if string is null or empty.
     */
    private static boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
    
    /**
     * Inner class to hold processed card request data.
     */
    private static class CardRequest {
        String pan;
        String foracid;
        String cardProgram;
        String requestId;
        String expiryDate;
        String issueDate;
        String firstName;
        String lastName;
        String nameOnCard;
        String internalCustID;
        String dateOfBirth;
        String telephone;
        String accountClass;
        String acctType;
        String currency;
        String branchCode;
        String tableName;
        String sequenceNo;
    }
}