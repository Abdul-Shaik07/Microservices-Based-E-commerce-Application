package com.api.gateway.filter;

import com.api.gateway.service.JwtService;
import com.api.gateway.validator.RouteValidator;
import lombok.RequiredArgsConstructor;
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
public class JwtAuthenticationFilter implements WebFilter {

    private final JwtService jwtService;
    private final RouteValidator routeValidator;
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {

        String path = exchange.getRequest().getURI().getPath();
        if(!routeValidator.isSecured.test(path)) {
            System.out.println("first debugging");
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);
        System.out.println("Authorization Header: " +authHeader);

        if(authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            System.out.println("unauthorized - 1");
            return exchange.getResponse().setComplete();
        }

        System.out.println("Reached after header validation");

        String token = "";
        try {
            token = authHeader.substring(7);
            System.out.println("Token: " +token);
        } catch(Exception e) {
            System.out.println("token error");
        }

        if(!jwtService.validateToken(token)) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            System.out.println("Invalid token");
            return exchange.getResponse().setComplete();
        }

        String username = jwtService.extractUsername(token);
        System.out.println("Username: " +username);
        String role = jwtService.extractRole(token);
        System.out.println("Role: " +role);



        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                new UsernamePasswordAuthenticationToken(username,
                        null,
                        List.of(new SimpleGrantedAuthority(role)));

        return chain.filter(exchange)
                .contextWrite(ReactiveSecurityContextHolder.withAuthentication(usernamePasswordAuthenticationToken));
    }
}
