package com.ecobank.cardlinkingprimeapi.payload;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class TokenRequest {
    private String clientId;
    private String clientSecret;
    private String grantType = "client_credentials";
    private List<String> scopes = new ArrayList<>();
}
