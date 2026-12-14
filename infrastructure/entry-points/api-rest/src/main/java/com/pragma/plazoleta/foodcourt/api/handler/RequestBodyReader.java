package com.pragma.plazoleta.foodcourt.api.handler;

import com.pragma.plazoleta.foodcourt.api.error.ApiErrorMessage;
import jakarta.servlet.ServletException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.function.ServerRequest;

import java.io.IOException;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class RequestBodyReader {

    private static final String ERROR_SEPARATOR = ", ";

    private final Validator validator;

    public <T> T readBody(ServerRequest request, Class<T> bodyType) throws ServletException, IOException {
        T body = request.body(bodyType);
        if (body == null) {
            throw new HttpMessageNotReadableException(
                    ApiErrorMessage.MISSING_BODY.getMessage(),
                    new ServletServerHttpRequest(request.servletRequest())
            );
        }
        validateBody(body);
        return body;
    }

    private <T> void validateBody(T body) {
        String errors = validator.validate(body).stream()
                .map(violation -> violation.getPropertyPath() + " " + violation.getMessage())
                .sorted()
                .collect(Collectors.joining(ERROR_SEPARATOR));

        if (!errors.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, errors);
        }
    }
}
