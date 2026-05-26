package com.api.gateway.filter;

import com.api.gateway.service.JwtService;
import com.api.gateway.validator.RouteValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter implements WebFilter {

    private final JwtService jwtService;
    private final RouteValidator routeValidator;
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {

        String path = exchange.getRequest().getURI().getPath();
        log.info("PATH:{}", path);
        log.info("IS SECURED:{}", routeValidator.isSecured.test(path));
        if(!routeValidator.isSecured.test(path)) {
            System.out.println("first debugging");
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);
        log.info("Authorization Header: {}", authHeader);
//        System.out.println("Authorization Header: " +authHeader);

        if(authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
//            System.out.println("unauthorized - 1");
            return exchange.getResponse().setComplete();
        }

        log.info("Reached after header validation");
        // System.out.println("Reached after header validation");

        String token = "";
        try {
            token = authHeader.substring(7);
            log.info("Gateway Token: {}", token);
            // System.out.println("Gateway Token: " +token);
        } catch(Exception e) {
            log.error("Token error: {}", e.getMessage());
            // System.out.println("token error");
        }

        if(!jwtService.validateToken(token)) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            log.warn("Invalid Token: {}", token);
            //System.out.println("Invalid token");
            return exchange.getResponse().setComplete();
        }

        String username = jwtService.extractUsername(token);
        log.info("Username: {}", username);
        // System.out.println("Username: " +username);
        String role = jwtService.extractRole(token);
        log.info("Role: {}", role);
        // System.out.println("Role: " +role);
        Long userId = jwtService.extractUserId(token);
        log.info("User Id: {}", userId);
//        System.out.println("User Id: " +userId);
        String email = jwtService.extractEmail(token);
        log.info("Email: {}", email);


        ServerWebExchange exchange1 = exchange.mutate()
                .request(builder -> builder.header("X-User-Id", String.valueOf(userId))
                        .header("X-User-Email", email)
                        .header("X-User-Name", username)).build();

        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                new UsernamePasswordAuthenticationToken(username,
                        null,
                        List.of(new SimpleGrantedAuthority(role)));

        return chain.filter(exchange1)
                .contextWrite(ReactiveSecurityContextHolder.withAuthentication(usernamePasswordAuthenticationToken));
    }
}
