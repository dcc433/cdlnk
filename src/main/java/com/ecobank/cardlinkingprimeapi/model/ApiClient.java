package com.ecobank.cardlinkingprimeapi.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "api_clients")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiClient {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false, length = 50)
    private String clientId;
    
    @Column(nullable = false)
    private String clientSecret; // This will be hashed
    
    @Column(length = 200)
    private String description;
    
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "api_client_scopes", 
        joinColumns = @JoinColumn(name = "client_id")
    )
    @Column(name = "scope")
    private Set<String> scopes;
    
    @Column(length = 100)
    private String contactEmail;
    
    @Column(nullable = false)
    private Boolean active = true;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    // Constructor for backward compatibility with your existing ClientDataInitializer
    public ApiClient(String clientId, String clientSecret, String description, Set<String> scopes) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.description = description;
        this.scopes = scopes;
        this.active = true;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
        if (active == null) {
            active = true;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

// package com.ecobank.cardlinkingprimeapi.model;

// import java.time.LocalDateTime;
// import java.util.HashSet;
// import java.util.Set;

// // import org.hibernate.annotations.CreationTimestamp;

// import jakarta.persistence.CollectionTable;
// import jakarta.persistence.Column;
// import jakarta.persistence.ElementCollection;
// import jakarta.persistence.Entity;
// import jakarta.persistence.FetchType;
// import jakarta.persistence.GeneratedValue;
// import jakarta.persistence.GenerationType;
// import jakarta.persistence.Id;
// import jakarta.persistence.Table;

// @Entity
// // @Getter
// // @Setter
// // @NoArgsConstructor
// @Table(name = "api_clients")
// public class ApiClient {
//     @Id
//     @GeneratedValue(strategy = GenerationType.IDENTITY)
//     private Long id;
    
//     @Column(unique = true, nullable = false)
//     private String clientId;
    
//     @Column(nullable = false)
//     private String clientSecret; // Store hashed
    
//     @Column(nullable = false)
//     private String clientName;
    
//     @ElementCollection(fetch = FetchType.EAGER)
//     @CollectionTable(name = "client_scopes")
//     private Set<String> allowedScopes = new HashSet<>();
    
//     @Column(nullable = false)
//     private Boolean active = true;
    
//     @Column(nullable = false)
//     private LocalDateTime createdAt;

//     // Constructors, getters, setters
//     public ApiClient() {
//         this.createdAt = LocalDateTime.now();
//     }
    
//     public ApiClient(String clientId, String clientSecret, String clientName, Set<String> allowedScopes) {
//         this.clientId = clientId;
//         this.clientSecret = clientSecret;
//         this.clientName = clientName;
//         this.allowedScopes = allowedScopes;
//         this.createdAt = LocalDateTime.now();
//     }
    
//     // Getters and setters
//     public Long getId() { return id; }
//     public void setId(Long id) { this.id = id; }
    
//     public String getClientId() { return clientId; }
//     public void setClientId(String clientId) { this.clientId = clientId; }
    
//     public String getClientSecret() { return clientSecret; }
//     public void setClientSecret(String clientSecret) { this.clientSecret = clientSecret; }
    
//     public String getClientName() { return clientName; }
//     public void setClientName(String clientName) { this.clientName = clientName; }
    
//     public Set<String> getAllowedScopes() { return allowedScopes; }
//     public void setAllowedScopes(Set<String> allowedScopes) { this.allowedScopes = allowedScopes; }
    
//     public Boolean getActive() { return active; }
//     public void setActive(Boolean active) { this.active = active; }
    
//     public LocalDateTime getCreatedAt() { return createdAt; }
//     public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
// }
