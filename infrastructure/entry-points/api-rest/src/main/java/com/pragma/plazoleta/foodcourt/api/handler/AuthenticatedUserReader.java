package com.pragma.plazoleta.foodcourt.api.handler;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.function.ServerRequest;

import java.security.Principal;

public final class AuthenticatedUserReader {

    private static final String MISSING_USER_MESSAGE = "The request has no authenticated user";

    private AuthenticatedUserReader() {}

    public static Long readUserId(ServerRequest request) {
        Principal principal = request.principal()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, MISSING_USER_MESSAGE));
        return Long.valueOf(principal.getName());
    }
}
