package com.ecobank.cardlinkingprimeapi.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ecobank.cardlinkingprimeapi.model.ApiClient;

@Repository
public interface ApiClientRepository extends JpaRepository<ApiClient, Long> {
    Optional<ApiClient> findByClientIdAndActiveTrue(String clientId);

    // Find all active clients
    List<ApiClient> findByActiveTrue();
    
    // Find clients by description containing text (for search)
    @Query("SELECT ac FROM ApiClient ac WHERE ac.active = true AND LOWER(ac.description) LIKE LOWER(CONCAT('%', :searchText, '%'))")
    Page<ApiClient> findByDescriptionContainingIgnoreCaseAndActiveTrue(@Param("searchText") String searchText, Pageable pageable);
    
    // Find clients by contact email
    Optional<ApiClient> findByContactEmailAndActiveTrue(String contactEmail);
    
    // Check if client exists (active or inactive)
    boolean existsByClientId(String clientId);
    
    // Find clients with specific scope
    @Query("SELECT DISTINCT ac FROM ApiClient ac JOIN ac.scopes s WHERE ac.active = true AND s = :scope")
    List<ApiClient> findByScope(@Param("scope") String scope);
    
    // Find clients created after a certain date
    @Query("SELECT ac FROM ApiClient ac WHERE ac.active = true AND ac.createdAt >= :fromDate")
    List<ApiClient> findActiveClientsCreatedAfter(@Param("fromDate") java.time.LocalDateTime fromDate);
    
    // Count active clients
    long countByActiveTrue();
}
