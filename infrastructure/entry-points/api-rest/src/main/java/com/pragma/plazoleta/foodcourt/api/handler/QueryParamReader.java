package com.pragma.plazoleta.foodcourt.api.handler;

import com.pragma.plazoleta.foodcourt.api.error.ApiErrorMessage;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.function.ServerRequest;

public final class QueryParamReader {

    private QueryParamReader() {}

    public static Long readId(ServerRequest request, String parameterName, ApiErrorMessage invalidIdMessage) {
        try {
            return request.param(parameterName)
                    .map(Long::valueOf)
                    .orElse(null);
        } catch (NumberFormatException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, invalidIdMessage.getMessage(), exception);
        }
    }
}
