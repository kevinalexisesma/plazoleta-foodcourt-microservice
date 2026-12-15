package com.pragma.plazoleta.foodcourt.api.handler;

import com.pragma.plazoleta.foodcourt.api.error.ApiErrorMessage;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.function.ServerRequest;

import java.security.Principal;

public final class AuthenticatedUserReader {

    private static final String RESTAURANT_ID_CLAIM = "restaurantId";

    private AuthenticatedUserReader() {}

    public static Long readUserId(ServerRequest request) {
        Principal principal = request.principal()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, ApiErrorMessage.MISSING_USER.getMessage()));
        return Long.valueOf(principal.getName());
    }

    public static Long readRestaurantId(ServerRequest request) {
        String restaurantId = request.principal()
                .filter(JwtAuthenticationToken.class::isInstance)
                .map(JwtAuthenticationToken.class::cast)
                .map(authentication -> authentication.getToken().getClaimAsString(RESTAURANT_ID_CLAIM))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, ApiErrorMessage.MISSING_RESTAURANT.getMessage()));
        return Long.valueOf(restaurantId);
    }
}
