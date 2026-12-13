package com.pragma.plazoleta.foodcourt.api.handler;

import com.pragma.plazoleta.foodcourt.api.error.ApiErrorMessage;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.function.ServerRequest;

public final class PathVariableReader {

    private PathVariableReader() {}

    public static Long readId(ServerRequest request, String variableName, ApiErrorMessage invalidIdMessage) {
        String id = request.pathVariable(variableName);
        try {
            return Long.valueOf(id);
        } catch (NumberFormatException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, invalidIdMessage.getMessage(), exception);
        }
    }
}
