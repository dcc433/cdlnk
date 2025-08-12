// package com.ecobank.cardlinkingprimeapi.config;

// import io.jsonwebtoken.Claims;
// import io.jsonwebtoken.JwtException;
// import io.jsonwebtoken.Jwts;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
// import org.springframework.security.core.authority.SimpleGrantedAuthority;
// import org.springframework.security.core.context.SecurityContextHolder;
// import org.springframework.stereotype.Component;
// import org.springframework.util.StringUtils;
// import org.springframework.web.filter.OncePerRequestFilter;

// import jakarta.servlet.FilterChain;
// import jakarta.servlet.ServletException;
// import jakarta.servlet.http.HttpServletRequest;
// import jakarta.servlet.http.HttpServletResponse;
// import java.io.IOException;
// import java.util.Arrays;
// import java.util.Collections;
// import java.util.Date;
// import java.util.List;
// import java.util.stream.Collectors;

// @Slf4j
// @Component
// public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
//     private final String jwtSecret;
    
//     // Public paths that should skip JWT processing entirely
//     private static final List<String> PUBLIC_PATHS = Arrays.asList(
//         "/api/public",
//         "/api/v1/card",
//         "/swagger-ui",
//         "/swagger-ui/**",
//         "/v3/api-docs",
//         "/swagger-resources",
//         "/webjars",
//         "/actuator/health",
//         "/actuator/info"
//     );

//     public JwtAuthenticationFilter(String jwtSecret) {
//         this.jwtSecret = jwtSecret;
//     }

//     @Override
//     protected void doFilterInternal(HttpServletRequest request, 
//                                   HttpServletResponse response, 
//                                   FilterChain filterChain) throws ServletException, IOException {
        
//         String requestURI = request.getRequestURI();
//         log.debug("Processing request: {} {}", request.getMethod(), requestURI);

//         // Skip JWT processing for public paths
//         if (isPublicPath(requestURI)) {
//             log.debug("Skipping JWT authentication for public path: {}", requestURI);
//             filterChain.doFilter(request, response);
//             return;
//         }

//         try {
//             String jwt = getJwtFromRequest(request);
            
//             if (StringUtils.hasText(jwt) && validateToken(jwt)) {
//                 Claims claims = getClaimsFromToken(jwt);
//                 String username = claims.getSubject();
//                 List<SimpleGrantedAuthority> authorities = getAuthoritiesFromClaims(claims);
                
//                 UsernamePasswordAuthenticationToken authentication = 
//                     new UsernamePasswordAuthenticationToken(username, null, authorities);
//                 SecurityContextHolder.getContext().setAuthentication(authentication);
                
//                 log.debug("Set Authentication for user: {}", username);
//             } else if (StringUtils.hasText(jwt)) {
//                 log.warn("Invalid JWT token for request: {}", requestURI);
//             }
            
//         } catch (Exception ex) {
//             log.error("Could not set user authentication in security context: {}", ex.getMessage());
//             SecurityContextHolder.clearContext();
//         }

//         filterChain.doFilter(request, response);
//     }

//     private String getJwtFromRequest(HttpServletRequest request) {
//         String bearerToken = request.getHeader("Authorization");
//         if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
//             return bearerToken.substring(7);
//         }
//         return null;
//     }

//     private boolean validateToken(String token) {
//         try {
//             Claims claims = Jwts.parser()
//                 .setSigningKey(jwtSecret)
//                 .parseClaimsJws(token)
//                 .getBody();
            
//             Date expiration = claims.getExpiration();
//             boolean isValid = expiration != null && !expiration.before(new Date());
            
//             if (!isValid) {
//                 log.debug("JWT token is expired");
//             }
            
//             return isValid;
//         } catch (JwtException | IllegalArgumentException e) {
//             log.debug("Invalid JWT token: {}", e.getMessage());
//             return false;
//         }
//     }

//     private Claims getClaimsFromToken(String token) {
//         return Jwts.parser()
//             .setSigningKey(jwtSecret)
//             .parseClaimsJws(token)
//             .getBody();
//     }

//     @SuppressWarnings("unchecked")
//     private List<SimpleGrantedAuthority> getAuthoritiesFromClaims(Claims claims) {
//         try {
//             List<String> roles = (List<String>) claims.get("authorities");
//             if (roles == null || roles.isEmpty()) {
//                 return Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
//             }
            
//             return roles.stream()
//                 .map(role -> new SimpleGrantedAuthority(role.startsWith("ROLE_") ? role : "ROLE_" + role))
//                 .collect(Collectors.toList());
//         } catch (Exception e) {
//             log.debug("Error extracting authorities from token, using default: {}", e.getMessage());
//             return Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"));
//         }
//     }

//     private boolean isPublicPath(String requestURI) {
//         return PUBLIC_PATHS.stream().anyMatch(requestURI::startsWith);
//     }
// }