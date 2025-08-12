package com.ecobank.cardlinkingprimeapi.payload;

import java.util.List;

public class TokenResponse {
    private String accessToken;
    private String tokenType = "Bearer";
    private Long expiresIn;
    private List<String> scopes;
    
    public TokenResponse(String accessToken, Long expiresIn, List<String> scopes) {
        this.accessToken = accessToken;
        this.expiresIn = expiresIn;
        this.scopes = scopes;
    }
    
    // Getters and setters
    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
    
    public String getTokenType() { return tokenType; }
    public void setTokenType(String tokenType) { this.tokenType = tokenType; }
    
    public Long getExpiresIn() { return expiresIn; }
    public void setExpiresIn(Long expiresIn) { this.expiresIn = expiresIn; }
    
    public List<String> getScopes() { return scopes; }
    public void setScopes(List<String> scopes) { this.scopes = scopes; }
}
