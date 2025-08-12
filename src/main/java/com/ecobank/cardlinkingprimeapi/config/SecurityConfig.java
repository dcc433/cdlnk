

// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.security.config.annotation.web.builders.HttpSecurity;
// import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
// import org.springframework.security.config.http.SessionCreationPolicy;
// import org.springframework.security.web.SecurityFilterChain;
// import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
// import org.springframework.web.cors.CorsConfiguration;
// import org.springframework.web.cors.CorsConfigurationSource;
// import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

// import java.util.Arrays;

// @Configuration
// @EnableWebSecurity
// public class SecurityConfig {

//     @Value("${jwt.secret}")
//     private String jwtSecret;

//     @Bean
//     public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//         http
//             // Disable CSRF for stateless API
//             .csrf(csrf -> csrf.disable())
            
//             // Configure CORS
//             .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            
//             // Configure authorization
//             .authorizeHttpRequests(auth -> auth
//                 // Public endpoints - no authentication required
//                 .requestMatchers(
//                     "/api/public/**",
//                     "/api/v1/card/**",
//                     // Swagger/OpenAPI endpoints
//                     "/swagger-ui/**",
//                     "/swagger-ui.html",
//                     "/swagger-ui/index.html",
//                     "/v3/api-docs/**",
//                     "/swagger-resources/**",
//                     "/webjars/**",
//                     // Health check endpoints (optional)
//                     "/actuator/health",
//                     "/actuator/info"
//                 ).permitAll()
                
//                 // All other endpoints require authentication
//                 .anyRequest().permitAll()
//             )
            
//             // Stateless session management
//             .sessionManagement(session -> session
//                 .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
//             )
            
//             // Add JWT filter before UsernamePasswordAuthenticationFilter
//             .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

//         return http.build();
//     }

//     @Bean
//     public JwtAuthenticationFilter jwtAuthenticationFilter() {
//         return new JwtAuthenticationFilter(jwtSecret);
//     }

//     @Bean
//     public CorsConfigurationSource corsConfigurationSource() {
//         CorsConfiguration configuration = new CorsConfiguration();
        
//         // Allow specific origins (replace with your frontend URLs)
//         configuration.setAllowedOriginPatterns(Arrays.asList("*"));
//         // Or for production, use specific origins:
//         // configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000", "https://yourdomain.com"));
        
//         configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
//         configuration.setAllowedHeaders(Arrays.asList("*"));
//         configuration.setAllowCredentials(false);
//         configuration.setMaxAge(3600L); // Cache preflight response for 1 hour
        
//         UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
//         source.registerCorsConfiguration("/**", configuration);
//         return source;
//     }
// }

package com.ecobank.cardlinkingprimeapi.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import com.ecobank.cardlinkingprimeapi.utils.JwtAuthenticationFilter;

// import com.ecobank.cardlinkingprimeapi.utils.JwtAuthenticationFilter;
// src/main/java/com/ecobank/cardlinkingprimeapi/utils/JwtAuthenticationFilter.java

@Configuration
@EnableWebSecurity
public class SecurityConfig {
        @Autowired
        private JwtAuthenticationFilter jwtAuthenticationFilter;

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        private static final String[] WHITELIST = {
                        "/",
                        "/openaccount",
                        "/register",
                        "/db-console/**",
                        "/css/**",
                        "/fonts/**",
                        "/images/**",
                        "/js/**",
        };

        // @Bean
        // public SecurityFilterChain securityFilterChain(HttpSecurity http) throws
        // Exception {
        // http
        // .csrf(csrf -> csrf.disable())
        // .authorizeHttpRequests(authorize -> authorize
        // .requestMatchers(WHITELIST).permitAll()
        // .requestMatchers("/v3/api-docs/**",
        // "/swagger-ui/**",
        // "/swagger-ui.html").permitAll()
        // .anyRequest().permitAll()
        // );

        // return http.build();
        // }

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
                http.csrf().disable()
                                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                                .and()
                                .authorizeHttpRequests(authz -> authz
                                                .requestMatchers("/oauth/**").permitAll()
                                                .requestMatchers(WHITELIST).permitAll()
                                                .requestMatchers("/v3/api-docs/**",
                                                                "/swagger-ui/**",
                                                                "/swagger-ui.html")
                                                .permitAll()
                                                .requestMatchers("/api/account/**")
                                                .hasAnyAuthority("SCOPE_account:read", "SCOPE_account:write")
                                                .requestMatchers("/api/oauth/**").permitAll()
                                                .requestMatchers("/api/v1/card/link").hasAuthority("SCOPE_account:write")
                                                .requestMatchers("/api/v1/admin/clients/**").hasAuthority("SCOPE_account:write")
                                                .anyRequest().authenticated())
                                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }

        @Bean
        public CorsFilter corsFilter() {
                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
                CorsConfiguration config = new CorsConfiguration();
                config.setAllowCredentials(true);
                config.addAllowedOriginPattern("*");
                config.addAllowedHeader("*");
                config.addAllowedMethod("*");
                source.registerCorsConfiguration("/**", config);
                return new CorsFilter(source);
        }
}