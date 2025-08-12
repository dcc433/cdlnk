package com.ecobank.cardlinkingprimeapi.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class CardPayloadDTO {
    private String PAN;

    private String REQUEST_ID;

    private String FORACID;

    private String ACCT_TYPE;

    private String EXPRY_DATE;

    private String FIRST_NAME;

    private String LAST_NAME;

    private String AC_DESC;


    private String INTERNAL_CUST_ID;

    private String ACCOUNT_CLASS;

    private String CARD_PROGRAM;

    private String CCY;

    private String BRANCH_CODE;

    private String DATE_OF_BIRTH;

    private String TELEPHONE;

    private String ISSUE_DATE;

    private String TABLENAME;

    private String seq_nr;
}
