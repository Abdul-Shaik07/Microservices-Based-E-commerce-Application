package com.api.gateway.configuration;

import com.api.gateway.filter.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebFluxSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity serverHttpSecurity) {
        return serverHttpSecurity.csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchange -> exchange
                        .pathMatchers("/auth/api/registerUser", "/auth/api/login").permitAll()
                        .pathMatchers("/actuator/**").permitAll()
                        .pathMatchers("/products/api/public/**").permitAll()

                        // ✅ Profile APIs
                        .pathMatchers(HttpMethod.PUT, "/auth/api/update-user").hasRole("USER")
                        .pathMatchers(HttpMethod.GET, "/auth/api/get-user-profile").hasRole("USER")

                        .pathMatchers("/products/api/admin/**").hasRole("ADMIN")
//                        .pathMatchers(HttpMethod.PUT, "/products/api/**").hasRole("ADMIN")
//                        .pathMatchers(HttpMethod.DELETE, "/products/api/**").hasRole("ADMIN")
//                        .pathMatchers(HttpMethod.GET, "/products/api/**").hasAnyRole("ADMIN", "USER")
                        .pathMatchers("/cart/api/**").hasRole("USER")
                        .pathMatchers(HttpMethod.POST, "/order/api/**").hasRole("USER")
                        .pathMatchers(HttpMethod.GET, "/order/api/**").hasRole("USER")
                        .pathMatchers(HttpMethod.PUT, "/order/api/**").hasRole("USER")
                        .pathMatchers(HttpMethod.DELETE, "/order/api/**").hasRole("USER")
                        .pathMatchers("/address/api/**").hasRole("USER")
                        .anyExchange().authenticated())
                .addFilterAt(jwtAuthenticationFilter, SecurityWebFiltersOrder.AUTHENTICATION)
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(List.of("http://localhost:5173"));
        config.setAllowedMethods(List.of("GET","POST","PUT","DELETE","PATCH","OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return source;
    }
}
