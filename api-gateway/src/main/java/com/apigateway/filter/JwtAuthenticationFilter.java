package com.apigateway.filter;

import com.apigateway.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements GlobalFilter {

    private final JwtService jwtService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        System.out.println("ENTRY POINT");

        String path = exchange.getRequest().getURI().getPath();

        // Allow auth-service without JWT
        if (path.startsWith("/auth")) {
            System.out.println("✅ Auth path allowed");
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

        System.out.println("🔹 Authorization header: " + authHeader);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("❌ Missing or invalid Authorization header");
            return unauthorized(exchange);
        }

        String token = authHeader.substring(7);
        System.out.println("🔹 Token received");

        try {
            jwtService.validateToken(token);
            System.out.println("✅ Token validated");
        } catch (Exception e) {
            System.out.println("❌ Token validation failed");
            e.printStackTrace();
            return unauthorized(exchange);
        }

        String role = jwtService.extractRole(token);
        String username = jwtService.extractUsername(token);

        System.out.println("ROLE: " + role + ", USERNAME: " + username);

        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(exchange.getRequest().mutate()
                        .header("X-User-Role", role)
                        .header("X-Username", username)
                        .build())
                .build();

        return chain.filter(mutatedExchange); // ✅ IMPORTANT
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }
}
