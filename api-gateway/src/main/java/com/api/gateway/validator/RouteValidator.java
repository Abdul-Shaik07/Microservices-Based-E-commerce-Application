package com.api.gateway.validator;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Predicate;

@Component
public class RouteValidator {

    public static final List<String> openApiEndPoints = List.of(
            "/auth/api/login",
            "/auth/api/register"
    );

    public Predicate<String> isSecured =
            uri -> openApiEndPoints
                    .stream()
                    .noneMatch(uri::contains);
}
