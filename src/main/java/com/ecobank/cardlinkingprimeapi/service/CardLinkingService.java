package com.ecobank.cardlinkingprimeapi.service;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class CardLinkingService {
    public String processCardLinking(String pan, String requestId, String foracid, String acctType, String expryDate,
            String firstName, String lastName, String acDesc, String internalCustId, String accountClass,
            String cardProgram, String ccy, String branchCode, String dateOfBirth, String telephone, String issueDate, String tableName) {
        // Implement your card linking logic here
        log.info("pan: {}, requestId: {}, foracid: {}, acctType: {}, expryDate: {}, firstName: {}, lastName: {}, acDesc: {}, internalCustId: {}, accountClass: {}, cardProgram: {}, ccy: {}, branchCode: {}, dateOfBirth: {}, telephone: {}, issueDate: {}, tableName: {}", pan, requestId, foracid, acctType, expryDate, firstName, lastName, acDesc, internalCustId, accountClass, cardProgram, ccy, branchCode, dateOfBirth, telephone, issueDate, tableName);
        return "Card linked successfully";
    }
}
