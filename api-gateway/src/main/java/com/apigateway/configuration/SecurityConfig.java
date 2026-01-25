package com.apigateway.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain getSecurityWebFilterChain(ServerHttpSecurity serverHttpSecurity) {
        return serverHttpSecurity.
                csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchange -> exchange
                        // PUBLIC
                        .pathMatchers("/auth/**").permitAll()
                        .pathMatchers(HttpMethod.GET, "/products/api/**").permitAll()

                        // USER
                        .pathMatchers("/cart/api/**").hasRole("USER")
                        .pathMatchers("/order/api/**").hasRole("USER")

                        // ADMIN
                        .pathMatchers(HttpMethod.POST,"/products/api/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.PUT, "/products/api/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.DELETE, "/products/api/**").hasRole("ADMIN")
                        .anyExchange().authenticated()).build();

    }
}
